package net.tsckey.dodo.entity.custom;

import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaChargeGoal;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaHoverGoal;
import net.tsckey.dodo.entity.ai.AnthaMeleeGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;

import java.util.EnumMap;
import java.util.Map;

/** The boss. {@link AnthaFight} runs the fight; the goals move him and carry out his attacks. */
public class AnthaEntity extends HostileEntity {
    /** Damage before armor, the same on every difficulty. */
    public static final float PUNCH_DAMAGE = 16.0F;
    public static final float KICK_DAMAGE = 18.0F;
    public static final float CHARGE_DAMAGE = 23.0F;
    public static final float LIGHTNING_DAMAGE = 14.0F;

    public static final double BASE_HEALTH = 200.0;

    private static final TrackedData<Integer> ACTION = DataTracker.registerData(AnthaEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnthaFight fight = new AnthaFight(this);

    /** Client only: one running animation per action. */
    private final Map<AnthaAction, AnimationState> animations = new EnumMap<>(AnthaAction.class);

    public AnthaEntity(EntityType<? extends AnthaEntity> type, World world) {
        super(type, world);
        experiencePoints = 50;
        for (AnthaAction action : AnthaAction.values()) {
            animations.put(action, new AnimationState());
        }
    }

    public static DefaultAttributeContainer.Builder createAnthaAttributes() {
        return createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, BASE_HEALTH)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, AnthaFight.ARENA_RADIUS)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, PUNCH_DAMAGE);
    }

    /** Hides Antha inside his spawn block, ready to rise out of it, and starts the fight. */
    public static AnthaEntity summon(ServerWorld world, BlockPos spawnBlock) {
        AnthaEntity antha = new AnthaEntity(ModEntities.ANTHA, world);
        Vec3d start = spawnBlock.up().toBottomCenterPos().add(0, -AnthaHoverGoal.RISE_FROM, 0);
        antha.refreshPositionAndAngles(start.x, start.y, start.z, 0.0F, 0.0F);
        antha.setFlying(true);
        antha.setAction(AnthaAction.RISE);
        antha.fight.begin(world, spawnBlock);
        antha.fight.faceClosestPlayer(world);
        world.spawnEntity(antha);
        return antha;
    }

    public static boolean isActiveAt(ServerWorld world, BlockPos spawnBlock) {
        return !world.getEntitiesByType(ModEntities.ANTHA, new Box(spawnBlock).expand(AnthaFight.ARENA_RADIUS * 2),
                antha -> antha.isAlive() && spawnBlock.equals(antha.fight.getHome())).isEmpty();
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new AnthaHoverGoal(this));
        goalSelector.add(1, new AnthaRoarGoal(this));
        goalSelector.add(2, new AnthaExecutionGoal(this));
        goalSelector.add(3, new AnthaChargeGoal(this));
        goalSelector.add(4, new AnthaMeleeGoal(this));
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ACTION, AnthaAction.IDLE.ordinal());
    }

    public AnthaFight getFight() {
        return fight;
    }

    public AnthaAction getAction() {
        return AnthaAction.byId(dataTracker.get(ACTION));
    }

    public void setAction(AnthaAction action) {
        dataTracker.set(ACTION, action.ordinal());
    }

    public AnimationState getAnimation(AnthaAction action) {
        return animations.get(action);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (ACTION.equals(data) && getWorld().isClient) {
            animations.values().forEach(AnimationState::stop);
            animations.get(getAction()).start(age);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        fight.tick((ServerWorld) getWorld());
    }

    /** Hurts someone with one of Antha's own damage types. Returns false if it was blocked or ignored. */
    public boolean hit(LivingEntity target, RegistryKey<DamageType> type, float amount) {
        return target.damage(ModDamageTypes.of(getWorld(), type, this), amount);
    }

    public void knockBack(LivingEntity target, double strength) {
        target.takeKnockback(strength, getX() - target.getX(), getZ() - target.getZ());
        target.velocityModified = true;
    }

    public void turnTowards(Vec3d point) {
        float yaw = (float) (MathHelper.atan2(point.z - getZ(), point.x - getX()) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
        setYaw(yaw);
        setBodyYaw(yaw);
        setHeadYaw(yaw);
    }

    /** Free flight ignores gravity and blocks. */
    public void setFlying(boolean flying) {
        setNoGravity(flying);
        noClip = flying;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return fight.isHovering() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        fight.end();
    }

    @Override
    public void remove(RemovalReason reason) {
        fight.end();
        super.remove(reason);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        fight.hideBossBar(player);
    }

    /** Only {@link AnthaFight} decides when he leaves, apart from Peaceful difficulty. */
    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canStartRiding(Entity entity) {
        return false;
    }

    @Override
    public boolean canUsePortals(boolean allowVehicles) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_GOAT_SCREAMING_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_GOAT_SCREAMING_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_GOAT_SCREAMING_DEATH;
    }

    @Override
    public float getSoundPitch() {
        return super.getSoundPitch() * 0.6F;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.put("Fight", fight.toNbt());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Fight")) {
            fight.readNbt(nbt.getCompound("Fight"));
        }
    }
}
