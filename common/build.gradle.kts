import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension

plugins {
    `java-library`
}

// Compiled against plain Minecraft only to prove that no loader code slipped in. The loaders compile these sources again.
if (sc.current.parsed < "1.20.2") {
    apply(plugin = "net.neoforged.moddev.legacyforge")
    configure<LegacyForgeExtension> { mcpVersion = sc.current.version }
} else {
    apply(plugin = "net.neoforged.moddev")
    configure<NeoForgeExtension> { neoFormVersion = sc.properties["deps.neoform"] }
}

dependencies {
    compileOnly("net.fabricmc:sponge-mixin:0.15.5+mixin.0.8.7")
    compileOnly("io.github.llamalad7:mixinextras-common:0.4.1")
}

java.toolchain.languageVersion = JavaLanguageVersion.of(sc.properties["mod.java"])

for (tool in listOf("gametest", "clientCheck")) sourceSets.register(tool) {
    compileClasspath += sourceSets.main.get().run { compileClasspath + output }
}

repositories {
    maven("https://maven.fabricmc.net/")
    mavenCentral()
}
