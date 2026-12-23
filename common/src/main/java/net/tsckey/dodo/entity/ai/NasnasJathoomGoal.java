package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import org.jetbrains.annotations.Nullable;

/** From phase 2: he sinks into the floor, follows someone as a dark spot, and pins whoever is still on it when he comes up. */
public class NasnasJathoomGoal extends NasnasGoal {
    public static final int SINK_TICKS = 16;
    private static final int MIN_FOLLOW_TICKS = 35;
    private static final int MAX_FOLLOW_TICKS = 90;
    /** The spot stays where it is, and boils. */
    private static final int STOP_TICKS = 16;
    public static final int RISE_TICKS = 14;
    private static final int PIN_TICKS = 40;
    private static final int COOLDOWN_TICKS = 300;
    /** Sprinting is 0.28. */
    private static final double SPEED = 0.24;
    public static final double RADIUS = 1.7;
    private static final double BREAK_DISTANCE = 5.0;
    private static final double GRIP_PULL = 0.3;

    private long nextSink;
    /** When he stopped following, or -1 before that. */
    private int stopped;
    @Nullable
    private LivingEntity prey;

    public NasnasJathoomGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        // Two riddles at once would be one too many.
        return nasnas.getFight().getPhase() >= 2 && nasnas.isReady() && isLate(nextSink) && !nasnas.getFight().isDisguised()
                && !nasnas.isOutOfReach(nasnas.getTarget());
    }

    @Override
    public void start() {
        super.start();
        nextSink = nasnas.level().getGameTime() + COOLDOWN_TICKS;
        stopped = -1;
        prey = null;
        begin(AnthaAction.SINK, SoundEvents.WARDEN_DIG, 2.0F, 1.2F);
    }

    @Override
    public void tick() {
        super.tick();
        nasnas.setDeltaMovement(Vec3.ZERO);
        switch (nasnas.getAction()) {
            case SINK -> {
                if (ticks >= SINK_TICKS) {
                    begin(AnthaAction.SUNK, SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.7F);
                    // Pillars don't stop him down there.
                    nasnas.setFlying(true);
                }
            }
            case SUNK -> follow();
            case PIN -> pin();
            default -> finished = ticks >= RISE_TICKS;
        }
    }

    private void follow() {
        if (stopped >= 0) {
            world().sendParticles(ParticleTypes.LARGE_SMOKE, nasnas.getX(), nasnas.getY() + 0.1, nasnas.getZ(), 4, 0.7, 0.05, 0.7, 0.02);
            if (ticks - stopped >= STOP_TICKS) {
                comeUp();
            }
            return;
        }
        LivingEntity target = nasnas.getTarget();
        Vec3 way = target == null ? Vec3.ZERO : nasnas.getFight().keepInside(target.position()).subtract(nasnas.position()).multiply(1, 0, 1);
        double distance = way.length();
        if (target == null || ticks >= MAX_FOLLOW_TICKS || ticks >= MIN_FOLLOW_TICKS && distance < 0.4) {
            stopped = ticks;
            nasnas.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 1.5F);
            return;
        }
        if (distance > 0.01) {
            nasnas.setDeltaMovement(way.scale(Math.min(SPEED, distance) / distance));
            nasnas.turnTowards(nasnas.position().add(way));
        }
        if (ticks % 14 == 0) {
            nasnas.playSound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.7F);
        }
    }

    private void comeUp() {
        prey = null;
        for (ServerPlayer player : nasnas.getFight().fighters(world())) {
            Vec3 offset = player.position().subtract(nasnas.position());
            if (offset.horizontalDistance() <= RADIUS && offset.y < 1.6 && nasnas.strike(player, AnthaAction.PIN) && player.isAlive()
                    && (prey == null || nasnas.distanceToSqr(player) < nasnas.distanceToSqr(prey))) {
                prey = player;
            }
        }
        nasnas.appearAt(nasnas.position());
        nasnas.getFight().smoke(world(), nasnas.position(), 12);
        if (prey == null) {
            begin(AnthaAction.APPEAR, SoundEvents.WARDEN_EMERGE, 2.0F, 1.4F);
            return;
        }
        prey.stopRiding();
        nasnas.setPrey(prey);
        begin(AnthaAction.PIN, SoundEvents.PHANTOM_BITE, 2.0F, 0.5F);
        nasnas.playSound(SoundEvents.WITCH_CELEBRATE, 2.0F, 0.5F);
    }

    /** He lies on their chest. */
    private void pin() {
        if (prey == null || !prey.isAlive() || !nasnas.getFight().fighters(world()).contains(prey) || !nasnas.closerThan(prey, BREAK_DISTANCE)) {
            finished = true;
            return;
        }
        Vec3 grip = nasnas.position().add(Vec3.directionFromRotation(0, nasnas.yBodyRot).scale(0.9));
        // Gently: what players do arrives late, and a strong pull would swing them back and forth.
        drag(prey, grip.subtract(prey.position()).multiply(GRIP_PULL, 1, GRIP_PULL));
        if (ticks % 14 == 0) {
            nasnas.playSound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 1.0F);
        }
        if (ticks >= PIN_TICKS) {
            nasnas.throwBack(prey, nasnas.position(), 0.6);
            finished = true;
        }
    }

    @Override
    public void stop() {
        super.stop();
        prey = null;
    }
}
