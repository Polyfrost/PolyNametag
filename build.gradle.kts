plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    oneconfig()
    api()
    publishing {
        maven = true
        mavenArtifactId = "{id}-{mc}"
    }
}

dependencies {
    if (sc.current.project.endsWith("-ornithe")) {
        modCompileOnly("maven.modrinth:argentum:${polyfrost.prop("deps.argentum")}") { isTransitive = false }
    }
}
