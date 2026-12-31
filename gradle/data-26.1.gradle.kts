// The data and models are kept in the form of 1.21.1. This turns them into what Minecraft 26.1 reads, so that there is only
// one copy to look after. What doesn't have a counterpart there is in common/src/modern/resources.

import groovy.json.JsonOutput
import groovy.json.JsonSlurper

val modern = rootProject.file("common/src/modern/resources")
val assets = rootProject.file("common/src/main/resources/assets/antha")
val recipes = rootProject.file("common/src/main/resources/data/antha/recipe")

@Suppress("UNCHECKED_CAST")
fun read(file: File) = JsonSlurper().parse(file) as MutableMap<String, Any?>

/** Ingredients are only their name. */
fun recipe(part: Any?): Any? = when (part) {
    is Map<*, *> -> if (part.keys == setOf("item")) part["item"] else part.mapValues { recipe(it.value) }
    is List<*> -> part.map(::recipe)
    else -> part
}

fun model(name: String) = mapOf("type" to "minecraft:model", "model" to "antha:item/$name")

/** Which model an item has used to be decided by the models themselves. */
fun itemDefinition(name: String, overrides: List<Map<String, Any?>>): Map<String, Any?> {
    fun path(override: Map<String, Any?>) = (override["model"] as String).substringAfter("item/")
    fun predicate(override: Map<String, Any?>) = (override["predicate"] as Map<*, *>)
    var result: Map<String, Any?> = model(name)
    overrides.find { predicate(it).containsKey("throwing") }?.let {
        result = mapOf("type" to "minecraft:condition", "property" to "minecraft:using_item", "on_true" to model(path(it)), "on_false" to result)
    }
    val pieces = overrides.filter { predicate(it).containsKey("antha:piece") }
    if (pieces.isNotEmpty()) {
        result = mapOf("type" to "minecraft:range_dispatch", "property" to "antha:piece", "fallback" to result,
                "entries" to pieces.map { mapOf("threshold" to predicate(it)["antha:piece"], "model" to model(path(it))) })
    }
    return mapOf("model" to result)
}

/** Faces with a tint index shine in the dark, which only a whole element can. See HauntedBlockModel. */
@Suppress("UNCHECKED_CAST")
fun glowingModel(file: File): Map<String, Any?> {
    val model = read(file)
    model["elements"] = (model["elements"] as List<Map<String, Any?>>).flatMap { element ->
        val (glowing, plain) = (element["faces"] as Map<String, Map<String, Any?>>).entries.partition { "tintindex" in it.value }
        listOfNotNull(
            if (plain.isEmpty()) null else element + ("faces" to plain.associate { it.toPair() }),
            if (glowing.isEmpty()) null else element + mapOf("light_emission" to 15, "shade" to false, "faces" to glowing.associate { it.key to it.value - "tintindex" }),
        )
    }
    return model
}

val advancementBackground = Regex("\"background\": \"(\\w+:)textures/([^\"]+)\\.png\"")

val generate = tasks.register("generateModernResources") {
    val output = layout.buildDirectory.dir("generated/modern-resources")
    inputs.files(fileTree(assets.resolve("models")), fileTree(recipes), fileTree(assets.resolve("textures/item")), rootProject.file("gradle/data-26.1.gradle.kts"))
    outputs.dir(output)
    doLast {
        val folder = output.get().asFile
        folder.deleteRecursively()
        fun write(path: String, content: Any) = folder.resolve(path).run { parentFile.mkdirs(); writeText(JsonOutput.toJson(content)) }
        for (file in recipes.listFiles()!!) {
            write("data/antha/recipe/${file.name}", recipe(read(file))!!)
        }
        val models = assets.resolve("models/item").listFiles()!!.associate { it.nameWithoutExtension to read(it) }
        @Suppress("UNCHECKED_CAST")
        val overrides = models.mapValues { (it.value["overrides"] ?: listOf<Any>()) as List<Map<String, Any?>> }
        // The poses and pieces of a staff aren't items.
        val parts = overrides.values.flatten().map { (it["model"] as String).substringAfter("item/") }
        for (name in models.keys - parts) {
            write("assets/antha/items/$name.json", itemDefinition(name, overrides.getValue(name)))
        }
        // Empty slots are drawn with the pictures of the interface, no longer with those of items.
        for (slot in listOf("trident", "head")) {
            assets.resolve("textures/item/empty_slot_$slot.png").copyTo(folder.resolve("assets/antha/textures/gui/sprites/container/slot/$slot.png"))
        }
        write("assets/antha/models/block/antha_spawn_block.json", glowingModel(assets.resolve("models/block/antha_spawn_block.json")))
    }
}

extensions.getByType<SourceSetContainer>()["main"].resources.srcDirs(modern, generate)

// The jar with the sources needs the same as the mod itself.
tasks.withType<AbstractCopyTask>().matching { it.name == "processResources" || it.name == "sourcesJar" }.configureEach {
    inputs.file(rootProject.file("gradle/data-26.1.gradle.kts"))
    val own = fileTree(modern).files.map { it.relativeTo(modern).invariantSeparatorsPath } +
            recipes.list()!!.map { "data/antha/recipe/$it" } + "assets/antha/models/block/antha_spawn_block.json"
    val generated = layout.buildDirectory.dir("generated/modern-resources").get().asFile
    exclude { !it.isDirectory && it.relativePath.pathString in own && !it.file.startsWith(modern) && !it.file.startsWith(generated) }
    // Pictures are named without their folder and ending there.
    filesMatching("data/*/advancement/*.json") { filter { line -> line.replace(advancementBackground, "\"background\": \"$1$2\"") } }
    eachFile {
        path = path.replace("tags/block/snow_layer_cannot_survive_on.json", "tags/block/cannot_support_snow_layer.json")
    }
}
