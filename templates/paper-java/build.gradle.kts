plugins {
    java
    alias(libs.plugins.shadow)
}

group = "__PACKAGE_NAME__"
version = System.getenv("PLUGIN_VERSION")?.takeIf { it.isNotBlank() } ?: "0.1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
__COMMON_REPO_BLOCK__}

dependencies {
    compileOnly(libs.paper.api)
__COMMON_DEP_BLOCK__
    testImplementation(libs.paper.api)
    testImplementation(libs.mockbukkit)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing"))
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "name" to "__DISPLAY_NAME__",
        "main" to "__PACKAGE_NAME__.__DISPLAY_NAME__Plugin",
        "apiVersion" to "__PAPER_API_VERSION__"
    )
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.shadowJar {
    archiveBaseName.set("__PLUGIN_SLUG__")
    archiveClassifier.set("all")
__COMMON_RELOCATE_BLOCK__}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.test {
    useJUnitPlatform()
}
