plugins {
    `java-library`
    `maven-publish`
    id("io.spring.dependency-management") version "1.1.7"
}

// Debe coincidir con la versión de Spring Boot de blocktics-core
val springBootVersion = "4.2.1"
val javaTargetVersion = 25

group = "io.blocktics"
// 2.x = generación Spring Boot 4 / Jackson 3. Al publicar se fija con -PreleaseVersion=X.Y.Z
version = providers.gradleProperty("releaseVersion").getOrElse("2.0.0-SNAPSHOT")

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaTargetVersion))
    }
    withSourcesJar()
    withJavadocJar()
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
    }
}

dependencies {
    api("org.springframework:spring-context")
    api("jakarta.persistence:jakarta.persistence-api")
    api("jakarta.validation:jakarta.validation-api")
    // En ejecución los aporta el core
    compileOnly("jakarta.servlet:jakarta.servlet-api")
    compileOnly("org.springframework:spring-jdbc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaTargetVersion)
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
    (options as StandardJavadocDocletOptions).apply {
        charSet = "UTF-8"
        docEncoding = "UTF-8"
        addStringOption("Xdoclint:none", "-quiet")
    }
}

tasks.withType<Jar>().configureEach {
    metaInf { from("LICENSE", "NOTICE") }
}

tasks.jar {
    manifest {
        attributes("Spring-Boot-Version" to springBootVersion)
    }
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            versionMapping {
                usage("java-api") {
                    fromResolutionOf("runtimeClasspath")
                }
                usage("java-runtime") {
                    fromResolutionResult()
                }
            }
            pom {
                name.set("BlockTics SDK")
                description.set("Contratos de plataforma: PlatformApp, PlatformAPI, BaseEntity, DomainEvent y tipos compartidos")
                url.set("https://github.com/blocktics/blocktics-sdk")
                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        name.set("Juan Martinez")
                        organization.set("BlockTics")
                    }
                }
                scm {
                    url.set("https://github.com/blocktics/blocktics-sdk")
                    connection.set("scm:git:https://github.com/blocktics/blocktics-sdk.git")
                }
            }
        }
    }
}
