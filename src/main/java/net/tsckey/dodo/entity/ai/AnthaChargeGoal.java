package net.tsckey.dodo.entity.ai;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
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
    private Vec3d direction = Vec3d.ZERO;
    private boolean finished;

    public AnthaChargeGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = antha.getTarget();
        long time = antha.getWorld().getTime();
        return antha.getFight().getPhase() == 3 && !antha.getFight().isHovering() && antha.isOnGround()
                && target != null && target.isAlive() && time >= nextCharge
                && (time >= nextCharge + MAX_WAIT_FOR_DISTANCE || !antha.isInRange(target, MIN_DISTANCE)) && antha.isInRange(target, MAX_DISTANCE);
    }

    @Override
    public boolean shouldContinue() {
        return !finished && ticks < WIND_UP_TICKS + MAX_DASH_TICKS;
    }

    @Override
    public void start() {
        super.start();
        finished = false;
        antha.setAction(AnthaAction.WIND_UP);
        antha.playSound(SoundEvents.ENTITY_GOAT_SCREAMING_PREPARE_RAM, 2.0F, 0.6F);
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = antha.getTarget();
        if (ticks < WIND_UP_TICKS) {
            if (target != null) {
                antha.turnTowards(target.getPos());
            }
            return;
        }
        if (ticks == WIND_UP_TICKS) {
            if (target == null) {
                finished = true;
                return;
            }
            direction = target.getPos().subtract(antha.getPos()).multiply(1, 0, 1).normalize();
            antha.setAction(AnthaAction.CHARGE);
            antha.playSound(SoundEvents.ITEM_TRIDENT_RIPTIDE_3.value(), 2.0F, 0.8F);
        } else if (antha.horizontalCollision) {
            finished = true;
            return;
        }

        antha.setVelocity(direction.x * SPEED, antha.getVelocity().y, direction.z * SPEED);
        antha.turnTowards(antha.getPos().add(direction));
        for (ServerPlayerEntity player : antha.getFight().fighters(world())) {
            if (antha.getBoundingBox().expand(0.5).intersects(player.getBoundingBox())) {
                if (antha.hit(player, ModDamageTypes.ANTHA_ATTACK, AnthaEntity.CHARGE_DAMAGE)) {
                    antha.knockBack(player, KNOCKBACK);
                }
                antha.playSound(SoundEvents.ENTITY_GOAT_SCREAMING_RAM_IMPACT, 2.0F, 0.7F);
                finished = true;
            }
        }
    }

    @Override
    public void stop() {
        super.stop();
        nextCharge = antha.getWorld().getTime() + COOLDOWN_TICKS;
        antha.setVelocity(antha.getVelocity().multiply(0.2, 1, 0.2));
    }
}
