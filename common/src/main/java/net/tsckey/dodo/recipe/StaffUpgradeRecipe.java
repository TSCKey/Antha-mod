package net.tsckey.dodo.recipe;

//? if >=1.21 {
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
//?} else {
/*import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.stream.Stream;

// Like vanilla's smithing upgrade, but the result keeps only the enchantments that suit the staff.
public record StaffUpgradeRecipe(ResourceLocation id, Ingredient template, Ingredient base, Ingredient addition, ItemStack result) implements SmithingRecipe {
    @Override
    public boolean matches(Container input, Level world) {
        return template.test(input.getItem(0)) && base.test(input.getItem(1)) && addition.test(input.getItem(2));
    }

    @Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        ItemStack stack = result.copy();
        CompoundTag nbt = input.getItem(1).getTag();
        if (nbt != null) {
            stack.setTag(nbt.copy());
            Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
            enchantments.keySet().removeIf(enchantment -> enchantment != Enchantments.UNBREAKING && enchantment != Enchantments.MENDING);
            EnchantmentHelper.setEnchantments(enchantments, stack);
        }
        return stack;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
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
    public boolean isIncomplete() {
        return Stream.of(template, base, addition).anyMatch(Ingredient::isEmpty);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STAFF_UPGRADE;
    }

    public static class Serializer implements RecipeSerializer<StaffUpgradeRecipe> {
        @Override
        public StaffUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new StaffUpgradeRecipe(id,
                    Ingredient.fromJson(GsonHelper.getNonNull(json, "template")),
                    Ingredient.fromJson(GsonHelper.getNonNull(json, "base")),
                    Ingredient.fromJson(GsonHelper.getNonNull(json, "addition")),
                    ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
        }

        @Override
        public StaffUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new StaffUpgradeRecipe(id, Ingredient.fromNetwork(buffer), Ingredient.fromNetwork(buffer),
                    Ingredient.fromNetwork(buffer), buffer.readItem());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, StaffUpgradeRecipe recipe) {
            recipe.template.toNetwork(buffer);
            recipe.base.toNetwork(buffer);
            recipe.addition.toNetwork(buffer);
            buffer.writeItem(recipe.result);
        }
    }
}
*///?}
