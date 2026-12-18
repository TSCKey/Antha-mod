package net.tsckey.dodo.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.SwordItem;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import net.tsckey.dodo.item.custom.AnthaToolMaterial;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.List;

public class ModItems {
    public static final Item Antha_Head = new Item(new Item.Properties());

    public static final Item Antha_Upgrade = createUpgradeTemplate();

    public static final Item Antha_Eye = new EyeOfAnthaItem(new Item.Properties());

    /** Wakes the Slain (see SlayedEntity). */
    public static final Item Antha_Core = new Item(new Item.Properties().rarity(Rarity.RARE));

    /** Turns an Antha Staff into a Slayed Staff. */
    public static final Item Slayed_Heart = new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE));

    public static final Item Antha_Staff = createStaff();

    // Only their looks differ from the Antha Staff for now.
    public static final Item Slayed_Staff = createStaff();
    public static final Item Kalkabot_Staff = createStaff();
    public static final Item Nasnas_Staff = createStaff();
    public static final Item Miraj_Staff = createStaff();

    public static final List<Item> STAFFS = List.of(Antha_Staff, Slayed_Staff, Kalkabot_Staff, Nasnas_Staff, Miraj_Staff);

    private static Item createStaff() {
        return new AnthaStaff(AnthaToolMaterial.BASIC, AnthaStaffStats.BASIC, new Item.Properties()
                //? if >=1.21 {
                .component(ModComponents.STAFF_MODE, StaffMode.THROW)
                .attributes(SwordItem.createAttributes(AnthaToolMaterial.BASIC, 0, -3.0F))
                //?}
        );
    }

    private static Item createUpgradeTemplate() {
        String key = "item.antha.antha_upgrade_smithing_template.";
        return new SmithingTemplateItem(
                Component.translatable(key + "applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + "ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable("upgrade.antha.antha_upgrade").withStyle(ChatFormatting.GRAY),
                Component.translatable(key + "base_slot_description"),
                Component.translatable(key + "additions_slot_description"),
                List.of(Antha.id("item/empty_slot_trident")),
                List.of(Antha.id("item/empty_slot_head")));
    }

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_head"), Antha_Head);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_upgrade_smithing_template"), Antha_Upgrade);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("eye_of_antha"), Antha_Eye);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_core"), Antha_Core);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("slayed_heart"), Slayed_Heart);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_staff"), Antha_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("slayed_staff"), Slayed_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("kalkabot_staff"), Kalkabot_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("nasnas_staff"), Nasnas_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("miraj_staff"), Miraj_Staff);
    }
}
