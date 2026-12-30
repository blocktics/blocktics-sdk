version = "1.0.0"

// El JAR no lleva dentro los contratos: los aporta ejemplo-api, que se activa antes
extra["pluginDependencies"] = "ejemplo-api@>=1.0.0"

dependencies {
    compileOnly(project(":ejemplo-api"))
    compileOnly("org.flywaydb:flyway-core")
    testImplementation(project(":ejemplo-api"))
    testImplementation("tools.jackson.core:jackson-databind")
    testImplementation("org.springframework.boot:spring-boot-starter-jdbc")
}
