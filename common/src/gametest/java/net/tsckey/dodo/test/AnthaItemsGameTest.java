package net.tsckey.dodo.test;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
*///?}
import net.minecraft.world.item.crafting.RecipeType;
//? if >=1.21 {
import net.minecraft.world.item.crafting.SmithingRecipeInput;
//?}
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;

import java.util.Arrays;
import java.util.List;

public class AnthaItemsGameTest {
    private static ItemStack smith(GameTestHelper context, ItemStack base) {
        return smith(context, new ItemStack(ModItems.Antha_Upgrade), base, new ItemStack(ModItems.Antha_Head));
    }

    private static ItemStack smith(GameTestHelper context, ItemStack template, ItemStack base, ItemStack addition) {
        //? if >=1.21 {
        var input = new SmithingRecipeInput(template, base, addition);
        //?} else {
        /*var input = new SimpleContainer(template, base, addition, ItemStack.EMPTY);
        *///?}
        return context.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, context.getLevel())
                .map(recipe -> recipe/*? if >=1.21 {*/.value()/*?}*/.assemble(input, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack craft(GameTestHelper context, Item... grid) {
        //? if >=1.21 {
        var input = CraftingInput.of(3, 3, Arrays.stream(grid).map(ItemStack::new).toList());
        //?} else {
        /*var input = new TransientCraftingContainer(null, 3, 3, NonNullList.of(ItemStack.EMPTY, Arrays.stream(grid).map(ItemStack::new).toArray(ItemStack[]::new)));
        *///?}
        return context.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, context.getLevel())
                .map(recipe -> recipe/*? if >=1.21 {*/.value()/*?}*/.assemble(input, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    //? if >=1.21 {
    private static void enchant(GameTestHelper context, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        stack.enchant(context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), level);
    }

    private static int level(GameTestHelper context, ItemStack stack, ResourceKey<Enchantment> key) {
        return EnchantmentHelper.getItemEnchantmentLevel(
                context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), stack);
    }
    //?} else {
    /*private static void enchant(GameTestHelper context, ItemStack stack, Enchantment enchantment, int level) {
        stack.enchant(enchantment, level);
    }

    private static int level(GameTestHelper context, ItemStack stack, Enchantment enchantment) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }
    *///?}

    private static int enchantments(ItemStack stack) {
        return /*? if >=1.21 {*/stack.getEnchantments()/*?} else {*//*EnchantmentHelper.getEnchantments(stack)*//*?}*/.size();
    }

    static void name(ItemStack stack, String name) {
        //? if >=1.21 {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        //?} else {
        /*stack.setHoverName(Component.literal(name));
        *///?}
    }

    private static void expect(GameTestHelper context, ItemStack stack, Item item, int count) {
        context.assertTrue(stack.is(item) && stack.getCount() == count, "expected " + count + " " + item + ", got " + stack);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void smithingMakesStaff(GameTestHelper context) {
        expect(context, smith(context, new ItemStack(Items.TRIDENT)), ModItems.Antha_Staff, 1);
        context.assertTrue(smith(context, new ItemStack(Items.DIAMOND_SWORD)).isEmpty(), "only tridents should work");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void smithingKeepsOnlyUnbreakingAndMending(GameTestHelper context) {
        ItemStack trident = new ItemStack(Items.TRIDENT);
        enchant(context, trident, Enchantments.UNBREAKING, 3);
        enchant(context, trident, Enchantments.MENDING, 1);
        for (var removed : List.of(Enchantments.LOYALTY, Enchantments.RIPTIDE, Enchantments.CHANNELING,
                Enchantments.IMPALING, Enchantments.VANISHING_CURSE)) {
            enchant(context, trident, removed, 1);
        }
        trident.setDamageValue(42);
        name(trident, "Poseidon");

        ItemStack staff = smith(context, trident);
        expect(context, staff, ModItems.Antha_Staff, 1);
        context.assertTrue(enchantments(staff) == 2, "expected 2 enchantments, got " + enchantments(staff));
        context.assertTrue(level(context, staff, Enchantments.UNBREAKING) == 3, "unbreaking III should stay");
        context.assertTrue(level(context, staff, Enchantments.MENDING) == 1, "mending should stay");
        context.assertTrue(staff.getDamageValue() == 42, "damage should stay");
        context.assertTrue(staff.getHoverName().getString().equals("Poseidon"), "name should stay");
        context.assertTrue(enchantments(trident) == 7, "the trident itself should not change");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void coreRecipe(GameTestHelper context) {
        Item quartz = Items.QUARTZ;
        Item glow = Items.GLOWSTONE;
        expect(context, craft(context, quartz, glow, quartz, glow, Items.NETHER_STAR, glow, quartz, glow, quartz), ModItems.Antha_Core, 1);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void upgradingKeepsEverything(GameTestHelper context) {
        ItemStack staff = new ItemStack(ModItems.Antha_Staff);
        context.assertTrue(AnthaStaff.upgrade(staff, ModItems.Slayed_Staff).is(ModItems.Slayed_Staff), "a new staff");
        enchant(context, staff, Enchantments.SHARPNESS, 4);
        staff.setDamageValue(12);
        ItemStack slayed = AnthaStaff.upgrade(staff, ModItems.Slayed_Staff);
        expect(context, slayed, ModItems.Slayed_Staff, 1);
        context.assertTrue(level(context, slayed, Enchantments.SHARPNESS) == 4 && slayed.getDamageValue() == 12, "enchantments and damage should stay");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffsSurviveFireAndLava(GameTestHelper context) {
        for (Item staff : ModItems.STAFFS) {
            ItemEntity dropped = new ItemEntity(context.getLevel(), 0, 0, 0, new ItemStack(staff));
            context.assertTrue(dropped.fireImmune(), staff + " should not burn");
            context.assertFalse(dropped.hurt(context.getLevel().damageSources().lava(), 4), staff + " should survive lava");
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void eyeRecipe(GameTestHelper context) {
        Item ice = Items.PACKED_ICE;
        expect(context, craft(context, ice, ice, ice, ice, Items.ENDER_EYE, ice, ice, ice, ice), ModItems.Antha_Eye, 1);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void upgradeDuplicates(GameTestHelper context) {
        Item d = Items.DIAMOND;
        expect(context, craft(context, d, ModItems.Antha_Upgrade, d, d, Items.PACKED_ICE, d, d, d, d), ModItems.Antha_Upgrade, 2);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void upgradeIsInChests(GameTestHelper context) {
        for (var chest : List.of(BuiltInLootTables.NETHER_BRIDGE, BuiltInLootTables.END_CITY_TREASURE,
                BuiltInLootTables.ANCIENT_CITY, BuiltInLootTables.BASTION_TREASURE, BuiltInLootTables.BASTION_OTHER,
                BuiltInLootTables.BASTION_BRIDGE, BuiltInLootTables.BASTION_HOGLIN_STABLE)) {
            int found = upgradesIn(context, chest, 2000);
            // 140 expected; this range is about 6 standard deviations wide on each side.
            context.assertTrue(found > 70 && found < 210, chest + " had " + found + " upgrades in 2000 chests");
        }
        context.assertTrue(upgradesIn(context, BuiltInLootTables.SIMPLE_DUNGEON, 2000) == 0, "dungeons should have none");
        context.succeed();
    }

    private static int upgradesIn(GameTestHelper context, /*? if >=1.21 {*/ResourceKey<LootTable>/*?} else {*//*ResourceLocation*//*?}*/ chest, int chests) {
        LootTable table = context.getLevel().getServer()./*? if >=1.21 {*/reloadableRegistries()/*?} else {*//*getLootData()*//*?}*/.getLootTable(chest);
        LootParams parameters = new LootParams.Builder(context.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
        int found = 0;
        for (int i = 0; i < chests; i++) {
            found += table.getRandomItems(parameters).stream().filter(stack -> stack.is(ModItems.Antha_Upgrade)).mapToInt(ItemStack::getCount).sum();
        }
        return found;
    }
}
