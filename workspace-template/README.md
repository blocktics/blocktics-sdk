# BlockTics Workspace Template

Plantilla mínima para crear un proyecto independiente sobre **BlockTics Core** sin copiar el código fuente de la plataforma.

La plantilla y `blocktics-sdk` tienen licencia Apache 2.0: el proyecto que crees con ellos puede tener la que elijas, también
cerrada.

**Generación 2.x:** Java 25, Spring Boot 4.2.1 y Jackson 3 (`tools.jackson.*`), con `blocktics-sdk` 2.0.0
y la imagen `ghcr.io/blocktics/core:2.0.0`. Los JAR compilados con la plantilla 1.x (Spring Boot 3.5) no cargan en este core:
el `MANIFEST.MF` debe traer `Spring-Boot-Version: 4.x`, que esta plantilla escribe sola. Para pasar un workspace 1.x,
ver la sección 3.

## 1. Qué necesitas

- **JDK 25** y **Docker**.
- **`blocktics-sdk` 2.0.0.** Gradle lo descarga si está publicado. Si no, instálalo en tu equipo desde el repositorio
  [blocktics-sdk](https://github.com/blocktics/blocktics-sdk):
  ```bash
  ./gradlew publishToMavenLocal -PreleaseVersion=2.0.0
  ```
- **La imagen de BlockTics** es pública y Docker la descarga sola: `ghcr.io/blocktics/core:2.0.0`.

## 2. Crear un workspace nuevo

La regla de la estructura: **lo que escribe una persona va en `src/`; lo que se genera va en `deploy/`**, que no se
versiona. Detalle en el [estándar de proyectos](https://github.com/blocktics/blocktics/blob/main/docs/guides/WORKSPACE_STANDARD.md).

```text
src/initializer/   sitio, páginas y contenidos iniciales (JSON)
src/plugins/       módulos Java; cada carpeta con build.gradle.kts se compila sola
plantillas/        modelos de plugin que copia scripts/crear-plugin.sh
src/frontend/      Client Extensions con build propio (Vite, Svelte…); compilan hacia deploy/static/extensions/
src/static/        logos, imágenes y JavaScript escrito a mano
src/config/        application-*.yml opcionales
deploy/            generado: plugins/, extensions/, static/
docker/            docker-compose.yml, .env, secrets/, backups/
scripts/           crear-plugin.sh, respaldar.sh, restaurar.sh, desplegar.sh
```

1. Copia el contenido de `workspace-template/` a la carpeta de tu proyecto, fuera de este repositorio.
2. Edita `src/initializer/` (`manifest.json`, `site.json`, `pages.json`, `contents.json`). En `presets/` hay manifiestos de
   ejemplo por sector para reemplazar `manifest.json`; después puedes borrar esa carpeta.
3. Copia `docker/.env.example` a `docker/.env` y completa nombre, puerto, dominio y contraseñas. La del administrador:
   mínimo 12 caracteres con mayúscula, minúscula, número y símbolo.
4. Crea las claves, una sola vez y **antes** del primer arranque:
   ```bash
   docker compose -f docker/docker-compose.yml --profile setup run --rm secrets
   ```
5. Si el proyecto tiene plugins propios ([cómo crear uno](#crear-un-plugin)), compílalos. `copyPlugins` es el destino normal; `copyExtensions` es solo para JAR que
   deban ir en el classpath del core (por ejemplo, con entidades JPA). No copies el mismo JAR a los dos:
   ```bash
   ./gradlew copyPlugins
   ```
6. Levanta el proyecto:
   ```bash
   docker compose -f docker/docker-compose.yml up -d
   ```

Al arrancar por primera vez con `BLOCKTICS_INITIALIZER_HEADLESS=true`, BlockTics crea la instancia, el usuario `SUPER_ADMIN`, habilita las apps indicadas en `manifest.json` y ejecuta los `SiteInitializerHandler` del proyecto de forma idempotente.

> `deploy/plugins/` también guarda lo que se instala desde el Marketplace del panel: respáldala antes de borrarla.

### Crear un plugin

```bash
bash scripts/crear-plugin.sh aplicacion notas
```

| Forma | Cuándo | Qué crea |
|---|---|---|
| `aplicacion` | Un tema pequeño, en un solo JAR | Tabla, permisos, menú, pantalla de administración y widget |
| `componente` | Solo un widget para las páginas | El widget y sus campos |
| `suite` | Un tema grande, en varios JAR que se actualizan por separado | `-api` (contratos), `-service` (datos y reglas) y `-admin-web` (pantalla) |

El resultado ya compila y se puede activar: cámbialo a tu gusto. El nombre va en minúsculas y sin guiones, porque se usa en
paquetes, tablas, rutas y permisos.

Para ponerlo en marcha sin reiniciar, compila con `./gradlew build` y sube el JAR de `src/plugins/<nombre>/build/libs/` en
**Apps → Subir App (.jar)**. En una suite, primero `-api`, luego `-service` y después el resto.

Al publicar una versión nueva, cambia `version` en su `build.gradle.kts`: `plugin.json` la toma de ahí. En `aplicacion` y
`-service`, cambia también la de `*App.java`; una prueba avisa si no coinciden.

> Un JAR tiene acceso a todo el servidor, aunque declare pocos permisos. Activa solo los que conozcas.

## 3. Respaldar, restaurar y desplegar

Los tres comandos solo necesitan Docker y Bash; en Windows, ejecútalos desde Git Bash.

| Qué | Dónde está | ¿Se respalda? |
|---|---|---|
| Base de datos, y otras que crees en el mismo servidor | volumen `postgres_data` | Sí |
| Imágenes y documentos | volumen `media_s3_data` | Sí |
| Configuración y claves | `docker/.env`, `docker/secrets/` | Sí |
| Módulos compilados y los instalados desde el panel | `deploy/` | Sí |
| Sesiones y caché | volumen `redis_data` | No: al restaurar hay que volver a iniciar sesión |
| Páginas iniciales, imágenes del diseño y código | `src/` | No: están en git y en el paquete de despliegue |

Si añades un servicio con su propio volumen, `respaldar.sh` lo incluye solo y lo detiene unos segundos para copiarlo. Para
una base de datos es mejor su propia herramienta: excluye el volumen con `SIN_COPIAR` en `scripts/comun.sh`.

**Respaldar.** Crea `docker/backups/<fecha>/` y comprueba que la base se puede restaurar. Los archivos no están
disponibles durante unos segundos.

```bash
bash scripts/respaldar.sh
sudo bash scripts/respaldar.sh programar     # cada noche, en un servidor Linux
```

Un respaldo en el mismo equipo no protege si se daña el disco. Para enviar una copia cifrada a otro lugar, completa
`RESPALDO_REMOTO` en `docker/.env` y pon las credenciales de [rclone](https://rclone.org/docs/#environment-variables) en
`docker/respaldo/rclone.env`. **Guarda `docker/respaldo/clave` fuera del equipo:** sin ella esa copia no se puede abrir.

**Restaurar.** Vuelve a un respaldo; antes guarda el estado actual. En un servidor nuevo, copia el paquete de despliegue y
el respaldo: recupera también la configuración y las claves.

```bash
bash scripts/restaurar.sh docker/backups/20270101-030000
```

**Desplegar.** En tu equipo se crea el paquete, sin claves ni datos; en el servidor se aplica. Antes respalda, y si la
aplicación no arranca vuelve sola al código y a la versión anteriores.

```bash
bash scripts/desplegar.sh empaquetar                 # en tu equipo, después de compilar
bash scripts/desplegar.sh mi-proyecto-20270101.tgz   # en el servidor
bash scripts/desplegar.sh 2.0.1                      # cambiar la versión de BlockTics
```

> Volver atrás recupera los archivos y la versión, no la base de datos. Si la versión nueva ya cambió las tablas y la
> anterior no arranca con ellas, usa `restaurar.sh` con el respaldo que se hizo justo antes.

En un servidor, la aplicación solo escucha en `127.0.0.1`: publícala con un proxy HTTPS. Los límites de memoria de cada
contenedor se ajustan en `docker/.env`.

## 4. Migrar un workspace de la plantilla 1.x (Spring Boot 3.5)

1. En `build.gradle.kts`: `blockticsSdkVersion = "2.0.0"`, `springBootVersion = "4.2.1"`,
   `spring-boot-starter-web` → `spring-boot-starter-webmvc`, y en el `jar` el atributo
   `"Spring-Boot-Version" to springBootVersion` (copia el bloque de esta plantilla).
2. Jackson 3: `com.fasterxml.jackson.databind.*` / `core.*` → `tools.jackson.databind.*` / `tools.jackson.core.*`
   (las anotaciones `com.fasterxml.jackson.annotation.*` no cambian). En el árbol JSON, `asText()` → `asString()`,
   `fields()` → `properties()`, y las variantes sin argumento de `asString()`/`asInt()`… lanzan error con valores no
   convertibles: usa `asString("")`, `asInt(0)`… si el JSON viene de usuarios. `JacksonException` ya no es
   `IOException`: revisa los `catch` alrededor de `readValue`/`readTree`.
3. Paquetes movidos de Spring Boot 4 (`EntityScan`, `FlywayMigrationStrategy`, `AutoConfigureMockMvc`, …) y
   Redis con `Duration` en vez de `TimeUnit`. La guía completa está en la
   [guía de migración](https://github.com/blocktics/blocktics/blob/main/docs/development/SPRING_BOOT_4_MIGRATION.md).
4. `plugin.json`: `"coreVersionRange": ">=2.0.0 <3.0.0"`.
5. `BLOCKTICS_CORE_IMAGE=ghcr.io/blocktics/core:2.0.0` en `docker/.env` y recompilar con `./gradlew copyPlugins` (o `copyExtensions`).

> Los JAR que se montan en `deploy/extensions` (`LOADER_PATH`) entran al classpath del core al arrancar y no pasan por la
> validación de plugins: un JAR 1.x ahí hace fallar el arranque del contenedor. Recompílalos antes de cambiar la imagen.
