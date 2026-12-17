package net.tsckey.dodo.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
//? if >=1.21 {
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else {
/*import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
*///?}
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ItemLike;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModCreativeTabs;
import net.tsckey.dodo.loot.ModLootTables;
//? if >=1.21 {
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
//?}

public class AnthaFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModContent.register(Registry::register);
        ModEntities.createAttributes(FabricDefaultAttributeRegistry::register);
        ModCreativeTabs.CHANGED.forEach(tab -> ItemGroupEvents.modifyEntriesEvent(tab)
                .register(entries -> ModCreativeTabs.addTo(tab, new TabEntries(entries))));
        //? if >=1.21 {
        PayloadTypeRegistry.playS2C().register(ShowAnthaTitlePayload.ID, ShowAnthaTitlePayload.CODEC);
        LootTableEvents.MODIFY.register((key, table, source, registries) -> ModLootTables.addTo(key, table::withPool));
        //?} else {
        /*LootTableEvents.MODIFY.register((resources, manager, id, table, source) -> ModLootTables.addTo(id, table::withPool));
        *///?}
    }

    private record TabEntries(FabricItemGroupEntries entries) implements ModCreativeTabs.Entries {
        @Override
        public void add(ItemLike item) {
            entries.accept(item);
        }

        @Override
        public void addAfter(ItemLike existing, ItemLike item) {
            entries.addAfter(existing, item);
        }
    }
}
