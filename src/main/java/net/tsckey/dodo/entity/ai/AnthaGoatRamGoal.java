package net.tsckey.dodo.entity.ai;

import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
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
    private Vec3d direction = Vec3d.ZERO;

    public AnthaGoatRamGoal(AnthaGoatEntity goat) {
        this.goat = goat;
        setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        LivingEntity target = goat.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean shouldRunEveryTick() {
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
            goat.getLookControl().lookAt(target, 30.0F, 30.0F);
            if (--cooldown <= 0 && goat.isInRange(target, RAM_RANGE) && goat.isOnGround()) {
                ramming = true;
                ticks = 0;
                goat.getNavigation().stop();
                goat.getWorld().sendEntityStatus(goat, EntityStatuses.PREPARE_RAM);
                goat.playSound(SoundEvents.ENTITY_GOAT_PREPARE_RAM, 1.0F, goat.getSoundPitch());
            } else if (goat.age % 10 == 0 && !goat.isInRange(target, RAM_RANGE * 0.6)) {
                goat.getNavigation().startMovingTo(target, 1.5);
            }
            return;
        }

        ticks++;
        if (ticks < PREPARE_TICKS) {
            goat.getLookControl().lookAt(target, 30.0F, 30.0F);
            return;
        }
        if (ticks == PREPARE_TICKS) {
            direction = target.getPos().subtract(goat.getPos()).multiply(1, 0, 1).normalize();
        }
        goat.setVelocity(direction.x * SPEED, goat.getVelocity().y, direction.z * SPEED);
        if (goat.getBoundingBox().expand(0.3).intersects(target.getBoundingBox())) {
            if (goat.tryAttack(target)) {
                target.takeKnockback(0.8, -direction.x, -direction.z);
                target.velocityModified = true;
            }
            goat.playSound(SoundEvents.ENTITY_GOAT_RAM_IMPACT, 1.0F, 1.0F);
            finishRam();
        } else if (ticks > PREPARE_TICKS + MAX_RAM_TICKS || ticks > PREPARE_TICKS && goat.horizontalCollision) {
            finishRam();
        }
    }

    private void finishRam() {
        ramming = false;
        cooldown = COOLDOWN_TICKS;
        goat.getWorld().sendEntityStatus(goat, EntityStatuses.FINISH_RAM);
    }

    @Override
    public void stop() {
        if (ramming) {
            finishRam();
        }
        goat.getNavigation().stop();
    }
}
