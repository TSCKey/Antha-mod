package net.tsckey.dodo.neoforge;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.item.ModCreativeTabs;
import net.tsckey.dodo.item.custom.StaffKeys;
import net.tsckey.dodo.loot.ModLootTables;
import net.tsckey.dodo.network.ShowTitlePayload;
import net.tsckey.dodo.network.StaffKeysPayload;

@Mod(Antha.MOD_ID)
public class AnthaNeoForge {
    public AnthaNeoForge(IEventBus modBus) {
        modBus.addListener(AnthaNeoForge::register);
        modBus.addListener((EntityAttributeCreationEvent event) -> ModEntities.createAttributes(event::put));
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> ModCreativeTabs.addTo(event.getTabKey(), new TabEntries(event)));
        modBus.addListener(AnthaNeoForge::registerPayloads);
        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> ModLootTables.addTo(
                ResourceKey.create(Registries.LOOT_TABLE, event.getName()), pool -> event.getTable().addPool(pool.build())));
    }

    /** The game's registries only open once the mods are loading, one after the other. */
    private static void register(RegisterEvent event) {
        ModContent.register(new ModContent.Registrar() {
            @Override
            public <T> void register(Registry<T> registry, ResourceLocation id, T object) {
                event.register(registry.key(), id, () -> object);
            }
        });
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional()
                .playToClient(ShowTitlePayload.ID, ShowTitlePayload.CODEC, (payload, context) -> AnthaTitleCard.show(payload.card()))
                .playToServer(StaffKeysPayload.ID, StaffKeysPayload.CODEC,
                        (payload, context) -> StaffKeys.receive((ServerPlayer) context.player(), payload.keys(), payload.press()));
    }

    private record TabEntries(BuildCreativeModeTabContentsEvent event) implements ModCreativeTabs.Entries {
        private static final CreativeModeTab.TabVisibility EVERYWHERE = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;

        @Override
        public void add(ItemLike item) {
            event.accept(item);
        }

        @Override
        public void addAfter(ItemLike existing, ItemLike item) {
            // NeoForge refuses to add next to an item that another mod took out.
            ItemStack neighbor = new ItemStack(existing);
            if (event.getParentEntries().contains(neighbor) && event.getSearchEntries().contains(neighbor)) {
                event.insertAfter(neighbor, new ItemStack(item), EVERYWHERE);
            } else {
                event.accept(item);
            }
        }
    }
}
