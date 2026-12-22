package net.tsckey.dodo.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The game keeps this to itself, and each loader opens it up in its own way. */
@Mixin(GameRules.class)
public interface GameRulesInvoker {
    @Invoker("register")
    static <T extends GameRules.Value<T>> GameRules.Key<T> antha$register(String name, GameRules.Category category, GameRules.Type<T> type) {
        throw new AssertionError();
    }
}
