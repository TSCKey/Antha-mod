package net.tsckey.dodo.entity.custom;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import org.jetbrains.annotations.Nullable;

public class AnthaStaffProjectileEntity extends PersistentProjectileEntity {
    private static final TrackedData<Direction> LANDED_SIDE =
            DataTracker.registerData(AnthaStaffProjectileEntity.class, TrackedDataHandlerRegistry.FACING);

    /** The thrown item, sent to clients so they can draw its enchantment glint. */
    private static final TrackedData<ItemStack> DISPLAYED_STACK =
            DataTracker.registerData(AnthaStaffProjectileEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

    /** Same pull as a trident with Loyalty III. */
    private static final int RETURN_STRENGTH = 3;

    private float rotation;
    private boolean hasHit;
    private boolean wasReturning;

    public AnthaStaffProjectileEntity(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
        super(entityType, world);
    }

    public AnthaStaffProjectileEntity(World world, LivingEntity thrower, ItemStack stack) {
        super(ModEntities.Antha_Staff, thrower, world, stack, null);
        dataTracker.set(DISPLAYED_STACK, getItemStack().copy());
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(LANDED_SIDE, Direction.UP);
        builder.add(DISPLAYED_STACK, getDefaultItemStack());
    }

    @Override
    protected ItemStack getDefaultItemStack() {
        return new ItemStack(ModItems.Antha_Staff);
    }

    public ItemStack getDisplayedStack() {
        return dataTracker.get(DISPLAYED_STACK);
    }

    public float getRenderingRotation() {
        rotation += 0.5f;
        if(rotation >= 360) {
            rotation = 0;
        }
        return rotation;
    }

    public boolean isGrounded() {
        return inGround && !isNoClip();
    }

    /** The side of the block the staff is stuck in. Only meaningful while grounded. */
    public Direction getLandedSide() {
        return dataTracker.get(LANDED_SIDE);
    }

    @Override
    public void tick() {
        if (inGroundTime > 4 || getY() < getWorld().getBottomY()) {
            hasHit = true;
        }
        updateReturn();
        super.tick();
    }

    /**
     * Flies back to the thrower through blocks, like a trident with Loyalty. The server decides when;
     * clients follow the synced no-clip flag. While the thrower is dead or away, the staff waits.
     */
    private void updateReturn() {
        boolean canReturn = getOwner() instanceof PlayerEntity player && player.isAlive() && !player.isSpectator();
        if (!getWorld().isClient) {
            boolean returning = hasHit && canReturn;
            if (returning && !isNoClip()) {
                playSound(SoundEvents.ITEM_TRIDENT_RETURN, 10.0F, 1.0F);
            }
            if (returning != isNoClip()) {
                setNoClip(returning);
            }
        }
        boolean startedReturning = isNoClip() && !wasReturning;
        wasReturning = isNoClip();
        if (startedReturning) {
            // A stuck staff keeps its impact speed, which would first carry it deeper into the block.
            setVelocity(Vec3d.ZERO);
        }
        if (!isNoClip() || !canReturn) {
            return;
        }

        Vec3d toOwner = getOwner().getEyePos().subtract(getPos());
        setPos(getX(), getY() + toOwner.y * 0.015 * RETURN_STRENGTH, getZ());
        if (getWorld().isClient) {
            lastRenderY = getY();
        }
        setVelocity(getVelocity().multiply(0.95).add(toOwner.normalize().multiply(0.05 * RETURN_STRENGTH)));
    }

    /** The staff is hard to replace, so it waits for its thrower instead of despawning. */
    @Override
    protected void age() {
        if (pickupType != PickupPermission.ALLOWED) {
            super.age();
        }
    }

    @Nullable
    @Override
    protected EntityHitResult getEntityCollision(Vec3d currentPosition, Vec3d nextPosition) {
        return hasHit ? null : super.getEntityCollision(currentPosition, nextPosition);
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        hasHit = true;
        if (getWorld() instanceof ServerWorld world) {
            explode(world, entityHitResult.getEntity());
        }
        setVelocity(getVelocity().multiply(-0.01, -0.1, -0.01));
    }

    private void explode(ServerWorld world, Entity target) {
        AnthaStaffStats stats = getItemStack().getItem() instanceof AnthaStaff staff ? staff.getStats() : AnthaStaffStats.BASIC;
        DamageSource source = ModDamageTypes.staffExplosion(world, this, getOwner());
        Entity directHit = target instanceof EnderDragonPart part ? part.owner : target;
        Vec3d center = target.getBoundingBox().getCenter();
        double radius = stats.explosionRadius();

        if (target != getOwner()) {
            target.damage(source, stats.explosionDamage());
        }
        for (LivingEntity entity : world.getNonSpectatingEntities(LivingEntity.class, Box.of(center, radius * 2, radius * 2, radius * 2))) {
            if (entity != directHit && entity != getOwner()
                    && entity.getBoundingBox().squaredMagnitude(center) <= radius * radius) {
                entity.damage(source, stats.explosionDamage());
            }
        }

        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        world.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    protected void onBlockHit(BlockHitResult result) {
        super.onBlockHit(result);
        dataTracker.set(LANDED_SIDE, result.getSide());
    }

    /** Only the thrower can pick the staff up, as with the trident. */
    @Override
    public void onPlayerCollision(PlayerEntity player) {
        if (isOwner(player) || getOwner() == null) {
            super.onPlayerCollision(player);
        }
    }

    @Override
    protected SoundEvent getHitSound() {
        return SoundEvents.ITEM_TRIDENT_HIT_GROUND;
    }

    @Override
    protected float getDragInWater() {
        return 0.99F;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("HasHit", hasHit);
        nbt.putByte("LandedSide", (byte) getLandedSide().getId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dataTracker.set(DISPLAYED_STACK, getItemStack().copy());
        hasHit = nbt.getBoolean("HasHit");
        if (nbt.contains("LandedSide")) {
            dataTracker.set(LANDED_SIDE, Direction.byId(nbt.getByte("LandedSide")));
        }
    }
}
