# Al-Nasnas, the final boss: design

Items marked *(proposed)* were filled in by Claude, not requested. Built last, after Al-Mi'raj.

## Intent

The last of the five bosses. An-nasnas is half a person: half a head, one eye, one arm, one leg. The player doesn't travel to
him. He comes at night as al-jathoom (الجاثوم), the weight on a sleeper's chest, and drags the player out of bed.

One idea ties it together *(proposed, and liked by the user)*: al-jathoom is his shadow. It is still whole,
as he was before he was cut in half, and it hunts for him. In the fight the two attack from two sides, and at the end they fuse:
the shadow fills the half he is missing.

- **Goals:** a frightening night that starts at home; the hardest fight in the mod; an ending that takes the world apart.
- **It fails if** a player can be locked out for good, loses gear to a place he can't return to, or gets stuck in the dimension.

## Look

As in the legends, after an old manuscript picture the user sent: a plain, barefoot person cut down the middle, not a king. Scarier,
and with an aura.

![The Nasnas, al-jathoom and the fused form](nasnas_concept.png)

- **The Nasnas:** half a head with one burning eye, one arm, one leg to hop on, wild matted hair, ash-gray skin and a plain red cloth
  around the waist. *(Proposed:)* the mouth is stretched too wide, the arm nearly reaches the ground and ends in black claws, and
  the cut side is open, with ribs and a glowing line. A violet aura burns around him, in which his missing half can faintly be seen.
- **Al-jathoom:** his full shadow (asked for by the user): a whole head, both arms and both legs, all in ragged darkness that smokes
  at the edges. *(Proposed:)* two pale eyes and no mouth.
- **Fused, in phase 3** (asked for by the user): one whole body that is half him and half shadow. *(Proposed:)* a burning seam runs down
  the middle, the shadow half moves a moment later than the other, and the aura splits: violet on the shadow's side, fire on his.
- About 3 blocks tall, and 4 when fused *(proposed)*.
- In the game the aura is made of moving, see-through layers and particles. Without shaders its edge is harder than in the picture.

`nasnas_concept.py` beside this file drew the picture and has the proportions, colors and poses.

## The way in

1. **Cook a dragon egg** in a furnace, smoker or campfire. It becomes a Cooked Dragon Egg.
2. **Eat it.** The player gets the effect **Dread** and keeps an **Empty Dragon Egg Shell**. Dread lasts until he sleeps. Milk
   ends it. It survives a normal death *(proposed)*.
3. **Sleep** in a bed. After 3 seconds the screen darkens and al-jathoom stands over the bed *(timing proposed)*. The night isn't
   skipped meanwhile.
4. He pulls the player to him and dives through the floor into the void. The void doesn't kill: the player falls through the
   dark and lands in the arena.

**Refilling the shell**, at a crafting table. There is only one dragon egg per world, so the shell must never be a dead end:

| Way | Recipe | For whom |
|-----|--------|----------|
| Dragon's breath | shell + 4 Dragon's Breath *(number proposed)* | Everyone: the dragon can be summoned again |
| Dragon head (asked for by the user) | shell + 1 Dragon Head | Whoever forgot the breath and finds an End ship |

Both give a normal Dragon Egg, which is cooked again. The bottles are given back. The shell's tooltip names both ways.

**Without an Al-Mi'raj Staff** in the inventory, al-jathoom only stares and leaves: "You carry nothing he wants." Dread stays.

On Peaceful he doesn't come, and Dread stays.

### The scene at the bed

The user approved the idea of this scene and leaves the animation itself to the agent who builds it: poses, movement, camera,
timing curves and sounds. This is what has to come across. *(Contents proposed.)*

![From the bed to Iram](jathoom_storyboard.png)

| Moment | What the player sees | What matters |
|--------|----------------------|--------------|
| 1. Two eyes in the dark | The room goes dark, except around the bed. Two pale eyes open in a corner. | Quiet. He is only seen if the player looks around. |
| 2. He stands over you | When the player looks away, or after a moment, he is beside the bed. | He is never seen walking. |
| 3. You can't move | His hand closes over the view. The eyes stay visible between the fingers. | The player can look around a little, but not get up: sleep paralysis. |
| 4. He pulls you through the floor | A black hole opens beside the bed. He is already sinking into it and drags the player along. | The room stays as it is. No real blocks change. |
| 5. Falling through the void | The bed gets smaller above. He holds on from below and looks up. | No fall damage, no void damage. |
| 6. Iram | He lets go and is gone. The player lands softly on the burning crack, and the name of the place appears. | Leads straight into the arrival below. |

- About 10 seconds from the first eyes to landing. The player can't be hurt or hurt anything during it.
- The way back is saved before the first moment, so leaving the game at any point is safe.
- Seen by the player in first person. Players nearby who aren't dragged in see al-jathoom and the hole from outside, as in pictures 2
  and 4.
