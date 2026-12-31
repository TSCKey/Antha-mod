package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.NasnasArmGoal;
import net.tsckey.dodo.entity.ai.NasnasEnterGoal;
import net.tsckey.dodo.entity.ai.NasnasFuseGoal;
import net.tsckey.dodo.entity.ai.NasnasHuntGoal;
import net.tsckey.dodo.entity.ai.NasnasJathoomGoal;
import net.tsckey.dodo.entity.ai.NasnasTradeGoal;
import net.tsckey.dodo.iram.Iram;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** The final boss: half a man, until he and his shadow become one. {@link NasnasFight} runs the fight. */
public class NasnasEntity extends AnthaEntity {
    /** Damage before armor, the same on every difficulty. */
    public static final float SLASH_DAMAGE = 22.0F;
    public static final float ARM_DAMAGE = 18.0F;
    public static final float JATHOOM_DAMAGE = 24.0F;
    public static final float FUSED_DAMAGE = 30.0F;
    /** What is left of a hit on his shadow side. */
    private static final float SHADOW_SIDE_FACTOR = 0.5F;

    public static final double BASE_HEALTH = 850.0;
    public static final float WIDTH = 0.9F;
    public static final float HEIGHT = 3.0F;
    /** How much bigger he is when fused. */
    public static final float FUSED_SCALE = 4.0F / 3.0F;
    private static final EntityDimensions HALF = size(WIDTH, HEIGHT, 2.5F);
    private static final EntityDimensions WHOLE = size(1.3F, HEIGHT * FUSED_SCALE, 3.4F);
    /** Not wider than he is, or the game would lift him up to make room for it. */
    private static final EntityDimensions SPOT = size(WIDTH, 0.2F, 0.1F);

    public static final double SLASH_REACH = 4.0;
    /** Whoever stands this much higher than he does can only be reached by his arm. */
    private static final double SLASH_HEIGHT = 2.5;
    /** How far to the side of his missing half his claws still reach. */
    private static final double MISSING_SIDE = 0.8;

    public static final DustParticleOptions VIOLET = new DustParticleOptions(new Vector3f(0.45F, 0.35F, 0.92F), 1.3F);

    /** The seam bursts, and the shadow is torn off him. What is left falls, and lies there until Iram collapses. */
    public static final int BURST_TICK = 16;
    public static final int FALLEN_TICK = 42;
    public static final int TAKEN_TICK = 62;
    public static final int DEATH_TICKS = 84;

    /** Who he is reaching for or lying on; 0 for nobody. */
    private static final EntityDataAccessor<Integer> PREY = SynchedEntityData.defineId(NasnasEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FUSED = SynchedEntityData.defineId(NasnasEntity.class, EntityDataSerializers.BOOLEAN);

    /** The world time from which he may attack again. */
    private long restUntil;

    public NasnasEntity(EntityType<? extends NasnasEntity> type, Level world) {
        super(type, world);
        xpReward = 0;
    }

    private static EntityDimensions size(float width, float height, float eyes) {
        return EntityDimensions.scalable(width, height)/*? if >=1.21 {*/.withEyeHeight(eyes)/*?}*/;
    }

    public static AttributeSupplier.Builder createNasnasAttributes() {
        return createAnthaAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, SLASH_DAMAGE);
    }

