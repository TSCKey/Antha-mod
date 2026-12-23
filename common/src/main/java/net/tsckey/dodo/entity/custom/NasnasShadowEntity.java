package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The Nasnas' shadow, al-jathoom, during the fight. It repeats his slashes from the other side of whoever he aimed at.
 * After he has traded places with it, it looks like him for a while, apart from its eye.
 */
public class NasnasShadowEntity extends Mob implements FightHelper {
    /** How long after him it slashes. */
    public static final int DELAY = 20;
    /** Out of the floor, and back into it. */
    public static final int RISE_TICKS = 8;
    public static final int SINK_TICKS = 10;
    /** From raising its claws until they hit, as with him. */
    public static final int SLASH_HIT_TICK = 10;
    private static final int SLASH_TICKS = 18;
    /** How far from its target it keeps when it plays him. */
    private static final double MIRROR_DISTANCE = 3.0;
    private static final double SPEED = 0.42;

    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(NasnasShadowEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DISGUISED = SynchedEntityData.defineId(NasnasShadowEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private UUID owner;
    /** Not known anymore after a restart, but then the fight is over anyway. */
    @Nullable
    private NasnasEntity nasnas;
    private int actionTicks;
    /** Ticks until its claws hit, or 0 if it has nothing to answer. */
    private int answerIn;
    private Vec3 aim = Vec3.ZERO;
    private int disguiseTicks;

    public NasnasShadowEntity(EntityType<? extends NasnasShadowEntity> type, Level world) {
        super(type, world);
        noPhysics = true;
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createShadowAttributes() {
        return createMobAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    static NasnasShadowEntity appear(ServerLevel world, NasnasEntity nasnas, Vec3 spot) {
        NasnasShadowEntity shadow = new NasnasShadowEntity(ModEntities.NASNAS_SHADOW, world);
        shadow.nasnas = nasnas;
        shadow.setOwner(nasnas);
        shadow.moveTo(spot.x, spot.y, spot.z, 0.0F, 0.0F);
        shadow.turnTowards(nasnas.position());
        shadow.setAction(AnthaAction.APPEAR);
        world.addFreshEntity(shadow);
        shadow.playSound(SoundEvents.VEX_CHARGE, 1.5F, 0.5F);
        return shadow;
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, AnthaAction.APPEAR.ordinal());
        builder.define(DISGUISED, false);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACTION, AnthaAction.APPEAR.ordinal());
        entityData.define(DISGUISED, false);
    }
    *///?}

    public AnthaAction getAction() {
        return AnthaAction.byId(entityData.get(ACTION));
    }

    private void setAction(AnthaAction action) {
        entityData.set(ACTION, action.ordinal());
        actionTicks = 0;
    }

    /** On both sides. */
    public int getActionTicks() {
        return actionTicks;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (ACTION.equals(data) && level().isClientSide()) {
            actionTicks = 0;
        }
    }

    /** Whether it looks like him. */
    public boolean isDisguised() {
        return entityData.get(DISGUISED);
    }

    @Override
    public void tick() {
        super.tick();
        actionTicks++;
        if (level().isClientSide() && getAction() != AnthaAction.SINK) {
            level().addParticle(ParticleTypes.SMOKE, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, 0.03, 0);
        }
    }

    // What it does. NasnasFight tells it when.

    /** Slashes at a place in a second. */
    void answer(Vec3 place) {
        aim = place;
        answerIn = DELAY;
    }

    void disguise(int ticks) {
        disguiseTicks = ticks;
        entityData.set(DISGUISED, true);
        setAction(AnthaAction.IDLE);
    }

    /** Back into the floor. */
    void leave() {
        answerIn = 0;
        disguiseTicks = 0;
        if (getAction() != AnthaAction.SINK) {
            setAction(AnthaAction.SINK);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (nasnas == null || !nasnas.isAlive()) {
            vanish();
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        if (getAction() == AnthaAction.SINK) {
            if (actionTicks >= SINK_TICKS) {
                discard();
            }
            return;
        }
        if (disguiseTicks > 0 && --disguiseTicks == 0) {
            leave();
            return;
        }
        if (answerIn > 0) {
            prepare();
        } else if (getAction() == AnthaAction.SLASH) {
            if (actionTicks >= SLASH_TICKS) {
                if (isDisguised()) {
                    setAction(AnthaAction.IDLE);
                } else {
                    leave();
                }
            }
        } else if (isDisguised()) {
            mirror();
        }
    }

    private void prepare() {
        answerIn--;
        if (answerIn > SLASH_HIT_TICK) {
            if (isDisguised()) {
                mirror();
            }
            return;
        }
        if (answerIn == SLASH_HIT_TICK) {
            turnTowards(aim);
            setAction(AnthaAction.SLASH);
            playSound(SoundEvents.VEX_AMBIENT, 1.5F, 0.5F);
        }
        if (answerIn == 0) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
            for (ServerPlayer player : nasnas.getFight().fighters((ServerLevel) level())) {
                if (NasnasEntity.isSlashed(this, isDisguised(), player)
                        && player.hurt(ModDamageTypes.of(level(), ModDamageTypes.NASNAS_SHADOW, this), NasnasEntity.SLASH_DAMAGE)) {
                    nasnas.throwBack(player, position(), 0.5);
                }
            }
        }
    }

    /** Hops along on the other side of whoever he is after. */
    private void mirror() {
        LivingEntity target = nasnas.getTarget();
        if (target == null) {
            return;
        }
        turnTowards(target.position());
        Vec3 away = target.position().subtract(nasnas.position()).multiply(1, 0, 1);
        double distance = Math.max(MIRROR_DISTANCE, away.length());
        Vec3 place = nasnas.getFight().keepInside(target.position().add(away.normalize().scale(distance)));
        Vec3 way = new Vec3(place.x - getX(), 0, place.z - getZ());
        double floor = nasnas.getFight().getMiddle().y;
        boolean hopping = getAction() == AnthaAction.HOP;
        if (way.length() < 1.0 && !hopping) {
            return;
        }
        if (!hopping || actionTicks >= 8) {
            if (way.length() < 1.0) {
                setAction(AnthaAction.IDLE);
                setPos(getX(), floor, getZ());
                return;
            }
            setAction(AnthaAction.HOP);
            playSound(SoundEvents.HUSK_STEP, 1.0F, 0.6F);
        }
        double height = Math.sin(Math.min(1.0, (actionTicks + 1) / 8.0) * Math.PI) * 0.9;
        Vec3 step = way.length() > SPEED ? way.normalize().scale(SPEED) : way;
        setDeltaMovement(step.x, floor + height - getY(), step.z);
    }

    private void turnTowards(Vec3 point) {
        float yaw = (float) (Mth.atan2(point.z - getZ(), point.x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    /** Weapons go right through it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(/*? if >=26.1 {*//*serverWorld, *//*?}*/source)) {
            return false;
        }
        if (level() instanceof ServerLevel world && source.getEntity() != null) {
            world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.55), getZ(), 14, 0.25, 0.6, 0.25, 0.02);
            playSound(SoundEvents.VEX_AMBIENT, 1.5F, 0.6F);
        }
        return false;
    }

    /** Only the end of the fight, or a command, gets rid of it. */
    @Override
    public void kill(/*? if >=26.1 {*//*ServerLevel serverWorld*//*?}*/) {
        discard();
    }

    /** It blocks like his own attacks: the shield is on cooldown afterwards. */
    @Override
    /*? if >=26.1 {*//*public float getSecondsToDisableBlocking()*//*?} else {*/public boolean canDisableShield()/*?}*/ {
        return /*? if >=26.1 {*//*5.0F*//*?} else {*/true/*?}*/;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Nullable
    @Override
    public UUID getBoss() {
        return owner;
    }

    @Override
    public void setBoss(@Nullable UUID boss) {
        owner = boss;
    }
}
