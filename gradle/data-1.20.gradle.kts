// Minecraft 1.21 renamed folders and fields in its data files. The files are kept in the new form; this turns them
// into the old one for older versions, so that there is only one copy to look after.

val renamedFolders = mapOf(
    "recipe" to "recipes",
    "loot_table" to "loot_tables",
    "advancement" to "advancements",
    "structure" to "structures",
    "tags/block" to "tags/blocks",
    "tags/item" to "tags/items",
    "tags/entity_type" to "tags/entity_types",
)
val folder = Regex("^(data/[^/]+)/(${renamedFolders.keys.joinToString("|")})/")
val recipeResult = Regex("\"id\": ")
val cookingResult = Regex("(\"result\": )\\{\\s*\"id\": (\"[^\"]+\")\\s*\\}")
val rangeEnd = Regex("\"max_inclusive\": \\d+")
val itemPredicate = Regex("\"items\": (\"[^\"]+\")")

tasks.withType<ProcessResources>().configureEach {
    inputs.file(rootProject.file("gradle/data-1.20.gradle.kts"))
    includeEmptyDirs = false
    // Doesn't exist there. AnthaExecutionGoal takes care of it.
    exclude("data/minecraft/tags/damage_type/no_knockback.json")
    // Cooking has the item itself as its result there, without anything around it.
    filesMatching("data/*/recipe/cooked_*.json") { filter { line -> line.replace(cookingResult, "$1$2") } }
    filesMatching("data/*/recipe/*.json") { filter { line -> line.replace(recipeResult, "\"item\": ") } }
    filesMatching("data/*/advancement/**/*.json") { filter { line -> line.replace(itemPredicate, "\"items\": [$1]") } }
    // Icons name their item like results do, and a place is in a single structure.
    filesMatching("data/*/advancement/*.json") {
        filter { line -> line.replace(recipeResult, "\"item\": ").replace("\"structures\": ", "\"structure\": ") }
    }
    // A random number's range has a level of its own there.
    filesMatching("data/*/worldgen/structure/*.json") {
        filter { line -> line.replace("\"min_inclusive\"", "\"value\": { \"min_inclusive\"").replace(rangeEnd, "$0 }") }
    }
    eachFile {
        path = path.replace(folder) { "${it.groupValues[1]}/${renamedFolders[it.groupValues[2]]}/" }
    }
}
