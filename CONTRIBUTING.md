# Contribuir al SDK de BlockTics

Valen las mismas reglas que en el core: [guía de contribución](https://github.com/blocktics/blocktics/blob/main/CONTRIBUTING.md) y
[gobernanza](https://github.com/blocktics/blocktics/blob/main/GOVERNANCE.md).

Lo propio de este:

- **Los contratos son públicos.** Los plugins ya compilados dependen de ellos. Antes de cambiar o quitar una interfaz, abre un issue: un
  cambio incompatible solo entra en una versión mayor.
- **Aquí van contratos, no implementaciones.** El comportamiento está en el [core](https://github.com/blocktics/blocktics).
- **La plantilla no lleva datos de proyectos reales**, claves ni nombres de clientes.

Antes de enviar el pull request:

```bash
./gradlew build
bash scripts/check-template.sh
```

Los plugins que crees con el SDK son tuyos: no tienes que enviarlos aquí.
