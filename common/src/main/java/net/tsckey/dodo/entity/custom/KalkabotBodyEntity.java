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

/** Kalkabot drops from wherever he was, rolls on his back and curls up like a spider. A Slayed Staff can absorb him. */
public class KalkabotBodyEntity extends BossBodyEntity {
    public KalkabotBodyEntity(EntityType<? extends KalkabotBodyEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected Item getAbsorber() {
        return ModItems.Slayed_Staff;
    }

    @Override
    protected Item getReward() {
        return ModItems.Kalkabot_Staff;
    }

    @Override
    protected Component getHint() {
        return Component.translatable("entity.antha.kalkabot_body.hint");
    }

    @Override
    protected void showImpact(ServerLevel world) {
        playSound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
        playSound(SoundEvents.SLIME_BLOCK_FALL, 2.0F, 0.5F);
        world.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.3, getZ(), 60, 1.3, 0.2, 1.3, 0.1);
    }

    @Override
    protected void showChange(ServerLevel world, double height) {
        world.sendParticles(KalkabotEntity.TOXIN, getX(), height, getZ(), 120, 0.5, 0.6, 0.5, 0.1);
        world.sendParticles(ParticleTypes.ITEM_SLIME, getX(), height, getZ(), 60, 0.2, 0.4, 0.2, 0.2);
        playSound(SoundEvents.SPIDER_DEATH, 2.0F, 0.4F);
    }

    @Override
    protected ParticleOptions getEssence() {
        return random.nextInt(4) == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SNEEZE;
    }

    @Override
    protected int getImpactTick() {
        return 20;
    }

    @Override
    protected double getHalfLength() {
        return 1.9;
    }
}
