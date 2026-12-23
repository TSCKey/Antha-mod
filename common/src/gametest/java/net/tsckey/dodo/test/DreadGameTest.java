package net.tsckey.dodo.test;

import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;
//?} else {
/*import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
*///?}
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.item.ModItems;

import java.util.Arrays;
import java.util.List;

/** The egg, its shell and the effect. What Dread leads to is in IramGameTest. */
public class DreadGameTest {
    private static ItemStack cook(GameTestHelper context, RecipeType<? extends net.minecraft.world.item.crafting.AbstractCookingRecipe> type) {
        var input = new /*? if >=1.21 {*/SingleRecipeInput/*?} else {*//*SimpleContainer*//*?}*/(new ItemStack(Items.DRAGON_EGG));
        return context.getLevel().getRecipeManager().getRecipeFor(type, input, context.getLevel())
                .map(recipe -> recipe/*? if >=1.21 {*/.value()/*?}*/.assemble(input, context.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void dragonEggCanBeCooked(GameTestHelper context) {
        for (var type : List.of(RecipeType.SMELTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING)) {
            context.assertTrue(cook(context, type).is(ModItems.Cooked_Dragon_Egg), "no cooked egg from " + type);
        }
        context.succeed();
    }

    /** Crafts, and counts the glass bottles that are left in the grid. */
    private static void refill(GameTestHelper context, int bottles, Item... with) {
        Item[] items = Arrays.copyOf(new Item[]{ModItems.Dragon_Egg_Shell}, 9);
        Arrays.fill(items, 1, 9, Items.AIR);
        System.arraycopy(with, 0, items, 1, with.length);
        //? if >=1.21 {
        var input = CraftingInput.of(3, 3, Arrays.stream(items).map(ItemStack::new).toList());
        //?} else {
        /*var input = new TransientCraftingContainer(null, 3, 3, NonNullList.of(ItemStack.EMPTY, Arrays.stream(items).map(ItemStack::new).toArray(ItemStack[]::new)));
        *///?}
        var recipe = context.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, context.getLevel())
                .orElseThrow(() -> new IllegalStateException("no recipe for " + Arrays.toString(with)))/*? if >=1.21 {*/.value()/*?}*/;
        ItemStack made = recipe.assemble(input, context.getLevel().registryAccess());
        context.assertTrue(made.is(Items.DRAGON_EGG) && made.getCount() == 1, "made " + made);
        NonNullList<ItemStack> left = recipe.getRemainingItems(input);
        int found = left.stream().filter(stack -> stack.is(Items.GLASS_BOTTLE)).mapToInt(ItemStack::getCount).sum();
        context.assertTrue(found == bottles, found + " bottles left");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void shellCanBeRefilled(GameTestHelper context) {
        refill(context, 4, Items.DRAGON_BREATH, Items.DRAGON_BREATH, Items.DRAGON_BREATH, Items.DRAGON_BREATH);
        refill(context, 0, Items.DRAGON_HEAD);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void eatingGivesDreadAndLeavesTheShell(GameTestHelper context) {
        Player player = AnthaGameTests.player(context);
        ItemStack left = new ItemStack(ModItems.Cooked_Dragon_Egg).finishUsingItem(context.getLevel(), player);
        context.assertTrue(left.is(ModItems.Dragon_Egg_Shell), "left " + left);
        context.assertTrue(ModEffects.hasDread(player), "no Dread");
        var effect = player.getEffect(ModEffects.dread());
        context.assertTrue(effect.isInfiniteDuration(), "Dread ends by itself");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void milkEndsDread(GameTestHelper context) {
        Player player = AnthaGameTests.player(context);
        ModEffects.giveDread(player);
        new ItemStack(Items.MILK_BUCKET).finishUsingItem(context.getLevel(), player);
        context.assertTrue(!ModEffects.hasDread(player), "still has Dread");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void dreadSurvivesATotem(GameTestHelper context) {
        Player player = AnthaGameTests.player(context);
        ModEffects.giveDread(player);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        player.hurt(context.getLevel().damageSources().magic(), 1000);
        context.assertTrue(player.isAlive() && player.getOffhandItem().isEmpty(), "the totem did nothing");
        context.assertTrue(ModEffects.hasDread(player), "the totem ended Dread");
        context.succeed();
    }
}
