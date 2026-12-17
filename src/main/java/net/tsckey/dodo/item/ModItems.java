package net.tsckey.dodo.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;

import net.minecraft.registry.Registry;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import net.tsckey.dodo.item.custom.AnthaToolMaterial;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.List;

public class ModItems {
    public static final Item Antha_Head = registerItem("antha_head", new Item(new Item.Settings()));

    public static final Item Antha_Upgrade = registerItem("antha_upgrade_smithing_template", createUpgradeTemplate());

    public static final Item Antha_Eye = registerItem("eye_of_antha", new EyeOfAnthaItem(new Item.Settings()));

    public static final Item Antha_Staff = registerItem("antha_staff", new AnthaStaff(AnthaToolMaterial.BASIC, AnthaStaffStats.BASIC, new Item.Settings()
            .component(ModComponents.STAFF_MODE, StaffMode.THROW)
            .attributeModifiers(SwordItem.createAttributeModifiers(AnthaToolMaterial.BASIC, 0, -3.0F))));


    private static Item createUpgradeTemplate() {
        String key = "item.antha.antha_upgrade_smithing_template.";
        return new SmithingTemplateItem(
                Text.translatable(key + "applies_to").formatted(Formatting.BLUE),
                Text.translatable(key + "ingredients").formatted(Formatting.BLUE),
                Text.translatable("upgrade.antha.antha_upgrade").formatted(Formatting.GRAY),
                Text.translatable(key + "base_slot_description"),
                Text.translatable(key + "additions_slot_description"),
                List.of(Identifier.of(Antha.MOD_ID, "item/empty_slot_trident")),
                List.of(Identifier.of(Antha.MOD_ID, "item/empty_slot_head")));
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(Antha.MOD_ID, name), item);
    }

    public static void registerModItems() {
        Antha.LOGGER.info("Registering Mod Items for " + Antha.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(Antha_Head);
            entries.addAfter(Items.ENDER_EYE, Antha_Eye);
            entries.addAfter(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, Antha_Upgrade);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.addAfter(Items.TRIDENT, Antha_Staff);
        });
    }
}
