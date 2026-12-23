package net.tsckey.dodo.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.Antha;
import org.jetbrains.annotations.Nullable;

public class ModDamageTypes {
    /** Vanilla's explosion damage changes with difficulty; this one doesn't when a player caused it. */
    public static final ResourceKey<DamageType> STAFF_EXPLOSION = key("staff_explosion");

    /** The same for a staff that splashes toxin. */
    public static final ResourceKey<DamageType> STAFF_TOXIN = key("staff_toxin");

    /** Landing on someone after a dive. */
    public static final ResourceKey<DamageType> STAFF_DIVE = key("staff_dive");

    public static final ResourceKey<DamageType> STAFF_SHADOW = key("staff_shadow");

    /** Antha's punches, kicks and charges. Like the rest of his damage, it ignores difficulty. */
    public static final ResourceKey<DamageType> ANTHA_ATTACK = key("antha_attack");

    public static final ResourceKey<DamageType> ANTHA_LIGHTNING = key("antha_lightning");

    /** Kills creative players, whatever they hold or wear. */
    public static final ResourceKey<DamageType> ANTHA_EXECUTION = key("antha_execution");

    /** The Slain's punches, kicks and rams. They also set people on fire. */
    public static final ResourceKey<DamageType> SLAYED_ATTACK = key("slayed_attack");

    public static final ResourceKey<DamageType> SLAYED_CHAIN = key("slayed_chain");

    public static final ResourceKey<DamageType> SLAYED_BEAM = key("slayed_beam");

    public static final ResourceKey<DamageType> KALKABOT_BITE = key("kalkabot_bite");

    /** Pinned to the ground by Kalkabot. */
    public static final ResourceKey<DamageType> KALKABOT_POUNCE = key("kalkabot_pounce");

    /** Hit by his toxin itself, not by its splash. */
    public static final ResourceKey<DamageType> KALKABOT_TOXIN = key("kalkabot_toxin");

    /** Al-Mi'raj's dashes and kicks. */
    public static final ResourceKey<DamageType> MIRAJ_ATTACK = key("miraj_attack");

    public static final ResourceKey<DamageType> MIRAJ_CHARGE = key("miraj_charge");

    public static final ResourceKey<DamageType> MIRAJ_BURROW = key("miraj_burrow");

    public static final ResourceKey<DamageType> MIRAJ_DIVE = key("miraj_dive");

    /** The Nasnas' slashes. */
    public static final ResourceKey<DamageType> NASNAS_ATTACK = key("nasnas_attack");

    /** His shadow's answer to them. */
    public static final ResourceKey<DamageType> NASNAS_SHADOW = key("nasnas_shadow");

    public static final ResourceKey<DamageType> NASNAS_ARM = key("nasnas_arm");

    /** Pinned to the floor, as al-jathoom does with sleepers. */
    public static final ResourceKey<DamageType> NASNAS_JATHOOM = key("nasnas_jathoom");

    /** One with his shadow. */
    public static final ResourceKey<DamageType> NASNAS_FUSED = key("nasnas_fused");

    /** Falling off Iram. */
    public static final ResourceKey<DamageType> IRAM_VOID = key("iram_void");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Antha.id(name));
    }

    public static void burn(Entity target, int seconds) {
        target./*? if >=1.21 {*/igniteForSeconds/*?} else {*//*setSecondsOnFire*//*?}*/(seconds);
    }

    /** Poison II. */
    public static void poison(LivingEntity target, int ticks, @Nullable Entity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.POISON, ticks, 1), attacker);
    }

    public static DamageSource of(Level world, ResourceKey<DamageType> type) {
        return of(world, type, null);
    }

    public static DamageSource of(Level world, ResourceKey<DamageType> type, @Nullable Entity attacker) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), attacker);
    }

    public static DamageSource ofStaff(Level world, ResourceKey<DamageType> type, Entity staff, @Nullable Entity thrower) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), staff, thrower);
    }
}
