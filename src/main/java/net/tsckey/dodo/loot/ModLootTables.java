package net.tsckey.dodo.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.registry.RegistryKey;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.item.ModItems;

import java.util.Set;

public class ModLootTables {
    /** Close to vanilla's rib and spire templates, which are in about 1 in 15 chests. */
    private static final float UPGRADE_CHANCE = 0.07F;

    private static final Set<RegistryKey<LootTable>> UPGRADE_CHESTS = Set.of(
            LootTables.NETHER_BRIDGE_CHEST,
            LootTables.END_CITY_TREASURE_CHEST,
            LootTables.ANCIENT_CITY_CHEST,
            LootTables.BASTION_TREASURE_CHEST,
            LootTables.BASTION_OTHER_CHEST,
            LootTables.BASTION_BRIDGE_CHEST,
            LootTables.BASTION_HOGLIN_STABLE_CHEST);

    public static void registerModLootTables() {
        Antha.LOGGER.info("Registering Mod Loot for " + Antha.MOD_ID);
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (UPGRADE_CHESTS.contains(key)) {
                tableBuilder.pool(LootPool.builder()
                        .with(ItemEntry.builder(ModItems.Antha_Upgrade))
                        .conditionally(RandomChanceLootCondition.builder(UPGRADE_CHANCE)));
            }
        });
    }
}
