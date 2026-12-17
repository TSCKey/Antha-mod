# Antha

A haunted ark in the snow, the one-eyed Deceiver who waits on it, and a staff worth fighting him for.

| Minecraft | Loaders          |
|-----------|------------------|
| 1.21.1    | Fabric, NeoForge |

Fabric needs [Fabric API](https://modrinth.com/mod/fabric-api). Nothing else is required.

## Working on it

- `common/` has the game code, assets and data. Every loader compiles it into its own jar.
- `fabric/` and `neoforge/` only hook it up to their loader.
- `stonecutter.properties.toml` has all version numbers.

The build needs Java 25, and downloads other Java versions when a Minecraft version needs them.

| Command (swap in `neoforge` for NeoForge)                      | What it does                          |
|----------------------------------------------------------------|---------------------------------------|
| `gradlew :fabric:1.21.1:runClient`                             | Starts the game with the mod          |
| `gradlew :fabric:1.21.1:runGametest`                           | Runs the in-world tests               |
| `gradlew :fabric:1.21.1:runClientCheck -Pcheck=staff`          | Plays a scenario and takes pictures   |
| `gradlew build`                                                | Builds all jars into `*/versions/*/build/libs` |
