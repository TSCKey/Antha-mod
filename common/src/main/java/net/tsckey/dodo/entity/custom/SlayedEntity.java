package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21 {
/*import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
*///?}
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.block.SlayedSealBlockEntity;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.AnthaChargeGoal;
import net.tsckey.dodo.entity.ai.AnthaExecutionGoal;
import net.tsckey.dodo.entity.ai.AnthaMeleeGoal;
import net.tsckey.dodo.entity.ai.AnthaRoarGoal;
import net.tsckey.dodo.entity.ai.SlayedBeamGoal;
import net.tsckey.dodo.entity.ai.SlayedPullGoal;
import net.tsckey.dodo.entity.ai.SlayedWakeGoal;
import net.tsckey.dodo.item.ModItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** What is left of Antha: flayed, burning and chained up in the Nether. {@link SlayedFight} runs the fight. */
public class SlayedEntity extends AnthaEntity {
    /** Damage before armor, the same on every difficulty. */
    public static final float PUNCH_DAMAGE = 18.0F;
    public static final float KICK_DAMAGE = 20.0F;
    public static final float CHARGE_DAMAGE = 25.0F;
    public static final float SQUEEZE_DAMAGE = 8.0F;
    public static final float BEAM_DAMAGE = 29.0F;

    public static final double BASE_HEALTH = 300.0;
    private static final int BURN_SECONDS = 4;
    /** Where the beam leaves his eye, above his feet and in front of them. */
    private static final double BEAM_HEIGHT = 3.5;
    private static final double BEAM_FORWARD = 1.0;

    /** Who his chain is reaching for or holding; 0 for nobody. Clients draw the chain. */
    private static final EntityDataAccessor<Integer> PREY = SynchedEntityData.defineId(SlayedEntity.class, EntityDataSerializers.INT);
    /** Where his gaze ends, measured from his feet. */
    private static final EntityDataAccessor<Vector3f> GAZE = SynchedEntityData.defineId(SlayedEntity.class, EntityDataSerializers.VECTOR3);

    public SlayedEntity(EntityType<? extends SlayedEntity> type, Level world) {
        super(type, world);
        xpReward = 100;
    }

    public static AttributeSupplier.Builder createSlayedAttributes() {
        return createAnthaAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, PUNCH_DAMAGE);
    }

    /** Puts him in his chains on top of a block. */
    public static boolean chainUp(ServerLevel world, BlockPos seal) {
        SlayedEntity slayed = new SlayedEntity(ModEntities.SLAYED, world);
        Vec3 pos = Vec3.atBottomCenterOf(seal.above());
        slayed.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        slayed.setAction(AnthaAction.CHAINED);
        slayed.getFight().claim(world, seal);
        return world.addFreshEntity(slayed);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SlayedWakeGoal(this));
        goalSelector.addGoal(1, new AnthaRoarGoal(this));
        goalSelector.addGoal(2, new AnthaExecutionGoal(this));
        goalSelector.addGoal(3, new SlayedBeamGoal(this));
        goalSelector.addGoal(4, new SlayedPullGoal(this));
        goalSelector.addGoal(5, new AnthaChargeGoal(this));
        goalSelector.addGoal(6, new AnthaMeleeGoal(this));
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PREY, 0);
        builder.define(GAZE, new Vector3f());
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PREY, 0);
        entityData.define(GAZE, new Vector3f());
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return ModEntities.SLAYED_EYE_HEIGHT;
    }
    *///?}

    @Override
    protected AnthaFight createFight() {
        return new SlayedFight(this);
    }

    @Override
    public SlayedFight getFight() {
        return (SlayedFight) super.getFight();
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

    public Vec3 getGaze() {
        return new Vec3(entityData.get(GAZE));
    }

    public void setGaze(Vec3 end) {
        entityData.set(GAZE, end.subtract(position()).toVector3f());
    }

    public Vec3 getBeamStart() {
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(BEAM_FORWARD)).add(0, BEAM_HEIGHT, 0);
    }

    @Override
    public boolean strike(LivingEntity target, AnthaAction attack) {
        boolean landed = hit(target, ModDamageTypes.SLAYED_ATTACK, switch (attack) {
            case KICK -> KICK_DAMAGE;
            case CHARGE -> CHARGE_DAMAGE;
            default -> PUNCH_DAMAGE;
        });
        if (landed) {
            ModDamageTypes.burn(target, BURN_SECONDS);
        }
        return landed;
    }

    /** Instead of tipping over and vanishing, he leaves a body, which shows him falling. */
    @Override
    protected void tickDeath() {
        if (level() instanceof ServerLevel world && !isRemoved()) {
            SlayedBodyEntity.leave(world, this);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean core = stack.is(ModItems.Antha_Core);
        if (!core && (hand == InteractionHand.OFF_HAND || player.getOffhandItem().is(ModItems.Antha_Core))) {
            return super.mobInteract(player, hand);
        }
        if (!(level() instanceof ServerLevel world)) {
            return core || getAction() == AnthaAction.CHAINED ? InteractionResult.SUCCESS : super.mobInteract(player, hand);
        }
        if (!getFight().isChained()) {
            return super.mobInteract(player, hand);
        }
        if (!core) {
            player.displayClientMessage(Component.translatable("entity.antha.slayed.chained"), true);
            return InteractionResult.CONSUME;
        }
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            player.displayClientMessage(Component.translatable("entity.antha.slayed.peaceful"), true);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        getFight().wake(world);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void remove(RemovalReason reason) {
        boolean first = !isRemoved();
        BlockPos home = getFight().getHome();
        super.remove(reason);
        // His seal puts a new one in chains: later if he was beaten, at once if he just disappeared.
        if (first && reason.shouldDestroy() && home != null && level() instanceof ServerLevel world && world.isLoaded(home)
                && world.getBlockEntity(home) instanceof SlayedSealBlockEntity seal) {
            seal.release(world, isDeadOrDying() ? SlayedSealBlockEntity.RETURN_TICKS : 0);
        }
    }

    /** Peaceful only puts him back in his chains. */
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    /** Embers from his open chest and, when he runs, from his legs. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide || isDeadOrDying()) {
            return;
        }
        boolean chained = getAction() == AnthaAction.CHAINED;
        boolean charging = getAction() == AnthaAction.CHARGE;
        for (int i = 0; i < (charging ? 8 : 1); i++) {
            if (!charging && random.nextInt(3) != 0) {
                continue;
            }
            double height = charging ? random.nextDouble() * 3.0 : chained ? 1.1 : 2.1;
            Vec3 front = Vec3.directionFromRotation(0, yBodyRot).scale(charging ? -0.4 : 0.5);
            level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME,
                    getX() + front.x + (random.nextDouble() - 0.5) * 0.8, getY() + height + random.nextDouble() * 0.5,
                    getZ() + front.z + (random.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getFight().isChained() ? SoundEvents.CHAIN_STEP : super.getAmbientSound();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75F;
    }
}
