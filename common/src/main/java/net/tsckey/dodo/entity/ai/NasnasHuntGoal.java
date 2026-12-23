package net.tsckey.dodo.entity.ai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What he does between his other attacks: he hops up to his target and slashes. The side of his missing half is safe, but his
 * shadow answers. Once they are one, there are also two wide slashes, which miss whoever is right in front of him.
 */
public class NasnasHuntGoal extends NasnasGoal {
    private static final int CROUCH_TICKS = 4;
    private static final int HOP_TICKS = 8;
    private static final double HOP_HEIGHT = 1.2;
    private static final double HOP_LENGTH = 4.5;
    private static final double SLASH_DISTANCE = 3.0;
    private static final double FAR_DISTANCE = 7.0;
    /** After this many he waits for a moment, which gives his other attacks a chance. */
    private static final int MAX_HOPS = 2;
    /** How far he stays away from someone above him, who could hit him otherwise. */
    private static final double BACK_DISTANCE = 6.0;

    /** Until this he still turns towards his target. After it they can step aside. */
    public static final int SLASH_AIM_TICK = 5;
    public static final int SLASH_HIT_TICK = 14;
    public static final int SLASH_TICKS = 24;

    public static final int SWEEP_AIM_TICK = 8;
    /** First his own arm, then the shadow's. */
    public static final int FIRST_SWEEP_TICK = 20;
    public static final int SECOND_SWEEP_TICK = 33;
    public static final int SWEEP_TICKS = 46;
    private static final double SWEEP_DISTANCE = 5.0;
    /** Between these two it hurts. */
    public static final double SWEEP_NEAR = 2.6;
    public static final double SWEEP_FAR = 6.5;
    /** How often he slashes at someone who stays that close before he sweeps again. */
    private static final int CLOSE_SLASHES = 2;

    /** Other goals are only looked at every second tick. This lets them go first. */
    private static final int LATE_TICKS = 3;

    private int readyTicks;
    private int hops;
    private boolean back;
    private int closeSlashes;

