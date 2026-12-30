# BlockTics SDK

Contratos de Java y plantilla de proyectos para crear componentes sobre [BlockTics](https://github.com/blocktics/blocktics).

| Carpeta | Contenido |
|---|---|
| `src/` | `io.blocktics:blocktics-sdk`: `PlatformApp`, `PlatformAPI`, `DomainEvent`, `BaseEntity`, plugins, permisos y respaldos |
| [`workspace-template/`](workspace-template/README.md) | Proyecto vacío listo para copiar: contenidos, plugins y Docker Compose |

## Requisitos

- JDK 25
- Docker, para ejecutar un proyecto con la imagen `blocktics/core`

| SDK | Core | Spring Boot | Jackson |
|---|---|---|---|
| 2.x | 2.x | 4.2 | 3 |

## Usarlo

En Gradle, solo para compilar. En ejecución lo aporta el core:

```kotlin
compileOnly("io.blocktics:blocktics-sdk:2.0.0")
```

Mientras la versión que necesitas no esté publicada, instálala en tu equipo (`~/.m2`) desde esta carpeta:

```bash
./gradlew publishToMavenLocal -PreleaseVersion=2.0.0
```

Para empezar un proyecto, copia `workspace-template/` y sigue su [README](workspace-template/README.md). Trae plantillas de
plugin: aplicación, componente y suite.

## Desarrollarlo

```bash
./gradlew build                  # compila y ejecuta las pruebas
bash scripts/check-template.sh   # compila un plugin de cada plantilla
```

Las referencias `ADR-00XX` del código son decisiones de arquitectura documentadas en el repositorio del core.

## Participar

[Cómo contribuir](CONTRIBUTING.md) e [informar una vulnerabilidad](SECURITY.md), siempre en privado.

## Licencia

[Apache 2.0](LICENSE). Tus plugins y proyectos pueden tener la licencia que elijas, también cerrada. El core tiene su propia
licencia, LGPL v3 o posterior.

La licencia no concede derechos sobre el nombre ni el logotipo de BlockTics:
[qué puedes hacer con ellos](https://github.com/blocktics/blocktics/blob/main/TRADEMARK.md).
