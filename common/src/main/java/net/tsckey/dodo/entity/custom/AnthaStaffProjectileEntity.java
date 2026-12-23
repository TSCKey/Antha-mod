package net.tsckey.dodo.entity.custom;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import org.jetbrains.annotations.Nullable;

public class AnthaStaffProjectileEntity extends AbstractArrow {
    private static final EntityDataAccessor<Direction> LANDED_SIDE =
            SynchedEntityData.defineId(AnthaStaffProjectileEntity.class, EntityDataSerializers.DIRECTION);

    /** The thrown item, sent to clients so they can draw its enchantment glint. */
    private static final EntityDataAccessor<ItemStack> DISPLAYED_STACK =
            SynchedEntityData.defineId(AnthaStaffProjectileEntity.class, EntityDataSerializers.ITEM_STACK);

    /** Same pull as a trident with Loyalty III. */
    private static final int RETURN_STRENGTH = 3;
    private static final int TRAIL_PARTICLES = 16;

    //? if <1.21 {
    /*private ItemStack thrownStack = new ItemStack(ModItems.Antha_Staff);
    *///?}
    private float rotation;
    private boolean hasHit;
    private boolean wasReturning;

    public AnthaStaffProjectileEntity(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    public AnthaStaffProjectileEntity(Level world, LivingEntity thrower, ItemStack stack) {
        //? if >=1.21 {
        super(ModEntities.Antha_Staff, thrower, world, stack, null);
        //?} else {
        /*super(ModEntities.Antha_Staff, thrower, world);
        thrownStack = stack.copy();
        *///?}
        entityData.set(DISPLAYED_STACK, getPickupItemStackOrigin().copy());
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LANDED_SIDE, Direction.UP);
        builder.define(DISPLAYED_STACK, getDefaultPickupItem());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.Antha_Staff);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LANDED_SIDE, Direction.UP);
        entityData.define(DISPLAYED_STACK, new ItemStack(ModItems.Antha_Staff));
    }

    @Override
    protected ItemStack getPickupItem() {
        return thrownStack.copy();
    }

    // Newer games keep the thrown item themselves, under this name.
    public ItemStack getPickupItemStackOrigin() {
        return thrownStack;
    }
    *///?}

    public ItemStack getDisplayedStack() {
        return entityData.get(DISPLAYED_STACK);
    }

    public float getRenderingRotation() {
        rotation += 0.5f;
        if(rotation >= 360) {
            rotation = 0;
        }
        return rotation;
    }

    public boolean isGrounded() {
        return inGround && !isNoPhysics();
    }

    /** The side of the block the staff is stuck in. Only meaningful while grounded. */
    public Direction getLandedSide() {
        return entityData.get(LANDED_SIDE);
    }

    @Override
    public void tick() {
        if (inGroundTime > 4 || getY() < level().getMinBuildHeight()) {
            hasHit = true;
        }
        updateReturn();
        super.tick();
        if (level().isClientSide() && !isGrounded()) {
            AnthaStaffStats stats = AnthaStaff.getStats(getDisplayedStack());
            if (stats.burnSeconds() > 0) {
                leaveTrail(ParticleTypes.FLAME, ParticleTypes.SMOKE);
            } else if (stats.poisonSeconds() > 0) {
                leaveTrail(KalkabotEntity.TOXIN, ParticleTypes.ITEM_SLIME);
            }
        }
    }

    private void leaveTrail(ParticleOptions most, ParticleOptions some) {
        for (int i = 0; i < TRAIL_PARTICLES; i++) {
            Vec3 spot = new Vec3(xo, yo, zo).lerp(position(), (double) i / TRAIL_PARTICLES);
            level().addParticle(i % 4 == 3 ? some : most, spot.x + (random.nextDouble() - 0.5) * 0.3,
                    spot.y + (random.nextDouble() - 0.5) * 0.3, spot.z + (random.nextDouble() - 0.5) * 0.3, 0, 0.01, 0);
        }
    }

    /**
     * Flies back to the thrower through blocks, like a trident with Loyalty. The server decides when;
     * clients follow the synced no-clip flag. While the thrower is dead or away, the staff waits.
     */
    private void updateReturn() {
        boolean canReturn = getOwner() instanceof Player player && player.isAlive() && !player.isSpectator();
        if (!level().isClientSide()) {
            boolean returning = hasHit && canReturn;
            if (returning && !isNoPhysics()) {
                playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
            }
            if (returning != isNoPhysics()) {
                setNoPhysics(returning);
            }
        }
        boolean startedReturning = isNoPhysics() && !wasReturning;
        wasReturning = isNoPhysics();
        if (startedReturning) {
            // A stuck staff keeps its impact speed, which would first carry it deeper into the block.
            setDeltaMovement(Vec3.ZERO);
        }
        if (!isNoPhysics() || !canReturn) {
            return;
        }

        Vec3 toOwner = getOwner().getEyePosition().subtract(position());
        setPosRaw(getX(), getY() + toOwner.y * 0.015 * RETURN_STRENGTH, getZ());
        if (level().isClientSide()) {
            yOld = getY();
        }
        setDeltaMovement(getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(0.05 * RETURN_STRENGTH)));
    }

    /** The staff is hard to replace, so it waits for its thrower instead of despawning. */
    @Override
    protected void tickDespawn() {
        if (pickup != Pickup.ALLOWED) {
            super.tickDespawn();
        }
    }

    @Nullable
    @Override
    protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
        return hasHit ? null : super.findHitEntity(currentPosition, nextPosition);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        hasHit = true;
        if (level() instanceof ServerLevel world) {
            AnthaStaffStats stats = AnthaStaff.getStats(getPickupItemStackOrigin());
            Entity target = entityHitResult.getEntity();
            boolean hurt;
            if (stats.splashRadius() > 0) {
                hurt = splash(world, target, stats);
            } else {
                hurt = hurt(target, damageSources().trident(this, getOwner()), stats);
                playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
            }
            if (hurt && stats.castsShadow()) {
                StaffShadowEntity.cast(world, getOwner(), target, getDeltaMovement(), getPickupItemStackOrigin(), stats.throwDamage() / 2);
            }
        }
        setDeltaMovement(getDeltaMovement().multiply(-0.01, -0.1, -0.01));
    }

    private boolean hurt(Entity target, DamageSource source, AnthaStaffStats stats) {
        if (target == getOwner() || !target.hurt(source, stats.throwDamage())) {
            return false;
        }
        stats.afflict(target, getOwner());
        return true;
    }

    /** Returns whether it hurt the target, not counting anyone else. */
    private boolean splash(ServerLevel world, Entity target, AnthaStaffStats stats) {
        boolean toxic = stats.poisonSeconds() > 0;
        DamageSource source = ModDamageTypes.ofStaff(world, toxic ? ModDamageTypes.STAFF_TOXIN : ModDamageTypes.STAFF_EXPLOSION, this, getOwner());
        Entity directHit = target instanceof EnderDragonPart part ? part.parentMob : target;
        Vec3 center = target.getBoundingBox().getCenter();
        double radius = stats.splashRadius();

        boolean hurt = hurt(target, source, stats);
        for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, radius * 2, radius * 2, radius * 2))) {
            if (entity != directHit && entity.getBoundingBox().distanceToSqr(center) <= radius * radius) {
                hurt(entity, source, stats);
            }
        }

        if (toxic) {
            ToxinEntity.showSplash(world, center, SoundSource.PLAYERS);
            return hurt;
        }
        if (stats.castsShadow()) {
            // The smoke of an explosion would hide the shadow.
            world.sendParticles(NasnasEntity.VIOLET, center.x, center.y, center.z, 24, 0.5, 0.5, 0.5, 0);
        } else {
            world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        }
        world.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.0F);
        return hurt;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        entityData.set(LANDED_SIDE, result.getDirection());
    }

    /** Only the thrower can pick the staff up, as with the trident. */
    @Override
    public void playerTouch(Player player) {
        if (ownedBy(player) || getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        //? if <1.21 {
        /*nbt.put("item", thrownStack.save(new CompoundTag()));
        *///?}
        nbt.putBoolean("HasHit", hasHit);
        nbt.putByte("LandedSide", (byte) getLandedSide().get3DDataValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        //? if <1.21 {
        /*if (nbt.contains("item")) {
            thrownStack = ItemStack.of(nbt.getCompound("item"));
        }
        *///?}
        entityData.set(DISPLAYED_STACK, getPickupItemStackOrigin().copy());
        hasHit = nbt.getBoolean("HasHit");
        if (nbt.contains("LandedSide")) {
            entityData.set(LANDED_SIDE, Direction.from3DDataValue(nbt.getByte("LandedSide")));
        }
    }
}
