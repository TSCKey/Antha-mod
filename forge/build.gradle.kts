plugins {
    id("net.neoforged.moddev.legacyforge")
}

val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)

version = "${sc.properties["mod.version"]}+${sc.current.version}-forge"
group = sc.properties["mod.group"]
base.archivesName = sc.properties["mod.id"]

sourceSets {
    main {
        java.srcDir(common.sourceSets["main"].java)
        resources.srcDir(common.sourceSets["main"].resources)
    }
    // Developer tools that never ship: the in-world tests and the scripted client.
    for (tool in listOf("gametest", "clientCheck")) register(tool) {
        java.srcDir(common.sourceSets[tool].java)
        resources.srcDir(common.sourceSets[tool].resources)
        compileClasspath += main.get().run { compileClasspath + output }
        runtimeClasspath += main.get().run { runtimeClasspath + output }
    }
}

dependencies {
    val mixinExtras = sc.properties["deps.mixinextras"]
    compileOnly("io.github.llamalad7:mixinextras-common:$mixinExtras")
    annotationProcessor("io.github.llamalad7:mixinextras-common:$mixinExtras")
    implementation("io.github.llamalad7:mixinextras-forge:$mixinExtras")
    jarJar("io.github.llamalad7:mixinextras-forge:$mixinExtras")
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

// Players' Forge uses other names for the game's methods than we do; this writes down which is which for the mixins.
mixin {
    add(sourceSets.main.get(), "antha.refmap.json")
    config("antha.mixins.json")
}

legacyForge {
    version = sc.properties["deps.forge"]

    val antha = mods.register("antha") { sourceSet(sourceSets["main"]) }
    val tests = mods.register("antha_gametest") { sourceSet(sourceSets["gametest"]) }
    val check = mods.register("antha_check") { sourceSet(sourceSets["clientCheck"]) }

    runs {
        register("client") {
            client()
            loadedMods = setOf(antha.get())
            gameDirectory = file("run")
        }
        register("server") {
            server()
            loadedMods = setOf(antha.get())
            gameDirectory = file("run")
        }
        // Runs the automated in-world tests.
        register("gametest") {
            type = "gameTestServer"
            sourceSet = sourceSets["gametest"]
            loadedMods = setOf(antha.get(), tests.get())
            gameDirectory = file("build/gametest")
            systemProperty("forge.enabledGameTestNamespaces", "antha")
        }
        // Plays through one scenario and takes pictures: -Pcheck=staff. See ClientCheck for the others.
        register("clientCheck") {
            client()
            sourceSet = sourceSets["clientCheck"]
            loadedMods = setOf(antha.get(), check.get())
            gameDirectory = file("build/client-check")
            systemProperty("antha.check", (findProperty("check") ?: "fight").toString())
            programArguments.addAll("--width", "1280", "--height", "720")
        }
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(sc.properties["mod.java"])
}

apply(from = rootProject.file("gradle/data-1.20.gradle.kts"))

tasks {
    // Forge would run the tests in a normal world, and call it a success if the server doesn't even start.
    named("runGametest") {
        val folder = file("build/gametest")
        doFirst {
            folder.resolve("world").deleteRecursively()
            folder.resolve("logs/latest.log").delete()
            folder.mkdirs()
            folder.resolve("server.properties").writeText("level-type=minecraft\\:flat\ngenerate-structures=false\ndifficulty=normal\n")
        }
        doLast {
            val log = folder.resolve("logs/latest.log")
            check(log.exists() && "required tests passed" in log.readText()) { "The game tests didn't run. See $log" }
        }
    }

    processResources {
        val values = mapOf(
            "version" to sc.properties["mod.version"],
            "description" to sc.properties["mod.description"],
            "loader" to sc.properties["mod.min_forge"],
            "minecraft" to sc.properties["mod.minecraft"],
            "java" to sc.properties["mod.java"],
            "mixins" to ", \"PlayerMixin\"",
            "refmap" to "\n\t\"refmap\": \"antha.refmap.json\",",
        )
        inputs.properties(values)
        filesMatching(listOf("META-INF/mods.toml", "*.mixins.json")) { expand(values) }
    }

    jar {
        manifest.attributes("MixinConfigs" to "antha.mixins.json")
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { "${it}_antha" } }
    }
}

val Project.sourceSets get() = extensions.getByType<SourceSetContainer>()
