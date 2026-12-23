package net.tsckey.dodo;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.entity.ModEntities;
//? if >=1.21 {
import net.tsckey.dodo.item.ModComponents;
//?}
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.recipe.ModRecipes;
import net.tsckey.dodo.world.ModStructures;

/** Everything the mod adds to the game's registries. The loader calls this while they are open. */
public final class ModContent {
    private ModContent() {
    }

    public static void register(Registrar registrar) {
        ModGameRules.register(registrar);
        //? if >=26.1 {
        /*net.tsckey.dodo.iram.Iram.register(registrar);
        *///?}
        //? if >=1.21 {
        ModComponents.register(registrar);
        //?}
        ModBlocks.register(registrar);
        ModItems.register(registrar);
        ModEffects.register(registrar);
        ModEntities.register(registrar);
        ModRecipes.register(registrar);
        ModStructures.register(registrar);
    }

    /** Takes every object; a loader that fills one registry at a time skips the others. */
    @FunctionalInterface
    public interface Registrar {
        <T> void register(Registry<T> registry, ResourceLocation id, T object);
    }
}
