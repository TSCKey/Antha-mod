//? if <1.21 {
/*package net.tsckey.dodo.entity.ai;

import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;

// Forge for 1.20.1 changed when a mob counts as having reached a point of its path. At Antha's width, a mob in the
// middle of a block is just outside that range because of rounding, so he would stand still after landing.
// This adds the original rule back.
public class PathFollower extends GroundPathNavigation {
    public PathFollower(Mob mob, Level world) {
        super(mob, world);
    }

    @Override
    protected void followThePath() {
        int before = path.getNextNodeIndex();
        super.followThePath();
        if (path == null || path.isDone() || path.getNextNodeIndex() != before) {
            return;
        }
        Vec3i point = path.getNextNodePos();
        if (Math.abs(mob.getX() - (point.getX() + 0.5)) < maxDistanceToWaypoint
                && Math.abs(mob.getZ() - (point.getZ() + 0.5)) < maxDistanceToWaypoint
                && Math.abs(mob.getY() - point.getY()) < 1) {
            path.advance();
        }
    }
}
*///?}
