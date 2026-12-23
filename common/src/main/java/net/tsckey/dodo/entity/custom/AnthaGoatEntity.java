package net.tsckey.dodo.entity.custom;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.entity.ai.AnthaGoatRamGoal;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** One of Antha's helpers. It looks like a goat, but only rams players, and lasts as long as the fight. */
public class AnthaGoatEntity extends Goat implements FightHelper {
    @Nullable
    private UUID owner;

    public AnthaGoatEntity(EntityType<? extends Goat> type, Level world) {
        super(type, world);
        setPersistenceRequired();
    }

    /** Vanilla goats are driven by their brain. This one uses goals instead, so the brain stays empty. */
    //? if >=26.1 {
    /*@Override
    protected Brain<Goat> makeBrain(Brain.Packed packed) {
        return Brain.<Goat>provider(java.util.List.of()).makeBrain(this, packed);
    }
    *///?} else {
    @Override
    protected Brain.Provider<Goat> brainProvider() {
        return Brain.provider(MEMORY_TYPES, ImmutableList.of());
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> dynamic) {
        return brainProvider().makeBrain(dynamic);
    }
    //?}

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AnthaGoatRamGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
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

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        vanishIfAlone();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public Goat getBreedOffspring(ServerLevel world, AgeableMob other) {
        return null;
    }

    @Override
    public boolean canBeLeashed(/*? if <1.21 {*//*Player player*//*?}*/) {
        return false;
    }

    @Override
    public boolean dropHorn() {
        return false;
    }

    @Override
    /*? if >=26.1 {*//*protected int getBaseExperienceReward(net.minecraft.server.level.ServerLevel world)*//*?} elif >=1.21 {*/protected int getBaseExperienceReward()/*?} else {*//*public int getExperienceReward()*//*?}*/ {
        return 0;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        saveBoss(nbt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        loadBoss(nbt);
    }
}
