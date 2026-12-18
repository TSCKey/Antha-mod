# Kalkabot (الكلكبوت): design

Items marked *(proposed)* were filled in by Claude, not requested. The user approved the whole design in chat.

## Intent

A third boss, after the Slain: only the Slayed Staff can free him. Half hound, half spider.

## Look

- Modelled on the user's picture: a pale hound's head with red eyes, fangs and pincers dripping
  green, a raised hairy back and eight long legs that end in clawed paws.
- `tools/build_kalkabot.py` writes his shape and textures, and those of the toxin and his nest block.

## Nest

- One beside every ancient city. The game's own city placement is used, the city is laid out
  again to see where its buildings are, and the nest takes a free place at its edge, with a
  webbed tunnel to the nearest building. Only new chunks get one.
  `/locate structure antha:kalkabot_nest` finds it.
- A closed cave 47 blocks wide: deepslate, sculk, webs, bones and glowing egg sacs, with rocks
  to hide behind. The file is written by `tools/build_kalkabot_nest.py`.
- Players can break and build in it, unlike the ark and the Slain's arena. Only the block he sleeps on
  can't be broken, because he returns there.

## Shell

- He sits in a shell in the middle and can't be hurt. Only a thrown Slayed Staff cracks it;
  everything else bounces off. It stays shut on Peaceful *(proposed)*.
- He breaks out in 3 seconds while the user's picture of his name is shown.
- When everyone is dead or gone, or 20 minutes after he was beaten, he is in a new shell *(proposed)*.

## Fight

500 health like a Warden, and 100 more for every extra player. His damage ignores the difficulty;
that of his spawn is for Normal and changes with it, like any spider's.

| Phase   | Attack | Damage | In full diamond | Notes                                                       |
|---------|--------|--------|-----------------|-------------------------------------------------------------|
| Both    | Spawn  | 3      |                 | At most 6 small ones. Their hits poison for 7 seconds       |
| Both    | Bite   | 16     | about 6         |                                                             |
| 1       | Pounce | 6 × 6  | 6 × about 1.5   | Pins a player for 3 seconds, with Poison II until 5 s after |
| 2 (1/2) | Toxin  | 29     | about 14        | Splashes Poison II for 6 seconds within 3 blocks            |

- Pounce: he crouches for 0.75 seconds, then leaps at a player 5 to 20 blocks away. Stepping aside
  or blocking with a shield avoids it *(proposed)*.
- Phase 2: he jumps from wall to ceiling to floor. From walls and the ceiling he spits; on the floor
  he rests for 2.5 seconds and can be hit up close.
- Unlike the other two, he can be hurt by arrows and thrown weapons, because he is often out of reach.
- Blocked attacks put the shield on cooldown. Creative players are executed.

## Reward

His body stays until it is used. A Slayed Staff absorbs it and becomes the Kalkabot Staff *(proposed)*.

| Staff          | Melee                | Thrown                                                           |
|----------------|----------------------|------------------------------------------------------------------|
| Slayed Staff   | 13, burns for 4 s    | Explodes: 8 within 3 blocks, burns for 4 s; a trail of fire      |
| Kalkabot Staff | 15, Poison II for 5 s | Splashes: 10 within 3 blocks, Poison II for 5 s; a trail of toxin |
