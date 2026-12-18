package net.tsckey.dodo.mixin;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public abstract class ArkExplosionMixin {
    @Shadow
    @Final
    private Level level;

    // Explosions still hurt, but leave the ark's blocks alone.
    @Inject(method = "explode", at = @At("TAIL"))
    private void antha$keepArk(CallbackInfo info) {
        ((Explosion) (Object) this).getToBlow().removeIf(pos -> StructureProtection.isProtected(level, pos));
    }
}
