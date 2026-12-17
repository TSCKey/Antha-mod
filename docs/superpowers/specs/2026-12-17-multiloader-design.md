# Multi-loader, multi-version Antha (approved 2026-12-17)

## Goal
One codebase that builds five jars which behave the same, and a release workflow that only
runs by hand.

| Minecraft | Loaders          | Java |
|-----------|------------------|------|
| 1.20.1    | Fabric, Forge    | 17   |
| 1.21.1    | Fabric, NeoForge | 21   |
| 26.3      | Fabric           | 25   |

## Not goals
No new gameplay, no Architectury API or other extra dependency for players, no automatic
publishing, no 26.4 yet.

## Approaches
- **Modules per loader, each versioned by Stonecutter (picked).** Loader code stays apart
  and the shared code can't use it by accident.
- One source folder with loader comments (Stonecutter's own template). Simpler to set up,
  but mixes loader code into the game code.
- Architectury. Ruled out: extra dependency, weak Forge support.

## Structure
- `common/`: all game code, assets and data. It may only use Minecraft and Mixin. It isn't a
  jar of its own: each loader compiles its sources.
- `fabric/`, `neoforge/`, `forge/`: entry points, registration, events, networking,
  rendering hooks, loader metadata.
- `AnthaPlatform` (a Java service) is the only way common code calls into a loader.
- Game objects stay in static fields. Each `Mod...` class hands its objects to the loader,
  which registers them when its registry is open.
- `stonecutter.properties.toml` holds every version number.
- Tools: Fabric Loom, ModDevGradle (its legacy plugin for Forge 1.20.1), Mojang's names.
- Game tests live in `common/src/gametest` and run on every loader through one generator.

## Choices
- License: MIT.
- The 1.21.1 jars target 1.21.1 only.
- Template leftovers are removed (example mixin, "another-mod", fabricmc.net homepage).
- The scripted client check lives in the repo as a developer tool and never ships.
- Jar names: `antha-<version>+<minecraft>-<loader>.jar`.

## Stages
Each stage is its own pull request, and the user is told before it starts.
1. 1.21.1 on Fabric and NeoForge, no change in behavior.
2. 1.20.1 on Fabric and Forge. Staff mode in item NBT, MixinExtras packed inside the Forge
   jar, the execution's "no knockback" and the riptide damage done in code.
3. 26.3 on Fabric. New item model format, reworked first-person rendering and HUD.
4. Release workflow: dry run by default, uploads only when asked, tokens from secrets.

Anything a version can't do the same is reported, not hidden.
