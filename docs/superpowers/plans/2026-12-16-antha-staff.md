# Antha Staff Implementation Plan

**Goal:** A sword-enchantable staff that is thrown with an explosion or used to launch the player.

**Architecture:** `AnthaStaff` extends `SwordItem`; its mode is an item component. The existing projectile keeps its model and gains explosion and pickup logic. Per-tier numbers live in one record.

**Tech Stack:** Minecraft 1.21, Fabric API 0.102.0, Yarn build 9, Java 21, Fabric game tests.

**Spec:** `docs/superpowers/specs/2026-12-16-antha-staff-design.md`

**Execution:** in this session, uncommitted (commits only when the user asks).

## Global Constraints

- 11 attack damage, 1.0 attack speed, 367 durability, repaired with Antha Rods.
- Explosion 12 damage, radius 3, thrower unharmed, no block damage.
- Charge 10 ticks, throw speed 2.5, launch 2.25 (Riptide II), collision damage 8, cooldown 20 ticks.
- A thrown staff returns to the thrower by itself (added after the first build).
- Recipe, vertical: head, rod, head.

## Review Focus

- Staff left in the ground for over a minute: must not despawn.
- World reloaded with a staff stuck in a block: no crash, same angle.
- Staff at 1 durability: cannot be thrown or launched, so it is never destroyed by use.
- Target that is hit directly: takes the 12 damage once, at any difficulty.
- Enchanted staff thrown and picked up: same enchantments, damage and mode; one copy only.

### Task 1: Projectile

**Files:** modify `AnthaStaffProjectileEntity`, `AnthaStaffProjectileRenderer`; create damage type `antha:staff_explosion`.
**Produces:** `AnthaStaffProjectileEntity(World, LivingEntity, ItemStack)`, `Direction getLandedSide()`.

- [x] Tests: `thrownStaffExplodes`, `explosionSparesThrowerAndBlocks`, `thrownStaffKeepsItemData`, `staffWaitsForDeadThrower`, `staffReturnsAfterHittingBlock`, `staffReturnsAfterHittingMob`, `staffReturnsFromVoid`, `landedSideSurvivesSave`
- [x] Explosion on entity hit, bounce, saved hit state, synced landed side, no despawn while pickable
- [x] Renderer uses the landed side; remove `+-false` and `Vector2f`

### Task 2: Staff item

**Files:** modify `AnthaStaff`, `ModItems`; create `AnthaStaffStats`, `StaffMode`, `ModComponents`, `AnthaToolMaterial`.
**Produces:** `AnthaStaff.getStats()`, `StaffMode AnthaStaff.getMode(ItemStack)`.

- [x] Tests: `sneakUseSwitchesMode`, `throwRemovesStaffFromHand`, `shortChargeDoesNothing`, `launchWorksWithoutWater`, `launchCollisionDamages`, `nearlyBrokenStaffCannotBeUsed`, `staffHasConfiguredStats`
- [x] Hold-and-release use, both modes, tooltip, cooldown

### Task 3: Rod and data

**Files:** rod model and texture, recipe, recipe unlock, `minecraft:swords` tag, language file, throwing model, creative tabs.

- [x] Tests: `recipeMakesStaff`, `acceptsSwordEnchantmentsOnly`
- [x] Add the data and assets

### Task 4: Verify

- [x] `gradlew runGametest` and `gradlew build` pass
- [x] Check pose, throw, launch and rendering in the running client
