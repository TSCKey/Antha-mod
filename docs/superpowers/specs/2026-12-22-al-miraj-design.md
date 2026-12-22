# Al-Mi'raj, "The Ascendant": design

Items marked *(proposed)* were filled in by Claude, not requested.

## Intent

The fourth of five bosses (Antha, the Slain, Kalkabot, Al-Mi'raj, Al-Nasnas; order chosen by the user), taken from the Arabic legend of the horned hare of Dragon Island. The islanders gave it
to Alexander for killing their dragon. In this mod the gift was a trick: the hare was the island's real monster.
A Kalkabot Staff that takes in its remains becomes the Al-Mi'raj Staff.

- **Goals:** a harmless-looking start and a nasty surprise; a fast, animal-like fight that feels nothing like
  Antha's or the Slain's; every big attack can be read and answered.
- **Difficulty:** harder than Kalkabot, with 650 health, chosen by the user. Still beatable in full diamond armor
  *(proposed)*.
- **It fails if** it plays like Antha with a rabbit skin, if the best tactic is shooting from another island, or if
  most deaths are falls into the void.

## Look

**The hare.** The size of a normal rabbit, golden yellow with black spots, one small black spiral horn. It sits
still in the middle of the island, twitches its nose and watches the nearest player.

**The beast.** About 3 blocks tall at the shoulders and lean *(proposed)*: long hind legs, visible ribs, torn ears laid
back, scars, amber eyes that glow, and a black spiral horn more than a block long with a gold ring at its base.
Colors come from the Al-Mi'raj Staff: spotted hide, amber, gold and black.

Every earlier boss was modelled on a picture from the user. If there is one for this boss, it replaces this description.

## Dragon Island

```
            /^^^^^^^^ rock rim ^^^^^^^^\
         /^   chorus           chorus   ^\
       /^     )  )  )  )  )               ^\
      |    ===o==o==o==o==o===<@@          |    ) (  rib arches
      |       (  (  (  (  (    skull       |    =o=  spine, half buried
       \_              h                 _/      h    the hare
         \_        end stone          _/
            \__      floor       ___/
               \___ hanging ___/
                    rock              (void below)
```

- In the End, chosen by the user. It floats alone over the void among the small outer islands *(proposed)*, so players
  get there after the Ender Dragon, by elytra, ender pearl or bridge. `/locate structure antha:dragon_island` finds it.
  Only new chunks get one.
- Round, 47 blocks wide, a single structure file like the Slain's arena, tapering to hanging rock underneath.
- A flat end stone floor, a few chorus plants, and the skeleton of an older dragon in bone blocks: skull, half-buried
  spine and five pairs of ribs, 6 to 8 blocks tall. The ribs matter in the fight.
- A jagged rock rim, 3 blocks high, keeps knockback from throwing players into the void *(proposed)*.
- A few endermen stand there. They teleport away as soon as the hare looks at them, as all beasts flee it in the
  legend. That is the only warning. No other mobs spawn on the island.
- Survival players can't change the island, as with the ark and the arena.
- Written by a new script, `tools/build_dragon_island.py`.

## Waking it

- The hare can't be hurt. Using anything else on it shows: "It sniffs at you. It looks hungry."
- A **golden carrot** wakes it and is used up *(also in creative it works, but isn't used up)*.
- It eats for a second, freezes, and then grows in cracks and jerks into the beast over 3 seconds. The last
  endermen vanish and the title card fades in.
- Boss bar: **"The Ascendant"**, next to "The Deceiver" and "The Slain". Title card: **المعراج**. Both names were
  chosen by the user.
- Refused, and the carrot kept, on Peaceful.
- If everyone is dead or gone for 10 seconds, it shrinks back into the hare and heals.
- 20 minutes after it was beaten, a new hare sits there.

## Fight

650 health, and 100 more for every extra player *(the extra is proposed)*. Damage ignores the difficulty.

| Phase      | Attack       | Damage | In full diamond | How to answer it                               |
|------------|--------------|--------|-----------------|------------------------------------------------|
| From 1     | Zigzag dash  | 18     | about 7         | Three quick hops; the last one is aimed at you |
| From 1     | Hind kick    | 20     | about 8         | It turns its back first; throws you back       |
| From 1     | Horn charge  | 26     | about 12        | Stand in front of a rib and step aside         |
| From 2 (2/3) | Burrow     | 24     | about 11        | Leave the moving ridge before it stops         |
| From 3 (1/3) | Scream     | none   | none            | Turns you away once and pushes you back        |
| From 3     | Rib dive     | 30     | about 15        | Leave the marked circle                        |

All damage *(proposed)*. It is about as high as the Slain's and Kalkabot's, and no single hit kills a healthy player in full diamond.

- **Horn charge:** lowers its head for 1 second, then runs straight. If it hits a rib, the horn sticks for
  3 seconds. It can't attack and takes half as much damage again. If it hits anything else, nothing happens. At most
  every 7 seconds.
- **Burrow:** it digs in and can't be hurt. A ridge of cracking end stone follows a player, a little slower than sprinting,
  for up to 5 seconds. It stops for 0.75 seconds, then the beast bursts out and hits everyone within 2.5 blocks.
  At most every 12 seconds.
- **Scream:** everyone within 16 blocks who can see it is turned around once and pushed back, never past the rim. It never holds or
  shakes the camera. A dive always follows, so the scream means "look for the circle".
- **Rib dive:** leaps from rib to rib two or three times, marks a circle under a player for 1 second and dives into
  it. Afterwards it is dazed for 1.5 seconds. It never stays on a rib for more than 1.5 seconds.
- Each phase change is a scream-like roar with a ring of dust, and a new boss bar color: yellow, then red, then purple.
- Nothing shot or thrown hurts it, as with Antha and the Slain *(proposed)*. So nobody can win from another island, and
  it is hit up close: while the horn is stuck, after a dive, and between attacks.
- Blocking its attacks with a shield puts the shield on cooldown, as with the other bosses *(proposed)*.
- Kicks near the rim throw players towards the middle. If the beast leaves the island or falls, it leaps back.
- Creative players are executed, as in the other fights.

## Reward

Asked for by the user: the body breaks apart, and a right click makes the staff reassemble while it absorbs the parts.
The details are *(proposed)*.

- **Death:** it rears up and screams without a sound, cracks glow amber all over it, and it bursts. Its parts fly 2 to 5
  blocks away and stay there until they are used: the hide, both ears, the ribs, both hind legs, one amber eye, and in
  the middle the black horn, upright in the ground. The horn gives off golden sparks, so it can be found.
- They always land on the island, inside the rim and where players can walk, even if it dies on a rib or in mid-air.
- **Right click:** within 5 blocks of the horn, a player holding a Kalkabot Staff sees "Right-click to reforge the staff".
  The click starts it, instead of charging a throw. It doesn't have to hit one of the parts. With anything else in hand,
  right-clicking the horn shows which staff is needed.
- **Reassembling (6 seconds):** the staff leaves the hand and floats above the horn, where it comes apart into its own
  pieces. The parts rise and fly in one after another, each becoming a piece of the new staff with a sound of its own:
  1. the hide wraps itself around the shaft,
  2. the amber eye becomes the stone in the head,
  3. the ribs bend into the golden horns; the ears and legs turn to golden dust that fills the gaps,
  4. the black horn pulls itself out of the ground and lands on the tip, with a flash and a shock wave of dust.
- The finished Al-Mi'raj Staff drops there and never despawns. Enchantments, damage, name and mode carry over.
- One kill upgrades one staff. The parts and a half-finished staff survive saving and leaving the world; whoever comes
  back finds the staff finished. The new hare after 20 minutes doesn't remove unused parts.

## Approaches

The user chose the idea. The technical choices are Claude's.

1. **Build on the shared boss code *(chosen)*.** The Slain and Kalkabot already share a boss who sleeps on a seal, wakes,
   goes back to sleep and leaves a body (`SealedBossEntity`, `SealedFight`, `BossBodyEntity`). Al-Mi'raj is a third one,
   whose sleeping form is the hare. New are the attacks, the change of size, the look and the
   scattered remains. Those are one `BossBodyEntity` that draws its parts in several places, not one creature per part, so
   they can't get lost or be used twice. `tools/build_staffs.py` also writes the staff's pieces as separate models.
2. **Two creatures**, a hare that is replaced by a beast. Simpler shapes and hitboxes, but health, the reset and the
   return after 20 minutes would have to be passed between them.
3. **A fight system of its own.** The most freedom, but it repeats rules that exist and work.

Also: the shape and textures come from a script, `tools/build_miraj.py`, as for the Slain. No new dependency.

## Left to the builder

Exact animation timing, sounds (existing game sounds, pitched), particles, the island's decoration and small tuning
of the numbers after playing.

## Non-goals

Al-Nasnas and the new look of his staff (later, with their own design), changes to how the staffs work (see the staff tiers design), a living
dragon, new music.

## Needed from the user

- The title card picture, like the other two. Until then a plain one is used.
- Optional: a reference picture of the beast.

## Stages

Each ends with `gradlew build` and the game tests passing on every loader and version.

1. The island and its seal.
2. The hare, the waking scene, boss bar, reset, return, and the remains with the reassembling.
3. Phase 1, with the horn getting stuck.
4. Phases 2 and 3.
5. Full check in the running client, then tuning.

## Verification

- Game tests: the hare can't be hurt; a golden carrot wakes it, anything else and Peaceful don't; phase thresholds;
  damage in full diamond; the horn sticks in ribs only; nothing shot or thrown hurts it; kicks and the
  scream never push a player over the rim; the remains land inside the rim, also
  after a death on a rib; a Kalkabot Staff within 5 blocks starts reassembling and isn't thrown, other staffs don't start
  it; enchantments stay; two players clicking at once lose no staff; saving halfway loses no staff; reset and return.
- Running client: island over the void, waking, the remains and every step of the reassembling, every attack and its warning, the scream, boss bar, title card.
