package net.tsckey.dodo.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.ModBlocks;

import java.util.List;

/** Where the mod's items go in the creative inventory. */
public final class ModCreativeTabs {
    private static final ResourceKey<CreativeModeTab> INGREDIENTS = vanilla("ingredients");
    private static final ResourceKey<CreativeModeTab> COMBAT = vanilla("combat");
    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = vanilla("functional_blocks");
    private static final ResourceKey<CreativeModeTab> FOOD = vanilla("food_and_drinks");
    public static final List<ResourceKey<CreativeModeTab>> CHANGED = List.of(INGREDIENTS, COMBAT, FOOD, FUNCTIONAL_BLOCKS);

    private ModCreativeTabs() {
    }

    private static ResourceKey<CreativeModeTab> vanilla(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Antha.vanillaId(name));
    }

    public static void addTo(ResourceKey<CreativeModeTab> tab, Entries entries) {
        if (tab == INGREDIENTS) {
            entries.add(ModItems.Antha_Head);
            entries.addAfter(Items.ENDER_EYE, ModItems.Antha_Eye);
            entries.addAfter(ModItems.Antha_Eye, ModItems.Antha_Core);
            entries.addAfter(ModItems.Antha_Core, ModItems.Dragon_Egg_Shell);
            entries.addAfter(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, ModItems.Antha_Upgrade);
        } else if (tab == COMBAT) {
            ItemLike previous = Items.TRIDENT;
            for (Item staff : ModItems.STAFFS) {
                entries.addAfter(previous, staff);
                previous = staff;
            }
        } else if (tab == FOOD) {
            entries.add(ModItems.Cooked_Dragon_Egg);
        } else if (tab == FUNCTIONAL_BLOCKS) {
            entries.add(ModBlocks.Antha_Spawn_Block);
            entries.add(ModBlocks.Slayed_Seal);
            entries.add(ModBlocks.Kalkabot_Nest);
            entries.add(ModBlocks.Miraj_Burrow);
        }
    }

    public interface Entries {
        void add(ItemLike item);

        void addAfter(ItemLike existing, ItemLike item);
    }
}
