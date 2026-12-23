package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import org.jetbrains.annotations.Nullable;

/** His arm grows until it reaches someone, and drags them to him. Only a wall between them helps. */
public class NasnasArmGoal extends NasnasGoal {
    /** His arm shoots out, and gets there. Clients draw it growing in between. */
    public static final int THROW_TICK = 18;
    public static final int CATCH_TICK = 25;
    private static final double MIN_DISTANCE = 4.0;
    private static final double MAX_DISTANCE = 30.0;
    private static final int FIRST_TICKS = 60;
    private static final int COOLDOWN_TICKS = 180;
    /** For someone who stands where nothing else reaches them. */
    private static final int SHORT_COOLDOWN_TICKS = 70;
    private static final int MAX_DRAG_TICKS = 40;
    private static final double SPEED = 0.95;
    /** Where he drops them. */
    private static final double GRIP = 2.0;

    private long nextReach;
    @Nullable
    private LivingEntity prey;

    public NasnasArmGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = nasnas.getTarget();
        if (nextReach == 0) {
            // Not the first thing he does.
            nextReach = nasnas.level().getGameTime() + NasnasEnterGoal.ENTER_TICKS + FIRST_TICKS;
        }
        if (!nasnas.isReady() || !nasnas.closerThan(target, MAX_DISTANCE)) {
            return false;
        }
        // From right below, he would only pull them against the top of the pillar.
        return isLate(nasnas.isOutOfReach(target) ? nextReach - COOLDOWN_TICKS + SHORT_COOLDOWN_TICKS : nextReach)
                && target.position().subtract(nasnas.position()).horizontalDistance() > MIN_DISTANCE && nasnas.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && prey != null && prey.isAlive() && nasnas.getFight().fighters(world()).contains(prey);
    }

    @Override
    public void start() {
        super.start();
        nextReach = nasnas.level().getGameTime() + COOLDOWN_TICKS;
        prey = nasnas.getTarget();
        nasnas.setPrey(prey);
        begin(AnthaAction.REACH, SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.9F);
    }

    @Override
    public void tick() {
        super.tick();
        nasnas.turnTowards(prey.position());
        if (nasnas.getAction() == AnthaAction.DRAG) {
            pull();
            return;
        }
        if (ticks == THROW_TICK) {
            nasnas.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.4F);
            nasnas.playSound(SoundEvents.PHANTOM_SWOOP, 3.0F, 0.6F);
        }
        if (ticks < CATCH_TICK) {
            return;
        }
        if (!nasnas.hasLineOfSight(prey)) {
            // They got behind something in time.
            nasnas.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.6F);
            finished = true;
            return;
        }
        if (nasnas.strike(prey, AnthaAction.REACH)) {
            prey.stopRiding();
            begin(AnthaAction.DRAG, SoundEvents.PHANTOM_BITE, 2.0F, 0.6F);
        } else {
            finished = true;
        }
    }

    private void pull() {
        Vec3 path = nasnas.position().add(Vec3.directionFromRotation(0, nasnas.yBodyRot).scale(GRIP)).subtract(prey.position());
        if (path.length() < 1.0 || ticks > MAX_DRAG_TICKS) {
            drag(prey, Vec3.ZERO);
            finished = true;
            return;
        }
        // A little upwards, so that rubble doesn't stop them.
        drag(prey, path.normalize().scale(Math.min(SPEED, path.length())).add(0, 0.12, 0));
        if (ticks % 4 == 0) {
            world().sendParticles(ParticleTypes.LARGE_SMOKE, prey.getX(), prey.getY(0.2), prey.getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        }
    }

    @Override
    public void stop() {
        super.stop();
        prey = null;
        // Just enough time to get away from his claws.
        nasnas.rest(12);
    }
}
