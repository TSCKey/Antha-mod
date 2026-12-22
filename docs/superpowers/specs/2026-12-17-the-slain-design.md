# The Slain (المسلوخ): design

Items marked *(proposed)* were filled in by Claude, not requested.

## Intent

A second boss, harder than Antha: what is left of him after he was flayed and sent to the
Nether. Beating him gives the item that turns the Antha Staff into the Slayed Staff.

## Look

- Modelled on the user's picture: dirty gray-brown torn fur, open ribs with a fire behind them,
  ringed horns, one square eye, a bloody mouth, iron cuffs, a spear in his back, a sword in
  his side and burnt stumps for feet. About 4 blocks tall.
- Before the fight he sits on the ground, chained to it on both sides.
- `tools/build_slayed.py` writes his shape and textures, and those of the goats and items.

## Arena

- In every biome of the Nether, about one per 36×36 chunks and never close to a fortress or
  bastion *(proposed)*. `/locate structure antha:slayed_arena` finds it. Only new chunks get one.
- Round, 47 blocks wide: a soul soil floor with magma and small lava pools, broken basalt
  pillars with blue fire, and a dome of air above. The file is written by
  `tools/build_slayed_arena.py`.
- Survival players can't change it, as with the ark.
- Within 20 blocks of him, each player once reads "You have discovered the remnant of The
  Deceiver...".

## Waking him

- Antha Core: a Nether Star surrounded by 4 Glowstone and 4 Nether Quartz.
- In his chains he can't be hurt. Using an Antha Core on him uses it up and wakes him: he
  breaks his chains in 3 seconds, then the fight starts.
- Meanwhile the user's picture of his name, المسلوخ, fades in above him and out again as the
  fight starts. Like Antha's it is cropped, with a faint red glow added.
- The core is refused and kept on Peaceful *(proposed)*. On Peaceful he returns to his chains.
- When everyone is dead or gone, he returns to his chains and heals.
- 20 minutes after he was beaten, he is back in his chains *(proposed)*. The seal in the
  middle of the floor takes care of that.

## Fight

300 health, and 100 more for every extra player *(proposed)*. Damage ignores the difficulty.

| Phase        | Attack      | Damage | In full diamond | Notes                                        |
|--------------|-------------|--------|-----------------|----------------------------------------------|
| From 1       | Punch       | 18     | about 7         | Burns for 4 seconds                          |
| From 1       | Kick        | 20     | about 8         | Burns for 4 seconds, throws back             |
| From 1       | Ram         | 25     | about 11        | Burns for 4 seconds                          |
| From 2 (2/3) | Devil goats |        |                 | At most 4. Their hits give Wither II for 5 s |
| From 2       | Chain       | 4 × 8  | 4 × about 2     | See below                                    |
| 3 (1/3)      | Eye beam    | 29     | about 14        | See below                                    |

- Chain: if his target is 7 to 32 blocks away, he throws a chain, pulls them in and holds them
  for 2 seconds. Getting behind a block before it arrives (0.75 seconds) avoids it. At most
  every 8 seconds *(numbers proposed)*.
- Eye beam: a thin line follows the player for 1.5 seconds, stops for half a second, and
  becomes a blue beam. Blocks stop it, so the pillars give cover *(proposed)*.
- Fire Resistance stops only the burning *(proposed)*.
- Creative players are executed, as in Antha's fight.
- Nothing shot or thrown hurts him: arrows, tridents, staffs, fireworks, potions. The same goes
  for Antha. TNT still works *(proposed)*.
- Blocking any of his or Antha's own attacks with a shield puts it on cooldown for 5 seconds, as
  an axe does. The goats don't do that *(proposed)*.

## Reward

- He drops to his knees, then on his face, and his body stays on the floor until it is used.
- Right-clicking it with an Antha Staff starts the upgrade: the staff floats above him, draws him
  in for 4 seconds, changes, and drops as a Slayed Staff. Enchantments, damage, name and mode
  carry over. The dropped staff doesn't despawn *(proposed)*.
- One body upgrades one staff, however many players fought.
- The new one in chains after 20 minutes doesn't remove an unused body *(proposed)*.

| Staff        | Melee            | Thrown                                                     |
|--------------|------------------|------------------------------------------------------------|
| Antha Staff  | 11               | 6 to whoever it hits                                       |
| Slayed Staff | 13, burns for 4 s | Explodes: 8 within 3 blocks, burns for 4 s; a trail of fire |

The stronger staffs, and what each one can do, are in 2026-12-22-staff-tiers-design.md. No staff can be
destroyed by fire or lava.
