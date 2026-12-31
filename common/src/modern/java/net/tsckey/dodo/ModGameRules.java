package net.tsckey.dodo;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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

    /** How much gear that is far better than the game's own helps against bosses, from 0 to 100. See BossScaling. */
    public static final GameRule<Integer> GEAR_ADVANTAGE = new GameRule<>(GameRuleCategory.MOBS, GameRuleType.INT, IntegerArgumentType.integer(0, 100),
            GameRuleTypeVisitor::visitInteger, Codec.intRange(0, 100), value -> value, 0, FeatureFlagSet.of());

    private ModGameRules() {
    }

    static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.GAME_RULE, Antha.id("punish_creative"), PUNISH_CREATIVE);
        registrar.register(BuiltInRegistries.GAME_RULE, Antha.id("gear_advantage"), GEAR_ADVANTAGE);
    }

    public static boolean punishesCreative(Level world) {
        return !(world instanceof ServerLevel server) || server.getGameRules().get(PUNISH_CREATIVE);
    }

    /** From 0, not at all, to 1, as much as it can. */
    public static float getGearAdvantage(ServerLevel world) {
        return world.getGameRules().get(GEAR_ADVANTAGE) / 100.0F;
    }
}
