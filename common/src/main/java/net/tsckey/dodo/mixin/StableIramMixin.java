package net.tsckey.dodo.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Registry;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.tsckey.dodo.iram.Iram;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game warns about "experimental settings" whenever a world has a dimension of a mod. Iram alone is no reason to. */
@Mixin(WorldDimensions.Complete.class)
public abstract class StableIramMixin {
    @Shadow
    @Final
    private Registry<LevelStem> dimensions;

    @Inject(method = "lifecycle", at = @At("HEAD"), cancellable = true)
    private void antha$trustIram(CallbackInfoReturnable<Lifecycle> info) {
        Lifecycle others = Lifecycle.stable();
        boolean found = false;
        for (var entry : dimensions.entrySet()) {
            if (entry.getKey().location().equals(Iram.LEVEL.location())) {
                found = true;
            } else {
                others = others.add(WorldDimensionsInvoker.antha$checkStability(entry.getKey(), entry.getValue()));
            }
        }
        if (found && dimensions.size() == 4) {
            info.setReturnValue(others);
        }
    }
}
