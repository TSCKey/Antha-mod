package net.tsckey.dodo.entity.custom;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;

/** The Slain's helpers: goats whose hits wither. */
public class DevilGoatEntity extends AnthaGoatEntity {
    private static final int WITHER_TICKS = 100;
    private static final int WITHER_LEVEL = 2;

    public DevilGoatEntity(EntityType<? extends Goat> type, Level world) {
        super(type, world);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean landed = super.doHurtTarget(target);
        if (landed && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, WITHER_TICKS, WITHER_LEVEL - 1), this);
        }
        return landed;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }
}
