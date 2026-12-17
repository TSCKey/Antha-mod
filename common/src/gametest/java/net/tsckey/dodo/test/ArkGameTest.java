package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.world.ArkStructure;

import java.util.OptionalInt;

public class ArkGameTest {
    private static final ResourceLocation ARK = ResourceLocation.fromNamespaceAndPath(Antha.MOD_ID, "ark");

    private static StructureTemplate piece(GameTestHelper context, String name) {
        return context.getLevel().getStructureManager().get(ResourceLocation.fromNamespaceAndPath(Antha.MOD_ID, "ark/" + name)).orElseThrow();
    }

    private static int count(StructureTemplate piece, Block block) {
        return piece.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).size();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arkPiecesFit(GameTestHelper context) {
        StructureTemplate bow = piece(context, "bow");
        StructureTemplate stern = piece(context, "stern");
        for (Vec3i size : new Vec3i[]{bow.getSize(), stern.getSize()}) {
            context.assertTrue(size.getX() == 15 && size.getZ() <= 48 && size.getY() <= 48, "piece size " + size);
        }
        context.assertTrue(bow.getSize().getZ() + stern.getSize().getZ() == 60, "the ark should be 60 long");
        context.assertTrue(count(bow, ModBlocks.Antha_Spawn_Block) + count(stern, ModBlocks.Antha_Spawn_Block) == 1, "one spawn block");
        var spawnBlock = stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ModBlocks.Antha_Spawn_Block).getFirst();
        context.assertTrue(spawnBlock.pos().equals(new BlockPos(7, 7, 0)), "on top of the deck, at " + spawnBlock.pos());
        context.assertTrue(stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.SPRUCE_PLANKS).stream()
                .anyMatch(info -> info.pos().equals(new BlockPos(7, 6, 0))), "a plank under it");
        for (Rotation rotation : Rotation.values()) {
            var turned = stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings().setRotation(rotation), ModBlocks.Antha_Spawn_Block).getFirst();
            context.assertTrue(turned.state().getValue(AnthaSpawnBlock.FACING) == rotation.rotate(Direction.NORTH), "should face the bow");
        }
        context.assertTrue(count(bow, Blocks.SPRUCE_FENCE) > 20 && count(stern, Blocks.SPRUCE_FENCE) > 20, "railing");
        context.assertTrue(count(bow, Blocks.LADDER) + count(stern, Blocks.LADDER) + count(bow, Blocks.CHAIN) + count(stern, Blocks.CHAIN) == 0, "no way up");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arkStaysUnderBuildLimit(GameTestHelper context) {
        context.assertTrue(ArkStructure.hullBottom(100, 70, 11, 320).equals(OptionalInt.of(170)), "normal ground");
        context.assertTrue(ArkStructure.hullBottom(249, 60, 11, 320).equals(OptionalInt.of(309)), "highest spot that fits");
        context.assertTrue(ArkStructure.hullBottom(250, 60, 11, 320).isEmpty(), "too high");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void spawnBlockIsUnbreakable(GameTestHelper context) {
        var state = ModBlocks.Antha_Spawn_Block.defaultBlockState();
        context.assertTrue(state.getDestroySpeed(context.getLevel(), BlockPos.ZERO) == -1, "hardness");
        context.assertTrue(ModBlocks.Antha_Spawn_Block.getExplosionResistance() >= 3600000, "blast resistance");
        context.assertTrue(state.getPistonPushReaction() == PushReaction.BLOCK, "pistons");
        context.assertTrue(state.is(BlockTags.DRAGON_IMMUNE) && state.is(BlockTags.WITHER_IMMUNE), "boss immune");
        BlockPos pos = new BlockPos(2, 2, 2);
        context.setBlock(pos, state);
        context.assertFalse(Blocks.SNOW.defaultBlockState().canSurvive(context.getLevel(), context.absolutePos(pos.above())), "snow would cover it");
        context.succeed();
    }

    /** Runs the real overworld generator, without building any chunks. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 400)
    public void arkFloatsAboveSnowyGround(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        RegistryAccess registries = world.registryAccess();
        Structure ark = registries.registryOrThrow(Registries.STRUCTURE).get(ARK);
        var set = registries.registryOrThrow(Registries.STRUCTURE_SET).get(ResourceLocation.fromNamespaceAndPath(Antha.MOD_ID, "arks"));
        context.assertTrue(ark != null && set != null, "the ark should be registered");
        context.assertTrue(set.placement() instanceof RandomSpreadStructurePlacement spread
                && spread.spacing() == 80 && spread.separation() == 20, "same rarity as the mansion");
        context.assertTrue(ark.biomes().size() == 5, "five biomes");

        ChunkGenerator generator = registries.registryOrThrow(Registries.WORLD_PRESET).get(WorldPresets.NORMAL).overworld().orElseThrow().generator();
        long seed = 12345;
        RandomState noise = RandomState.create(registries.asGetterLookup(), NoiseGeneratorSettings.OVERWORLD, seed);
        // Same height as the overworld.
        var height = net.minecraft.world.level.LevelHeightAccessor.create(-64, 384);
        int found = 0;
        int tried = 0;
        for (int x = -60; x < 60 && found < 12; x++) {
            for (int z = -60; z < 60 && found < 12; z++) {
                ChunkPos chunk = new ChunkPos(x * 12, z * 12);
                var biome = generator.getBiomeSource().getNoiseBiome(chunk.x << 2, 20, chunk.z << 2, noise.sampler());
                if (!ark.biomes().contains(biome)) {
                    continue;
                }
                tried++;
                StructureStart start = ark.generate(registries, generator, generator.getBiomeSource(), noise,
                        world.getStructureManager(), seed, chunk, 0, height, ark.biomes()::contains);
                if (!start.isValid()) {
                    continue;
                }
                found++;
                BoundingBox box = start.getBoundingBox();
                int ground = -64;
                for (int bx = box.minX(); bx <= box.maxX(); bx += 2) {
                    for (int bz = box.minZ(); bz <= box.maxZ(); bz += 2) {
                        ground = Math.max(ground, generator.getFirstOccupiedHeight(bx, bz, Heightmap.Types.WORLD_SURFACE_WG, height, noise));
                    }
                }
                int clearance = box.minY() - ground;
                // The ark measures every fourth block, so a peak in between can be slightly higher.
                context.assertTrue(clearance >= 57 && clearance <= 80, "floats " + clearance + " above ground at " + box);
                context.assertTrue(box.maxY() < 320, "cut off at the build limit: " + box);
                context.assertTrue(start.getPieces().size() == 2 && box.getXSpan() * box.getZSpan() == 900, "two joined halves: " + box);
            }
        }
        context.assertTrue(found >= 12, "only " + found + " arks in " + tried + " snowy spots");
        context.succeed();
    }
}
