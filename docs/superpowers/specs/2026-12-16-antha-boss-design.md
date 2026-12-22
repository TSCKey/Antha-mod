# Antha boss fight: design

Items marked *(proposed)* were filled in by Claude, not requested.

## Intent

Antha becomes a boss that players find, summon and beat, and his head becomes the
way to make the Antha Staff. Beating him should be possible in full diamond armor.

## Staff

- Remove the Antha Rod completely (item, texture, model, lang, creative tab) along
  with the crafting-table recipe and its recipe advancement. Rods in existing
  worlds disappear.
- Smithing table: Antha Upgrade + Trident + Antha Head → Antha Staff.
- Unbreaking and Mending carry over. Every other enchantment is removed, including
  Curse of Vanishing *(proposed)*.
- Custom name and damage points carry over, as in vanilla smithing *(proposed)*.
- Repaired with Antha Heads at an anvil.
- Renamed from "Antha" to "Antha Staff" so it doesn't share the boss's name *(proposed)*.

## Antha Upgrade

- Found in nether fortress, end city, ancient city and all four bastion chest
  types. About 7% per chest *(proposed)*, added to the vanilla loot tables rather
  than replacing them.
- 7 diamonds + 1 packed ice + the template → 2 templates, in vanilla's layout.

## Eye of Antha

- Eye of Ender surrounded by 8 Packed Ice → 1 Eye of Antha.
- Thrown anywhere but at the spawn block, it flies towards the nearest ark like an Eye of
  Ender, with the same 1 in 5 chance to shatter. It aims just above the ark's spawn block,
  and climbs about 30 blocks when the ark is right overhead. Without an ark in the world
  it isn't used up and a message says so.
- Look: the user's own picture, as a 32×32 texture.
- Consumed when it summons Antha; not in creative *(proposed)*.
- Refused and kept if an Antha is already active at that block, or on Peaceful
  *(proposed)*.

## Antha spawn block

- Unbreakable in survival, like bedrock. Explosions and pistons don't affect it
  *(proposed)*. It has no recipe and drops nothing.
- Using an Eye: visual lightning strikes the block, then Antha appears above it.
- Reusable after he is beaten or resets.

## Ark

- Modelled on the user's picture: a goat skull with one glowing eye and curling horns for
  a bow, a gray stone hull with black ribs and a jagged red vein, four legs on each side
  and a spiked tail. 72 blocks long, 23 wide and 24 tall; the open deck is 15 wide, with a
  low railing and the spawn block near its middle. Stored as two pieces of at most 48
  blocks, written by `tools/build_ark.py`.
- Survival players can't place or break blocks on it, at any time. Explosions and fire
  don't damage it, and snow never settles on it. Creative players can change it.
- Biomes: snowy plains, snowy taiga, ice spikes, snowy slopes, frozen peaks.
- The bottom of the hull is 60–80 blocks above the highest ground under the hull
  *(highest ground is proposed)*. The ground is sampled every 4 blocks.
- If it wouldn't fit under the build limit (y=320), it doesn't generate there
  *(proposed)*.
- Spacing 80 and separation 20 chunks, the same as the woodland mansion.
- No way up. No natural mob spawns on it *(proposed)*.
- Works with `/locate`. Only appears in newly generated chunks.
- The ship is replaced by overwriting the two piece files. Their sizes and
  the join between them are written down next to the files.

## Antha

### Look
His head is a spooky cyclops: one glowing eye in the center of a hollow socket, a
toothed jaw that opens when he roars, and dark horns. The Antha Head item is a 3D
model of the same head.

Humanoid goat: goat horns, two goat-like legs with hooves, furred human hands,
light-gray fur. Model and keyframe animations are written by hand in Blockbench's
Java export format: hover, land, walk, punch, kick, charge, roar. There is no
editable Blockbench project file.

### Stats
- 200 health, +100 for each extra survival player in the arena, counted at summoning
  *(proposed)*.
- Damage, chosen by the user as what a player in full unenchanted diamond loses:

| Attack | Before armor | In full diamond |
|---|---|---|
| Punch | 16 | 5.8 |
| Kick (knockback) | 18 | 6.8 |
| Charge | 23 | 9.9 |
| Lightning | 14 | 4.8 |

- The damage is the same on Easy, Normal and Hard *(proposed)*. With vanilla
  scaling, a charge on Hard would deal about 19 of 20 health through diamond.
- Boss bar with his name and health. White, yellow, then red by phase *(colors
  proposed)*.
- Drops exactly one Antha Head, unaffected by Looting *(proposed)*.

### Phases
1. **Full health.** Hovers around the ark for about 10 seconds and can't be hurt
   meanwhile *(proposed)*, then lands and uses punches and kicks.
2. **From 2/3 health.** Adds lightning at players about every 5 seconds
   *(proposed)* and summons Antha goats, at most 4 alive.
3. **From 1/3 health.** Adds the charge: he lowers his horns for about 1 second,
   then dashes at a player with a riptide-style swirl *(wind-up proposed)*.
   He prefers a run-up, but charges from close by if a player keeps standing next
   to him.

Each phase change is a roar, lightning around him and a new boss bar color. A hit
that crosses both thresholds goes straight to phase 3 with one roar. Healing never
moves him back a phase during a fight *(proposed)*.

### Lightning
Always visual-only: no fire, no block damage. In phase 2 a marker shows on the
deck for about 1 second, then the strike damages players within about 2 blocks of
it *(proposed)*. Summoning and phase-change lightning does no damage *(proposed)*.

