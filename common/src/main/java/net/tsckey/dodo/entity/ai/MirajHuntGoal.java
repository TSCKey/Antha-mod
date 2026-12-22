package net.tsckey.dodo.entity.ai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

import java.util.HashSet;
import java.util.Set;

/** What he does between his big attacks: he zigzags at his target, and kicks whoever stands next to him. */
public class MirajHuntGoal extends MirajGoal {
    private static final int HOPS = 3;
    private static final int CROUCH_TICKS = 9;
    /** On the ground between two hops, and a little longer before the one that counts. */
    private static final int PAUSE_TICKS = 2;
    private static final int AIM_TICKS = 6;
    private static final int HOP_TICKS = 7;
    private static final double HOP_HEIGHT = 1.1;
    private static final double SIDE_STEP = 3.5;
    private static final double MAX_DASH = 16.0;
    private static final double DASH_THROW = 0.5;

    private static final int TURN_TICKS = 14;
    private static final int KICK_HIT_TICK = 4;
    public static final int KICK_TICKS = 16;
    private static final double KICK_REACH = 3.0;
    private static final double KICK_THROW = 1.3;

    /** Other goals are only looked at every second tick. This lets his big attacks go first. */
    private static final int LATE_TICKS = 3;

    private static final double KEPT_DISTANCE = 8.0;
    private static final double KICK_DISTANCE = 4.0;

    private int readyTicks;
    /** He never kicks twice in a row. */
    private boolean kicked;
    private int hop;
    private int side;
    private final Set<LivingEntity> struck = new HashSet<>();

    public MirajHuntGoal(MirajEntity miraj) {
        super(miraj);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = miraj.getTarget();
        return !miraj.getFight().isEntering() && target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && (isBusy() || canUse());
    }

    private boolean isBusy() {
        return miraj.getAction() != AnthaAction.IDLE;
    }

    /** Only while he walks. */
    @Override
    public boolean isInterruptable() {
        return !isBusy();
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = miraj.getTarget();
        if (target == null) {
            finished = true;
            return;
        }
        switch (miraj.getAction()) {
            case CROUCH -> crouch(target);
            case HOP -> hop();
            case TURN -> turn();
            case KICK -> kick();
            default -> approach(target);
        }
    }

    private void approach(LivingEntity target) {
        miraj.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = miraj.position().subtract(target.position()).horizontalDistance();
        // Leaves room for the next attack instead of standing on their toes.
        if (distance < KEPT_DISTANCE) {
            miraj.getNavigation().stop();
        } else if (ticks % 5 == 1 && !miraj.getNavigation().moveTo(target, 1.0)) {
            miraj.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
        }
        if (!miraj.isReady() || distance > MAX_DASH) {
            readyTicks = 0;
            return;
        }
        if (++readyTicks < LATE_TICKS) {
            return;
        }
        readyTicks = 0;
        miraj.getNavigation().stop();
        struck.clear();
        kicked = distance < KICK_DISTANCE && !kicked;
        if (kicked) {
            // Shows his back first: a warning.
            begin(AnthaAction.TURN, SoundEvents.RABBIT_JUMP, 2.0F, 0.5F);
            miraj.turnTowards(miraj.position().scale(2).subtract(target.position()));
        } else {
            hop = 0;
            side = miraj.getRandom().nextBoolean() ? 1 : -1;
            begin(AnthaAction.CROUCH, SoundEvents.RAVAGER_AMBIENT, 2.0F, 1.4F);
        }
    }

    // The dash

    private void crouch(LivingEntity target) {
        miraj.turnTowards(target.position());
        boolean last = hop == HOPS - 1;
        if (ticks < (hop == 0 ? CROUCH_TICKS : last ? AIM_TICKS : PAUSE_TICKS)) {
            return;
        }
        Vec3 way = target.position().subtract(miraj.position()).multiply(1, 0, 1);
        // The first hops go past both sides of the straight line. The last one goes to where the target is now.
        Vec3 place = miraj.position().add(last ? way : way.scale(1.0 / (HOPS - hop)).add(way.normalize().yRot((float) Math.PI / 2 * side).scale(SIDE_STEP * (hop + 1))));
        side = -side;
        begin(AnthaAction.HOP, SoundEvents.RABBIT_JUMP, 3.0F, 0.6F);
        jump(miraj.getFight().keepInside(place), HOP_HEIGHT, HOP_TICKS);
    }

    private void hop() {
        boolean landed = fly();
        if (hop == HOPS - 1) {
            for (ServerPlayer player : miraj.getFight().fighters(world())) {
                if (miraj.getBoundingBox().inflate(0.4).intersects(player.getBoundingBox()) && struck.add(player) && miraj.strike(player, AnthaAction.HOP)) {
                    miraj.throwBack(player, DASH_THROW);
                    miraj.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.5F, 0.6F);
                }
            }
        }
        if (!landed && !(ticks > 1 && miraj.horizontalCollision)) {
            return;
        }
        miraj.setDeltaMovement(0, -0.3, 0);
        miraj.playSound(SoundEvents.RAVAGER_STEP, 1.5F, 1.1F);
        if (++hop < HOPS) {
            begin(AnthaAction.CROUCH, SoundEvents.RABBIT_JUMP, 1.0F, 0.5F);
        } else {
            rest(24);
        }
    }

    // The kick

    private void turn() {
        if (ticks >= TURN_TICKS) {
            begin(AnthaAction.KICK, SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
        }
    }

    private void kick() {
        if (ticks == KICK_HIT_TICK) {
            Vec3 back = Vec3.directionFromRotation(0, miraj.yBodyRot).scale(-1);
            for (ServerPlayer player : miraj.getFight().fighters(world())) {
                Vec3 offset = player.position().subtract(miraj.position()).multiply(1, 0, 1);
                if (miraj.getBoundingBox().inflate(KICK_REACH, 0.5, KICK_REACH).intersects(player.getBoundingBox())
                        && offset.normalize().dot(back) > 0.3 && miraj.strike(player, AnthaAction.KICK)) {
                    miraj.throwBack(player, KICK_THROW);
                    miraj.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.6F);
                }
            }
        }
        if (ticks >= KICK_TICKS) {
            rest(26);
        }
    }

    private void rest(int restTicks) {
        ticks = 0;
        miraj.setAction(AnthaAction.IDLE);
        miraj.rest(restTicks);
    }
}
