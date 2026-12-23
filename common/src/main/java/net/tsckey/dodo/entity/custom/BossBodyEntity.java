package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.jetbrains.annotations.Nullable;

/** What a boss leaves behind. A staff can absorb it, and drops as a better one. */
public abstract class BossBodyEntity extends Entity {
    public static final int FALL_TICKS = 32;

    /** The staff rises out of the player's hand, draws the body in, changes and drops. */
    public static final int RISE_TICKS = 20;
    public static final int CHANGE_TICK = 80;
    static final int DROP_TICK = 100;
    /** How high the staff floats meanwhile. */
    public static final double STAFF_HEIGHT = 2.6;

    private static final int MAX_FALL_TICKS = 200;
    private static final double MAX_HEIGHT = 2.5;
    private static final double SLIDE_SPEED = 0.25;
    private static final float PICK_RADIUS = 1.0F;

    private static final EntityDataAccessor<Boolean> LYING = SynchedEntityData.defineId(BossBodyEntity.class, EntityDataSerializers.BOOLEAN);
    /** The staff that is absorbing him, or nothing. */
    private static final EntityDataAccessor<ItemStack> STAFF = SynchedEntityData.defineId(BossBodyEntity.class, EntityDataSerializers.ITEM_STACK);

    private boolean landed;
    /** Where players can reach him, if he may have died high up. */
    @Nullable
    private Vec3 reachable;
    /** Both sides count for themselves. */
    private int absorbTicks;

    public BossBodyEntity(EntityType<? extends BossBodyEntity> type, Level world) {
        super(type, world);
    }

    static void leave(ServerLevel world, AnthaEntity boss, BossBodyEntity body, Vec3 place) {
        body.moveTo(place.x, place.y, place.z, boss.yBodyRot, 0.0F);
        world.addFreshEntity(body);
    }

    /** Makes him slide towards this place until he lies about as low. */
    protected void slideTo(Vec3 place) {
        reachable = place;
    }

    private boolean isTooHigh() {
        return reachable != null && getY() > reachable.y + MAX_HEIGHT;
    }

