package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import org.jetbrains.annotations.Nullable;

/** What Kalkabot spits. It poisons everyone near where it lands, and badly hurts whoever it hits. */
public class ToxinEntity extends ThrowableProjectile {
    public static final double SPLASH_RADIUS = 3.0;
    public static final int POISON_TICKS = 120;
    private static final double SPEED = 1.5;
    private static final float GRAVITY = 0.03F;
    /** What the game leaves of a thrown thing's speed every tick. */
    private static final double DRAG = 0.99;

    /** Someone who caught it with their shield, and so isn't poisoned. */
    @Nullable
    private Entity blocker;

    public ToxinEntity(EntityType<? extends ToxinEntity> type, Level world) {
        super(type, world);
    }

    public static ToxinEntity spit(KalkabotEntity kalkabot, Vec3 from, Vec3 target) {
        ToxinEntity toxin = new ToxinEntity(ModEntities.TOXIN, kalkabot.level());
        toxin.setOwner(kalkabot);
        toxin.setPos(from);
        Vec3 path = target.subtract(from);
        double ticks = Math.max(1, path.length() / SPEED);
        double slowed = (1 - Math.pow(DRAG, ticks)) / (1 - DRAG);
        toxin.setDeltaMovement(path.add(0, GRAVITY * ticks * ticks / 2, 0).scale(1 / slowed));
        kalkabot.level().addFreshEntity(toxin);
        return toxin;
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return GRAVITY;
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
    }

    @Override
    protected float getGravity() {
        return GRAVITY;
    }
    *///?}

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            for (int i = 0; i < 4; i++) {
                Vec3 spot = new Vec3(xo, yo, zo).lerp(position(), i / 4.0);
                level().addParticle(i == 0 ? ParticleTypes.ITEM_SLIME : KalkabotEntity.TOXIN, spot.x + (random.nextDouble() - 0.5) * 0.4,
                        spot.y + random.nextDouble() * 0.4, spot.z + (random.nextDouble() - 0.5) * 0.4, 0, 0, 0);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return canHurt(entity) && super.canHitEntity(entity);
    }

    private static boolean canHurt(Entity entity) {
        return !(entity instanceof AnthaEntity) && !(entity instanceof FightHelper) && !(entity instanceof ToxinEntity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!level().isClientSide() && getOwner() instanceof KalkabotEntity kalkabot && result.getEntity() instanceof LivingEntity target) {
            DamageSource source = ModDamageTypes.of(level(), ModDamageTypes.KALKABOT_TOXIN, kalkabot);
            blocker = target.isDamageSourceBlocked(source) ? target : null;
            target.hurt(source, KalkabotEntity.TOXIN_DAMAGE);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel world) {
            Vec3 center = result.getLocation();
            for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, SPLASH_RADIUS * 2, SPLASH_RADIUS * 2, SPLASH_RADIUS * 2))) {
                if (canHurt(entity) && entity != blocker && entity.getBoundingBox().distanceToSqr(center) <= SPLASH_RADIUS * SPLASH_RADIUS) {
                    ModDamageTypes.poison(entity, POISON_TICKS, getOwner());
                }
            }
            showSplash(world, center, SoundSource.HOSTILE);
            discard();
        }
    }

    /** Also what a thrown Kalkabot Staff does. */
    static void showSplash(ServerLevel world, Vec3 center, SoundSource category) {
        world.sendParticles(KalkabotEntity.TOXIN, center.x, center.y + 0.3, center.z, 70, SPLASH_RADIUS / 3, 0.4, SPLASH_RADIUS / 3, 0);
        world.sendParticles(ParticleTypes.ITEM_SLIME, center.x, center.y + 0.2, center.z, 40, 0.4, 0.2, 0.4, 0.2);
        world.playSound(null, center.x, center.y, center.z, SoundEvents.SPLASH_POTION_BREAK, category, 1.5F, 0.6F);
        world.playSound(null, center.x, center.y, center.z, SoundEvents.SLIME_BLOCK_BREAK, category, 1.5F, 0.6F);
    }
}
