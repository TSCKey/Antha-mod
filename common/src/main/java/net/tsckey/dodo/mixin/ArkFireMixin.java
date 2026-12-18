package net.tsckey.dodo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FireBlock.class)
public abstract class ArkFireMixin {
    // Otherwise a thunderstorm could burn the deck down.
    @Inject(method = "canSurvive", at = @At("RETURN"), cancellable = true)
    private void antha$keepArkFromBurning(BlockState state, LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValue() && StructureProtection.isProtected(world, pos)) {
            info.setReturnValue(false);
        }
    }
}
