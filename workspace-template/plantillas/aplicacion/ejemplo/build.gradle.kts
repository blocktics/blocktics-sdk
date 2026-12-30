version = "1.0.0"

dependencies {
    compileOnly("org.flywaydb:flyway-core")
    testImplementation("tools.jackson.core:jackson-databind")
    testImplementation("org.springframework.boot:spring-boot-starter-jdbc")
}
