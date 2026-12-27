plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.shadow)
}

group = "__PACKAGE_NAME__"
version = System.getenv("PLUGIN_VERSION")?.takeIf { it.isNotBlank() } ?: "0.1.0-SNAPSHOT"

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
__COMMON_REPO_BLOCK__}

dependencies {
    compileOnly(libs.velocity.api)
__COMMON_DEP_BLOCK__
    testImplementation(libs.velocity.api)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "id" to "__PLUGIN_ID__",
        "name" to "__DISPLAY_NAME__",
        "main" to "__PACKAGE_NAME__.__DISPLAY_NAME__Plugin"
    )
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("velocity-plugin.json") {
        expand(props)
    }
}

tasks.shadowJar {
    archiveBaseName.set("__PLUGIN_SLUG__")
    archiveClassifier.set("all")
    relocate("kotlin", "__PACKAGE_NAME__.libs.kotlin")
__COMMON_RELOCATE_BLOCK__}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.test {
    useJUnitPlatform()
}
