package net.tsckey.dodo.entity.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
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
