package net.tsckey.dodo.test;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.item.ModItems;

import java.util.Arrays;
import java.util.List;

public class AnthaItemsGameTest {
    private static ItemStack smith(GameTestHelper context, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.Antha_Upgrade), base, new ItemStack(ModItems.Antha_Head));
        return context.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, context.getLevel())
                .map(recipe -> recipe.value().assemble(input, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack craft(GameTestHelper context, Item... grid) {
        CraftingInput input = CraftingInput.of(3, 3, Arrays.stream(grid).map(ItemStack::new).toList());
        return context.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, context.getLevel())
                .map(recipe -> recipe.value().assemble(input, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void enchant(GameTestHelper context, ItemStack stack, ResourceKey<Enchantment> key, int level) {
        stack.enchant(context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key), level);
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
        for (ResourceKey<Enchantment> removed : List.of(Enchantments.LOYALTY, Enchantments.RIPTIDE, Enchantments.CHANNELING,
                Enchantments.IMPALING, Enchantments.VANISHING_CURSE)) {
            enchant(context, trident, removed, 1);
        }
        trident.setDamageValue(42);
        trident.set(DataComponents.CUSTOM_NAME, Component.literal("Poseidon"));

        ItemStack staff = smith(context, trident);
        expect(context, staff, ModItems.Antha_Staff, 1);
        ItemEnchantments kept = staff.getEnchantments();
        var enchantments = context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        context.assertTrue(kept.size() == 2, "expected 2 enchantments, got " + kept);
        context.assertTrue(kept.getLevel(enchantments.getHolderOrThrow(Enchantments.UNBREAKING)) == 3, "unbreaking III should stay");
        context.assertTrue(kept.getLevel(enchantments.getHolderOrThrow(Enchantments.MENDING)) == 1, "mending should stay");
        context.assertTrue(staff.getDamageValue() == 42, "damage should stay");
        context.assertTrue(staff.getHoverName().getString().equals("Poseidon"), "name should stay");
        context.assertTrue(trident.getEnchantments().size() == 7, "the trident itself should not change");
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
        for (ResourceKey<LootTable> chest : List.of(BuiltInLootTables.NETHER_BRIDGE, BuiltInLootTables.END_CITY_TREASURE,
                BuiltInLootTables.ANCIENT_CITY, BuiltInLootTables.BASTION_TREASURE, BuiltInLootTables.BASTION_OTHER,
                BuiltInLootTables.BASTION_BRIDGE, BuiltInLootTables.BASTION_HOGLIN_STABLE)) {
            int found = upgradesIn(context, chest, 2000);
            // 140 expected; this range is about 6 standard deviations wide on each side.
            context.assertTrue(found > 70 && found < 210, chest.location() + " had " + found + " upgrades in 2000 chests");
        }
        context.assertTrue(upgradesIn(context, BuiltInLootTables.SIMPLE_DUNGEON, 2000) == 0, "dungeons should have none");
        context.succeed();
    }

    private static int upgradesIn(GameTestHelper context, ResourceKey<LootTable> chest, int chests) {
        LootTable table = context.getLevel().getServer().reloadableRegistries().getLootTable(chest);
        LootParams parameters = new LootParams.Builder(context.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
        int found = 0;
        for (int i = 0; i < chests; i++) {
            found += table.getRandomItems(parameters).stream().filter(stack -> stack.is(ModItems.Antha_Upgrade)).mapToInt(ItemStack::getCount).sum();
        }
        return found;
    }
}
