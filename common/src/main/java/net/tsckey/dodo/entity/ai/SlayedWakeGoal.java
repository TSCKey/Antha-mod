package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.SlayedEntity;

/** The core has woken him: he strains, breaks his chains and stands up. */
public class SlayedWakeGoal extends AnthaGoal {
    public static final int WAKE_TICKS = 60;
    /** Clients stop drawing the chains at the same moment. */
    public static final int SNAP_TICK = 34;

    private final SlayedEntity slayed;

    public SlayedWakeGoal(SlayedEntity slayed) {
        super(slayed);
        this.slayed = slayed;
    }

    @Override
    public boolean canUse() {
        return slayed.getFight().isWaking();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        slayed.setAction(AnthaAction.BREAK_FREE);
        int time = slayed.getFight().nextEntranceTick();
        if (time == 1) {
            slayed.getFight().showTitle(world());
            slayed.playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.5F);
        } else if (time < SNAP_TICK && time % 8 == 0) {
            slayed.playSound(SoundEvents.CHAIN_HIT, 2.0F, 0.5F);
        } else if (time == SNAP_TICK) {
            slayed.playSound(SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
            slayed.playSound(SoundEvents.ANVIL_LAND, 1.5F, 0.6F);
            slayed.playSound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 3.0F, 0.4F);
            world().sendParticles(ParticleTypes.CRIT, slayed.getX(), slayed.getY() + 0.8, slayed.getZ(), 60, 1.8, 0.4, 1.8, 0.4);
            world().sendParticles(ParticleTypes.FLAME, slayed.getX(), slayed.getY() + 0.5, slayed.getZ(), 60, 1.0, 0.3, 1.0, 0.12);
        } else if (time >= WAKE_TICKS) {
            slayed.getFight().finishEntering();
        }
    }
}
