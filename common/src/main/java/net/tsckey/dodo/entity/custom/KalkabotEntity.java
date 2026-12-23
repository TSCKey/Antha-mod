package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21 {
/*import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
*///?}
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaMeleeGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.KalkabotClingGoal;
import net.tsckey.dodo.entity.ai.KalkabotHatchGoal;
import net.tsckey.dodo.entity.ai.KalkabotPounceGoal;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Half hound, half spider, in a shell beside the ancient city. {@link KalkabotFight} runs the fight. */
public class KalkabotEntity extends SealedBossEntity {
    /** Damage before armor, the same on every difficulty. */
    private static final double BODY_ROOM_HEIGHT = 4.0;
    private static final int BODY_ROOM_TRIES = 32;
    public static final float BITE_DAMAGE = 16.0F;
    public static final float POUNCE_DAMAGE = 6.0F;
    public static final float TOXIN_DAMAGE = 29.0F;

    public static final double BASE_HEALTH = 500.0;
    public static final float WIDTH = 2.6F;
    public static final float HEIGHT = 2.2F;

    public static final DustParticleOptions TOXIN = new DustParticleOptions(new Vector3f(0.45F, 0.84F, 0.16F), 1.4F);

    /** Which way his back points: up on the floor, away from a wall or the ceiling he clings to. */
    private static final EntityDataAccessor<Direction> SURFACE = SynchedEntityData.defineId(KalkabotEntity.class, EntityDataSerializers.DIRECTION);

    // Client only: how he is turned, which takes him a moment to change.
    private final Quaternionf orientation = new Quaternionf();
    private final Quaternionf lastOrientation = new Quaternionf();
    private boolean oriented;

    public KalkabotEntity(EntityType<? extends KalkabotEntity> type, Level world) {
        super(type, world);
        xpReward = 150;
    }

    public static AttributeSupplier.Builder createKalkabotAttributes() {
        return createAnthaAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, BITE_DAMAGE);
    }

    /** Puts him in a new shell on top of his nest. */
    public static boolean enclose(ServerLevel world, BlockPos nest) {
        return new KalkabotEntity(ModEntities.KALKABOT, world).settle(world, nest);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new KalkabotHatchGoal(this));
        goalSelector.addGoal(1, new AnthaRoarGoal(this));
        goalSelector.addGoal(2, new AnthaExecutionGoal(this));
        goalSelector.addGoal(3, new KalkabotClingGoal(this));
        goalSelector.addGoal(4, new KalkabotPounceGoal(this));
        goalSelector.addGoal(5, new AnthaMeleeGoal(this, 0.0F));
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SURFACE, Direction.UP);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SURFACE, Direction.UP);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return ModEntities.KALKABOT_EYE_HEIGHT;
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }
    *///?}

    @Override
    protected AnthaFight createFight() {
        return new KalkabotFight(this);
    }

    @Override
    protected double getBaseHealth() {
        return BASE_HEALTH;
    }

    // The shell

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level() instanceof ServerLevel world && getFight().isAsleep() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            hitShell(world, source);
            return false;
        }
        return super.hurt(source, amount);
    }

    private void hitShell(ServerLevel world, DamageSource source) {
        boolean fits = source.getDirectEntity() instanceof AnthaStaffProjectileEntity staff && staff.getDisplayedStack().is(ModItems.Slayed_Staff);
        if (fits && world.getDifficulty() != Difficulty.PEACEFUL) {
            getFight().wake(world);
        } else if (source.getEntity() instanceof Player player) {
            player.displayClientMessage(Component.translatable(fits ? "entity.antha.kalkabot.peaceful" : "entity.antha.kalkabot.shelled"), true);
            playSound(SoundEvents.SHULKER_HURT_CLOSED, 1.5F, 0.6F);
        }
    }

    /** Tells players what the shell needs when they try to open it by hand. */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        // With a staff in hand they are about to throw it.
        if (getAction() != AnthaAction.SHELLED || player.getItemInHand(hand).getItem() instanceof AnthaStaff) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide() && hand == InteractionHand.MAIN_HAND) {
            player.displayClientMessage(Component.translatable("entity.antha.kalkabot.shelled"), true);
        }
        return InteractionResult.PASS;
    }

    // Moving

    public Direction getSurface() {
        return entityData.get(SURFACE);
    }

    public void setSurface(Direction surface) {
        entityData.set(SURFACE, surface);
    }

    public Vec3 getCenter() {
        return position().add(0, HEIGHT / 2, 0);
    }

    /** Back on the ground means back on his feet. */
    @Override
    public void setFlying(boolean flying) {
        super.setFlying(flying);
        if (!flying) {
            setSurface(Direction.UP);
        }
    }

    /** His own webs don't slow him down. */
    @Override
    public void makeStuckInBlock(BlockState state, Vec3 slowdown) {
        if (!state.is(Blocks.COBWEB)) {
            super.makeStuckInBlock(state, slowdown);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            lastOrientation.set(orientation);
            orientation.slerp(findOrientation(), oriented ? 0.35F : 1.0F);
            if (!oriented) {
                lastOrientation.set(orientation);
                oriented = true;
            }
        }
    }

    /** Client only. Turns a model that stands upright and looks north. */
    public Quaternionf getOrientation(float tickDelta) {
        return new Quaternionf(lastOrientation).slerp(orientation, tickDelta);
    }

    private Quaternionf findOrientation() {
        Direction surface = getSurface();
        if (surface == Direction.UP) {
            return new Quaternionf().rotationY((180.0F - yBodyRot) * Mth.DEG_TO_RAD);
        }
        Vec3 up = Vec3.atLowerCornerOf(surface.getNormal());
        Vec3 front = flatten(getWatched(), up);
        if (front.lengthSqr() < 0.01) {
            front = flatten(surface.getAxis().isVertical() ? Vec3.directionFromRotation(0, yBodyRot) : new Vec3(0, -1, 0), up);
        }
        front = front.normalize();
        Vec3 right = front.cross(up);
        return new Quaternionf().setFromNormalized(new Matrix3f(right.toVector3f(), up.toVector3f(), front.scale(-1).toVector3f()));
    }

    private static Vec3 flatten(Vec3 direction, Vec3 up) {
        return direction.subtract(up.scale(direction.dot(up)));
    }

    /** From his middle to the player he is after. */
    private Vec3 getWatched() {
        Entity prey = getPrey();
        return prey == null ? Vec3.ZERO : prey.getEyePosition().subtract(getCenter());
    }

    /** How far he has to look away from the wall or ceiling to see his prey, in radians. */
    public float getLookAway() {
        Vec3 up = Vec3.atLowerCornerOf(getSurface().getNormal());
        return (float) Math.asin(Mth.clamp(getWatched().normalize().dot(up), -1.0, 1.0));
    }

    /** His legs reach far out of his box. */
    /*? if >=26.1 {*//**//*?} else {*/@Override/*?}*/
    public AABB getBoundingBoxForCulling() {
        return /*? if >=26.1 {*//*getBoundingBox()*//*?} else {*/super.getBoundingBoxForCulling()/*?}*/.inflate(2.0);
    }

    // Fighting

    @Override
    public boolean strike(LivingEntity target, AnthaAction attack) {
        playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1.5F, 0.7F);
        return hit(target, ModDamageTypes.KALKABOT_BITE, BITE_DAMAGE);
    }

    /** He is often out of reach, so bows help. */
    @Override
    protected boolean ignoresRanged() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    /** A little away from the wall or ceiling he died on, so that he can fall. */
    @Override
    protected void leaveBody(ServerLevel world) {
        KalkabotBodyEntity body = new KalkabotBodyEntity(ModEntities.KALKABOT_BODY, world);
        Vec3 deck = getFight().getDeck();
        Vec3 place = position();
        // His body is wider than the gaps in a bumpy wall, but there is room towards the middle of the nest.
        Vec3 away = deck.add(0, BODY_ROOM_HEIGHT, 0).subtract(place).normalize().scale(0.25);
        for (int i = 0; i < BODY_ROOM_TRIES && !fits(world, body, place); i++) {
            place = place.add(away);
        }
        body.slideTo(deck);
        BossBodyEntity.leave(world, this, body, fits(world, body, place) ? place : deck);
    }

    private static boolean fits(ServerLevel world, Entity entity, Vec3 place) {
        return world.noCollision(entity, entity.getType().getDimensions().makeBoundingBox(place));
    }

    /** Toxin drips from his jaw. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide() && !isDeadOrDying() && getAction() != AnthaAction.SHELLED && random.nextInt(4) == 0) {
            Vec3 jaw = new Vec3(getOrientation(1.0F).transform(new Vector3f((random.nextFloat() - 0.5F) * 0.5F, -0.2F, -1.7F))).add(getCenter());
            level().addParticle(ParticleTypes.ITEM_SLIME, jaw.x, jaw.y, jaw.z, 0, 0, 0);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.SPIDER_STEP, 0.6F, 0.6F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getFight().isAsleep() ? SoundEvents.SCULK_BLOCK_CHARGE : SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public SoundEvent getRoarSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8F;
    }
}
