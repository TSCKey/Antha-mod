# Antha Staff: design

Items marked *(proposed)* were filled in by Claude, not requested.

> Since The Slain (2026-12-17-the-slain-design.md), only the Slayed Staff explodes when thrown.
> The Antha Staff deals 6 damage to whoever it hits.
> Since the staff tiers (2026-12-22-staff-tiers-design.md), every staff has its own damage, launch and durability.

## Intent

Make the Antha Staff its own weapon: throw it like a trident, launch yourself
with it like Riptide, enchant it like a sword. Later, defeating specific mobs
yields the items that upgrade it to stronger tiers.

## This build

### Throw mode (default)
- Hold right-click to raise, release to throw. Minimum charge and speed match
  the trident (10 ticks, 2.5). Costs 1 durability.
- The staff leaves the hand, except in creative.
- Hitting an entity explodes: 12 damage to everything living within 3 blocks,
  including the target, which is hit once.
- The thrower is unharmed and no blocks break *(proposed)*.
- The staff then flies back to the thrower on its own (Loyalty III speed),
  keeping its enchantments, name, damage and mode. It also returns after
  hitting a block, with no explosion, and from the void *(proposed)*.
- If the thrower is dead or in another dimension, it waits and never despawns
  *(proposed)*.

### Launch mode
- Hold and release to launch in the look direction. No water, rain or
  enchantment needed. Strength equals Riptide II *(proposed)*.
- Colliding with a living entity deals 8 damage plus sword enchantments and
  ends the spin, as in vanilla.
- 1-second cooldown. 1 durability per launch, normal fall damage *(proposed)*.
  The cooldown blocks throwing too, since it applies to the item.

### Switching modes *(proposed)*
- Sneak + right-click. The new mode shows above the hotbar and in the tooltip.
- Mode is stored on the item.

### Melee and enchantments
- 11 attack damage, 1.0 attack speed, 367 durability.
- Accepts every sword enchantment and no trident enchantments. They affect
  melee and launch hits, not the explosion *(proposed)*.
- Repaired with Antha Rods *(proposed)*.

### Antha Rod and recipe
- New item `antha_rod` with a placeholder texture.
- Staff recipe: Antha Head, Antha Rod, Antha Head in a vertical line, rod in the middle
  (vertical is *proposed*).
- Until the Antha mob exists, rods come only from creative or commands.
- Staff goes in the Combat tab, rod in Ingredients *(proposed)*.

### Fixes included
- `+-false` in the projectile renderer, which does not compile.
- Duplication: the staff stays in hand while the thrown copy can be picked up.
- Client-only `Vector2f` used in the projectile's shared code.
- Null landing angle when a client loads a staff already stuck in a block.

## Later, with the mobs

- Each upgrade tier is a separate item, made at a smithing table from the
  previous staff and an item dropped by that tier's mob. Enchantments carry over.
- This build keeps explosion damage, radius, launch strength, melee damage and
  durability as per-staff values, so a tier is a new registration, not new logic.
- No tier 2 or 3 items are added now: their mobs, drops and names do not exist.

## Variants

Four stronger staffs (see 2026-12-22-staff-tiers-design.md). Their looks follow the user's pictures.

| Item             | Arabic name | Look                                                                    |
|------------------|-------------|-------------------------------------------------------------------------|
| `slayed_staff`   | المسلوخ     | Cracked lava stone, a fire behind four arches, four curling horns       |
| `kalkabot_staff` | الكلكبوت    | A spider: eight legs with webs, red eyes, fangs around a green stone    |
| `nasnas_staff`   | النسناس     | Half bound wood, half carved stone, two burning eyes, bone prongs       |
| `miraj_staff`    | المعراج     | Spotted hide, an amber stone, golden horns and a black spiral horn      |

- `tools/build_staffs.py` writes their models and textures. The flames, embers and sparkles are part of
  an animated texture, so they show in the inventory and while the staff flies too.
- An Antha Staff becomes the Slayed Staff by absorbing the Slain's body (see the Slain's design).
  The others come only from the creative inventory or commands for now. They have no recipe.

## Non-goals

The Antha mob and its drops, upgrade mobs, higher-tier items, final rod art.

## Approaches

1. **Extend the sword item, keep the custom projectile (chosen by Claude).**
   Vanilla's sweep attack checks for `SwordItem`, and the `#minecraft:swords` tag
   grants all sword enchantments. Throw and launch are small additions.
2. Extend the trident item. Throw comes free, but there is no sweep attack, and
   its release logic must be replaced anyway because it spawns a vanilla trident
   and ties launching to the Riptide enchantment.
3. One staff with a stored level instead of separate tier items. Less art, but
   every tier looks the same. Separate items suit mob-gated upgrades better.

## Verification

- `gradlew build` passes on Java 21.
- Automated game tests where practical: explosion damage and thrower immunity,
  no block damage, single pickup with item data kept, enchantment acceptance,
  recipe output.
- In-game check of the charge pose, launch feel, collision hit and rendering.
