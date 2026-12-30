import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

plugins {
    id("io.spring.dependency-management") version "1.1.7" apply false
}

// Generación 2.x del SDK = blocktics-core con Spring Boot 4 / Jackson 3.
// Debe coincidir con la versión de Spring Boot del core: el core rechaza los JAR de otra generación.
val blockticsSdkVersion = "2.0.0"
val springBootVersion = "4.2.1"

allprojects {
    group = "io.blocktics.apps"
    version = "2.0.0-SNAPSHOT"

    repositories {
        mavenLocal()
        mavenCentral()
    }
}

subprojects {
    if (childProjects.isNotEmpty()) return@subprojects

    apply(plugin = "java-library")
    apply(plugin = "io.spring.dependency-management")

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_25
        targetCompatibility = JavaVersion.VERSION_25
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    extensions.configure<DependencyManagementExtension> {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
        }
    }

    dependencies {
        // Solo contratos del SDK (el runtime los provee blocktics/core en el contenedor)
        "compileOnly"("io.blocktics:blocktics-sdk:$blockticsSdkVersion")
        "compileOnly"("org.springframework.boot:spring-boot-starter-webmvc")
        "compileOnly"("org.springframework.boot:spring-boot-starter-data-jpa")
        "compileOnly"("org.springframework.boot:spring-boot-starter-thymeleaf")
        "compileOnly"("org.springframework.boot:spring-boot-starter-security")

        "testImplementation"("io.blocktics:blocktics-sdk:$blockticsSdkVersion")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<JavaCompile>().configureEach {
        // Sin esto, en Windows los acentos se compilan mal y Spring no conoce los nombres de los parámetros
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    // En plugin.json, "@version@" toma la versión del build.gradle.kts del plugin
    tasks.named<ProcessResources>("processResources") {
        val pluginVersion = project.version.toString()
        inputs.property("pluginVersion", pluginVersion)
        filteringCharset = "UTF-8"
        filesMatching("META-INF/blocktics/plugin.json") {
            filter { it.replace("@version@", pluginVersion) }
        }
    }

    // Cabeceras PF4J estándar para hot-deploy (ADR-0061)
    tasks.named<Jar>("jar") {
        manifest {
            attributes(
                "Plugin-Id" to project.name,
                "Plugin-Version" to project.version.toString(),
                // El core la exige para cargar el JAR (PluginBuildCompatibility, Spring Boot 4.x)
                "Spring-Boot-Version" to springBootVersion
            )
            val pf4jDeps = project.findProperty("pluginDependencies")?.toString()
            if (!pf4jDeps.isNullOrBlank()) {
                attributes("Plugin-Dependencies" to pf4jDeps)
            }
        }
    }
}

// Destino normal de tus plugins: deploy/plugins/enabled (PF4J, se cargan en caliente)
tasks.register<Copy>("copyPlugins") {
    dependsOn(subprojects.filter { it.childProjects.isEmpty() }.map { it.tasks.named("jar") })
    from(subprojects.filter { it.childProjects.isEmpty() }.map { it.layout.buildDirectory.dir("libs") }) {
        include("*.jar")
        exclude("*-plain.jar")
    }
    into(layout.projectDirectory.dir("deploy/plugins/enabled"))
}

// Solo para JAR que deban ir en el classpath del core (p. ej. entidades JPA): deploy/extensions (LOADER_PATH, exige reiniciar)
tasks.register<Copy>("copyExtensions") {
    dependsOn(subprojects.filter { it.childProjects.isEmpty() }.map { it.tasks.named("jar") })
    from(subprojects.filter { it.childProjects.isEmpty() }.map { it.layout.buildDirectory.dir("libs") }) {
        include("*.jar")
        exclude("*-plain.jar")
    }
    into(layout.projectDirectory.dir("deploy/extensions"))
}
