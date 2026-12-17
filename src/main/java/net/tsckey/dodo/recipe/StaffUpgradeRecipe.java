package net.tsckey.dodo.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

/** Like vanilla's smithing upgrade, but the result keeps only the enchantments that suit the staff. */
public record StaffUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result) implements SmithingRecipe {
    @Override
    public boolean matches(SmithingRecipeInput input, World world) {
        return template.test(input.template()) && base.test(input.base()) && addition.test(input.addition());
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        ItemStack stack = input.base().copyComponentsToNewStack(result.getItem(), result.getCount());
        stack.applyUnvalidatedChanges(result.getComponentChanges());
        EnchantmentHelper.apply(stack, enchantments -> enchantments.remove(
                enchantment -> !enchantment.matchesKey(Enchantments.UNBREAKING) && !enchantment.matchesKey(Enchantments.MENDING)));
        return stack;
    }

    @Override
    public ItemStack getResult(RegistryWrapper.WrapperLookup lookup) {
        return result;
    }

    @Override
    public boolean testTemplate(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean testBase(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean testAddition(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STAFF_UPGRADE;
    }

    public static class Serializer implements RecipeSerializer<StaffUpgradeRecipe> {
        private static final MapCodec<StaffUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.DISALLOW_EMPTY_CODEC.fieldOf("template").forGetter(StaffUpgradeRecipe::template),
                Ingredient.DISALLOW_EMPTY_CODEC.fieldOf("base").forGetter(StaffUpgradeRecipe::base),
                Ingredient.DISALLOW_EMPTY_CODEC.fieldOf("addition").forGetter(StaffUpgradeRecipe::addition),
                ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(StaffUpgradeRecipe::result)
        ).apply(instance, StaffUpgradeRecipe::new));

        private static final PacketCodec<RegistryByteBuf, StaffUpgradeRecipe> PACKET_CODEC = PacketCodec.tuple(
                Ingredient.PACKET_CODEC, StaffUpgradeRecipe::template,
                Ingredient.PACKET_CODEC, StaffUpgradeRecipe::base,
                Ingredient.PACKET_CODEC, StaffUpgradeRecipe::addition,
                ItemStack.PACKET_CODEC, StaffUpgradeRecipe::result,
                StaffUpgradeRecipe::new);

        @Override
        public MapCodec<StaffUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public PacketCodec<RegistryByteBuf, StaffUpgradeRecipe> packetCodec() {
            return PACKET_CODEC;
        }
    }
}
