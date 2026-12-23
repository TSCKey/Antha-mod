pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    // Picks the right Fabric Loom: Minecraft 26.1 and newer need a different one than older versions.
    id("dev.kikugie.loom-back-compat") version "0.4.3"
    // Downloads the Java version a Minecraft version needs when it isn't installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "antha"

// common holds the game code; every loader compiles it into its own jar, for each Minecraft version it supports.
stonecutter {
    create(rootProject) {
        branch("common") { versions("1.20.1", "1.21.1", "26.1.2") }
        branch("fabric") { versions("1.20.1", "1.21.1") }
        branch("forge") { versions("1.20.1") }
        branch("neoforge") { versions("1.21.1", "26.1.2") }
        vcsVersion = "1.21.1"
    }
}
