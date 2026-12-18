package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.item.ModItems;

/** The Slain drops to his knees, then on his face. An Antha Staff can absorb him. */
public class SlayedBodyEntity extends BossBodyEntity {
    public SlayedBodyEntity(EntityType<? extends SlayedBodyEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected Item getAbsorber() {
        return ModItems.Antha_Staff;
    }

    @Override
    protected Item getReward() {
        return ModItems.Slayed_Staff;
    }

    @Override
    protected Component getHint() {
        return Component.translatable("entity.antha.slayed_body.hint");
    }

    @Override
    protected void showImpact(ServerLevel world) {
        playSound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
        playSound(SoundEvents.CHAIN_FALL, 2.0F, 0.6F);
        world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 40, 1.3, 0.1, 1.3, 0.03);
    }

    @Override
    protected void showChange(ServerLevel world, double height) {
        world.sendParticles(ParticleTypes.FLAME, getX(), height, getZ(), 80, 0.1, 0.4, 0.1, 0.2);
        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), height, getZ(), 30, 0.1, 0.4, 0.1, 0.12);
        playSound(SoundEvents.GOAT_SCREAMING_DEATH, 2.0F, 0.4F);
    }

    @Override
    protected ParticleOptions getEssence() {
        return random.nextInt(5) == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
    }

    @Override
    protected int getImpactTick() {
        return 24;
    }

    @Override
    protected double getHalfLength() {
        return 1.9;
    }
}
