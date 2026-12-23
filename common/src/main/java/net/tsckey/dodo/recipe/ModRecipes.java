package net.tsckey.dodo.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;

public class ModRecipes {
    public static final RecipeSerializer<StaffUpgradeRecipe> STAFF_UPGRADE = /*? if >=26.1 {*//*StaffUpgradeRecipe.SERIALIZER*//*?} else {*/new StaffUpgradeRecipe.Serializer()/*?}*/;

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.RECIPE_SERIALIZER, Antha.id("staff_upgrade"), STAFF_UPGRADE);
    }
}
