package net.tsckey.dodo.block;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.tsckey.dodo.Antha;

public class ModBlocks {
    public static final Block Antha_Spawn_Block = registerBlock("antha_spawn_block", new AnthaSpawnBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.BLACK)
            .strength(-1.0F, 3600000.0F)
            .dropsNothing()
            .pistonBehavior(PistonBehavior.BLOCK)
            .allowsSpawning((state, world, pos, type) -> false)
            .nonOpaque()
            .luminance(state -> 7)
            .sounds(BlockSoundGroup.LODESTONE)));

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(Antha.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings().rarity(Rarity.EPIC)));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void registerModBlocks() {
        Antha.LOGGER.info("Registering Mod Blocks for " + Antha.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> entries.add(Antha_Spawn_Block));
    }
}
