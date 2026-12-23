# Staff tiers: design

Items marked *(proposed)* were filled in by Claude, not requested. The user approved the whole design in chat.

## Intent

The Antha, Slayed and Kalkabot staffs already differ in melee damage, in what a throw does and in fire or poison. Their
launch is still the same, they last equally long, and the Al-Mi'raj and Nasnas staffs are only Antha Staffs that look
different. Each staff becomes a real tier: the launch starts weaker and grows, and every tier adds strength.

## Order (chosen by the user)

1. Antha, 2. Slayed, 3. Kalkabot, 4. Al-Mi'raj, 5. Nasnas. Al-Nasnas is the final boss.

Asked for by the user before his boss: the Nasnas Staff already has its numbers and its shadow. Its new look comes with the
boss, and until then the staff is creative-only.

## Numbers

**Melee and throw.** The first three were in the game before and stay as they are. The user set those of the Antha and Slayed
staffs. The last two continue the same steps *(proposed)*.

|              | 1 Antha          | 2 Slayed    | 3 Kalkabot      | 4 Al-Mi'raj | 5 Nasnas |
|--------------|------------------|-------------|-----------------|-------------|----------|
| Melee        | 11               | 13          | 15              | 17          | 19       |
| Throw damage | 6                | 8           | 10              | 12          | 14       |
| Throw radius | only who it hits | 3           | 3               | 3           | 3.5      |
| On hit       | nothing          | burns 4 s   | Poison II 5 s   | nothing     | nothing  |

**Launch and durability.** That the launch starts weaker and grows with every tier was requested. The numbers are
*(proposed)*.

|                 | Now (all) | 1 Antha | 2 Slayed | 3 Kalkabot | 4 Al-Mi'raj | 5 Nasnas |
|-----------------|-----------|---------|----------|------------|-------------|----------|
| Launch strength | 2.25      | 1.5     | 1.9      | 2.25       | 2.6         | 3.0      |
| Launch cooldown | 1 s       | 2 s     | 1.75 s   | 1.5 s      | 1.25 s      | 1 s      |
| Launch hit      | 8         | 6       | 7        | 8          | 10          | 12       |
| Durability      | 367       | 367     | 700      | 1100       | 1600        | 2031     |

A launch strength of 1.5 equals Riptide I, 2.25 Riptide II and 3.0 Riptide III.
Asked for by the user: every launch carries the player equally far, even one right after another. It replaces the speed they
had, so falling doesn't weaken it and momentum doesn't add up.
Staffs that players already own change to these numbers too. The damage already on them stays.

## Abilities

| Staff     | Ability | State |
|-----------|---------|-------|
| Antha     | None. | |
| Slayed    | Every hit burns for 4 seconds. Thrown, it explodes and leaves a trail of fire. | In the game |
| Kalkabot  | Every hit gives Poison II for 5 seconds. Thrown, it splashes toxin and leaves a trail of it. | In the game |
| Al-Mi'raj | Sneaking in mid-air after a launch dives horn first, in the direction the player looks. The landing deals the throw damage around the player, who takes no fall damage from it. | In the game, *(proposed)* |
| Nasnas    | The same dive. A shadow copy of a thrown staff also strikes the same target from the opposite side for half damage. | In the game, *(proposed)* |

- Slayed and Kalkabot keep what they have. The webs that an earlier version of this design gave Kalkabot are dropped,
  because his staff poisons instead.
- A dive ends without a landing hit in water or lava, on ladders, while riding, gliding or flying, and when the staff leaves
  the inventory. Falling hurts as usual again then.
- The dive follows the player's view until they land (asked for by the user). It never gets flatter than 20 degrees below the
  horizon *(proposed)*, so whoever looks up still comes down.
- A thrown Nasnas Staff shows no explosion, because the smoke hid the shadow (asked for by the user). A few violet sparks and the
  sound stay *(proposed)*.
- Switching the mode and diving have their own entries in the game's Controls menu (asked for by the user). They start unbound,
  and sneaking does the same as before. Once a key is set, it replaces sneaking *(proposed)*, and the tooltip names it.
- The dive counts as melee, so it also hurts bosses that ignore thrown staffs. The shadow doesn't, and only shows up if the
  throw did damage. It strikes 0.6 seconds later, because the game ignores weaker hits within half a second.
- The tooltip names the ability in one line *(proposed)*.
- Abilities follow the same rules as the staff's hits: they never hurt the user and never break blocks.

## Upgrade chain

- A boss leaves his body, and right-clicking it with the staff of the tier before absorbs it. The staff drops as the next
  one. Enchantments, damage, name and mode carry over. In the game for Antha → Slayed → Kalkabot.
- Then Kalkabot → Al-Mi'raj → Nasnas. Al-Mi'raj's body scatters, and the staff reassembles from the parts. For Al-Nasnas the
  staff absorbs his whole dimension. See their designs.
- A staff whose boss doesn't exist yet stays creative-only.

## Approaches

1. **Numbers per tier plus one small ability each *(chosen by Claude)*.** Launch strength, launch hit and the throw are
   stored per staff already (`AnthaStaffStats`); the cooldown and the two abilities are added to them. Melee and durability are in
   `AnthaToolMaterial`, which gets entries for Al-Mi'raj and Nasnas.
2. Numbers only. Less work, but the staffs would still feel the same.
3. A new throw and launch for every staff. The most variety, and five weapons to balance and test.

## Non-goals

New staff looks (the Nasnas Staff's new carving comes with its boss), new enchantments, changes to the switch between
throw and launch.

## Verification

- Game tests: numbers of every tier; cooldown per tier; dive damage and no fall damage, shadow strike; no ability hurts
  its user; every upgrade keeps enchantments. Fire, poison and the first two upgrades are already tested.
- Running client: feel of the weakest and strongest launch, the dive, the shadow strike.
