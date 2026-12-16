package net.tsckey.dodo.item.custom;

/** The numbers that differ between staff tiers. Melee damage and durability come from {@link AnthaToolMaterial}. */
public record AnthaStaffStats(float explosionDamage, float explosionRadius, float launchStrength, float launchDamage) {
    public static final AnthaStaffStats BASIC = new AnthaStaffStats(12.0F, 3.0F, 2.25F, 8.0F);
}
