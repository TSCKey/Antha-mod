package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.block.BossSealBlockEntity;
import org.jetbrains.annotations.Nullable;

/** A boss who sleeps on a seal until he is woken, and leaves a body behind. {@link SealedFight} runs the fight. */
public abstract class SealedBossEntity extends AnthaEntity {
    /** Who he is reaching for, holding or watching; 0 for nobody. */
    private static final EntityDataAccessor<Integer> PREY = SynchedEntityData.defineId(SealedBossEntity.class, EntityDataSerializers.INT);

    public SealedBossEntity(EntityType<? extends SealedBossEntity> type, Level world) {
        super(type, world);
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PREY, 0);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PREY, 0);
    }
    *///?}

    @Override
    public SealedFight getFight() {
        return (SealedFight) super.getFight();
    }

    /** Puts him to sleep on top of his seal. */
    protected boolean settle(ServerLevel world, BlockPos seal) {
        Vec3 pos = Vec3.atBottomCenterOf(seal.above());
        moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        setAction(getFight().getSleepAction());
        getFight().claim(world, seal);
        return world.addFreshEntity(this);
    }

    @Nullable
    public Entity getPrey() {
        int id = entityData.get(PREY);
        return id == 0 ? null : level().getEntity(id);
    }

    public void setPrey(@Nullable Entity prey) {
        entityData.set(PREY, prey == null ? 0 : prey.getId());
    }

    protected abstract void leaveBody(ServerLevel world);

    /** Instead of tipping over and vanishing, he leaves a body, which shows him falling. */
    @Override
    protected void tickDeath() {
        if (level() instanceof ServerLevel world && !isRemoved()) {
            leaveBody(world);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        boolean first = !isRemoved();
        BlockPos home = getFight().getHome();
        super.remove(reason);
        // His seal brings a new one: later if he was beaten, at once if he just disappeared.
        if (first && reason.shouldDestroy() && home != null && level() instanceof ServerLevel world && world.isLoaded(home)
                && world.getBlockEntity(home) instanceof BossSealBlockEntity seal) {
            seal.release(world, isDeadOrDying() ? BossSealBlockEntity.RETURN_TICKS : 0);
        }
    }

    // Peaceful only puts him back to sleep. Newer versions ask for the entity's type instead, see ModEntities.
    //? if <26.1 {
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }
    //?}
}
