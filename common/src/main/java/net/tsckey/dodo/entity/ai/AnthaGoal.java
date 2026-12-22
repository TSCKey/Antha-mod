package net.tsckey.dodo.entity.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

import java.util.EnumSet;

/** One thing Antha can do. He does one at a time, and the goals earlier in his list can interrupt the later ones. */
abstract class AnthaGoal extends Goal {
    protected final AnthaEntity antha;
    /** Ticks since the goal started. */
    protected int ticks;

    AnthaGoal(AnthaEntity antha) {
        this.antha = antha;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    protected ServerLevel world() {
        return (ServerLevel) antha.level();
    }

    /** Players move themselves, so this only tells their game how fast to go. */
    protected static void drag(LivingEntity prey, Vec3 velocity) {
        prey.setDeltaMovement(velocity);
        prey.hurtMarked = true;
        prey.resetFallDistance();
    }

    @Override
    public void start() {
        ticks = 0;
        antha.getNavigation().stop();
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public void stop() {
        antha.setAction(AnthaAction.IDLE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
