package net.tsckey.dodo.forge;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.forge.client.AnthaForgeClient;
import net.tsckey.dodo.item.ModCreativeTabs;
import net.tsckey.dodo.loot.ModLootTables;

@Mod(Antha.MOD_ID)
public class AnthaForge {
    public AnthaForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(AnthaForge::register);
        modBus.addListener((EntityAttributeCreationEvent event) -> ModEntities.createAttributes(event::put));
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> ModCreativeTabs.addTo(event.getTabKey(), new TabEntries(event)));
        ForgePlatform.registerMessages();
        MinecraftForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> ModLootTables.addTo(
                event.getName(), pool -> event.getTable().addPool(pool.build())));
        if (FMLEnvironment.dist == Dist.CLIENT) {
            AnthaForgeClient.register(modBus);
        }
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

    private record TabEntries(BuildCreativeModeTabContentsEvent event) implements ModCreativeTabs.Entries {
        private static final CreativeModeTab.TabVisibility EVERYWHERE = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;

        @Override
        public void add(ItemLike item) {
            event.accept(item);
        }

        @Override
        public void addAfter(ItemLike existing, ItemLike item) {
            // Forge refuses to add next to an item that another mod took out.
            ItemStack neighbor = new ItemStack(existing);
            if (event.getEntries().contains(neighbor)) {
                event.getEntries().putAfter(neighbor, new ItemStack(item), EVERYWHERE);
            } else {
                event.accept(item);
            }
        }
    }
}
