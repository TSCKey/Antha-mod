package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21 {
/*import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
*///?}
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaChargeGoal;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaHoverGoal;
import net.tsckey.dodo.entity.ai.AnthaMeleeGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import org.jetbrains.annotations.Nullable;
//? if <1.21 {
/*import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.tsckey.dodo.entity.ai.PathFollower;
*///?}

import java.util.EnumMap;
import java.util.Map;

/** The boss. {@link AnthaFight} runs the fight; the goals move him and carry out his attacks. */
public class AnthaEntity extends Monster {
    /** Damage before armor, the same on every difficulty. */
    public static final float PUNCH_DAMAGE = 16.0F;
    public static final float KICK_DAMAGE = 18.0F;
    public static final float CHARGE_DAMAGE = 23.0F;
    public static final float LIGHTNING_DAMAGE = 14.0F;

    public static final double BASE_HEALTH = 200.0;
    private static final float STEP_HEIGHT = 1.0F;

    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(AnthaEntity.class, EntityDataSerializers.INT);

    private final AnthaFight fight = createFight();

    /** While something hurts him. */
    @Nullable
    private DamageSource hurtBy;

    /** Client only: one running animation per action. */
    private final Map<AnthaAction, AnimationState> animations = new EnumMap<>(AnthaAction.class);

    public AnthaEntity(EntityType<? extends AnthaEntity> type, Level world) {
        super(type, world);
        xpReward = 50;
        //? if <1.21 {
        /*setMaxUpStep(STEP_HEIGHT);
        *///?}
        for (AnthaAction action : AnthaAction.values()) {
            animations.put(action, new AnimationState());
        }
    }

    public static AttributeSupplier.Builder createAnthaAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, AnthaFight.ARENA_RADIUS)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                //? if >=1.21 {
                .add(Attributes.STEP_HEIGHT, STEP_HEIGHT)
                //?}
                .add(Attributes.ATTACK_DAMAGE, PUNCH_DAMAGE);
    }

    /** Hides Antha inside his spawn block, ready to rise out of it, and starts the fight. */
    public static AnthaEntity summon(ServerLevel world, BlockPos spawnBlock) {
        AnthaEntity antha = new AnthaEntity(ModEntities.ANTHA, world);
        Vec3 start = Vec3.atBottomCenterOf(spawnBlock.above()).add(0, -AnthaHoverGoal.RISE_FROM, 0);
        antha.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
        antha.setFlying(true);
        antha.setAction(AnthaAction.RISE);
        antha.fight.begin(world, spawnBlock);
        antha.fight.faceClosestPlayer(world);
        world.addFreshEntity(antha);
        return antha;
    }

    public static boolean isActiveAt(ServerLevel world, BlockPos spawnBlock) {
        return !world.getEntities(ModEntities.ANTHA, new AABB(spawnBlock).inflate(AnthaFight.ARENA_RADIUS * 2),
                antha -> antha.isAlive() && spawnBlock.equals(antha.fight.getHome())).isEmpty();
    }

    //? if >=26.1 {
    /*/^* The game would forget creative players again, but bosses fight them if the game rule says so. ^/
    @Override
    protected LivingEntity asValidTarget(LivingEntity target) {
        return target;
    }
    *///?}

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new AnthaHoverGoal(this));
        goalSelector.addGoal(1, new AnthaRoarGoal(this));
        goalSelector.addGoal(2, new AnthaExecutionGoal(this));
        goalSelector.addGoal(3, new AnthaChargeGoal(this));
        goalSelector.addGoal(4, new AnthaMeleeGoal(this));
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, AnthaAction.IDLE.ordinal());
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACTION, AnthaAction.IDLE.ordinal());
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return ModEntities.ANTHA_EYE_HEIGHT;
    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        return new PathFollower(this, world);
    }
    *///?}

    protected AnthaFight createFight() {
        return new AnthaFight(this, "bossbar.antha.antha");
    }

    public AnthaFight getFight() {
        return fight;
    }

    public AnthaAction getAction() {
        return AnthaAction.byId(entityData.get(ACTION));
    }

    public void setAction(AnthaAction action) {
        entityData.set(ACTION, action.ordinal());
    }

    public AnimationState getAnimation(AnthaAction action) {
        return animations.get(action);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (ACTION.equals(data) && level().isClientSide()) {
            animations.values().forEach(AnimationState::stop);
            animations.get(getAction()).start(tickCount);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        fight.tick((ServerLevel) level());
    }

    protected double getBaseHealth() {
        return BASE_HEALTH;
    }

    /** Lands a punch, kick or charge. Returns false if it was blocked or ignored. */
    public boolean strike(LivingEntity target, AnthaAction attack) {
        return hit(target, ModDamageTypes.ANTHA_ATTACK, switch (attack) {
            case KICK -> KICK_DAMAGE;
            case CHARGE -> CHARGE_DAMAGE;
            default -> PUNCH_DAMAGE;
        });
    }

    /** Hurts someone with one of Antha's own damage types. Returns false if it was blocked or ignored. */
    public boolean hit(LivingEntity target, ResourceKey<DamageType> type, float amount) {
        return target.hurt(ModDamageTypes.of(level(), type, this), amount);
    }

    public void knockBack(LivingEntity target, double strength) {
        target.knockback(strength, getX() - target.getX(), getZ() - target.getZ());
        target.hurtMarked = true;
    }

    public void turnTowards(Vec3 point) {
        float yaw = (float) (Mth.atan2(point.z - getZ(), point.x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    /** Free flight ignores gravity and blocks. */
    public void setFlying(boolean flying) {
        setNoGravity(flying);
        noPhysics = flying;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return (fight.isEntering() || ignoresRanged() && isRanged(source)) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    /** Whether he has to be fought up close. */
    protected boolean ignoresRanged() {
        return true;
    }

    /** Anything shot or thrown, including a thrown staff and potions. */
    private static boolean isRanged(DamageSource source) {
        return source.is(DamageTypeTags.IS_PROJECTILE) || source.getDirectEntity() instanceof Projectile
                || source.getDirectEntity() instanceof AreaEffectCloud;
    }

    /** Every attack of his that is blocked puts the shield on cooldown, like an axe does. */
    @Override
    /*? if >=26.1 {*//*public float getSecondsToDisableBlocking()*//*?} else {*/public boolean canDisableShield()/*?}*/ {
        return /*? if >=26.1 {*//*5.0F*//*?} else {*/true/*?}*/;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource source) {
        return false;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        fight.creditFighters();
        fight.end();
    }

    @Override
    public void remove(RemovalReason reason) {
        fight.end();
        super.remove(reason);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        fight.hideBossBar(player);
    }

    /** Only {@link AnthaFight} decides when he leaves, apart from Peaceful difficulty. */
    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public boolean /*? if >=1.21 {*/canUsePortal(boolean allowVehicles)/*?} else {*//*canChangeDimensions()*//*?}*/ {
        return false;
    }

    @Override
    public boolean canBeLeashed(/*? if <1.21 {*//*Player player*//*?}*/) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GOAT_SCREAMING_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GOAT_SCREAMING_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GOAT_SCREAMING_DEATH;
    }

    /** Heard together with a deeper one. */
    public SoundEvent getRoarSound() {
        return SoundEvents.GOAT_SCREAMING_PREPARE_RAM;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        DamageSource outer = hurtBy;
        // Meant to be final, such as a command.
        hurtBy = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? null : source;
        try {
            return super.hurt(source, amount * getHitFactor(source));
        } finally {
            hurtBy = outer;
        }
    }

    private float getHitFactor(DamageSource source) {
        return fight.getDamageShare() * getWeakness(source);
    }

    /** What a hit is multiplied by because of what he is doing, or where it comes from. */
    protected float getWeakness(DamageSource source) {
        return 1.0F;
    }

    /** Other mods can still change a hit after hurt, so this is where it is limited. */
    @Override
    public void setHealth(float health) {
        if (hurtBy != null && health < getHealth() && level() instanceof ServerLevel world) {
            health = getHealth() - fight.getScaling().limit(world, hurtBy, getHealth() - health, getHitFactor(hurtBy));
        }
        super.setHealth(health);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.put("Fight", fight.toNbt());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Fight")) {
            fight.readNbt(nbt.getCompound("Fight"));
        }
    }
}
