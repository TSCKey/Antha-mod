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
    public static final RegistryKey<DamageType> STAFF_EXPLOSION =
            RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(Antha.MOD_ID, "staff_explosion"));

    public static DamageSource staffExplosion(World world, Entity staff, @Nullable Entity thrower) {
        return new DamageSource(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(STAFF_EXPLOSION), staff, thrower);
    }
}
