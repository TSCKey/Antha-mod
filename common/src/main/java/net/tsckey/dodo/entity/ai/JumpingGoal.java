package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** An attack made of several moves, some of them jumps. Once it has started, only the end of the fight stops it. */
abstract class JumpingGoal extends AnthaGoal {
    protected boolean finished;

    // A jump that is under way.
    private Vec3 from = Vec3.ZERO;
    private Vec3 to = Vec3.ZERO;
    private double height;
    private int length;
    private int passed;

    JumpingGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && !antha.getFight().isEntering();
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
        antha.setAction(action);
        antha.playSound(sound, volume, pitch);
    }

    protected void jump(Vec3 to, double height, int length) {
        from = antha.position();
        this.to = to;
        this.height = height;
        this.length = length;
        passed = 0;
        antha.turnTowards(to);
    }

    /** Moves him along his jump. Returns true once he is there. */
    protected boolean fly() {
        if (passed >= length) {
            return true;
        }
        double progress = ++passed / (double) length;
        Vec3 next = from.lerp(to, progress).add(0, Math.sin(progress * Math.PI) * height, 0);
        antha.setDeltaMovement(next.subtract(antha.position()));
        return false;
    }
}
