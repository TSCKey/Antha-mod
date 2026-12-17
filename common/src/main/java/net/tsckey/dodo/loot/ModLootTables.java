package net.tsckey.dodo.loot;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.tsckey.dodo.item.ModItems;

import java.util.Set;
import java.util.function.Consumer;

public class ModLootTables {
    /** Close to vanilla's rib and spire templates, which are in about 1 in 15 chests. */
    private static final float UPGRADE_CHANCE = 0.07F;

    private static final Set</*? if >=1.21 {*/ResourceKey<LootTable>/*?} else {*//*ResourceLocation*//*?}*/> UPGRADE_CHESTS = Set.of(
            BuiltInLootTables.NETHER_BRIDGE,
            BuiltInLootTables.END_CITY_TREASURE,
            BuiltInLootTables.ANCIENT_CITY,
            BuiltInLootTables.BASTION_TREASURE,
            BuiltInLootTables.BASTION_OTHER,
            BuiltInLootTables.BASTION_BRIDGE,
            BuiltInLootTables.BASTION_HOGLIN_STABLE);

    /** Adds the upgrade template to a table that should have it, by giving its extra pool to the loader. */
    public static void addTo(/*? if >=1.21 {*/ResourceKey<LootTable>/*?} else {*//*ResourceLocation*//*?}*/ table, Consumer<LootPool.Builder> pools) {
        if (UPGRADE_CHESTS.contains(table)) {
            pools.accept(LootPool.lootPool()
                    .add(LootItem.lootTableItem(ModItems.Antha_Upgrade))
                    .when(LootItemRandomChanceCondition.randomChance(UPGRADE_CHANCE)));
        }
    }
}
