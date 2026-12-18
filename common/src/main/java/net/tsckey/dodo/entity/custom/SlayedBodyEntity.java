package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;

/** What the Slain leaves behind. An Antha Staff can absorb it, and drops as a Slayed Staff. */
public class SlayedBodyEntity extends Entity {
    /** He drops to his knees, then on his face. */
    public static final int FALL_TICKS = 32;
    private static final int IMPACT_TICK = 24;

    /** The staff rises out of the player's hand, draws the body in, changes and drops. */
    public static final int RISE_TICKS = 20;
    public static final int CHANGE_TICK = 80;
    private static final int DROP_TICK = 100;
    /** How high the staff floats meanwhile. */
    public static final double STAFF_HEIGHT = 2.6;

    private static final float PICK_RADIUS = 1.0F;
    /** From his middle to his feet or his horns. */
    private static final double HALF_LENGTH = 1.9;

    private static final EntityDataAccessor<Boolean> LYING = SynchedEntityData.defineId(SlayedBodyEntity.class, EntityDataSerializers.BOOLEAN);
    /** The staff that is absorbing him, or nothing. */
    private static final EntityDataAccessor<ItemStack> STAFF = SynchedEntityData.defineId(SlayedBodyEntity.class, EntityDataSerializers.ITEM_STACK);

    /** Both sides count for themselves. */
    private int absorbTicks;

    public SlayedBodyEntity(EntityType<? extends SlayedBodyEntity> type, Level world) {
        super(type, world);
    }

    static void leave(ServerLevel world, SlayedEntity slayed) {
        SlayedBodyEntity body = new SlayedBodyEntity(ModEntities.SLAYED_BODY, world);
        body.moveTo(slayed.getX(), slayed.getY(), slayed.getZ(), slayed.yBodyRot, 0.0F);
        world.addFreshEntity(body);
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LYING, false);
        builder.define(STAFF, ItemStack.EMPTY);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        entityData.define(LYING, false);
        entityData.define(STAFF, ItemStack.EMPTY);
    }
    *///?}

    public boolean isLying() {
        return entityData.get(LYING);
    }

    public ItemStack getStaff() {
        return entityData.get(STAFF);
    }

    public boolean isAbsorbed() {
        return !getStaff().isEmpty();
    }

    public float getFallTime(float tickDelta) {
        return isLying() ? FALL_TICKS : Math.min(FALL_TICKS, tickCount + tickDelta);
    }

    public float getAbsorbTime(float tickDelta) {
        return isAbsorbed() ? absorbTicks + tickDelta : 0.0F;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!isLying() || isAbsorbed()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.Antha_Staff)) {
            if (!level().isClientSide) {
                entityData.set(STAFF, stack.copy());
                player.setItemInHand(hand, ItemStack.EMPTY);
                playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.6F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide && hand == InteractionHand.MAIN_HAND && !player.getOffhandItem().is(ModItems.Antha_Staff)) {
            player.displayClientMessage(Component.translatable("entity.antha.slayed_body.hint"), true);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(getDeltaMovement().add(0, -0.04, 0));
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.9));

        if (isAbsorbed()) {
            absorbTicks++;
        }
        if (level() instanceof ServerLevel world) {
            tickFall(world);
            if (isAbsorbed()) {
                tickAbsorbing(world);
            }
        } else if (isAbsorbed() && absorbTicks < CHANGE_TICK) {
            drawParticlesIn();
        } else if (random.nextInt(8) == 0) {
            Vec3 spot = randomSpot();
            level().addParticle(ParticleTypes.SMOKE, spot.x, spot.y, spot.z, 0, 0.02, 0);
        }
    }

    private void tickFall(ServerLevel world) {
        if (isLying()) {
            return;
        }
        if (tickCount == IMPACT_TICK) {
            playSound(SoundEvents.RAVAGER_STEP, 3.0F, 0.5F);
            playSound(SoundEvents.CHAIN_FALL, 2.0F, 0.6F);
            world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 40, 1.3, 0.1, 1.3, 0.03);
        } else if (tickCount >= FALL_TICKS) {
            entityData.set(LYING, true);
        }
    }

    private void tickAbsorbing(ServerLevel world) {
        double height = getY() + STAFF_HEIGHT;
        if (absorbTicks < CHANGE_TICK && absorbTicks % 10 == 0) {
            // Higher and higher while it fills up.
            playSound(SoundEvents.FIRECHARGE_USE, 1.0F, 0.5F + absorbTicks / (float) CHANGE_TICK);
        } else if (absorbTicks == CHANGE_TICK) {
            entityData.set(STAFF, AnthaStaff.upgrade(getStaff(), ModItems.Slayed_Staff));
            world.sendParticles(ParticleTypes.FLASH, getX(), height, getZ(), 1, 0, 0, 0, 0);
            world.sendParticles(ParticleTypes.FLAME, getX(), height, getZ(), 80, 0.1, 0.4, 0.1, 0.2);
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), height, getZ(), 30, 0.1, 0.4, 0.1, 0.12);
            playSound(SoundEvents.TOTEM_USE, 1.0F, 0.6F);
            playSound(SoundEvents.GOAT_SCREAMING_DEATH, 2.0F, 0.4F);
        } else if (absorbTicks >= DROP_TICK) {
            ItemEntity item = new ItemEntity(world, getX(), height, getZ(), getStaff(), 0, 0, 0);
            item.setDefaultPickUpDelay();
            // It is worth a whole fight, so it waits for its owner.
            item.setUnlimitedLifetime();
            world.addFreshEntity(item);
            discard();
        }
    }

    /** Fire streams from all over him into the staff. */
    private void drawParticlesIn() {
        Vec3 staff = position().add(0, STAFF_HEIGHT, 0);
        for (int i = 0; i < 5; i++) {
            Vec3 from = randomSpot();
            Vec3 speed = staff.subtract(from).scale(1 / 14.0);
            level().addParticle(i == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, from.x, from.y, from.z, speed.x, speed.y, speed.z);
        }
    }

    private Vec3 randomSpot() {
        Vec3 along = Vec3.directionFromRotation(0, getYRot()).scale((random.nextDouble() * 2 - 1) * HALF_LENGTH);
        return position().add(along).add(random.nextDouble() - 0.5, 0.2 + random.nextDouble() * 0.5, random.nextDouble() - 0.5);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    /** He is longer than his box. */
    @Override
    public float getPickRadius() {
        return PICK_RADIUS;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean /*? if >=1.21 {*/canUsePortal(boolean allowVehicles)/*?} else {*//*canChangeDimensions()*//*?}*/ {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("Lying", isLying());
        nbt.putInt("AbsorbTicks", absorbTicks);
        if (isAbsorbed()) {
            nbt.put("Staff", getStaff().save(/*? if >=1.21 {*/registryAccess()/*?} else {*//*new CompoundTag()*//*?}*/));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        entityData.set(LYING, nbt.getBoolean("Lying"));
        absorbTicks = nbt.getInt("AbsorbTicks");
        if (nbt.contains("Staff")) {
            entityData.set(STAFF, ItemStack./*? if >=1.21 {*/parseOptional(registryAccess(), /*?} else {*//*of(*//*?}*/nbt.getCompound("Staff")));
        }
    }
}
