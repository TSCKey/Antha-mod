package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.MirajBurrowGoal;
import net.tsckey.dodo.entity.ai.MirajChargeGoal;
import net.tsckey.dodo.entity.ai.MirajDiveGoal;
import net.tsckey.dodo.entity.ai.MirajHuntGoal;
import net.tsckey.dodo.entity.ai.MirajWakeGoal;

/** A harmless hare on Dragon Island, until it is fed. {@link MirajFight} runs the fight. */
public class MirajEntity extends SealedBossEntity {
    /** Damage before armor, the same on every difficulty. */
    public static final float DASH_DAMAGE = 18.0F;
    public static final float KICK_DAMAGE = 20.0F;
    public static final float CHARGE_DAMAGE = 26.0F;
    public static final float BURROW_DAMAGE = 24.0F;
    public static final float DIVE_DAMAGE = 30.0F;
    /** While his horn is stuck. */
    private static final float STUCK_FACTOR = 1.5F;

    public static final double BASE_HEALTH = 650.0;
    public static final float WIDTH = 2.0F;
    public static final float HEIGHT = 3.2F;
    private static final EntityDimensions BEAST = size(WIDTH, HEIGHT, 2.9F);
    private static final EntityDimensions HARE = size(0.45F, 0.6F, 0.5F);
    private static final EntityDimensions MOUND = size(1.2F, 0.5F, 0.4F);

    /** The world time from which he may attack again. */
    private long restUntil;

    public MirajEntity(EntityType<? extends MirajEntity> type, Level world) {
        super(type, world);
        xpReward = 200;
    }

    private static EntityDimensions size(float width, float height, float eyes) {
        return EntityDimensions.scalable(width, height)/*? if >=1.21 {*/.withEyeHeight(eyes)/*?}*/;
    }

