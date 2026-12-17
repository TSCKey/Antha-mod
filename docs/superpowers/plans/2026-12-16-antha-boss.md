# Antha Boss Fight Implementation Plan

**Goal:** A floating ark, a summoned three-phase boss, and a smithing recipe that turns his head and a trident into the Antha Staff.

**Architecture:** The boss entity owns an `AnthaFight` object that decides phase, timers, players, boss bar and reset. Movement and attacks are goals. The client only sees a synced `AnthaAction`, which selects the animation. The ark is a small structure type configured from JSON that places two template files.

**Tech Stack:** Minecraft 1.21, Fabric API 0.102.0, Yarn 1.21+build.9, Java 21, Fabric game tests. No new dependencies.

**Spec:** `docs/superpowers/specs/2026-12-16-antha-boss-design.md`

**Execution:** in this session, uncommitted (commits only when the user asks).

## Global Constraints

- Damage before armor: punch 16, kick 18, charge 23, lightning 14. Same on every difficulty.
- 200 health, +100 per extra survival player. Phases at 2/3 and 1/3 health.
- Arena radius 48. Reset after 10 seconds without a living, non-spectator player.
- Fight lightning is always cosmetic. Goats: at most 4 alive.
- Ark: 60-80 blocks above the highest ground under the hull, never past the build limit; spacing 80, separation 20.
- Upgrade chance 7% per chest. Chat line: `<Antha> Hmmm... Cheaters. NOT ON MY WATCH!!!!!!!`
- Server code never touches client classes.

## Review Focus

- Flying far away so the chunk unloads: he must reset, not wait half-dead. Store the last time a player was seen, not a countdown.
- One huge hit from phase 1 to below 1/3: phase 3, one roar.
- Cheater disconnects or changes mode while bound: never left unable to move.
- Snow covering the spawn block: the Eye must still reach it.
- Two players using Eyes at the same moment: one Antha, one Eye consumed.

### Task 1: Items and recipes

**Files:** modify `ModItems`, `AnthaToolMaterial`, `en_us.json`, `AnthaStaffGameTest`; create `recipe/StaffUpgradeRecipe`, `recipe/ModRecipes`, `loot/ModLootTables`, recipe, advancement, model and texture files; delete the rod files and the old staff recipe.
**Produces:** `ModItems.Antha_Upgrade`, `ModItems.Antha_Eye`.

- [x] Tests: `smithingMakesStaff`, `smithingKeepsOnlyUnbreakingAndMending` (name and damage kept), `headRepairsStaff`, `eyeRecipe`, `upgradeDuplicates`, `upgradeIsInChests` (all seven tables, and not in `simple_dungeon`)
- [x] Implement until they pass

### Task 2: Spawn block and ark

**Files:** create `block/ModBlocks`, `block/AnthaSpawnBlock`, `world/ModStructures`, `world/ArkStructure`, `world/ArkPiece`, `worldgen/structure/ark.json`, `worldgen/structure_set/arks.json`, `tags/worldgen/biome/has_structure/ark.json`, `structure/ark/{bow,stern}.nbt`, `docs/ark-pieces.md`.
**Produces:** `ModBlocks.Antha_Spawn_Block`; `static OptionalInt ArkStructure.hullBottom(int highestGround, int clearance, int height, int topY)`.

- [x] Tests: `arkPiecesFit` (15 wide, 60 long together, each at most 48, one spawn block, deck railing), `arkStaysUnderBuildLimit`, `spawnBlockIsUnbreakable`, `arkStructureIsRegistered` (biomes and spacing)
- [x] Implement until they pass

### Task 3: Antha's base

**Files:** create `entity/custom/AnthaEntity`, `AnthaAction`, `AnthaFight`, `entity/client/AnthaModel`, `AnthaAnimations`, `AnthaRenderer`, loot table, texture.
**Produces:** `AnthaEntity.summon(ServerWorld, BlockPos)`, `getFight()`, `getAction()`; `AnthaFight.getPhase()`.

- [x] Tests: `eyeSummonsAntha`, `eyeRefusedWhileActive`, `dropsOneHead`, `resetsWhenPlayersLeave`, `canBeSummonedAgain`, `fightSurvivesSave`
- [x] Implement until they pass

### Task 4: Phase 1

**Files:** create `entity/ai/AnthaHoverGoal`, `AnthaMeleeGoal`.

- [x] Tests: `invulnerableWhileHovering`, `landsAfterHover`, `damageThroughDiamond` (5.8 / 6.8 / 9.9 / 4.8, within 0.1), `returnsToDeck`
- [x] Implement until they pass

### Task 5: Phases 2 and 3, cheaters

**Files:** create `entity/ai/AnthaRoarGoal`, `AnthaChargeGoal`, `AnthaExecutionGoal`, `entity/custom/AnthaGoatEntity`, `entity/client/AnthaSwirlFeatureRenderer`, damage types and tags.

- [x] Tests: `phaseThresholds`, `hugeHitSkipsToPhaseThree`, `lightningLeavesNoFire`, `goatsAreCappedAndVanish`, `creativePlayerIsExecuted` (holding a totem), `switchingModeFreesPlayer`
- [x] Implement until they pass

### Task 6: Verify

- [x] `gradlew build` and `gradlew runGametest` pass
- [x] Running client: every item in the spec's verification list
