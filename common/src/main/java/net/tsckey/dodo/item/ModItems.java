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

    public static final Item Antha_Staff = createStaff(AnthaToolMaterial.BASIC, AnthaStaffStats.BASIC);

    /** What an Antha Staff becomes when it absorbs the Slain (see SlayedBodyEntity). */
    public static final Item Slayed_Staff = createStaff(AnthaToolMaterial.SLAYED, AnthaStaffStats.SLAYED);

    /** What a Slayed Staff becomes when it absorbs Kalkabot (see KalkabotBodyEntity). */
    public static final Item Kalkabot_Staff = createStaff(AnthaToolMaterial.KALKABOT, AnthaStaffStats.KALKABOT);

    /** What a Kalkabot Staff becomes when it is reforged with Al-Mi'raj's remains (see MirajBodyEntity). */
    public static final Item Miraj_Staff = createStaff(AnthaToolMaterial.MIRAJ, AnthaStaffStats.MIRAJ);

    /** The strongest one. Creative only until its boss exists. */
    public static final Item Nasnas_Staff = createStaff(AnthaToolMaterial.NASNAS, AnthaStaffStats.NASNAS);

    /** Weakest first. */
    public static final List<Item> STAFFS = List.of(Antha_Staff, Slayed_Staff, Kalkabot_Staff, Miraj_Staff, Nasnas_Staff);

    private static Item createStaff(AnthaToolMaterial material, AnthaStaffStats stats) {
        return new AnthaStaff(material, stats, new Item.Properties().fireResistant()
                //? if >=1.21 {
                .component(ModComponents.STAFF_MODE, StaffMode.THROW)
                .attributes(SwordItem.createAttributes(material, 0, -3.0F))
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
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_staff"), Antha_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("slayed_staff"), Slayed_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("kalkabot_staff"), Kalkabot_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("nasnas_staff"), Nasnas_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("miraj_staff"), Miraj_Staff);
    }
}
