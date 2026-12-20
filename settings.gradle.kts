pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

rootProject.name = "CBots"

stonecutter {
    create(rootProject) {
        versions(
                "1.21.11",
                "26.1", "26.1.1", "26.1.2",
                "26.2",
                "26.3",
                "26.4", "26.4.1"
        ).buildscript("build.fabric.gradle.kts")
        vcsVersion = "26.3"
    }
}
