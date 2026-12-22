package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** An attack of Al-Mi'raj's. Once it has started, only the end of the fight stops it. */
abstract class MirajGoal extends AnthaGoal {
    private static final int REST_TICKS = 25;

    protected final MirajEntity miraj;
    protected boolean finished;

    // A jump that is under way.
    private Vec3 from = Vec3.ZERO;
    private Vec3 to = Vec3.ZERO;
    private double height;
    private int length;
    private int passed;

    MirajGoal(MirajEntity miraj) {
        super(miraj);
        this.miraj = miraj;
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && !miraj.getFight().isEntering();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        super.start();
        finished = false;
    }

    /** The next thing he does. Its ticks count from 0. */
    protected void begin(AnthaAction action, SoundEvent sound, float volume, float pitch) {
        ticks = 0;
        miraj.setAction(action);
        miraj.playSound(sound, volume, pitch);
    }

    protected void jump(Vec3 to, double height, int length) {
        from = miraj.position();
        this.to = to;
        this.height = height;
        this.length = length;
        passed = 0;
        miraj.turnTowards(to);
    }

    /** Moves him along his jump. Returns true once he is there. */
    protected boolean fly() {
        if (passed >= length) {
            return true;
        }
        double progress = ++passed / (double) length;
        Vec3 next = from.lerp(to, progress).add(0, Math.sin(progress * Math.PI) * height, 0);
        miraj.setDeltaMovement(next.subtract(miraj.position()));
        return false;
    }

    @Override
    public void stop() {
        super.stop();
        miraj.setFlying(false);
        miraj.rest(REST_TICKS);
    }
}
