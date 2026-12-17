package net.tsckey.dodo.recipe;

import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;

public class ModRecipes {
    public static final RecipeSerializer<StaffUpgradeRecipe> STAFF_UPGRADE = Registry.register(Registries.RECIPE_SERIALIZER,
            Identifier.of(Antha.MOD_ID, "staff_upgrade"), new StaffUpgradeRecipe.Serializer());

    public static void registerModRecipes() {
        Antha.LOGGER.info("Registering Mod Recipes for " + Antha.MOD_ID);
    }
}
