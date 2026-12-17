package net.tsckey.dodo.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.Antha;
import org.jetbrains.annotations.Nullable;

public class ModDamageTypes {
    /** Vanilla's explosion damage changes with difficulty; this one doesn't when a player caused it. */
    public static final ResourceKey<DamageType> STAFF_EXPLOSION = key("staff_explosion");

    /** Antha's punches, kicks and charges. Like the rest of his damage, it ignores difficulty. */
    public static final ResourceKey<DamageType> ANTHA_ATTACK = key("antha_attack");

    public static final ResourceKey<DamageType> ANTHA_LIGHTNING = key("antha_lightning");

    /** Kills creative players, whatever they hold or wear. */
    public static final ResourceKey<DamageType> ANTHA_EXECUTION = key("antha_execution");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Antha.id(name));
    }

    public static DamageSource of(Level world, ResourceKey<DamageType> type, Entity attacker) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), attacker);
    }

    public static DamageSource staffExplosion(Level world, Entity staff, @Nullable Entity thrower) {
        return new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(STAFF_EXPLOSION), staff, thrower);
    }
}
