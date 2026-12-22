package net.tsckey.dodo.item.custom;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.entity.ModDamageTypes;
import org.jetbrains.annotations.Nullable;

/**
 * The numbers that differ between staff tiers. Melee damage and durability come from {@link AnthaToolMaterial}.
 *
 * @param splashRadius  how far a thrown staff's damage reaches, or 0 if it only hurts who it hits
 * @param burnSeconds   how long everyone hit by the staff burns; a staff that burns also leaves a trail of fire
 * @param poisonSeconds the same for Poison II and a trail of toxin
 */
public record AnthaStaffStats(float throwDamage, float splashRadius, int burnSeconds, int poisonSeconds, float launchStrength, float launchDamage) {
    public static final AnthaStaffStats BASIC = new AnthaStaffStats(6.0F, 0.0F, 0, 0, 2.25F, 8.0F);
    public static final AnthaStaffStats SLAYED = new AnthaStaffStats(8.0F, 3.0F, 4, 0, 2.25F, 8.0F);
    public static final AnthaStaffStats KALKABOT = new AnthaStaffStats(10.0F, 3.0F, 0, 5, 2.25F, 8.0F);

    /** What else happens to someone the staff has hurt. */
    public void afflict(Entity target, @Nullable Entity attacker) {
        if (burnSeconds > 0) {
            ModDamageTypes.burn(target, burnSeconds);
        }
        if (poisonSeconds > 0 && target instanceof LivingEntity living) {
            ModDamageTypes.poison(living, poisonSeconds * 20, attacker);
        }
    }
}
