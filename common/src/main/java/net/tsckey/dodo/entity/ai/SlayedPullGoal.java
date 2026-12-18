package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import org.jetbrains.annotations.Nullable;

/** From phase 2: catches a player who keeps their distance with his chain, reels them in and crushes them for a while. */
public class SlayedPullGoal extends AnthaGoal {
    /** The chain leaves his hand, and reaches the player. Clients draw it flying in between. */
    public static final int THROW_TICK = 8;
    public static final int CATCH_TICK = 15;
    public static final double MIN_DISTANCE = 7.0;
    private static final double MAX_DISTANCE = 32.0;
    /** A pearl or a wall between them breaks the chain. */
    private static final double BREAK_DISTANCE = 12.0;
    private static final int MAX_REEL_TICKS = 45;
    private static final int HOLD_TICKS = 40;
    private static final int SQUEEZE_INTERVAL = 10;
    private static final int COOLDOWN_TICKS = 160;
    private static final double REEL_SPEED = 1.0;
    /** Where he holds them: in front of him, off the ground. */
    private static final double GRIP_FORWARD = 2.0;
    private static final double GRIP_HEIGHT = 1.0;
    private static final double RELEASE_KNOCKBACK = 0.8;

    private final SlayedEntity slayed;
    private long nextPull;
    @Nullable
    private LivingEntity prey;
    /** Ticks since he got hold of them, or -1 before that. */
    private int held;
    private boolean finished;

    public SlayedPullGoal(SlayedEntity slayed) {
        super(slayed);
        this.slayed = slayed;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = slayed.getTarget();
        return slayed.getFight().getPhase() >= 2 && !slayed.getFight().isEntering() && slayed.getAction() == AnthaAction.IDLE
                && target != null && target.isAlive() && slayed.level().getGameTime() >= nextPull
                && !slayed.closerThan(target, MIN_DISTANCE) && slayed.closerThan(target, MAX_DISTANCE) && slayed.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && prey != null && prey.isAlive() && slayed.getFight().isInArena(prey)
                && slayed.getFight().fighters(world()).contains(prey);
    }

    @Override
    public void start() {
        super.start();
        prey = slayed.getTarget();
        held = -1;
        finished = false;
        slayed.setAction(AnthaAction.PULL);
        slayed.playSound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
    }

    @Override
    public void tick() {
        super.tick();
        if (ticks < CATCH_TICK) {
            slayed.turnTowards(prey.position());
            if (ticks == THROW_TICK) {
                slayed.setPrey(prey);
                slayed.playSound(SoundEvents.FISHING_BOBBER_THROW, 2.0F, 0.5F);
            }
            return;
        }
        if (ticks == CATCH_TICK) {
            if (!slayed.hasLineOfSight(prey)) {
                // They got behind something in time.
                slayed.playSound(SoundEvents.CHAIN_HIT, 2.0F, 0.8F);
                finished = true;
                return;
            }
            prey.stopRiding();
            prey.playSound(SoundEvents.CHAIN_BREAK, 1.5F, 0.7F);
        }
        if (held < 0) {
            reel();
        } else {
            hold();
        }
    }

    private Vec3 grip() {
        return slayed.position().add(Vec3.directionFromRotation(0, slayed.yBodyRot).scale(GRIP_FORWARD)).add(0, GRIP_HEIGHT, 0);
    }

    private void reel() {
        slayed.turnTowards(prey.position());
        if (ticks > CATCH_TICK + MAX_REEL_TICKS) {
            finished = true;
            return;
        }
        Vec3 path = grip().subtract(prey.position());
        if (path.length() < 1.2) {
            held = 0;
            slayed.setAction(AnthaAction.HOLD);
            return;
        }
        // A little upwards, so the edge of a step doesn't stop them.
        move(path.normalize().scale(Math.min(REEL_SPEED, path.length())).add(0, 0.12, 0));
        if (ticks % 5 == 0) {
            slayed.playSound(SoundEvents.CHAIN_STEP, 2.0F, 0.6F);
        }
    }

    private void hold() {
        held++;
        if (!slayed.closerThan(prey, BREAK_DISTANCE)) {
            finished = true;
            return;
        }
        move(grip().subtract(prey.position()).scale(0.5));
        if (held % SQUEEZE_INTERVAL == 0) {
            slayed.hit(prey, ModDamageTypes.SLAYED_CHAIN, SlayedEntity.SQUEEZE_DAMAGE);
            slayed.playSound(SoundEvents.CHAIN_HIT, 2.0F, 0.5F);
            world().sendParticles(ParticleTypes.DAMAGE_INDICATOR, prey.getX(), prey.getY(0.6), prey.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
        }
        if (held >= HOLD_TICKS) {
            slayed.knockBack(prey, RELEASE_KNOCKBACK);
            finished = true;
        }
    }

    /** Players move themselves, so this only tells their game how fast to go. */
    private void move(Vec3 velocity) {
        prey.setDeltaMovement(velocity);
        prey.hurtMarked = true;
        prey.resetFallDistance();
    }

    @Override
    public void stop() {
        super.stop();
        nextPull = slayed.level().getGameTime() + COOLDOWN_TICKS;
        slayed.setPrey(null);
        prey = null;
    }
}
