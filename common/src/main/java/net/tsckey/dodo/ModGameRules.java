package net.tsckey.dodo;

import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.mixin.BooleanRuleInvoker;
import net.tsckey.dodo.mixin.GameRulesInvoker;
import net.tsckey.dodo.mixin.IntegerRuleInvoker;

public final class ModGameRules {
    /** Whether bosses execute creative players. If not, they fight them like anyone else, which is handy for testing. */
    public static final GameRules.Key<GameRules.BooleanValue> PUNISH_CREATIVE =
            GameRulesInvoker.antha$register("anthaPunishCreative", GameRules.Category.MOBS, BooleanRuleInvoker.antha$create(true));

    /** How much gear that is far better than the game's own helps against bosses, from 0 to 100. See BossScaling. */
    public static final GameRules.Key<GameRules.IntegerValue> GEAR_ADVANTAGE =
            GameRulesInvoker.antha$register("anthaGearAdvantage", GameRules.Category.MOBS, IntegerRuleInvoker.antha$create(0));

    private ModGameRules() {
    }

    /** Loading this class adds the rules. It has to happen before a world is opened, and may be asked for more than once. */
    static void register(ModContent.Registrar registrar) {
    }

    public static boolean punishesCreative(Level world) {
        return world.getGameRules().getBoolean(PUNISH_CREATIVE);
    }

    /** From 0, not at all, to 1, as much as it can. */
    public static float getGearAdvantage(Level world) {
        return Mth.clamp(world.getGameRules().getInt(GEAR_ADVANTAGE), 0, 100) / 100.0F;
    }
}
