package net.tsckey.dodo.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorSettings;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.world.ArkStructure;

import java.util.OptionalInt;

public class ArkGameTest implements FabricGameTest {
    private static final Identifier ARK = Identifier.of(Antha.MOD_ID, "ark");

    private static StructureTemplate piece(TestContext context, String name) {
        return context.getWorld().getStructureTemplateManager().getTemplate(Identifier.of(Antha.MOD_ID, "ark/" + name)).orElseThrow();
    }

    private static int count(StructureTemplate piece, Block block) {
        return piece.getInfosForBlock(BlockPos.ORIGIN, new StructurePlacementData(), block).size();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void arkPiecesFit(TestContext context) {
        StructureTemplate bow = piece(context, "bow");
        StructureTemplate stern = piece(context, "stern");
        for (Vec3i size : new Vec3i[]{bow.getSize(), stern.getSize()}) {
            context.assertTrue(size.getX() == 15 && size.getZ() <= 48 && size.getY() <= 48, "piece size " + size);
        }
        context.assertTrue(bow.getSize().getZ() + stern.getSize().getZ() == 60, "the ark should be 60 long");
        context.assertTrue(count(bow, ModBlocks.Antha_Spawn_Block) + count(stern, ModBlocks.Antha_Spawn_Block) == 1, "one spawn block");
        var spawnBlock = stern.getInfosForBlock(BlockPos.ORIGIN, new StructurePlacementData(), ModBlocks.Antha_Spawn_Block).getFirst();
        context.assertTrue(spawnBlock.pos().equals(new BlockPos(7, 7, 0)), "on top of the deck, at " + spawnBlock.pos());
        context.assertTrue(stern.getInfosForBlock(BlockPos.ORIGIN, new StructurePlacementData(), Blocks.SPRUCE_PLANKS).stream()
                .anyMatch(info -> info.pos().equals(new BlockPos(7, 6, 0))), "a plank under it");
        for (BlockRotation rotation : BlockRotation.values()) {
            var turned = stern.getInfosForBlock(BlockPos.ORIGIN, new StructurePlacementData().setRotation(rotation), ModBlocks.Antha_Spawn_Block).getFirst();
            context.assertTrue(turned.state().get(AnthaSpawnBlock.FACING) == rotation.rotate(Direction.NORTH), "should face the bow");
        }
        context.assertTrue(count(bow, Blocks.SPRUCE_FENCE) > 20 && count(stern, Blocks.SPRUCE_FENCE) > 20, "railing");
        context.assertTrue(count(bow, Blocks.LADDER) + count(stern, Blocks.LADDER) + count(bow, Blocks.CHAIN) + count(stern, Blocks.CHAIN) == 0, "no way up");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void arkStaysUnderBuildLimit(TestContext context) {
        context.assertTrue(ArkStructure.hullBottom(100, 70, 11, 320).equals(OptionalInt.of(170)), "normal ground");
        context.assertTrue(ArkStructure.hullBottom(249, 60, 11, 320).equals(OptionalInt.of(309)), "highest spot that fits");
        context.assertTrue(ArkStructure.hullBottom(250, 60, 11, 320).isEmpty(), "too high");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void spawnBlockIsUnbreakable(TestContext context) {
        var state = ModBlocks.Antha_Spawn_Block.getDefaultState();
        context.assertTrue(state.getHardness(context.getWorld(), BlockPos.ORIGIN) == -1, "hardness");
        context.assertTrue(ModBlocks.Antha_Spawn_Block.getBlastResistance() >= 3600000, "blast resistance");
        context.assertTrue(state.getPistonBehavior() == PistonBehavior.BLOCK, "pistons");
        context.assertTrue(state.isIn(BlockTags.DRAGON_IMMUNE) && state.isIn(BlockTags.WITHER_IMMUNE), "boss immune");
        BlockPos pos = new BlockPos(2, 2, 2);
        context.setBlockState(pos, state);
        context.assertFalse(Blocks.SNOW.getDefaultState().canPlaceAt(context.getWorld(), context.getAbsolutePos(pos.up())), "snow would cover it");
        context.complete();
    }

    /** Runs the real overworld generator, without building any chunks. */
    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400)
    public void arkFloatsAboveSnowyGround(TestContext context) {
        ServerWorld world = context.getWorld();
        DynamicRegistryManager registries = world.getRegistryManager();
        Structure ark = registries.get(RegistryKeys.STRUCTURE).get(ARK);
        var set = registries.get(RegistryKeys.STRUCTURE_SET).get(Identifier.of(Antha.MOD_ID, "arks"));
        context.assertTrue(ark != null && set != null, "the ark should be registered");
        context.assertTrue(set.placement() instanceof RandomSpreadStructurePlacement spread
                && spread.getSpacing() == 80 && spread.getSeparation() == 20, "same rarity as the mansion");
        context.assertTrue(ark.getValidBiomes().size() == 5, "five biomes");

        ChunkGenerator generator = registries.get(RegistryKeys.WORLD_PRESET).get(WorldPresets.DEFAULT).getOverworld().orElseThrow().chunkGenerator();
        long seed = 12345;
        NoiseConfig noise = NoiseConfig.create(registries.createRegistryLookup(), ChunkGeneratorSettings.OVERWORLD, seed);
        // Same height as the overworld.
        var height = net.minecraft.world.HeightLimitView.create(-64, 384);
        int found = 0;
        int tried = 0;
        for (int x = -60; x < 60 && found < 12; x++) {
            for (int z = -60; z < 60 && found < 12; z++) {
                ChunkPos chunk = new ChunkPos(x * 12, z * 12);
                var biome = generator.getBiomeSource().getBiome(chunk.x << 2, 20, chunk.z << 2, noise.getMultiNoiseSampler());
                if (!ark.getValidBiomes().contains(biome)) {
                    continue;
                }
                tried++;
                StructureStart start = ark.createStructureStart(registries, generator, generator.getBiomeSource(), noise,
                        world.getStructureTemplateManager(), seed, chunk, 0, height, ark.getValidBiomes()::contains);
                if (!start.hasChildren()) {
                    continue;
                }
                found++;
                BlockBox box = start.getBoundingBox();
                int ground = -64;
                for (int bx = box.getMinX(); bx <= box.getMaxX(); bx += 2) {
                    for (int bz = box.getMinZ(); bz <= box.getMaxZ(); bz += 2) {
                        ground = Math.max(ground, generator.getHeightInGround(bx, bz, Heightmap.Type.WORLD_SURFACE_WG, height, noise));
                    }
                }
                int clearance = box.getMinY() - ground;
                // The ark measures every fourth block, so a peak in between can be slightly higher.
                context.assertTrue(clearance >= 57 && clearance <= 80, "floats " + clearance + " above ground at " + box);
                context.assertTrue(box.getMaxY() < 320, "cut off at the build limit: " + box);
                context.assertTrue(start.getChildren().size() == 2 && box.getBlockCountX() * box.getBlockCountZ() == 900, "two joined halves: " + box);
            }
        }
        context.assertTrue(found >= 12, "only " + found + " arks in " + tried + " snowy spots");
        context.complete();
    }
}
