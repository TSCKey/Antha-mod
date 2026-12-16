package net.tsckey.dodo.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.tsckey.dodo.Antha;

import net.minecraft.registry.Registry;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import net.tsckey.dodo.item.custom.AnthaToolMaterial;
import net.tsckey.dodo.item.custom.StaffMode;

public class ModItems {
    public static final Item Antha_Head = registerItem("antha_head", new Item(new Item.Settings()));

    public static final Item Antha_Rod = registerItem("antha_rod", new Item(new Item.Settings()));

    public static final Item Antha_Staff = registerItem("antha_staff", new AnthaStaff(AnthaToolMaterial.BASIC, AnthaStaffStats.BASIC, new Item.Settings()
            .component(ModComponents.STAFF_MODE, StaffMode.THROW)
            .attributeModifiers(SwordItem.createAttributeModifiers(AnthaToolMaterial.BASIC, 0, -3.0F))));




    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(Antha.MOD_ID, name), item);
    }



    public static void registerModItems() {
        Antha.LOGGER.info("Registering Mod Items for " + Antha.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(Antha_Head);
            entries.add(Antha_Rod);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.addAfter(Items.TRIDENT, Antha_Staff);
        });
    }
}
