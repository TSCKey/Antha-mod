package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.KalkabotEntity;

/** A Slayed Staff has cracked his shell: it shakes, falls apart, and he climbs out. */
public class KalkabotHatchGoal extends AnthaGoal {
    public static final int HATCH_TICKS = 60;
    /** Clients let the shell fall apart at the same moment. */
    public static final int BREAK_TICK = 30;

    private final KalkabotEntity kalkabot;

    public KalkabotHatchGoal(KalkabotEntity kalkabot) {
        super(kalkabot);
        this.kalkabot = kalkabot;
    }

    @Override
    public boolean canUse() {
        return kalkabot.getFight().isWaking();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        kalkabot.setAction(AnthaAction.HATCH);
        int time = kalkabot.getFight().nextEntranceTick();
        if (time == 1) {
            kalkabot.getFight().showTitle(world());
            kalkabot.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.6F);
        }
        if (time < BREAK_TICK && time % 7 == 1) {
            kalkabot.playSound(SoundEvents.TURTLE_EGG_CRACK, 3.0F, 0.5F);
            world().sendParticles(ParticleTypes.ITEM_SLIME, kalkabot.getX(), kalkabot.getY() + 1.6, kalkabot.getZ(), 25, 1.2, 0.9, 1.2, 0.1);
        } else if (time == BREAK_TICK) {
            kalkabot.playSound(SoundEvents.TURTLE_EGG_BREAK, 3.0F, 0.4F);
            kalkabot.playSound(SoundEvents.SCULK_BLOCK_BREAK, 3.0F, 0.5F);
            kalkabot.playSound(SoundEvents.WARDEN_ROAR, 2.0F, 1.4F);
            world().sendParticles(KalkabotEntity.TOXIN, kalkabot.getX(), kalkabot.getY() + 1.5, kalkabot.getZ(), 150, 1.4, 1.0, 1.4, 0);
            world().sendParticles(ParticleTypes.ITEM_SLIME, kalkabot.getX(), kalkabot.getY() + 1.5, kalkabot.getZ(), 80, 1.0, 1.0, 1.0, 0.3);
        } else if (time >= HATCH_TICKS) {
            kalkabot.getFight().finishEntering();
        }
    }
}
