package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaGoatEntity;

import java.util.EnumSet;

/** The vanilla goat ram, aimed at the goat's target. */
public class AnthaGoatRamGoal extends Goal {
    private static final int PREPARE_TICKS = 20;
    private static final int MAX_RAM_TICKS = 20;
    private static final int COOLDOWN_TICKS = 50;
    private static final double RAM_RANGE = 6.0;
    private static final double SPEED = 0.6;

    private final AnthaGoatEntity goat;
    private int ticks;
    private int cooldown;
    private boolean ramming;
    private Vec3 direction = Vec3.ZERO;

    public AnthaGoatRamGoal(AnthaGoatEntity goat) {
        this.goat = goat;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = goat.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        cooldown = 20;
        ramming = false;
    }

    @Override
    public void tick() {
        LivingEntity target = goat.getTarget();
        if (target == null) {
            return;
        }
        if (!ramming) {
            goat.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--cooldown <= 0 && goat.closerThan(target, RAM_RANGE) && goat.onGround()) {
                ramming = true;
                ticks = 0;
                goat.getNavigation().stop();
                goat.level().broadcastEntityEvent(goat, EntityEvent.START_RAM);
                goat.playSound(SoundEvents.GOAT_PREPARE_RAM, 1.0F, goat.getVoicePitch());
            } else if (goat.tickCount % 10 == 0 && !goat.closerThan(target, RAM_RANGE * 0.6)) {
                goat.getNavigation().moveTo(target, 1.5);
            }
            return;
        }

        ticks++;
        if (ticks < PREPARE_TICKS) {
            goat.getLookControl().setLookAt(target, 30.0F, 30.0F);
            return;
        }
        if (ticks == PREPARE_TICKS) {
            direction = target.position().subtract(goat.position()).multiply(1, 0, 1).normalize();
        }
        goat.setDeltaMovement(direction.x * SPEED, goat.getDeltaMovement().y, direction.z * SPEED);
        if (goat.getBoundingBox().inflate(0.3).intersects(target.getBoundingBox())) {
            if (goat.doHurtTarget(/*? if >=26.1 {*//*(net.minecraft.server.level.ServerLevel) goat.level(), *//*?}*/target)) {
                target.knockback(0.8, -direction.x, -direction.z);
                target.hurtMarked = true;
            }
            goat.playSound(SoundEvents.GOAT_RAM_IMPACT, 1.0F, 1.0F);
            finishRam();
        } else if (ticks > PREPARE_TICKS + MAX_RAM_TICKS || ticks > PREPARE_TICKS && goat.horizontalCollision) {
            finishRam();
        }
    }

    private void finishRam() {
        ramming = false;
        cooldown = COOLDOWN_TICKS;
        goat.level().broadcastEntityEvent(goat, EntityEvent.END_RAM);
    }

    @Override
    public void stop() {
        if (ramming) {
            finishRam();
        }
        goat.getNavigation().stop();
    }
}
