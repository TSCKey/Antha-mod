package net.tsckey.dodo.entity.custom;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.ai.AnthaGoatRamGoal;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** One of Antha's helpers. It looks like a goat, but only rams players, and lasts as long as the fight. */
public class AnthaGoatEntity extends GoatEntity {
    /** Time for Antha to load as well after the world is opened. */
    private static final int OWNER_GRACE_TICKS = 40;

    @Nullable
    private UUID owner;

    public AnthaGoatEntity(EntityType<? extends GoatEntity> type, World world) {
        super(type, world);
        setPersistent();
    }

    /** Vanilla goats are driven by their brain. This one uses goals instead, so the brain stays empty. */
    @Override
    protected Brain.Profile<GoatEntity> createBrainProfile() {
        return Brain.createProfile(MEMORY_MODULES, ImmutableList.of());
    }

    @Override
    protected Brain<?> deserializeBrain(Dynamic<?> dynamic) {
        return createBrainProfile().deserialize(dynamic);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new AnthaGoatRamGoal(this));
        goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
        goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    public void setOwner(AnthaEntity antha) {
        owner = antha.getUuid();
    }

    public boolean isOwnedBy(AnthaEntity antha) {
        return antha.getUuid().equals(owner);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (owner != null && age > OWNER_GRACE_TICKS
                && !(((ServerWorld) getWorld()).getEntity(owner) instanceof AnthaEntity antha && antha.isAlive())) {
            vanish();
        }
    }

    public void vanish() {
        if (getWorld() instanceof ServerWorld world) {
            world.spawnParticles(ParticleTypes.CLOUD, getX(), getBodyY(0.5), getZ(), 15, 0.4, 0.4, 0.4, 0.02);
        }
        discard();
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        return ActionResult.PASS;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public GoatEntity createChild(ServerWorld world, PassiveEntity other) {
        return null;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean dropHorn() {
        return false;
    }

    @Override
    protected int getXpToDrop() {
        return 0;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (owner != null) {
            nbt.putUuid("Owner", owner);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        owner = nbt.containsUuid("Owner") ? nbt.getUuid("Owner") : null;
    }
}