### Cheaters
Antha executes creative players in the arena, one at a time:
1. Once he has landed, in any phase, he stops what he is doing and turns to the
   creative player *(timing proposed)*.
2. Everyone in the arena sees in chat:
   `<Antha> Hmmm... Cheaters. NOT ON MY WATCH!!!!!!!`
3. The player is pulled out of the air and bound to the ground for about 2 seconds:
   no flying, walking, jumping or teleporting by pearl *(duration proposed)*.
4. He charges and kills them in one hit, through creative immunity and totems
   *(totems proposed)*. The charge can't miss the bound player.

- The execution ignores walls and other players, and hurts nobody else *(proposed)*.
- Switching to survival or spectator, or leaving, during the wind-up cancels it
  and removes the binding *(proposed)*. The binding never outlasts the fight.
- It is a normal death: items drop unless `keepInventory` is on *(proposed)*.
- It has its own death message: "<player> cheated, and Antha noticed" *(proposed)*.
- Creative players don't count towards his extra health *(proposed)*.
- `/gamerule anthaPunishCreative false` turns this off for every boss, for testing. They then fight creative players
  like anyone else. Goats and spawn still ignore them, as all mobs do *(the last two sentences are proposed)*.

### Antha goats
A separate entity that looks like the vanilla goat and rams players with vanilla
goat damage. They can't be bred or milked, and drop no horns, items or experience
*(proposed)*. They disappear when the fight ends. Vanilla goats are unchanged.

### Arena and reset
- The arena reaches 48 blocks from the spawn block *(proposed)*.
- If Antha leaves the deck area or falls, he returns to the deck *(proposed)*.
- With no living, non-spectator player in the arena for 10 seconds, he heals
  fully, then he and his goats disappear *(proposed)*. The Eye is not returned.
- Creative players keep the fight alive until he deals with them (see Cheaters).
  Spectators are ignored, so spectator mode is the safe way to watch *(proposed)*.
- Leaving the world mid-fight saves his health, phase and spawn block; the fight
  resumes on return *(proposed)*.

## Non-goals

Higher staff tiers, ark loot, custom sounds or music, and any
new dependency.

## Approaches

The user chose the damage numbers. The technical choices are Claude's.

- **Smithing:** a custom recipe type that filters enchantments *(chosen)*. The
  vanilla type copies all of them, and intercepting it would affect other recipes.
- **Ark placement:** a small custom structure type configured by data files
  *(chosen)*. Vanilla's jigsaw type needs no code, but measures ground only under
  the center and lets the ship be cut off at the build limit.
- **Boss behavior:** one server-side fight controller for phases, with separate
  attack goals *(chosen)*. The Warden's brain system suits sensing and wandering,
  and adds much more code for a fixed arena fight.

## Stages

Each ends with `gradlew build` and `gradlew runGametest` passing.

1. Items, recipes, repair, chest loot.
2. Spawn block, placeholder ark, world generation.
3. Antha's model, animations, summoning, boss bar, drop and reset.
4. Phase 1: hover, land, punch, kick.
5. Phases 2 and 3: lightning, goats, charge, roars.
6. Full check in the running client.

## Verification

- Game tests: recipes; smithing keeps only Unbreaking and Mending; Head repairs
  the staff; chest loot can contain the Upgrade; Eye summons Antha and is refused
  while he is active; phase thresholds; damage values in full diamond; goat cap;
  lightning leaves no fire; one Head dropped;
  creative player is bound and killed, and freed if they switch mode; reset when players leave; re-summon.
- Running client: ark in a snowy biome at the right height, summoning sequence,
  all phases and animations, the cheater execution, goats, no fires, boss bar, drop, re-summon.

## Update 2026-12-17: template, spawn block and entrance (approved)

These replace the matching parts above.

- **Template:** broken stone outline like vanilla's, with a carved horned head.
- **Spawn block:** stands on the deck instead of replacing a plank. Haunted look, after
  the user's reference picture: stone core 1 px in, raised dark rusted frame with iron
  corners, and two black horns curling inwards, a bit over half a block high. Side 2 has
  an eye, side 3 three watching red eyes, side 4 blood. The red parts glow in the dark
  (`HauntedBlockModel`, faces with tint index 1), and smoke and red embers drift off the
  horns. The hitbox stays a full cube. The block has a facing; on the ark, side 1 points
  at the bow.
- **Inscription:** one line per side, going clockwise seen from above, so it reads
  right to left: اِبْتَعِدْ... / اِخْــشَ ذَا الْعَــيْنِ / اَلْجِنُّ يَسْكُنُونَ هُنَا / وَالْمَوْتُ يَنْتَظِرُكَ.
  128×128 textures with the words on one or two rows, because 64×64 was unreadable.
  Written in dripping blood; drips never start from or touch a dot or vowel mark.
  Drawn from the Amiri Bold font (SIL Open Font License); the font isn't shipped.
- **Entrance:** he rises out of the block for 2 seconds to 2 blocks above it and
  can't be hurt, then hovers for 10 seconds and lands on the deck in front of side 1.
- **Title card:** the image الغَرَّار fades in for everyone within 48 blocks, holds for
  3.5 seconds and fades out. It is an image because Minecraft only joins Arabic
  letters when the game language is Arabic.
  The artwork is the user's own picture (cracked gold, embers, blood), cropped to 704×640
  with a faint red glow added so it stays readable at night.
- **Boss bar:** "The Deceiver". Chat and death messages still say "Antha".
