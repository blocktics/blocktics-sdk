# BlockTics Workspace Template

Plantilla mínima para crear un proyecto independiente sobre **BlockTics Core** sin copiar el código fuente de la plataforma.

La plantilla y `blocktics-sdk` tienen licencia Apache 2.0: el proyecto que crees con ellos puede tener la que elijas, también
cerrada.

**Generación 2.x:** Java 25, Spring Boot 4.2.1 y Jackson 3 (`tools.jackson.*`), con `blocktics-sdk` 2.0.0
y la imagen `blocktics/core:2.0.0`. Los JAR compilados con la plantilla 1.x (Spring Boot 3.5) no cargan en este core:
el `MANIFEST.MF` debe traer `Spring-Boot-Version: 4.x`, que esta plantilla escribe sola. Para pasar un workspace 1.x,
ver la sección 3.

## 1. Qué necesitas

- **JDK 25** y **Docker**.
- **`blocktics-sdk` 2.0.0.** Gradle lo descarga si está publicado. Si no, instálalo en tu equipo desde el repositorio
  [blocktics-sdk](https://github.com/blocktics/blocktics-sdk):
  ```bash
  ./gradlew publishToMavenLocal -PreleaseVersion=2.0.0
  ```
- **La imagen `blocktics/core:2.0.0`.** Si no está publicada, constrúyela desde el repositorio
  [blocktics](https://github.com/blocktics/blocktics):
  ```bash
  ./gradlew :platform:blocktics-core:bootJar -x test
  docker build -f infrastructure/docker/core/Dockerfile.runtime -t blocktics/core:2.0.0 .
  ```

## 2. Crear un workspace nuevo

La regla de la estructura: **lo que escribe una persona va en `src/`; lo que se genera va en `deploy/`**, que no se
versiona. Detalle en el [estándar de proyectos](https://github.com/blocktics/blocktics/blob/main/docs/guides/WORKSPACE_STANDARD.md).

```text
src/initializer/   sitio, páginas y contenidos iniciales (JSON)
src/plugins/       módulos Java; cada carpeta con build.gradle.kts se compila sola
src/frontend/      Client Extensions con build propio (Vite, Svelte…); compilan hacia deploy/static/extensions/
src/static/        logos, imágenes y JavaScript escrito a mano
src/config/        application-*.yml opcionales
deploy/            generado: plugins/, extensions/, static/
docker/            docker-compose.yml, .env, secrets/, backups/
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
5. Si el proyecto tiene plugins propios, compílalos. `copyPlugins` es el destino normal; `copyExtensions` es solo para JAR que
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

## 3. Migrar un workspace de la plantilla 1.x (Spring Boot 3.5)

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
5. `BLOCKTICS_CORE_IMAGE=blocktics/core:2.0.0` en `docker/.env` y recompilar con `./gradlew copyPlugins` (o `copyExtensions`).

> Los JAR que se montan en `deploy/extensions` (`LOADER_PATH`) entran al classpath del core al arrancar y no pasan por la
> validación de plugins: un JAR 1.x ahí hace fallar el arranque del contenedor. Recompílalos antes de cambiar la imagen.