    /** @param middle the block in the middle of the arena's floor */
    public static NasnasEntity summon(ServerLevel world, BlockPos spot, BlockPos middle) {
        NasnasEntity nasnas = new NasnasEntity(ModEntities.NASNAS, world);
        Vec3 start = Vec3.atBottomCenterOf(spot);
        nasnas.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
        nasnas.setAction(AnthaAction.RISE);
        nasnas.getFight().begin(world, middle);
        nasnas.getFight().faceClosestPlayer(world);
        world.addFreshEntity(nasnas);
        return nasnas;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new NasnasEnterGoal(this));
        goalSelector.addGoal(1, new NasnasFuseGoal(this));
        goalSelector.addGoal(2, new AnthaRoarGoal(this));
        goalSelector.addGoal(3, new AnthaExecutionGoal(this));
        goalSelector.addGoal(4, new NasnasTradeGoal(this));
        goalSelector.addGoal(5, new NasnasJathoomGoal(this));
        goalSelector.addGoal(6, new NasnasArmGoal(this));
        goalSelector.addGoal(7, new NasnasHuntGoal(this));
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PREY, 0);
        builder.define(FUSED, false);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PREY, 0);
        entityData.define(FUSED, false);
    }
    *///?}

    @Override
    protected AnthaFight createFight() {
        return new NasnasFight(this);
    }

    @Override
    public NasnasFight getFight() {
        return (NasnasFight) super.getFight();
    }

    @Override
    protected double getBaseHealth() {
        return BASE_HEALTH;
    }

    @Nullable
    public Entity getPrey() {
        int id = entityData.get(PREY);
        return id == 0 ? null : level().getEntity(id);
    }

    public void setPrey(@Nullable Entity prey) {
        entityData.set(PREY, prey == null ? 0 : prey.getId());
    }

    // Shape

    public boolean isFused() {
        return entityData.get(FUSED);
    }

    public void fuse() {
        entityData.set(FUSED, true);
    }

    /** Only a dark spot on the floor, or not even that. */
    public boolean isGone() {
        return getAction() == AnthaAction.SUNK || getAction() == AnthaAction.HIDDEN;
    }

    private EntityDimensions getSize() {
        return isGone() ? SPOT : isFused() ? WHOLE : HALF;
    }

    //? if >=1.21 {
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return getSize();
    }
    //?} else {
    /*@Override
    public EntityDimensions getDimensions(Pose pose) {
        return getSize();
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.85F;
    }
    *///?}

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (getBbHeight() != getSize().height/*? if >=1.21 {*/()/*?}*/) {
            refreshDimensions();
        }
    }

    // Fighting

    /** Gives players a moment to hit back. */
    public void rest(int ticks) {
        restUntil = level().getGameTime() + ticks;
    }

    /** Whether he can start another attack. */
    public boolean isReady() {
        LivingEntity target = getTarget();
        return !getFight().isEntering() && getAction() == AnthaAction.IDLE && onGround() && level().getGameTime() >= restUntil
                && target != null && target.isAlive();
    }

    @Override
    public boolean strike(LivingEntity target, AnthaAction attack) {
        return switch (attack) {
            case REACH -> hit(target, ModDamageTypes.NASNAS_ARM, ARM_DAMAGE);
            case PIN -> hit(target, ModDamageTypes.NASNAS_JATHOOM, JATHOOM_DAMAGE);
            case SWEEP -> hit(target, ModDamageTypes.NASNAS_FUSED, FUSED_DAMAGE);
            default -> hit(target, ModDamageTypes.NASNAS_ATTACK, SLASH_DAMAGE);
        };
    }

    /** Whether his claws, or his shadow's, reach someone. The side of a missing half is safe. */
    static boolean isSlashed(LivingEntity slasher, boolean half, LivingEntity target) {
        Vec3 offset = target.position().subtract(slasher.position());
        Vec3 front = Vec3.directionFromRotation(0, slasher.yBodyRot);
        double forward = offset.dot(front);
        double right = offset.dot(new Vec3(-front.z, 0, front.x));
        return Math.abs(offset.y) < SLASH_HEIGHT && offset.horizontalDistance() <= SLASH_REACH && forward > -0.5 && (!half || right < MISSING_SIDE);
    }

    /** On a pillar, for example. */
    public boolean isOutOfReach(LivingEntity target) {
        return target.getY() - getY() >= SLASH_HEIGHT;
    }

    /** Everyone in front of him is hit. */
    public void slash() {
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
        for (ServerPlayer player : getFight().fighters((ServerLevel) level())) {
            if (isSlashed(this, true, player) && strike(player, AnthaAction.SLASH)) {
                throwBack(player, position(), 0.5);
            }
        }
    }

    /** Away from a point, or towards the middle of the arena if that would end in the void. */
    public void throwBack(LivingEntity target, Vec3 from, double strength) {
        double push = strength * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (push <= 0) {
            return;
        }
        Vec3 away = target.position().subtract(from).multiply(1, 0, 1).normalize();
        if (!getFight().isInside(target.position().add(away.scale(push * 9)))) {
            away = getFight().getMiddle().subtract(target.position()).multiply(1, 0, 1).normalize();
        }
        target.setDeltaMovement(away.scale(push).add(0, 0.3, 0));
        target.hurtMarked = true;
    }

    /** Whether something comes from his right, which is the shadow's side once they are one. */
    public boolean isShadowSide(Vec3 from) {
        Vec3 offset = from.subtract(position()).multiply(1, 0, 1).normalize();
        Vec3 front = Vec3.directionFromRotation(0, yBodyRot);
        return offset.dot(new Vec3(-front.z, 0, front.x)) > 0.2;
    }

    @Override
    protected float getWeakness(DamageSource source) {
        return hitsShadow(source) ? SHADOW_SIDE_FACTOR : 1.0F;
    }

    private boolean hitsShadow(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        return isFused() && from != null && isShadowSide(from) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean shadow = hitsShadow(source);
        boolean hurt = super.hurt(source, amount);
        if (hurt && shadow && level() instanceof ServerLevel world) {
            Vec3 from = source.getSourcePosition();
            // It gives way like smoke.
            Vec3 side = position().add(from.subtract(position()).multiply(1, 0, 1).normalize().scale(0.6));
            world.sendParticles(ParticleTypes.LARGE_SMOKE, side.x, getY(0.5), side.z, 12, 0.2, 0.7, 0.2, 0.02);
            playSound(SoundEvents.VEX_HURT, 1.5F, 0.5F);
        }
        return hurt;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return isGone() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    // Dying

    @Override
    public void die(DamageSource source) {
        // He may have been a spot on the floor.
        setAction(AnthaAction.IDLE);
        setPrey(null);
        setNoGravity(false);
        noPhysics = false;
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (!(level() instanceof ServerLevel world)) {
            return;
        }
        double middle = getY() + HEIGHT * (isFused() ? FUSED_SCALE : 1.0F) / 2;
        if (deathTime < BURST_TICK) {
            world.sendParticles(ParticleTypes.FLAME, getX(), middle, getZ(), 6, 0.1, 0.9, 0.1, 0.06);
            if (deathTime % 5 == 1) {
                playSound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.8F + deathTime * 0.04F);
            }
        } else if (deathTime == BURST_TICK) {
            world.sendParticles(ParticleTypes.EXPLOSION, getX(), middle, getZ(), 3, 0.2, 0.8, 0.2, 0);
            world.sendParticles(ParticleTypes.FLAME, getX(), middle, getZ(), 60, 0.1, 0.9, 0.1, 0.18);
            world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), middle, getZ(), 40, 0.4, 0.9, 0.4, 0.06);
            playSound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 2.0F, 0.6F);
            playSound(SoundEvents.ENDERMAN_DEATH, 3.0F, 0.5F);
        } else if (deathTime == FALLEN_TICK) {
            world.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.1, getZ(), 20, 1.0, 0.05, 1.0, 0.03);
            playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0F, 0.6F);
        } else if (deathTime >= TAKEN_TICK) {
            world.sendParticles(VIOLET, getX(), getY() + 0.5, getZ(), 8, 0.8, 0.3, 0.8, 0);
        }
        if (deathTime >= DEATH_TICKS && !isRemoved()) {
            remove(RemovalReason.KILLED);
        }
    }

    /** Puts him somewhere else, next to a pillar if he would be inside it. */
    public void appearAt(Vec3 place) {
        setFlying(false);
        setDeltaMovement(Vec3.ZERO);
        Vec3 spot = getFight().findSpot(place);
        teleportTo(spot.x, spot.y, spot.z);
    }

    /** Sparks of his aura. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() || isDeadOrDying() || getAction() == AnthaAction.HIDDEN) {
            return;
        }
        if (getAction() == AnthaAction.SUNK) {
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.SMOKE, getRandomX(1.2), getY() + 0.1, getRandomZ(1.2), 0, 0.04, 0);
            }
            return;
        }
        Vec3 front = Vec3.directionFromRotation(0, yBodyRot);
        Vec3 left = new Vec3(front.z, 0, -front.x);
        for (int i = 0; i < 2; i++) {
            double side = random.nextDouble() * 1.6 - 0.8;
            Vec3 spot = position().add(left.scale(side)).add(front.scale(random.nextDouble() - 0.5)).add(0, random.nextDouble() * getBbHeight(), 0);
            level().addParticle(isFused() && side > 0 ? ParticleTypes.FLAME : VIOLET, spot.x, spot.y, spot.z, 0, 0.04, 0);
        }
    }

    /** His arm can be on the screen while he isn't. */
    /*? if >=26.1 {*//**//*?} else {*/@Override/*?}*/
    public AABB getBoundingBoxForCulling() {
        Entity prey = getPrey();
        AABB box = /*? if >=26.1 {*//*getBoundingBox()*//*?} else {*/super.getBoundingBoxForCulling()/*?}*/.inflate(3.0);
        return prey == null ? box : box.minmax(prey.getBoundingBox());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isGone() ? null : SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HUSK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    public SoundEvent getRoarSound() {
        return SoundEvents.WITCH_CELEBRATE;
    }
}
