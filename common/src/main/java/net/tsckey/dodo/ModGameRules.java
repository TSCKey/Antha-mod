package net.tsckey.dodo;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.mixin.BooleanRuleInvoker;
import net.tsckey.dodo.mixin.GameRulesInvoker;

public final class ModGameRules {
    /** Whether bosses execute creative players. If not, they fight them like anyone else, which is handy for testing. */
    public static final GameRules.Key<GameRules.BooleanValue> PUNISH_CREATIVE =
            GameRulesInvoker.antha$register("anthaPunishCreative", GameRules.Category.MOBS, BooleanRuleInvoker.antha$create(true));

    private ModGameRules() {
    }

    /** Loading this class adds the rules. It has to happen before a world is opened, and may be asked for more than once. */
    static void register(ModContent.Registrar registrar) {
    }

    public static boolean punishesCreative(Level world) {
        return world.getGameRules().getBoolean(PUNISH_CREATIVE);
    }
}
