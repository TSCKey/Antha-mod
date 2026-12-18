package net.tsckey.dodo.entity.custom;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.entity.ModDamageTypes;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** A small Kalkabot: a cave spider that also hunts in the light, and whose bite poisons on every difficulty. */
public class KalkabotSpawnEntity extends Spider implements FightHelper {
    public static final int POISON_TICKS = 140;

    @Nullable
    private UUID boss;

    public KalkabotSpawnEntity(EntityType<? extends Spider> type, Level world) {
        super(type, world);
        setPersistenceRequired();
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createSpawnAttributes() {
        return createAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, AnthaFight.ARENA_RADIUS);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4F));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean landed = super.doHurtTarget(target);
        if (landed && target instanceof LivingEntity living) {
            ModDamageTypes.poison(living, POISON_TICKS, this);
        }
        return landed;
    }

    @Nullable
    @Override
    public UUID getBoss() {
        return boss;
    }

    @Override
    public void setBoss(@Nullable UUID boss) {
        this.boss = boss;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        vanishIfAlone();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.4F;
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
