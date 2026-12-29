rootProject.name = "blocktics-workspace"

// Cada carpeta de src/plugins con su build.gradle.kts es un módulo: no hace falta registrarlo aquí
file("src/plugins").listFiles { dir -> dir.resolve("build.gradle.kts").isFile }?.sorted()?.forEach { dir ->
    include(dir.name)
    project(":${dir.name}").projectDir = dir
}
