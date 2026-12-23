package net.tsckey.dodo.entity.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import org.jetbrains.annotations.Nullable;

/** Al-jathoom, as he comes for one sleeper. BedScene and Nightmare say what he does, and the sleeper's game shows it to them. */
public class JathoomEntity extends Entity {
    private static final EntityDataAccessor<Integer> VICTIM = SynchedEntityData.defineId(JathoomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SCENE = SynchedEntityData.defineId(JathoomEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SKIPPABLE = SynchedEntityData.defineId(JathoomEntity.class, EntityDataSerializers.BOOLEAN);

    /** Server only. */
    @Nullable
    private ServerPlayer victim;
    /** Client only: how long the current scene has been going on. */
    private int sceneTicks;

    public JathoomEntity(EntityType<? extends JathoomEntity> type, Level world) {
        super(type, world);
        noPhysics = true;
        setNoGravity(true);
    }

    public static JathoomEntity appear(ServerLevel world, Vec3 spot, ServerPlayer victim, Scene scene, boolean skippable) {
        JathoomEntity jathoom = new JathoomEntity(ModEntities.JATHOOM, world);
        jathoom.victim = victim;
        jathoom.entityData.set(VICTIM, victim.getId());
        jathoom.entityData.set(SCENE, scene.ordinal());
        jathoom.entityData.set(SKIPPABLE, skippable);
        jathoom.moveTo(spot.x, spot.y, spot.z);
        world.addFreshEntity(jathoom);
        return jathoom;
    }

    /** He is never seen walking: he is just somewhere else, facing his victim. */
    @Override
    public void moveTo(double x, double y, double z) {
        float yaw = getYRot();
        if (victim != null) {
            Vec3 way = victim.position().subtract(x, y, z);
            yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
        }
        moveTo(x, y, z, yaw, 0.0F);
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VICTIM, 0);
        builder.define(SCENE, 0);
        builder.define(SKIPPABLE, false);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        entityData.define(VICTIM, 0);
        entityData.define(SCENE, 0);
        entityData.define(SKIPPABLE, false);
    }
    *///?}

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (SCENE.equals(data)) {
            sceneTicks = 0;
        }
    }

    @Override
    public void tick() {
        super.tick();
        sceneTicks++;
        if (!level().isClientSide() && (victim == null || victim.isRemoved() || victim.hasDisconnected())) {
            discard();
        }
    }

    public boolean isAfter(Entity entity) {
        return entityData.get(VICTIM) == entity.getId();
    }

    public Scene getScene() {
        return Scene.values()[Mth.clamp(entityData.get(SCENE), 0, Scene.values().length - 1)];
    }

    public void setScene(Scene scene) {
        entityData.set(SCENE, scene.ordinal());
    }

    public int getSceneTicks() {
        return sceneTicks;
    }

    public boolean isSkippable() {
        return entityData.get(SKIPPABLE);
    }

    //? if >=26.1 {
    /*@Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        return false;
    }
    *///?} else {
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }
    //?}

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }

    /** The moments from the bed to Iram. */
    public enum Scene {
        /** Two eyes in a dark corner. */
        EYES,
        /** Beside the bed. */
        STAND,
        /** His hand closes over the sleeper's view. */
        HAND,
        /** He sinks into a hole and drags the sleeper along. */
        SINK,
        /** Both fall through the void. */
        FALL,
        /** He found nothing, and closes his eyes. */
        LEAVE
    }
}
