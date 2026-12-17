package net.tsckey.dodo.entity.ai;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Phase 3: lowers his horns, then dashes in a straight line at his target. */
public class AnthaChargeGoal extends AnthaGoal {
    private static final int WIND_UP_TICKS = 20;
    private static final int MAX_DASH_TICKS = 18;
    private static final int COOLDOWN_TICKS = 140;
    /** He prefers a run-up, but after this long he charges from right next to his target. */
    private static final int MAX_WAIT_FOR_DISTANCE = 60;
    private static final double SPEED = 1.1;
    private static final double MIN_DISTANCE = 4.0;
    private static final double MAX_DISTANCE = 22.0;
    private static final double KNOCKBACK = 1.2;

    private long nextCharge;
    private Vec3 direction = Vec3.ZERO;
    private boolean finished;

    public AnthaChargeGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canUse() {
        LivingEntity target = antha.getTarget();
        long time = antha.level().getGameTime();
        return antha.getFight().getPhase() == 3 && !antha.getFight().isHovering() && antha.onGround()
                && target != null && target.isAlive() && time >= nextCharge
                && (time >= nextCharge + MAX_WAIT_FOR_DISTANCE || !antha.closerThan(target, MIN_DISTANCE)) && antha.closerThan(target, MAX_DISTANCE);
    }

    @Override
    public boolean canContinueToUse() {
        return !finished && ticks < WIND_UP_TICKS + MAX_DASH_TICKS;
    }

    @Override
    public void start() {
        super.start();
        finished = false;
        antha.setAction(AnthaAction.WIND_UP);
        antha.playSound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 2.0F, 0.6F);
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = antha.getTarget();
        if (ticks < WIND_UP_TICKS) {
            if (target != null) {
                antha.turnTowards(target.position());
            }
            return;
        }
        if (ticks == WIND_UP_TICKS) {
            if (target == null) {
                finished = true;
                return;
            }
            direction = target.position().subtract(antha.position()).multiply(1, 0, 1).normalize();
            antha.setAction(AnthaAction.CHARGE);
            antha.playSound(SoundEvents.TRIDENT_RIPTIDE_3/*? if >=1.21 {*/.value()/*?}*/, 2.0F, 0.8F);
        } else if (antha.horizontalCollision) {
            finished = true;
            return;
        }

        antha.setDeltaMovement(direction.x * SPEED, antha.getDeltaMovement().y, direction.z * SPEED);
        antha.turnTowards(antha.position().add(direction));
        for (ServerPlayer player : antha.getFight().fighters(world())) {
            if (antha.getBoundingBox().inflate(0.5).intersects(player.getBoundingBox())) {
                if (antha.hit(player, ModDamageTypes.ANTHA_ATTACK, AnthaEntity.CHARGE_DAMAGE)) {
                    antha.knockBack(player, KNOCKBACK);
                }
                antha.playSound(SoundEvents.GOAT_SCREAMING_RAM_IMPACT, 2.0F, 0.7F);
                finished = true;
            }
        }
    }

    @Override
    public void stop() {
        super.stop();
        nextCharge = antha.level().getGameTime() + COOLDOWN_TICKS;
        antha.setDeltaMovement(antha.getDeltaMovement().multiply(0.2, 1, 0.2));
    }
}
