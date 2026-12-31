plugins {
    id("net.neoforged.moddev")
}

val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)

version = "${sc.properties["mod.version"]}+${sc.current.version}-neoforge"
group = sc.properties["mod.group"]
base.archivesName = sc.properties["mod.id"]

if (sc.current.parsed >= "26.1") apply(from = rootProject.file("gradle/data-26.1.gradle.kts"))

sourceSets {
    main {
        java.srcDir(common.sourceSets["main"].java)
        resources.srcDir(common.sourceSets["main"].resources)
    }
    // Files in src/modern replace those of the same name where Minecraft's drawing code has nothing in common with the old one.
    if (sc.current.parsed >= "26.1") {
        val modern = rootProject.file("common/src/modern/java")
        val replaced = modern.walk().filter { it.isFile }.map { it.relativeTo(modern).invariantSeparatorsPath }.toSet() +
                listOf("GameRulesInvoker", "BooleanRuleInvoker", "IntegerRuleInvoker", "client/LevelRendererMixin").map { "net/tsckey/dodo/mixin/$it.java" }
        fun PatternFilterable.leaveOutReplaced() {
            exclude { it.relativePath.pathString in replaced && !it.file.startsWith(modern) }
            // JSON models can shine in the dark there.
            exclude("net/tsckey/dodo/neoforge/client/HauntedBlockModel.java")
        }
        main {
            java.srcDir(rootProject.file("neoforge/src/modern/java"))
            java.leaveOutReplaced()
        }
        tasks.withType<Jar>().matching { it.name == "sourcesJar" }.configureEach { leaveOutReplaced() }
    }
    // Developer tools that never ship: the in-world tests and the scripted client.
    for (tool in listOf("gametest", "clientCheck")) register(tool) {
        java.srcDir(common.sourceSets[tool].java)
        if (sc.current.parsed >= "26.1" && tool == "gametest") {
            java.srcDir(rootProject.file("common/src/modern/gametest"))
        }
        resources.srcDir(common.sourceSets[tool].resources)
        compileClasspath += main.get().run { compileClasspath + output }
        runtimeClasspath += main.get().run { runtimeClasspath + output }
    }
}

neoForge {
    version = sc.properties["deps.neoforge"]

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
            systemProperty("neoforge.enabledGameTestNamespaces", "antha")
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

tasks {
    processResources {
        val values = mapOf(
            "version" to sc.properties["mod.version"],
            "description" to sc.properties["mod.description"],
            "loader" to sc.properties["mod.min_neoforge"],
            "minecraft" to sc.properties["mod.minecraft"],
            "java" to sc.properties["mod.java"],
            "mixins" to "",
            "refmap" to "",
        )
        inputs.properties(values)
        if (sc.current.parsed >= "26.1") filesMatching("antha.mixins.json") {
            val removed = Regex("\\s*\"(GameRulesInvoker|BooleanRuleInvoker|IntegerRuleInvoker|client\\.LevelRendererMixin)\",")
            val added = listOf("ItemInHandLayerMixin", "ItemLayerAccessor", "ItemStateAccessor", "LivingEntityRenderStateMixin")
            filter { line -> if (removed.matches(line)) "" else line.replace("\"client\": [", "\"client\": [" + added.joinToString("") { "\"client.$it\", " }) }
        }
        filesMatching(listOf("META-INF/neoforge.mods.toml", "*.mixins.json")) { expand(values) }
    }

    // Anything an earlier run left lying around could end up in another test's arena.
    matching { it.name == "runGametest" }.configureEach {
        val world = file("build/gametest/world")
        doFirst { world.deleteRecursively() }
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename { "${it}_antha" } }
    }
}

val Project.sourceSets get() = extensions.getByType<SourceSetContainer>()
