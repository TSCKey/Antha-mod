plugins {
    // Loaded once here, because the modules using it share its background services.
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
}

stonecutter active "1.21.1"

stonecutter parameters {
    // Which tables of stonecutter.properties.toml count for a module: its Minecraft version's and its loader's.
    properties {
        tags(current.version, branch.id)
    }
}