    /** Webs would hold him up there. */
    @Override
    public void makeStuckInBlock(BlockState state, Vec3 slowdown) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, slowdown);
        }
    }

    /** The staff that can absorb him, and what it becomes. */
    protected abstract Item getAbsorber();

    protected abstract Item getReward();

    /** What other players read when they touch him. */
    protected abstract Component getHint();

    /** He hit the ground. */
    protected abstract void showImpact(ServerLevel world);

    /** The staff at this height has changed. */
    protected abstract void showChange(ServerLevel world, double height);

    /** What streams from him into the staff. */
    protected abstract ParticleOptions getEssence();

    protected abstract int getImpactTick();

    /** From his middle to his ends. */
    protected abstract double getHalfLength();

    /** How long he needs until he lies there. */
    protected int getFallTicks() {
        return FALL_TICKS;
    }

    /** When the staff has changed, after so many ticks of absorbing him. */
    protected int getChangeTick() {
        return CHANGE_TICK;
    }

    protected int getDropTick() {
        return DROP_TICK;
    }

    public double getStaffHeight() {
        return STAFF_HEIGHT;
    }

    /** Every tick from when the staff is taken until it has changed. */
    protected void showAbsorbing(ServerLevel world, int ticks) {
        if (ticks % 10 == 0) {
            // Higher and higher while it fills up.
            playSound(SoundEvents.FIRECHARGE_USE, 1.0F, 0.5F + ticks / (float) CHANGE_TICK);
        }
    }

    /** The same on clients. */
    protected void showAbsorbing() {
        drawParticlesIn();
    }

    /** What lies there and waits. Clients only. */
    protected void showWaiting() {
        if (random.nextInt(8) == 0) {
            Vec3 spot = randomSpot();
            level().addParticle(ParticleTypes.SMOKE, spot.x, spot.y, spot.z, 0, 0.02, 0);
        }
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
        return isLying() ? getFallTicks() : Math.min(getFallTicks(), tickCount + tickDelta);
    }

    public float getAbsorbTime(float tickDelta) {
        return isAbsorbed() ? absorbTicks + tickDelta : 0.0F;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand/*? if >=26.1 {*//*, Vec3 location*//*?}*/) {
        if (absorb(player, hand)) {
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (isLying() && !isAbsorbed() && !level().isClientSide() && hand == InteractionHand.MAIN_HAND && !player.getOffhandItem().is(getAbsorber())) {
            player.displayClientMessage(getHint(), true);
        }
        return InteractionResult.PASS;
    }

    /** Takes the staff out of someone's hand if it is the right one. Returns false if nothing happened. */
    public boolean absorb(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isLying() || isAbsorbed() || isRemoved() || !stack.is(getAbsorber())) {
            return false;
        }
        if (!level().isClientSide()) {
            entityData.set(STAFF, stack.copy());
            player.setItemInHand(hand, ItemStack.EMPTY);
            playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.6F);
        }
        return true;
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
        } else if (isAbsorbed() && absorbTicks < getChangeTick()) {
            showAbsorbing();
        } else if (!isAbsorbed()) {
            showWaiting();
        }
    }

    private void tickFall(ServerLevel world) {
        if (isLying()) {
            return;
        }
        if (isTooHigh()) {
            if (tickCount >= MAX_FALL_TICKS) {
                setPos(reachable);
            } else if (onGround()) {
                Vec3 way = reachable.subtract(position()).multiply(1, 0, 1).normalize();
                setDeltaMovement(way.x * SLIDE_SPEED, 0.2, way.z * SLIDE_SPEED);
            }
            return;
        }
        if (tickCount >= getImpactTick() && onGround() && !landed) {
            landed = true;
            showImpact(world);
        }
        // He may have died high up, but nothing holds him back for ever.
        if (tickCount >= getFallTicks() && (landed || tickCount >= MAX_FALL_TICKS)) {
            entityData.set(LYING, true);
        }
    }

    private void tickAbsorbing(ServerLevel world) {
        double height = getY() + getStaffHeight();
        if (absorbTicks < getChangeTick()) {
            showAbsorbing(world, absorbTicks);
        } else if (absorbTicks == getChangeTick()) {
            entityData.set(STAFF, AnthaStaff.upgrade(getStaff(), getReward()));
            world.sendParticles(ParticleTypes.FLASH, getX(), height, getZ(), 1, 0, 0, 0, 0);
            playSound(SoundEvents.TOTEM_USE, 1.0F, 0.6F);
            showChange(world, height);
        } else if (absorbTicks >= getDropTick()) {
            ItemEntity item = new ItemEntity(world, getX(), height, getZ(), getStaff(), 0, 0, 0);
            item.setDefaultPickUpDelay();
            // It is worth a whole fight, so it waits for its owner.
            item.setUnlimitedLifetime();
            world.addFreshEntity(item);
            discard();
        }
    }

    /** It streams from all over him into the staff. */
    private void drawParticlesIn() {
        Vec3 staff = position().add(0, STAFF_HEIGHT, 0);
        for (int i = 0; i < 5; i++) {
            Vec3 from = randomSpot();
            Vec3 speed = staff.subtract(from).scale(1 / 14.0);
            level().addParticle(getEssence(), from.x, from.y, from.z, speed.x, speed.y, speed.z);
        }
    }

    private Vec3 randomSpot() {
        Vec3 along = Vec3.directionFromRotation(0, getYRot()).scale((random.nextDouble() * 2 - 1) * getHalfLength());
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

    //? if >=26.1 {
    /*@Override
    public boolean hurtServer(ServerLevel world, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }
    *///?}

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        nbt.putBoolean("Lying", isLying());
        nbt.putInt("AbsorbTicks", absorbTicks);
        if (isAbsorbed()) {
            //? if >=26.1 {
            /*nbt.store("Staff", ItemStack.CODEC, registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), getStaff());
            *///?} else {
            nbt.put("Staff", getStaff().save(/*? if >=1.21 {*/registryAccess()/*?} else {*//*new CompoundTag()*//*?}*/));
            //?}
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        entityData.set(LYING, nbt.getBoolean("Lying"));
        absorbTicks = nbt.getInt("AbsorbTicks");
        if (nbt.contains("Staff")) {
            //? if >=26.1 {
            /*entityData.set(STAFF, nbt.read("Staff", ItemStack.CODEC, registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE)).orElse(ItemStack.EMPTY));
            *///?} else {
            entityData.set(STAFF, ItemStack./*? if >=1.21 {*/parseOptional(registryAccess(), /*?} else {*//*of(*//*?}*/nbt.getCompound("Staff")));
            //?}
        }
    }

    /** Whoever comes back finds the staff all but finished. */
    protected void skipToChange() {
        if (isAbsorbed() && absorbTicks < getChangeTick()) {
            absorbTicks = getChangeTick() - 1;
        }
    }
}
