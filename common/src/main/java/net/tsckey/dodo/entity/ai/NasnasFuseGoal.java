package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;

/** The start of phase 3: his shadow becomes his missing half, and the edge of Iram begins to break. */
public class NasnasFuseGoal extends NasnasGoal {
    public static final int FUSE_TICK = 30;
    public static final int FUSE_TICKS = 60;

    public NasnasFuseGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        return nasnas.getFight().getPhase() == 3 && nasnas.getFight().isRoarPending();
    }

    @Override
    public void start() {
        super.start();
        nasnas.getFight().startRoar(world());
        nasnas.getFight().dismissShadow();
        nasnas.getFight().breakEdge(world());
        begin(AnthaAction.FUSE, SoundEvents.WITCH_CELEBRATE, 4.0F, 0.4F);
    }

    @Override
    public void tick() {
        super.tick();
        nasnas.setDeltaMovement(0, -0.1, 0);
        if (ticks < FUSE_TICK) {
            // Everything dark is drawn to him.
            double angle = ticks * 0.7;
            nasnas.getFight().smoke(world(), nasnas.position().add(Math.cos(angle) * (3.0 - ticks * 0.09), -0.6, Math.sin(angle) * (3.0 - ticks * 0.09)), 6);
        }
        if (ticks == FUSE_TICK) {
            nasnas.fuse();
            // He gets wider, and mustn't get stuck in a pillar.
            Vec3 spot = nasnas.getFight().findSpot(nasnas.position());
            if (spot.distanceTo(nasnas.position()) > 0.1) {
                nasnas.teleportTo(spot.x, spot.y, spot.z);
            }
            nasnas.getFight().smoke(world(), nasnas.position(), 60);
            nasnas.playSound(SoundEvents.WARDEN_ROAR, 4.0F, 0.7F);
        }
        finished = ticks >= FUSE_TICKS;
    }
}
