package net.tsckey.dodo.platform;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;

/** Whether someone's shield would stop an attack. The game only finds out while it deals the damage. */
public final class Blocking {
    private Blocking() {
    }

    /** Follows LivingEntity.applyItemBlocking. */
    public static boolean blocks(LivingEntity target, DamageSource source) {
        ItemStack shield = target.getItemBlockingWith();
        BlocksAttacks blocking = shield == null ? null : shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocking == null || blocking.bypassedBy().map(types -> types.contains(source.typeHolder())).orElse(false)) {
            return false;
        }
        double angle = Math.PI;
        Vec3 from = source.getSourcePosition();
        if (from != null) {
            Vec3 way = from.subtract(target.position()).multiply(1, 0, 1).normalize();
            angle = Math.acos(way.dot(target.calculateViewVector(0.0F, target.getYHeadRot())));
        }
        return blocking.resolveBlockedDamage(source, 1.0F, angle) > 0;
    }
}
