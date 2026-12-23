package net.tsckey.dodo.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.effect.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A totem ends all effects. Dread even survives a death, so it survives a totem too. */
@Mixin(LivingEntity.class)
public abstract class DreadTotemMixin {
    @Unique
    private boolean antha$hadDread;

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"))
    private void antha$rememberDread(DamageSource source, CallbackInfoReturnable<Boolean> info) {
        antha$hadDread = ModEffects.hasDread((LivingEntity) (Object) this);
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void antha$keepDread(DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (antha$hadDread && info.getReturnValue()) {
            ModEffects.giveDread((LivingEntity) (Object) this);
        }
    }
}
