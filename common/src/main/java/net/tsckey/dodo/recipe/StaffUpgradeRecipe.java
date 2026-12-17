package net.tsckey.dodo.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/** Like vanilla's smithing upgrade, but the result keeps only the enchantments that suit the staff. */
public record StaffUpgradeRecipe(Ingredient template, Ingredient base, Ingredient addition, ItemStack result) implements SmithingRecipe {
    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        return template.test(input.template()) && base.test(input.base()) && addition.test(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider lookup) {
        ItemStack stack = input.base().transmuteCopy(result.getItem(), result.getCount());
        stack.applyComponents(result.getComponentsPatch());
        EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.removeIf(
                enchantment -> !enchantment.is(Enchantments.UNBREAKING) && !enchantment.is(Enchantments.MENDING)));
        return stack;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider lookup) {
        return result;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return template.test(stack);
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STAFF_UPGRADE;
    }

    public static class Serializer implements RecipeSerializer<StaffUpgradeRecipe> {
        private static final MapCodec<StaffUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("template").forGetter(StaffUpgradeRecipe::template),
                Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(StaffUpgradeRecipe::base),
                Ingredient.CODEC_NONEMPTY.fieldOf("addition").forGetter(StaffUpgradeRecipe::addition),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(StaffUpgradeRecipe::result)
        ).apply(instance, StaffUpgradeRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, StaffUpgradeRecipe> PACKET_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, StaffUpgradeRecipe::template,
                Ingredient.CONTENTS_STREAM_CODEC, StaffUpgradeRecipe::base,
                Ingredient.CONTENTS_STREAM_CODEC, StaffUpgradeRecipe::addition,
                ItemStack.STREAM_CODEC, StaffUpgradeRecipe::result,
                StaffUpgradeRecipe::new);

        @Override
        public MapCodec<StaffUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StaffUpgradeRecipe> streamCodec() {
            return PACKET_CODEC;
        }
    }
}
