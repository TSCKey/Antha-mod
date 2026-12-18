plugins {
    id("dev.kikugie.loom-back-compat")
}

val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)

version = "${sc.properties["mod.version"]}+${sc.current.version}-fabric"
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
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

loom {
    runs {
        // Runs the automated in-world tests.
        register("gametest") {
            server()
            source(sourceSets["gametest"])
            vmArg("-Dfabric-api.gametest")
            runDir("build/gametest")
        }
        // Plays through one scenario and takes pictures: -Pcheck=staff. See ClientCheck for the others.
        register("clientCheck") {
            client()
            source(sourceSets["clientCheck"])
            vmArg("-Dantha.check=${findProperty("check") ?: "fight"}")
            programArgs("--width", "1280", "--height", "720")
            runDir("build/client-check")
        }
    }
}

java {
    withSourcesJar()
    toolchain.languageVersion = JavaLanguageVersion.of(sc.properties["mod.java"])
}

if (sc.current.parsed < "1.21") apply(from = rootProject.file("gradle/data-1.20.gradle.kts"))

tasks {
    processResources {
        val values = mapOf(
            "version" to sc.properties["mod.version"],
            "description" to sc.properties["mod.description"],
            "loader" to sc.properties["mod.min_fabric_loader"],
            "minecraft" to sc.properties["mod.minecraft"],
            "java" to sc.properties["mod.java"],
            "mixins" to if (sc.current.parsed < "1.21") ", \"PlayerMixin\"" else "",
            "refmap" to "",
        )
        inputs.properties(values)
        filesMatching(listOf("fabric.mod.json", "*.mixins.json")) { expand(values) }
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
