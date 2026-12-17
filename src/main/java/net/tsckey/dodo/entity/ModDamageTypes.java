package net.tsckey.dodo.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.tsckey.dodo.Antha;
import org.jetbrains.annotations.Nullable;

public class ModDamageTypes {
    /** Vanilla's explosion damage changes with difficulty; this one doesn't when a player caused it. */
    public static final RegistryKey<DamageType> STAFF_EXPLOSION = key("staff_explosion");

    /** Antha's punches, kicks and charges. Like the rest of his damage, it ignores difficulty. */
    public static final RegistryKey<DamageType> ANTHA_ATTACK = key("antha_attack");

    public static final RegistryKey<DamageType> ANTHA_LIGHTNING = key("antha_lightning");

    /** Kills creative players, whatever they hold or wear. */
    public static final RegistryKey<DamageType> ANTHA_EXECUTION = key("antha_execution");

    private static RegistryKey<DamageType> key(String name) {
        return RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(Antha.MOD_ID, name));
    }

    public static DamageSource of(World world, RegistryKey<DamageType> type, Entity attacker) {
        return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(type), attacker);
    }

    public static DamageSource staffExplosion(World world, Entity staff, @Nullable Entity thrower) {
        return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(STAFF_EXPLOSION), staff, thrower);
    }
}
