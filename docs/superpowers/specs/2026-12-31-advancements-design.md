# Advancements

An advancement tab for Antha. Its main use is in quest mods such as FTB Quests, whose kill task only counts for whoever
lands the last hit. Players without a quest mod get to see their progress too.

## What players see

One tab, on dark oak planks like the ark, with one line of advancements:

| Id | Given for | Frame |
|---|---|---|
| `antha:find_ark` (opens the tab) | Standing on an ark | task |
| `antha:beat_antha` | Beating The Deceiver | goal |
| `antha:beat_slayed` | Beating The Slain | goal |
| `antha:beat_kalkabot` | Beating Kalkabot | goal |
| `antha:beat_miraj` | Beating Al-Mi'raj | goal |
| `antha:enter_iram` | Arriving in Iram | task |
| `antha:beat_nasnas` | Beating Al-Nasnas | challenge |

## Rules

- A boss counts for everyone the fight treats as a fighter at the moment he dies: alive, in the arena, not a spectator, and
  not a creative player whom the game rule punishes. Who lands the last hit doesn't matter.
- Someone who died before the end, or was outside the arena, gets nothing.
- A boss who is removed while he sleeps or arrives wasn't beaten, so nobody gets anything.
- The ids are used by other people's quests, so they must not change once released.

## Approaches

1. **Given by the fight itself (chosen).** The files use `minecraft:impossible`, and the fight awards them.
2. Vanilla's `player_killed_entity`. No code, but only the last hit counts, which is the problem to solve.
3. Calling FTB Quests' own code. Needs a dependency whose event classes differ between 1.21.1 and 26.1, and helps nobody else.

The ark and Iram use the vanilla triggers `location` and `changed_dimension`.

## Building it

- `ModAdvancements.beat(ServerPlayer, EntityType<?>)` awards `beat_<entity id>`. `AnthaFight.creditFighters()` calls it for
  all fighters, from `AnthaEntity.die`, which every boss goes through.
- The files are kept in the form of 1.21.1. `gradle/data-1.20.gradle.kts` and `gradle/data-26.1.gradle.kts` convert the icon,
  the structure and the background for the other versions.
- `AdvancementGameTest` covers the rules above for all bosses. The ark is tested in `ArkGameTest`, Iram in `IramGameTest`.

## Not included

Quest files, a dependency on FTB Quests, and rewards.
