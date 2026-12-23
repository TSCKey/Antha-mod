package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;

/** He comes up out of the floor in front of the gate, together with his name. */
public class NasnasEnterGoal extends NasnasGoal {
    public static final int RISE_TICKS = 30;
    public static final int ENTER_TICKS = 60;
    private static final int LAUGH_TICK = 34;

    public NasnasEnterGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        return nasnas.getFight().isEntering();
    }

    @Override
    public boolean canContinueToUse() {
        return nasnas.getFight().isEntering();
    }

    @Override
    public void start() {
        super.start();
        begin(AnthaAction.RISE, SoundEvents.WARDEN_EMERGE, 3.0F, 0.8F);
    }

    @Override
    public void tick() {
        super.tick();
        nasnas.getFight().faceClosestPlayer(world());
        if (ticks == 2) {
            nasnas.getFight().showTitle(world());
        }
        if (ticks < RISE_TICKS && ticks % 2 == 0) {
            nasnas.getFight().smoke(world(), nasnas.position().add(0, -0.8, 0), 6);
        }
        if (ticks == LAUGH_TICK) {
            nasnas.playSound(SoundEvents.WITCH_CELEBRATE, 4.0F, 0.5F);
        }
        if (ticks >= ENTER_TICKS) {
            nasnas.getFight().finishEntering();
        }
    }
}
