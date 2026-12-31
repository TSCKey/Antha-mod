# Bosses that match overpowered players

In modpacks such as ATM10, players hit for hundreds and have far more than 10 hearts. The bosses should still be fights
there: nobody ends one in a single hit or can ignore his attacks. Players with vanilla gear should notice no change.

## What happens

- **Damage to a boss:** each player can take off 30 health per second. Up to 45 can come at once, so that a strong vanilla
  hit always counts in full. Everything that isn't a player, such as pets and machines, shares one more limit of that size.
- **Damage from a boss:** a hit takes the same share of a player's health as it would take from a player with 20 health in
  the same armor. Absorption counts as health. Nothing changes for players with 20 health or less.
- **Every player is matched on their own.** A strong player doesn't make the fight harder for a weaker friend.
- **Weak moments still count:** the horn stuck in the ribs and the shadow side change the limit as they change the damage.
- **Not matched:** helpers such as goats, poison, falling out of Iram, and the execution of cheaters.

## The game rule

`anthaGearAdvantage` (26.1: `antha:gear_advantage`), from 0 to 100, says how much overpowered gear helps:

| Value | Effect |
|---|---|
| 0 (default) | Not at all |
| in between | A hit 4 times over the limit does 2 times the limit at 50. A player with 80 health takes 2 times the damage at 50. |
| 100 | Bosses aren't matched to players, as before |

In between, whatever is over the normal amount counts to the power of the rule: `ratio ^ (rule / 100)` for hits on bosses,
and `ratio ^ (1 - rule / 100)` for hits on players.

## Approaches

1. **Limit what is really lost (chosen).** Works with any weapon, enchantment or mod, and can't be tricked by swapping
   weapons. More health for the boss isn't possible: the game stops at 1024.
2. Read the player's weapon and armor when the fight starts. Misses what other mods add, and swapping weapons gets around it.
3. Multiply the boss's damage before armor. Big hits cut through armor: a charge that takes 49% of a player with 20 health in
   diamond would take 97% of one with 100.

## Building it

- `BossScaling` holds the numbers and one limit per attacker. Every `AnthaFight` has one.
- `AnthaEntity.hurt` notes who attacks, and `setHealth` stops at the limit. Other mods change the damage in between, so
  limiting it before that wouldn't be enough.
- `BossDamageMixin` compares a player's health before and after a boss's hit, and takes the rest.
- Damage that ignores invulnerability, such as `/kill`, is left alone.

## Limits

Armor that blocks all damage still does. Mods that set a boss's health directly aren't stopped.
