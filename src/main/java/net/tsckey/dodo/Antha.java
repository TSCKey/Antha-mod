package net.tsckey.dodo;

import net.fabricmc.api.ModInitializer;


import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.loot.ModLootTables;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import net.tsckey.dodo.recipe.ModRecipes;
import net.tsckey.dodo.world.ModStructures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Antha implements ModInitializer {
	public static final String MOD_ID = "antha";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModEntities.registerModEntities();
		ModStructures.registerModStructures();
		ModRecipes.registerModRecipes();
		ShowAnthaTitlePayload.register();
		ModLootTables.registerModLootTables();
	}
}