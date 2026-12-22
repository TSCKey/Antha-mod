package net.tsckey.dodo.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.BooleanValue.class)
public interface BooleanRuleInvoker {
    @Invoker("create")
    static GameRules.Type<GameRules.BooleanValue> antha$create(boolean value) {
        throw new AssertionError();
    }
}
