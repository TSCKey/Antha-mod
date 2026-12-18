package net.tsckey.dodo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SnowLayerBlock.class)
public abstract class ArkSnowMixin {
    // World generation, weather and snow golems all ask this first. The block below counts too, for the top of the horns.
    @Inject(method = "canSurvive", at = @At("RETURN"), cancellable = true)
    private void antha$keepArkClear(BlockState state, LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValue() && (StructureProtection.isProtected(world, pos) || StructureProtection.isProtected(world, pos.below()))) {
            info.setReturnValue(false);
        }
    }
}
