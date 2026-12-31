package net.tsckey.dodo.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.tsckey.dodo.ModGameRules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Keeps a fight a fight for players with far better gear than the game itself has. Everyone is matched on their own, and a
 * game rule says how much such gear still helps.
 */
public final class BossScaling {
    /** How much health a player can take off a boss at once. The strongest hits without other mods stay below it. */
    public static final float MOST_AT_ONCE = 45.0F;
    /** How fast that comes back: 30 health per second. */
    public static final float PER_TICK = 1.5F;
    /** The health the bosses' attacks are made for. */
    private static final float NORMAL_HEALTH = 20.0F;
    /** Far more than any boss has, but still safe to calculate with. */
    private static final float HIGHEST = 1.0E9F;
    /** Everything that isn't a player: pets, machines and so on. */
    private static final UUID OTHERS = new UUID(0, 0);

    private final Map<UUID, Limit> limits = new HashMap<>();

    /**
     * How much health a boss really loses.
     *
     * @param factor what a hit counts at the moment, for example more while he is stuck
     */
    float limit(ServerLevel world, DamageSource source, float loss, float factor) {
        float advantage = ModGameRules.getGearAdvantage(world);
        if (advantage >= 1.0F || factor <= 0.0F) {
            return loss;
        }
        UUID attacker = source.getEntity() instanceof Player player ? player.getUUID() : OTHERS;
        return limits.computeIfAbsent(attacker, id -> new Limit(world.getGameTime()))
                .take(world.getGameTime(), Math.min(loss, HIGHEST) / factor, advantage) * factor;
    }

    /** What a boss's hit on this player is multiplied by, after armor. */
    public static float getDamageFactor(ServerLevel world, Player player) {
        return (float) Math.pow(Math.max(1.0F, player.getMaxHealth() / NORMAL_HEALTH), 1.0F - ModGameRules.getGearAdvantage(world));
    }

    private static final class Limit {
        private float left = MOST_AT_ONCE;
        private long time;

        Limit(long time) {
            this.time = time;
        }

        float take(long now, float loss, float advantage) {
            left = Math.min(MOST_AT_ONCE, left + (now - time) * PER_TICK);
            time = now;
            float raised = (float) Math.pow(Math.max(1.0F, loss / MOST_AT_ONCE), advantage);
            float taken = Math.min(loss, left * raised);
            left -= taken / raised;
            return taken;
        }
    }
}