- Whoever has seen it once can skip to landing by holding sneak.
- Without an Al-Mi'raj Staff it ends after moment 2: he stares, and the eyes close.

## The arena

**Iram** (إرم), the user's choice of name, in a dimension of its own, `antha:iram`. Iram is known as "Iram of the Pillars" (إرم ذات العماد), so its
pillars carry the idea: they are broken like the Nasnas, and their shadows are still whole like al-jathoom. The user agreed to
this look before it was drawn; the details are *(proposed)*.

![Iram](iram_concept.png)

- Round, 47 blocks wide, floating in a violet void, from a structure file written by `tools/build_iram.py`.
- **Pale half:** sandstone and bone, partly buried, with broken pillars and fallen pieces. Sand pours over its edge into the void.
- **Black half:** blackstone with crying obsidian. Every broken pillar has its shadow here, mirrored, whole and 13 blocks tall.
- **The burning crack** winds between them from edge to edge and through the rock below. It glows and is safe to walk on.
- **The gate** at the far end: a ruined half arch on the pale side, its whole shadow on the black side. Players land at the other
  end, on the crack, and see him in front of it.
- **Flames** stand around the edge, violet with a few of fire on the pale side. They only mark the edge and do no damage. Pieces of the
  city float outside.
- Pillars, in blocks from the middle (to the pale side, towards the players) and their height: (9, 9) 6, (16, 2) 9, (9, -8) 4,
  (17, -9) 7, (17, 11) 3. Both kinds are cover from the long arm.
- **Last phase:** everything more than 15.5 blocks from the middle breaks off, with the gate and the outer pillars. The two inner
  pillars and their shadows stay as cover. The edge cracks and shakes for 3 seconds before it falls.
- Every fight gets its own arena, 1000 blocks from the next. It is built when players arrive and cleared when they leave.
- Falling off costs 8 health, and the player drops back in from above.
- Survival players can't change it, as with the other arenas.

### The name of the place

Asked for by the user: on arrival, the name of the place appears in both languages, as games do when entering a new area. The
details are *(proposed)*.

![Arriving in Iram](iram_arrival.png)

