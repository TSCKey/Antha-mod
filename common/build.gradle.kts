plugins {
    id("net.neoforged.moddev")
}

// Compiled against plain Minecraft only to prove that no loader code slipped in. The loaders compile these sources again.
neoForge {
    neoFormVersion = sc.properties["deps.neoform"]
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