    public NasnasHuntGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = nasnas.getTarget();
        return !nasnas.getFight().isEntering() && target != null && target.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && (isBusy() || canUse());
    }

    private boolean isBusy() {
        return nasnas.getAction() != AnthaAction.IDLE;
    }

    /** Only while he waits. */
    @Override
    public boolean isInterruptable() {
        return !isBusy();
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = nasnas.getTarget();
        if (target == null) {
            finished = true;
            return;
        }
        switch (nasnas.getAction()) {
            case CROUCH -> crouch(target);
            case HOP -> hop();
            case SLASH -> slash(target);
            case SWEEP -> sweep(target);
            default -> await(target);
        }
    }

    private void await(LivingEntity target) {
        nasnas.turnTowards(target.position());
        if (!nasnas.isReady()) {
            readyTicks = 0;
        } else if (++readyTicks >= LATE_TICKS) {
            readyTicks = 0;
            next(target);
        }
    }

    /** Closer, or the slash if he is there. */
    private void next(LivingEntity target) {
        double distance = nasnas.position().subtract(target.position()).horizontalDistance();
        back = nasnas.isOutOfReach(target) && distance < BACK_DISTANCE;
        if (nasnas.isOutOfReach(target) && !back && nasnas.hasLineOfSight(target)) {
            // His arm gets them down.
            rest(0);
        } else if (back || distance > getStrikeDistance()) {
            begin(AnthaAction.CROUCH, SoundEvents.HUSK_STEP, 1.0F, 0.5F);
        } else if (nasnas.isFused() && (distance >= SWEEP_NEAR || closeSlashes >= CLOSE_SLASHES)) {
            closeSlashes = 0;
            begin(AnthaAction.SWEEP, SoundEvents.WARDEN_SONIC_CHARGE, 1.5F, 1.4F);
        } else {
            closeSlashes++;
            begin(AnthaAction.SLASH, SoundEvents.HUSK_AMBIENT, 2.0F, 0.5F);
        }
    }

    private double getStrikeDistance() {
        return nasnas.isFused() ? SWEEP_DISTANCE : SLASH_DISTANCE;
    }

    // Hopping

    private void crouch(LivingEntity target) {
        nasnas.turnTowards(target.position());
        if (ticks < CROUCH_TICKS) {
            return;
        }
        Vec3 place = back ? findWayBack(target) : findWay(target);
        if (place == null) {
            rest(10);
            return;
        }
        begin(AnthaAction.HOP, SoundEvents.HUSK_STEP, 2.0F, 0.5F);
        jump(place, HOP_HEIGHT, HOP_TICKS);
        nasnas.turnTowards(target.position());
    }

    /** Straight at them, or around what is in between. */
    private Vec3 findWay(LivingEntity target) {
        Vec3 from = nasnas.position();
        Vec3 way = target.position().subtract(from).multiply(1, 0, 1);
        double keep = nasnas.isFused() ? SWEEP_DISTANCE - 1 : SLASH_DISTANCE - 0.8;
        Vec3 straight = from.add(way.normalize().scale(Math.min(HOP_LENGTH, Math.max(0.5, way.length() - keep))));
        if (isFree(from, straight)) {
            return nasnas.getFight().keepInside(straight);
        }
        Path path = nasnas.getNavigation().createPath(target, 1);
        if (path != null) {
            for (int i = Math.min(path.getNodeCount() - 1, 5); i > 0; i--) {
                Vec3 node = Vec3.atBottomCenterOf(path.getNodePos(i));
                if (isFree(from, node)) {
                    return nasnas.getFight().keepInside(node);
                }
            }
        }
        // Sideways, until something opens up.
        for (int turn = 1; turn <= 8; turn++) {
            double angle = Math.toRadians(turn / 2.0 * 40) * (turn % 2 == 0 ? 1 : -1);
            Vec3 aside = from.add(way.normalize().yRot((float) angle).scale(HOP_LENGTH - 1.5));
            if (isFree(from, aside)) {
                return nasnas.getFight().keepInside(aside);
            }
        }
        return nasnas.getFight().findSpot(straight);
    }

    /** Away from them, or null if he has his back to something. */
    @Nullable
    private Vec3 findWayBack(LivingEntity target) {
        Vec3 from = nasnas.position();
        Vec3 away = from.subtract(target.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, nasnas.yBodyRot) : away.normalize();
        for (int turn = 0; turn <= 8; turn++) {
            double angle = Math.toRadians((turn + 1) / 2 * 30) * (turn % 2 == 0 ? 1 : -1);
            Vec3 place = from.add(away.yRot((float) angle).scale(HOP_LENGTH));
            if (nasnas.getFight().isInside(place) && isFree(from, place)) {
                return place;
            }
        }
        return null;
    }

    /** Whether he fits everywhere on the way. He jumps over what is only a block high. */
    private boolean isFree(Vec3 from, Vec3 to) {
        double floor = nasnas.getFight().getMiddle().y;
        for (int i = 1; i <= 8; i++) {
            Vec3 spot = from.lerp(to, i / 8.0);
            if (!nasnas.getFight().fits(new Vec3(spot.x, floor + (i < 8 ? 1.0 : 0.0), spot.z))) {
                return false;
            }
        }
        return true;
    }

    private void hop() {
        if (!fly() && !(ticks > 1 && nasnas.horizontalCollision)) {
            return;
        }
        nasnas.setDeltaMovement(0, -0.4, 0);
        nasnas.playSound(SoundEvents.RAVAGER_STEP, 1.0F, 0.9F);
        LivingEntity target = nasnas.getTarget();
        double distance = nasnas.position().subtract(target.position()).horizontalDistance();
        if (distance > FAR_DISTANCE || ++hops >= MAX_HOPS && distance > getStrikeDistance()) {
            hops = 0;
            rest(0);
            return;
        }
        next(target);
        if (nasnas.getAction() == AnthaAction.CROUCH && nasnas.getFight().getPhase() == 1) {
            ticks = -2;
        }
    }

    // Slashing

    private void slash(LivingEntity target) {
        nasnas.setDeltaMovement(0, -0.1, 0);
        if (ticks <= SLASH_AIM_TICK) {
            nasnas.turnTowards(target.position());
        }
        if (ticks == SLASH_HIT_TICK) {
            nasnas.slash();
            if (!nasnas.isFused()) {
                nasnas.getFight().answer(world(), target.position());
            }
        }
        if (ticks >= SLASH_TICKS) {
            rest(nasnas.getFight().getPhase() == 1 ? 26 : 18);
        }
    }

    private void sweep(LivingEntity target) {
        nasnas.setDeltaMovement(0, -0.1, 0);
        if (ticks <= SWEEP_AIM_TICK) {
            nasnas.turnTowards(target.position());
        }
        if (ticks == FIRST_SWEEP_TICK || ticks == SECOND_SWEEP_TICK) {
            nasnas.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, ticks == FIRST_SWEEP_TICK ? 0.5F : 0.35F);
            nasnas.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.0F, 0.7F);
            Vec3 front = Vec3.directionFromRotation(0, nasnas.yBodyRot);
            for (ServerPlayer player : nasnas.getFight().fighters(world())) {
                Vec3 offset = player.position().subtract(nasnas.position());
                double distance = offset.horizontalDistance();
                if (distance > SWEEP_NEAR && distance <= SWEEP_FAR && offset.y < 2.5 && offset.y > -2
                        && offset.multiply(1, 0, 1).normalize().dot(front) > -0.35 && nasnas.strike(player, AnthaAction.SWEEP)) {
                    nasnas.throwBack(player, nasnas.position(), 0.7);
                }
            }
        }
        if (ticks >= SWEEP_TICKS) {
            rest(24);
        }
    }

    private void rest(int restTicks) {
        ticks = 0;
        nasnas.setAction(AnthaAction.IDLE);
        nasnas.rest(restTicks);
    }
}
