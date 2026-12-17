package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Marks a new phase. */
public class AnthaRoarGoal extends AnthaGoal {
    public static final int ROAR_TICKS = 40;

    public AnthaRoarGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canUse() {
        return antha.getFight().isRoarPending();
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < ROAR_TICKS;
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        super.start();
        antha.setAction(AnthaAction.ROAR);
        antha.getFight().startRoar(world());
        antha.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.8F);
        antha.playSound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 3.0F, 0.5F);
    }
}
