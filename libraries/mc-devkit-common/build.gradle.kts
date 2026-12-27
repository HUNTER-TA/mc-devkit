plugins {
    `java-library`
    `maven-publish`
}

val libGroupId = System.getenv("MAVEN_GROUP_ID")?.takeIf { it.isNotBlank() } ?: "io.github.mcdevkit"
val libVersion = libs.versions.mcDevkitCommon.get()

group = libGroupId
version = libVersion

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    // Paper and Velocity both provide Adventure at runtime.
    compileOnly(libs.adventure.api)
    compileOnly(libs.adventure.minimessage)
    compileOnly(libs.adventure.plain)

    testImplementation(libs.adventure.api)
    testImplementation(libs.adventure.minimessage)
    testImplementation(libs.adventure.plain)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.addAll(listOf("-Xlint:all,-processing", "-Werror"))
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            groupId = libGroupId
            artifactId = "mc-devkit-common"
            version = libVersion

            pom {
                name.set("mc-devkit-common")
                description.set("Lightweight shared utilities for Paper and Velocity Minecraft plugins.")
            }
        }
    }
    repositories {
        maven {
            name = "localStaging"
            val stagingDir = System.getenv("MAVEN_STAGING_DIR")
                ?.takeIf { it.isNotBlank() }
                ?.let { file(it) }
                ?: layout.buildDirectory.dir("local-staging").get().asFile
            url = stagingDir.toURI()
        }
    }
}