- Only Iram gets this, because it is special (the user's decision). The other bosses' places show no name.
- **إرم** large, **IRAM** small below it, and between them a thin line with a split diamond: violet on the side of the shadow, gold on
  the other, like his seam. The world darkens slightly behind it.
- Timing, from landing: 0.5 s nothing; the line opens from the middle until 1.2 s; the names rise until 2 s; they stay until 4.5 s;
  the letters of IRAM drift apart and everything fades until 5.5 s. A single deep, distant sound when the line opens.
- The Nasnas only appears after that, and his own title card comes with him, so the two never overlap.
- The names are pictures, like the title cards, because the game only joins Arabic letters when its language is Arabic. The line is
  drawn by the game. Fonts in the drawing: Amiri and Cinzel, both free to use in a mod (SIL Open Font License).
- It doesn't block the view or the controls, and is hidden together with the rest of the interface (F1).

## Fight

850 health, and 100 more for every extra player. Boss bar **"Nasnas"** (the user's choice), title card **النسناس**. Damage ignores the
difficulty. *(The rest is proposed.)*

| Phase        | Attack          | Damage | In full diamond | How to answer it                                              |
|--------------|-----------------|--------|-----------------|---------------------------------------------------------------|
| From 1       | Hop and slash   | 22     | about 9         | Step to the side of his missing half                          |
| From 1       | Shadow's answer | 22     | about 9         | The shadow repeats every slash from the other side 1 s later  |
| From 1       | Long arm        | 18     | about 7         | Get behind a pillar; otherwise it drags you to him            |
| From 2 (2/3) | Trading places  | none   | none            | It turns dark and he and his shadow swap. Only the one with the burning eye can be hurt |
| From 2       | Al-jathoom      | 24     | about 11        | He sinks into the floor. Leave the shadow under you, or he pins you for 2 s |
| From 3 (1/3) | Fused           | 30     | about 15        | Wide slashes, first the arm of flesh, then the shadow's. Get close or far, not in between |

- The long arm answers everyone who keeps away, in every phase. If someone stands more than 2.5 blocks above him, such as on a broken
  pillar, he hops back and pulls them down with it.
- In phase 3 he also slashes at whoever stays close, without the shadow's answer. His claws miss the shadow's side, where hits on him
  do only half damage.
- The game allows at most 1024 health. With three or more players he takes less damage from every hit instead, which comes to the same.
- In phase 3 they fuse. Hits on his shadow side do half damage, so players try to stay on the side of flesh. Meanwhile the edge of the arena breaks off until it is 31 blocks wide.
- Nothing shot or thrown hurts him, as with Antha, the Slain and Al-Mi'raj. Shields go on cooldown. Creative players are
  executed unless `anthaPunishCreative` is off.

## If the player dies

It was a nightmare. A player who would die in the arena wakes up in his bed instead:

- He keeps items, levels and experience. It doesn't count as a death, also in hardcore. A Totem of Undying works as usual.
- He wakes with 6 health (3 hearts) and Weakness for 3 minutes.
- Dread is gone. To try again, he refills and cooks the egg.
- If others are still fighting, they go on. When nobody is left, the Nasnas is gone, and the next fight starts from the beginning.

## The ending

1. The seam bursts. The shadow is torn off him, and the half that is left falls.
2. He leaves the **Heart of Iram** (asked for by the user). It floats where he fell for 2 seconds, and then goes into the inventory
   of everyone who is still there *(proposed: everyone, not only one)*.
3. Nothing else happens until someone uses it with a right-click. There is no time limit.
4. The heart is gone, and the Al-Mi'raj Staff rises and starts to turn. The arena breaks apart from the edge inwards, and
   ground, pillars and sky spiral into the staff, until only the player is left in the dark. About 8 seconds *(proposed)*. The
   view is locked on the staff meanwhile (asked for by the user).
5. He wakes in his bed with the **Nasnas Staff** in his inventory. Enchantments, damage, name and mode carry over.

**The heart can't be lost.** It doesn't burn or despawn, and whoever drops it has it back at once. In a full inventory it takes the
free other hand, or else the place of the last item that isn't a staff, which comes back when the heart is used *(proposed)*. It
only works in Iram, and is gone once they are home.

**If nobody has the staff anymore** (lost or broken in the fight), Iram goes into its own heart instead, and a win upgrades nothing.

One win upgrades one staff: that of the player who dealt the last hit, or else of the nearest one who has it. It doesn't matter who
uses the heart. If the winner leaves the game before that, their staff is upgraded when they are back.

## Special cases *(proposed)*

- **Bed gone:** he wakes on a safe spot next to where it stood, otherwise at the world's spawn.
- **Leaving the game or a crash during the fight:** counts as losing. He wakes in bed when he returns. During the ending, the win counts.
- **Several players:** everyone with Dread who sleeps within 16 blocks is dragged in together. Each wakes in his own bed. At least
  one needs the staff.
- **Dropped items** in the arena land beside the bed of whoever leaves last.
- **Anyone who gets into `antha:iram` without a fight** is sent to his spawn point.

## The staff's new look

Asked for by the user: the Nasnas Staff looks better, with a better carved handle. From three drawings he chose **"The Reaching
Hand"**. It is built as drawn:

![The Reaching Hand](nasnas_staff_concept.png)

- **Head:** a hand grips the eye, as al-jathoom grips the sleeper. The fingers and thumb are bone on one side and shadow on the
  other, where their pieces float slightly apart. The eye is split as well: burning on the side of bone, pale on the side of
  shadow. Smoke and embers rise around it.
- **Shaft:** two halves with real depth, joined by a burning seam that moves. Bone with raised rings, engraved chevrons and runes;
  shadow with uneven edges and splinters coming off.
- **Grip:** narrower and wrapped, with a gold collar at each end.
- Both ends have a hand, like the other staffs.

`nasnas_staff_concept.py` beside this file has the exact shape and colors, made with the rules of `tools/build_staffs.py`: 127
boxes, against 109 now and 187 for the Kalkabot Staff. Not yet decided: how the hand looks while throwing, and whether the fingers
close during a launch.

Numbers and the shadow strike are in the staff tiers design.

## Approaches

The user chose the idea. The technical choices are Claude's.

1. **A dimension from data files, with one arena per fight *(chosen)*.** Works the same on every loader. The way back is saved with
   the player before he is moved, so a crash can't strand him.
2. **An arena far away in the End or below the Overworld.** No new dimension, but players could find it, and the sky couldn't be its own.
3. **A new dimension for every fight.** Clean, but creating them while the game runs differs between loaders and versions.

The ending is drawn by the client from copies of the arena's blocks, so the server doesn't move thousands of blocks. The boss uses the
shared fight rules (`AnthaFight`). He doesn't sleep on a seal, so not `SealedBossEntity`.

## Needed from the user

- The title card picture.

## Stages

1. Egg, shell, both recipes and Dread.
2. The dimension, arena, dragging in, waking up, and all special cases, with a dummy as the boss.
3. The Nasnas and phase 1, then phases 2 and 3.
4. The ending, the heart, the staff's numbers, shadow strike and new look.
5. Full check in the running client, then tuning.

Stage 2 comes before the boss, because a player who can't get home is the worst bug this can have.

## Verification

- Game tests: both recipes give an egg and return the bottles; Dread survives death and ends with milk; no staff, no dragging;
  dying keeps everything, also in hardcore; returning with the bed gone; leaving mid-fight; two fights at once; last hit decides the
  staff; nothing happens until the heart is used, and it can't be lost; enchantments stay.
- Running client: the scene at the bed, the fall, every attack, the ending, waking up.
