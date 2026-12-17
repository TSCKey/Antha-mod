package net.tsckey.dodo.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.tsckey.dodo.item.ModItems;

import java.util.Arrays;
import java.util.List;

public class AnthaItemsGameTest implements FabricGameTest {
    private static ItemStack smith(TestContext context, ItemStack base) {
        SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(ModItems.Antha_Upgrade), base, new ItemStack(ModItems.Antha_Head));
        return context.getWorld().getRecipeManager().getFirstMatch(RecipeType.SMITHING, input, context.getWorld())
                .map(recipe -> recipe.value().craft(input, context.getWorld().getRegistryManager())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack craft(TestContext context, Item... grid) {
        CraftingRecipeInput input = CraftingRecipeInput.create(3, 3, Arrays.stream(grid).map(ItemStack::new).toList());
        return context.getWorld().getRecipeManager().getFirstMatch(RecipeType.CRAFTING, input, context.getWorld())
                .map(recipe -> recipe.value().craft(input, context.getWorld().getRegistryManager())).orElse(ItemStack.EMPTY);
    }

    private static void enchant(TestContext context, ItemStack stack, RegistryKey<Enchantment> key, int level) {
        stack.addEnchantment(context.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).entryOf(key), level);
    }

    private static void expect(TestContext context, ItemStack stack, Item item, int count) {
        context.assertTrue(stack.isOf(item) && stack.getCount() == count, "expected " + count + " " + item + ", got " + stack);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void smithingMakesStaff(TestContext context) {
        expect(context, smith(context, new ItemStack(Items.TRIDENT)), ModItems.Antha_Staff, 1);
        context.assertTrue(smith(context, new ItemStack(Items.DIAMOND_SWORD)).isEmpty(), "only tridents should work");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void smithingKeepsOnlyUnbreakingAndMending(TestContext context) {
        ItemStack trident = new ItemStack(Items.TRIDENT);
        enchant(context, trident, Enchantments.UNBREAKING, 3);
        enchant(context, trident, Enchantments.MENDING, 1);
        for (RegistryKey<Enchantment> removed : List.of(Enchantments.LOYALTY, Enchantments.RIPTIDE, Enchantments.CHANNELING,
                Enchantments.IMPALING, Enchantments.VANISHING_CURSE)) {
            enchant(context, trident, removed, 1);
        }
        trident.setDamage(42);
        trident.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Poseidon"));

        ItemStack staff = smith(context, trident);
        expect(context, staff, ModItems.Antha_Staff, 1);
        ItemEnchantmentsComponent kept = staff.getEnchantments();
        var enchantments = context.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT);
        context.assertTrue(kept.getSize() == 2, "expected 2 enchantments, got " + kept);
        context.assertTrue(kept.getLevel(enchantments.entryOf(Enchantments.UNBREAKING)) == 3, "unbreaking III should stay");
        context.assertTrue(kept.getLevel(enchantments.entryOf(Enchantments.MENDING)) == 1, "mending should stay");
        context.assertTrue(staff.getDamage() == 42, "damage should stay");
        context.assertTrue(staff.getName().getString().equals("Poseidon"), "name should stay");
        context.assertTrue(trident.getEnchantments().getSize() == 7, "the trident itself should not change");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void eyeRecipe(TestContext context) {
        Item ice = Items.PACKED_ICE;
        expect(context, craft(context, ice, ice, ice, ice, Items.ENDER_EYE, ice, ice, ice, ice), ModItems.Antha_Eye, 1);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void upgradeDuplicates(TestContext context) {
        Item d = Items.DIAMOND;
        expect(context, craft(context, d, ModItems.Antha_Upgrade, d, d, Items.PACKED_ICE, d, d, d, d), ModItems.Antha_Upgrade, 2);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void upgradeIsInChests(TestContext context) {
        for (RegistryKey<LootTable> chest : List.of(LootTables.NETHER_BRIDGE_CHEST, LootTables.END_CITY_TREASURE_CHEST,
                LootTables.ANCIENT_CITY_CHEST, LootTables.BASTION_TREASURE_CHEST, LootTables.BASTION_OTHER_CHEST,
                LootTables.BASTION_BRIDGE_CHEST, LootTables.BASTION_HOGLIN_STABLE_CHEST)) {
            int found = upgradesIn(context, chest, 2000);
            // 140 expected; this range is about 6 standard deviations wide on each side.
            context.assertTrue(found > 70 && found < 210, chest.getValue() + " had " + found + " upgrades in 2000 chests");
        }
        context.assertTrue(upgradesIn(context, LootTables.SIMPLE_DUNGEON_CHEST, 2000) == 0, "dungeons should have none");
        context.complete();
    }

    private static int upgradesIn(TestContext context, RegistryKey<LootTable> chest, int chests) {
        LootTable table = context.getWorld().getServer().getReloadableRegistries().getLootTable(chest);
        LootContextParameterSet parameters = new LootContextParameterSet.Builder(context.getWorld())
                .add(LootContextParameters.ORIGIN, Vec3d.ZERO).build(LootContextTypes.CHEST);
        int found = 0;
        for (int i = 0; i < chests; i++) {
            found += table.generateLoot(parameters).stream().filter(stack -> stack.isOf(ModItems.Antha_Upgrade)).mapToInt(ItemStack::getCount).sum();
        }
        return found;
    }
}
