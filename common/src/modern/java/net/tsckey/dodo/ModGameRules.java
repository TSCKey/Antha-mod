package net.tsckey.dodo;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;

public final class ModGameRules {
    /** Whether bosses execute creative players. If not, they fight them like anyone else, which is handy for testing. */
    public static final GameRule<Boolean> PUNISH_CREATIVE = new GameRule<>(GameRuleCategory.MOBS, GameRuleType.BOOL, BoolArgumentType.bool(),
            GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, true, FeatureFlagSet.of());

    private ModGameRules() {
    }

    static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.GAME_RULE, Antha.id("punish_creative"), PUNISH_CREATIVE);
    }

    public static boolean punishesCreative(Level world) {
        return !(world instanceof ServerLevel server) || server.getGameRules().get(PUNISH_CREATIVE);
    }
}
