package net.tsckey.dodo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ServerExplosion.class)
public abstract class ArkExplosionMixin {
    @Shadow
    @Final
    private ServerLevel level;

    // Explosions still hurt, but leave the ark's blocks alone.
    @Inject(method = "calculateExplodedPositions", at = @At("RETURN"))
    private void antha$keepArk(CallbackInfoReturnable<List<BlockPos>> info) {
        info.getReturnValue().removeIf(pos -> StructureProtection.isProtected(level, pos));
    }
}