    public static AttributeSupplier.Builder createMirajAttributes() {
        return createAnthaAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, DASH_DAMAGE);
    }

    /** Puts a hare on top of its burrow. */
    public static boolean nestle(ServerLevel world, BlockPos burrow) {
        return new MirajEntity(ModEntities.MIRAJ, world).settle(world, burrow);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new MirajWakeGoal(this));
        goalSelector.addGoal(1, new AnthaRoarGoal(this));
        goalSelector.addGoal(2, new AnthaExecutionGoal(this));
        goalSelector.addGoal(3, new MirajDiveGoal(this));
        goalSelector.addGoal(4, new MirajBurrowGoal(this));
        goalSelector.addGoal(5, new MirajChargeGoal(this));
        goalSelector.addGoal(6, new MirajHuntGoal(this));
    }

    @Override
    protected AnthaFight createFight() {
        return new MirajFight(this);
    }

    @Override
    public MirajFight getFight() {
        return (MirajFight) super.getFight();
    }

    @Override
    protected double getBaseHealth() {
        return BASE_HEALTH;
    }

    // Hare and beast

    /** A goal that is called off by the end of the fight can't turn the hare back into the beast. */
    @Override
    public void setAction(AnthaAction action) {
        super.setAction(getFight().isAsleep() ? AnthaAction.HARE : action);
    }

    public boolean isHare() {
        return getAction() == AnthaAction.HARE || getAction() == AnthaAction.EAT;
    }

    public boolean isBurrowed() {
        return getAction() == AnthaAction.BURROW;
    }

    private EntityDimensions getSize() {
        return isHare() ? HARE : isBurrowed() ? MOUND : BEAST;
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
        return dimensions.height * 0.9F;
    }
    *///?}

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (getBbHeight() != getSize().height/*? if >=1.21 {*/()/*?}*/) {
            refreshDimensions();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getAction() != AnthaAction.HARE) {
            return super.mobInteract(player, hand);
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean carrot = stack.is(Items.GOLDEN_CARROT);
        if (!carrot && (hand == InteractionHand.OFF_HAND || player.getOffhandItem().is(Items.GOLDEN_CARROT))) {
            return super.mobInteract(player, hand);
        }
        if (!(level() instanceof ServerLevel world)) {
            return InteractionResult.SUCCESS;
        }
        boolean peaceful = carrot && world.getDifficulty() == Difficulty.PEACEFUL;
        if (!carrot || peaceful) {
            player.displayClientMessage(Component.translatable(peaceful ? "entity.antha.miraj.peaceful" : "entity.antha.miraj.hungry"), true);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        getFight().wake(world);
        return InteractionResult.SUCCESS;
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
            case KICK -> hit(target, ModDamageTypes.MIRAJ_ATTACK, KICK_DAMAGE);
            case CHARGE -> hit(target, ModDamageTypes.MIRAJ_CHARGE, CHARGE_DAMAGE);
            case BURST -> hit(target, ModDamageTypes.MIRAJ_BURROW, BURROW_DAMAGE);
            case DIVE -> hit(target, ModDamageTypes.MIRAJ_DIVE, DIVE_DAMAGE);
            default -> hit(target, ModDamageTypes.MIRAJ_ATTACK, DASH_DAMAGE);
        };
    }

    /** Strikes everyone around a point and throws them back. */
    public void strikeAround(Vec3 point, double radius, AnthaAction attack, double strength) {
        for (var player : getFight().fighters((ServerLevel) level())) {
            Vec3 offset = player.position().subtract(point);
            if (offset.horizontalDistance() <= radius && Math.abs(offset.y) <= 3.0 && strike(player, attack)) {
                throwBack(player, strength);
            }
        }
    }

    /** Away from him, or towards the middle of the island if that would end at its rim. */
    public void throwBack(LivingEntity target, double strength) {
        Vec3 away = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        double push = strength * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (push > 0) {
            target.setDeltaMovement(getFight().keepOnIsland(target.position(), away, push).add(0, 0.35, 0));
            target.hurtMarked = true;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, getAction() == AnthaAction.STUCK ? amount * STUCK_FACTOR : amount);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return isBurrowed() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    /** Ends a move that ignored blocks, next to them if he came down inside some. */
    public void land(Vec3 place) {
        ServerLevel world = (ServerLevel) level();
        setFlying(false);
        setDeltaMovement(Vec3.ZERO);
        Vec3 deck = getFight().getDeck();
        Vec3 spot = getFight().keepInside(place);
        Vec3 step = deck.subtract(spot).multiply(1, 0, 1).normalize().scale(0.5);
        for (int i = 0; i < 20 && !world.noCollision(this, BEAST.makeBoundingBox(spot)); i++) {
            spot = spot.add(step);
        }
        if (!spot.equals(position())) {
            teleportTo(spot.x, spot.y, spot.z);
        }
    }

    /** His body bursts. The parts land around a place on the island where players can walk. */
    @Override
    protected void leaveBody(ServerLevel world) {
        MirajBodyEntity.scatter(world, this);
    }

    /** End stone breaks above him while he digs. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide() || isDeadOrDying()) {
            return;
        }
        if (isBurrowed() || getAction() == AnthaAction.DIG) {
            BlockParticleOption stone = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState());
            for (int i = 0; i < 6; i++) {
                level().addParticle(stone, getRandomX(1.0), getY() + 0.3, getRandomZ(1.0), 0, 0.3, 0);
            }
        }
    }

    /** His horn and ears reach far out of his box. */
    /*? if >=26.1 {*//**//*?} else {*/@Override/*?}*/
    public AABB getBoundingBoxForCulling() {
        return /*? if >=26.1 {*//*getBoundingBox()*//*?} else {*/super.getBoundingBoxForCulling()/*?}*/.inflate(3.0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isHare() ? SoundEvents.RABBIT_AMBIENT : SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    public SoundEvent getRoarSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return isHare() ? 1.0F : super.getVoicePitch() * 0.75F;
    }

    /** What he does isn't saved. Without this he would be the beast for a moment. */
    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        setAction(AnthaAction.IDLE);
    }
}
