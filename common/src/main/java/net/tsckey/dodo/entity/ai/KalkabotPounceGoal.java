package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import org.jetbrains.annotations.Nullable;

/** Phase 1: leaps at a player, pins them down and gnaws at them for three seconds. */
public class KalkabotPounceGoal extends AnthaGoal {
    public static final int CROUCH_TICKS = 15;
    public static final int HOLD_TICKS = 60;
    public static final int BITE_INTERVAL = 10;
    public static final int POISON_TICKS = 100;
    private static final double MIN_DISTANCE = 5.0;
    private static final double MAX_DISTANCE = 20.0;
    private static final double BREAK_DISTANCE = 12.0;
    private static final int COOLDOWN_TICKS = 140;
    private static final double SPEED = 1.1;
    private static final int MIN_AIR_TICKS = 8;
    private static final double JUMP_HEIGHT = 2.0;
    /** Where he pins them: on the ground under his jaw. */
    private static final double GRIP_FORWARD = 2.0;
    private static final double RELEASE_KNOCKBACK = 0.8;

    private final KalkabotEntity kalkabot;
    private long nextPounce;
    @Nullable
    private LivingEntity prey;
    private Vec3 from = Vec3.ZERO;
    private Vec3 to = Vec3.ZERO;
    private int airTicks;
    /** Ticks since he got hold of them, or -1 before that. */
    private int held;
    private boolean finished;

    public KalkabotPounceGoal(KalkabotEntity kalkabot) {
        super(kalkabot);
        this.kalkabot = kalkabot;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = kalkabot.getTarget();
        return kalkabot.getFight().getPhase() == 1 && !kalkabot.getFight().isEntering() && kalkabot.getAction() == AnthaAction.IDLE
                && target != null && target.isAlive() && kalkabot.onGround() && kalkabot.level().getGameTime() >= nextPounce
                && !kalkabot.closerThan(target, MIN_DISTANCE) && kalkabot.closerThan(target, MAX_DISTANCE) && kalkabot.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && prey != null && prey.isAlive() && kalkabot.getFight().fighters(world()).contains(prey);
    }

    @Override
    public void start() {
        super.start();
        prey = kalkabot.getTarget();
        held = -1;
        finished = false;
        kalkabot.setPrey(prey);
        kalkabot.setAction(AnthaAction.WIND_UP);
        kalkabot.playSound(SoundEvents.SPIDER_AMBIENT, 3.0F, 0.4F);
    }

    @Override
    public void tick() {
        super.tick();
        if (held >= 0) {
            hold();
        } else if (ticks < CROUCH_TICKS) {
            kalkabot.turnTowards(prey.position());
        } else {
            leap(ticks - CROUCH_TICKS);
        }
    }

    /** Towards where they were when he jumped, so that they can step aside. */
    private void leap(int time) {
        if (time == 0) {
            from = kalkabot.position();
            to = prey.position();
            airTicks = Math.max(MIN_AIR_TICKS, (int) Math.ceil(from.distanceTo(to) / SPEED));
            kalkabot.setAction(AnthaAction.LEAP);
            kalkabot.playSound(SoundEvents.RAVAGER_ATTACK, 2.0F, 0.8F);
        }
        if (kalkabot.getBoundingBox().inflate(0.3).intersects(prey.getBoundingBox())) {
            seize();
            return;
        }
        if (time > airTicks) {
            kalkabot.setDeltaMovement(Vec3.ZERO);
            kalkabot.playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
            finished = true;
            return;
        }
        double progress = Math.min(1.0, (time + 1) / (double) airTicks);
        Vec3 next = from.lerp(to, progress).add(0, Math.sin(progress * Math.PI) * JUMP_HEIGHT, 0);
        kalkabot.setDeltaMovement(next.subtract(kalkabot.position()));
    }

    private void seize() {
        kalkabot.setDeltaMovement(Vec3.ZERO);
        if (prey.isDamageSourceBlocked(ModDamageTypes.of(world(), ModDamageTypes.KALKABOT_POUNCE, kalkabot))) {
            // It still counts as a blocked hit, which disables the shield.
            kalkabot.hit(prey, ModDamageTypes.KALKABOT_POUNCE, KalkabotEntity.POUNCE_DAMAGE);
            kalkabot.knockBack(prey, RELEASE_KNOCKBACK);
            finished = true;
            return;
        }
        held = 0;
        prey.stopRiding();
        kalkabot.setAction(AnthaAction.HOLD);
        kalkabot.playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
    }

    private void hold() {
        held++;
        if (!kalkabot.closerThan(prey, BREAK_DISTANCE)) {
            finished = true;
            return;
        }
        Vec3 grip = kalkabot.position().add(Vec3.directionFromRotation(0, kalkabot.yBodyRot).scale(GRIP_FORWARD));
        drag(prey, grip.subtract(prey.position()).scale(0.5));
        if (held % BITE_INTERVAL == 0) {
            kalkabot.hit(prey, ModDamageTypes.KALKABOT_POUNCE, KalkabotEntity.POUNCE_DAMAGE);
            ModDamageTypes.poison(prey, POISON_TICKS, kalkabot);
            kalkabot.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0F, 0.8F);
            world().sendParticles(ParticleTypes.ITEM_SLIME, prey.getX(), prey.getY(0.6), prey.getZ(), 12, 0.2, 0.2, 0.2, 0.1);
        }
        if (held >= HOLD_TICKS) {
            kalkabot.knockBack(prey, RELEASE_KNOCKBACK);
            finished = true;
        }
    }

    @Override
    public void stop() {
        super.stop();
        nextPounce = kalkabot.level().getGameTime() + COOLDOWN_TICKS;
        kalkabot.setPrey(null);
        prey = null;
    }
}
