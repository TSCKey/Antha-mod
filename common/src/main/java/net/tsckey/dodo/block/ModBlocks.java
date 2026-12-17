package net.tsckey.dodo.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;

public class ModBlocks {
    public static final Block Antha_Spawn_Block = new AnthaSpawnBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, world, pos, type) -> false)
            .noOcclusion()
            .lightLevel(state -> 7)
            .sound(SoundType.LODESTONE));

    private static final Item ANTHA_SPAWN_BLOCK_ITEM = new BlockItem(Antha_Spawn_Block, new Item.Properties().rarity(Rarity.EPIC));

    public static void register(ModContent.Registrar registrar) {
        ResourceLocation id = Antha.id("antha_spawn_block");
        registrar.register(BuiltInRegistries.BLOCK, id, Antha_Spawn_Block);
        registrar.register(BuiltInRegistries.ITEM, id, ANTHA_SPAWN_BLOCK_ITEM);
    }
}
