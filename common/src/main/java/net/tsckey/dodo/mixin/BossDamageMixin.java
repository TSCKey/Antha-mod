package net.tsckey.dodo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.BossScaling;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A boss's hit takes as big a share of a player's health as it would with 20 health. Only what is left after armor is
 * multiplied, because bigger hits would cut through armor.
 */
@Mixin(Player.class)
public abstract class BossDamageMixin extends LivingEntity {
    @Unique
    private float antha$healthBefore;

    protected BossDamageMixin(EntityType<? extends LivingEntity> type, Level world) {
        super(type, world);
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void antha$beforeHit(CallbackInfo info) {
        antha$healthBefore = getHealth() + getAbsorptionAmount();
    }

    // Not TAIL: the game returns early once absorption takes a whole hit.
    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void antha$afterHit(CallbackInfo info, @Local(argsOnly = true) DamageSource source) {
        boolean boss = source.getEntity() instanceof AnthaEntity || source.getEntity() instanceof NasnasShadowEntity;
        if (!boss || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(level() instanceof ServerLevel world)) {
            return;
        }
        float lost = antha$healthBefore - getHealth() - getAbsorptionAmount();
        float more = lost * (BossScaling.getDamageFactor(world, (Player) (Object) this) - 1.0F);
        if (more > 0.0F) {
            float absorbed = Math.min(more, getAbsorptionAmount());
            setAbsorptionAmount(getAbsorptionAmount() - absorbed);
            setHealth(getHealth() - (more - absorbed));
        }
    }
}
