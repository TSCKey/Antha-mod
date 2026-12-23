package net.tsckey.dodo.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
//? if >=26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?} else {
import net.minecraft.world.item.SwordItem;
//?}
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.AnthaStaffStats;
import net.tsckey.dodo.item.custom.AnthaToolMaterial;
import net.tsckey.dodo.item.custom.CookedDragonEggItem;
import net.tsckey.dodo.item.custom.DragonEggShellItem;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;
import net.tsckey.dodo.item.custom.HeartOfIramItem;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.List;

public class ModItems {
    public static final Item Antha_Head = new Item(settings("antha_head"));

    public static final Item Antha_Upgrade = createUpgradeTemplate();

    public static final Item Antha_Eye = new EyeOfAnthaItem(settings("eye_of_antha"));

    /** Wakes the Slain (see SlayedEntity). */
    public static final Item Antha_Core = new Item(settings("antha_core").rarity(Rarity.RARE));

    /** Gives Dread. There is only one dragon egg in a world, so neither this nor the shell can burn. */
    public static final Item Cooked_Dragon_Egg = new CookedDragonEggItem(settings("cooked_dragon_egg").rarity(Rarity.EPIC).fireResistant().stacksTo(1).food(CookedDragonEggItem.FOOD));

    /** What is left of an eaten one. Dragon's breath or a dragon head make it a dragon egg again. */
    public static final Item Dragon_Egg_Shell = new DragonEggShellItem(settings("dragon_egg_shell").rarity(Rarity.EPIC).fireResistant());

    public static final Item Antha_Staff = createStaff("antha_staff", AnthaToolMaterial.BASIC, AnthaStaffStats.BASIC);

    /** What an Antha Staff becomes when it absorbs the Slain (see SlayedBodyEntity). */
    public static final Item Slayed_Staff = createStaff("slayed_staff", AnthaToolMaterial.SLAYED, AnthaStaffStats.SLAYED);

    /** What a Slayed Staff becomes when it absorbs Kalkabot (see KalkabotBodyEntity). */
    public static final Item Kalkabot_Staff = createStaff("kalkabot_staff", AnthaToolMaterial.KALKABOT, AnthaStaffStats.KALKABOT);

    /** What a Kalkabot Staff becomes when it is reforged with Al-Mi'raj's remains (see MirajBodyEntity). */
    public static final Item Miraj_Staff = createStaff("miraj_staff", AnthaToolMaterial.MIRAJ, AnthaStaffStats.MIRAJ);

    /** The way out of Iram if nobody can take it with them. It isn't in the creative inventory, because it only exists in Iram. */
    public static final Item Heart_Of_Iram = new HeartOfIramItem(settings("heart_of_iram").rarity(Rarity.EPIC).fireResistant().stacksTo(1));

    /** The strongest one: what an Al-Mi'raj Staff becomes when Iram goes into it (see CollapseEntity). */
    public static final Item Nasnas_Staff = createStaff("nasnas_staff", AnthaToolMaterial.NASNAS, AnthaStaffStats.NASNAS);

    /** Weakest first. */
    public static final List<Item> STAFFS = List.of(Antha_Staff, Slayed_Staff, Kalkabot_Staff, Miraj_Staff, Nasnas_Staff);

    /** Since 1.21.2 the game wants to know an item's name from the start. */
    public static Item.Properties settings(String name) {
        return new Item.Properties()/*? if >=26.1 {*//*.setId(ResourceKey.create(Registries.ITEM, Antha.id(name)))*//*?}*/;
    }

    private static Item createStaff(String name, AnthaToolMaterial material, AnthaStaffStats stats) {
        return new AnthaStaff(material, stats, settings(name).fireResistant()
                //? if >=1.21 {
                .component(ModComponents.STAFF_MODE, StaffMode.THROW)
                //?}
                //? if >=26.1 {
                /*.sword(material.asToolMaterial(), 0, -3.0F)
                .repairable(Antha_Head)
                *///?} elif >=1.21 {
                .attributes(SwordItem.createAttributes(material, 0, -3.0F))
                //?}
        );
    }

    private static Item createUpgradeTemplate() {
        String key = "item.antha.antha_upgrade_smithing_template.";
        return new SmithingTemplateItem(
                Component.translatable(key + "applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable(key + "ingredients").withStyle(ChatFormatting.BLUE),
                //? if <26.1 {
                Component.translatable("upgrade.antha.antha_upgrade").withStyle(ChatFormatting.GRAY),
                //?}
                Component.translatable(key + "base_slot_description"),
                Component.translatable(key + "additions_slot_description"),
                //? if >=26.1 {
                /*List.of(Antha.id("container/slot/trident")),
                List.of(Antha.id("container/slot/head")),
                settings("antha_upgrade_smithing_template").overrideDescription("upgrade.antha.antha_upgrade")
                *///?} else {
                List.of(Antha.id("item/empty_slot_trident")),
                List.of(Antha.id("item/empty_slot_head"))
                //?}
        );
    }

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_head"), Antha_Head);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_upgrade_smithing_template"), Antha_Upgrade);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("eye_of_antha"), Antha_Eye);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_core"), Antha_Core);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("cooked_dragon_egg"), Cooked_Dragon_Egg);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("dragon_egg_shell"), Dragon_Egg_Shell);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("heart_of_iram"), Heart_Of_Iram);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("antha_staff"), Antha_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("slayed_staff"), Slayed_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("kalkabot_staff"), Kalkabot_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("nasnas_staff"), Nasnas_Staff);
        registrar.register(BuiltInRegistries.ITEM, Antha.id("miraj_staff"), Miraj_Staff);
    }
}
