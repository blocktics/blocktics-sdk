version = "1.0.0"

// El JAR no lleva dentro los contratos: los aporta ejemplo-api, que se activa antes
extra["pluginDependencies"] = "ejemplo-api@>=1.0.0,ejemplo-service@>=1.0.0"

dependencies {
    compileOnly(project(":ejemplo-api"))
}
