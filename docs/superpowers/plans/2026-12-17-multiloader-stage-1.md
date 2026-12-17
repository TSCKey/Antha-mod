# Stage 1: 1.21.1 on Fabric and NeoForge

**Goal:** the mod as it was at `41b5d00`, built for both loaders, with no change in behavior.
**Spec:** [multi-loader design](../specs/2026-12-17-multiloader-design.md)

- [x] Translate the code to Mojang's names (Loom's `migrateMappings`), fix the mixin targets.
- [x] Stonecutter build with `common`, `fabric` and `neoforge`.
- [x] Move Fabric code out of common: registration, creative tabs, attributes, loot,
      title packet, ticks, HUD, spawn block glow, the staff's re-equip animation.
- [x] NeoForge module doing the same jobs.
- [x] Game tests on both loaders through one generator: all 46 must pass on each.
- [x] Scripted client check on both loaders: staff throw, riptide and twirl, whole fight,
      ark, spawn block, title card, template, Eye of Antha. Compare with the old Fabric jar.
- [ ] CI builds and tests both loaders (workflow written, first run is on the pull request).

**Watch for**
- Objects created before NeoForge opens its registries crash the game.
- Mixins that apply on Fabric but not on NeoForge, where Minecraft is patched.
- The glow and cutout of the spawn block, which NeoForge reads from the model file.
- Loot tables changed twice or not at all.
- Data present in the jar but not loaded.
