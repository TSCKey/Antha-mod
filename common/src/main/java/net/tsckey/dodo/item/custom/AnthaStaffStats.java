package net.tsckey.dodo.item.custom;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.entity.ModDamageTypes;
import org.jetbrains.annotations.Nullable;

/**
 * The numbers that differ between staff tiers. Melee damage and durability come from {@link AnthaToolMaterial}.
 *
 * @param splashRadius        how far a thrown staff's damage reaches, or 0 if it only hurts who it hits
 * @param burnSeconds         how long everyone hit by the staff burns; a staff that burns also leaves a trail of fire
 * @param poisonSeconds       the same for Poison II and a trail of toxin
 * @param launchCooldownTicks how long the staff can't be used after a launch
 * @param dives               whether the player can dive after a launch (see {@link StaffDive})
 * @param castsShadow         whether a second, weaker staff strikes from behind (see StaffShadowEntity)
 */
public record AnthaStaffStats(float throwDamage, float splashRadius, int burnSeconds, int poisonSeconds,
                              float launchStrength, float launchDamage, int launchCooldownTicks, boolean dives, boolean castsShadow) {
    public static final AnthaStaffStats BASIC = new AnthaStaffStats(6.0F, 0.0F, 0, 0, 1.5F, 6.0F, 40, false, false);
    public static final AnthaStaffStats SLAYED = new AnthaStaffStats(8.0F, 3.0F, 4, 0, 1.9F, 7.0F, 35, false, false);
    public static final AnthaStaffStats KALKABOT = new AnthaStaffStats(10.0F, 3.0F, 0, 5, 2.25F, 8.0F, 30, false, false);
    public static final AnthaStaffStats MIRAJ = new AnthaStaffStats(12.0F, 3.0F, 0, 0, 2.6F, 10.0F, 25, true, false);
    public static final AnthaStaffStats NASNAS = new AnthaStaffStats(14.0F, 3.5F, 0, 0, 3.0F, 12.0F, 20, true, true);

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
