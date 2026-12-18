package net.tsckey.dodo.item.custom;

/**
 * The numbers that differ between staff tiers. Melee damage and durability come from {@link AnthaToolMaterial}.
 *
 * @param explosionRadius how far a thrown staff's damage reaches, or 0 if it only hurts who it hits
 * @param burnSeconds     how long everyone hit by the staff burns; a staff that burns also leaves a trail of fire
 */
public record AnthaStaffStats(float throwDamage, float explosionRadius, int burnSeconds, float launchStrength, float launchDamage) {
    public static final AnthaStaffStats BASIC = new AnthaStaffStats(6.0F, 0.0F, 0, 2.25F, 8.0F);
    public static final AnthaStaffStats SLAYED = new AnthaStaffStats(8.0F, 3.0F, 4, 2.25F, 8.0F);
}
