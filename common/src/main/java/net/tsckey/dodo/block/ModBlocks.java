package net.tsckey.dodo.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import net.tsckey.dodo.platform.AnthaPlatform;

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

    public static final Block Slayed_Seal = new BossSealBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, world, pos, type) -> false)
            .lightLevel(state -> 5)
            .sound(SoundType.LODESTONE), SlayedEntity::chainUp);

    public static final Block Kalkabot_Nest = new BossSealBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GREEN)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, world, pos, type) -> false)
            .lightLevel(state -> 7)
            .sound(SoundType.SCULK), KalkabotEntity::enclose);

    public static final Block Miraj_Burrow = new BossSealBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, world, pos, type) -> false)
            .sound(SoundType.STONE), MirajEntity::nestle);

    /** Splits Iram in two. It looks hot, but is safe to walk on. */
    public static final Block Burning_Crack = new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.GOLD)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, world, pos, type) -> false)
            .lightLevel(state -> 13)
            .emissiveRendering((state, world, pos) -> true)
            .sound(SoundType.BASALT));

    public static final Block Iram_Flame = new IramFlameBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE)
            .strength(-1.0F, 3600000.0F)
            .noLootTable()
            .noCollission()
            .noOcclusion()
            .pushReaction(PushReaction.BLOCK)
            .lightLevel(state -> state.getValue(IramFlameBlock.FIRE) ? 9 : 5)
            .emissiveRendering((state, world, pos) -> true)
            .sound(SoundType.WOOL));

    public static final BlockEntityType<BossSealBlockEntity> BOSS_SEAL_ENTITY =
            AnthaPlatform.INSTANCE.blockEntity(BossSealBlockEntity::new, Slayed_Seal, Kalkabot_Nest, Miraj_Burrow);

    private static final Item ANTHA_SPAWN_BLOCK_ITEM = new BlockItem(Antha_Spawn_Block, new Item.Properties().rarity(Rarity.EPIC));

    private static final Item SLAYED_SEAL_ITEM = new BlockItem(Slayed_Seal, new Item.Properties().rarity(Rarity.EPIC));

    private static final Item KALKABOT_NEST_ITEM = new BlockItem(Kalkabot_Nest, new Item.Properties().rarity(Rarity.EPIC));

    private static final Item MIRAJ_BURROW_ITEM = new BlockItem(Miraj_Burrow, new Item.Properties().rarity(Rarity.EPIC));

    public static void register(ModContent.Registrar registrar) {
        ResourceLocation id = Antha.id("antha_spawn_block");
        registrar.register(BuiltInRegistries.BLOCK, id, Antha_Spawn_Block);
        registrar.register(BuiltInRegistries.ITEM, id, ANTHA_SPAWN_BLOCK_ITEM);

        ResourceLocation seal = Antha.id("slayed_seal");
        registrar.register(BuiltInRegistries.BLOCK, seal, Slayed_Seal);
        registrar.register(BuiltInRegistries.ITEM, seal, SLAYED_SEAL_ITEM);
        registrar.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, seal, BOSS_SEAL_ENTITY);

        ResourceLocation nest = Antha.id("kalkabot_nest");
        registrar.register(BuiltInRegistries.BLOCK, nest, Kalkabot_Nest);
        registrar.register(BuiltInRegistries.ITEM, nest, KALKABOT_NEST_ITEM);

        ResourceLocation burrow = Antha.id("miraj_burrow");
        registrar.register(BuiltInRegistries.BLOCK, burrow, Miraj_Burrow);
        registrar.register(BuiltInRegistries.ITEM, burrow, MIRAJ_BURROW_ITEM);

        // Without items: they only belong in Iram.
        registrar.register(BuiltInRegistries.BLOCK, Antha.id("burning_crack"), Burning_Crack);
        registrar.register(BuiltInRegistries.BLOCK, Antha.id("iram_flame"), Iram_Flame);
    }
}
