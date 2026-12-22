package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import org.jetbrains.annotations.Nullable;

/** The shadow of a thrown Nasnas Staff. It shows up behind whoever the staff hit, and strikes them again. */
public class StaffShadowEntity extends Projectile {
    private static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(StaffShadowEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final int HOVER_TICKS = 7;
    private static final int FLY_TICKS = 5;
    /** For half a second, the game ignores a hit that isn't stronger than the one before. */
    public static final int STRIKE_TICKS = HOVER_TICKS + FLY_TICKS;
    private static final double DISTANCE = 4.0;

    @Nullable
    private Entity target;
    /** Points from the target to where the shadow comes from. */
    private Vec3 side = Vec3.ZERO;
    private float damage;

    public StaffShadowEntity(EntityType<? extends StaffShadowEntity> type, Level world) {
        super(type, world);
        noPhysics = true;
    }

    /** @param direction where the staff was flying */
    static void cast(ServerLevel world, @Nullable Entity thrower, Entity target, Vec3 direction, ItemStack staff, float damage) {
        StaffShadowEntity shadow = new StaffShadowEntity(ModEntities.STAFF_SHADOW, world);
        shadow.setOwner(thrower);
        shadow.target = target;
        shadow.side = direction.normalize();
        shadow.damage = damage;
        shadow.entityData.set(STACK, staff.copy());
        shadow.setYRot((float) (Mth.atan2(direction.x, direction.z) * Mth.RAD_TO_DEG) + 180.0F);
        shadow.yRotO = shadow.getYRot();
        shadow.setPos(shadow.getSpot());
        world.addFreshEntity(shadow);
        shadow.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.0F, 0.7F);
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STACK, ItemStack.EMPTY);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        entityData.define(STACK, ItemStack.EMPTY);
    }
    *///?}

    public ItemStack getStack() {
        return entityData.get(STACK);
    }

    private Vec3 getSpot() {
        double left = 1.0 - Mth.clamp((double) (tickCount - HOVER_TICKS) / FLY_TICKS, 0.0, 1.0);
        return target.getBoundingBox().getCenter().add(side.scale(DISTANCE * left));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world)) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.SMOKE, getRandomX(0.8), getY() + random.nextDouble() - 0.5, getRandomZ(0.8), 0, 0, 0);
            }
            return;
        }
        if (target == null || !target.isAlive() || target.level() != world) {
            vanish(world);
            return;
        }
        setPos(getSpot());
        if (tickCount >= STRIKE_TICKS) {
            target.hurt(ModDamageTypes.ofStaff(world, ModDamageTypes.STAFF_SHADOW, this, getOwner()), damage);
            playSound(SoundEvents.TRIDENT_HIT, 1.0F, 0.6F);
            vanish(world);
        }
    }

    private void vanish(ServerLevel world) {
        world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 15, 0.3, 0.3, 0.3, 0.02);
        discard();
    }
}
