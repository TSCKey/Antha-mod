package net.tsckey.dodo.test;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;
import net.tsckey.dodo.world.ArkPiece;
import net.tsckey.dodo.world.StructureProtection;
import net.tsckey.dodo.world.ArkStructure;

import java.util.List;
import java.util.OptionalInt;

public class ArkGameTest {
    private static final ResourceLocation ARK = Antha.id("ark");

    private static StructureTemplate piece(GameTestHelper context, String name) {
        return context.getLevel().getStructureManager().get(Antha.id("ark/" + name)).orElseThrow();
    }

    private static int count(StructureTemplate piece, Block block) {
        return piece.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), block).size();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arkPiecesFit(GameTestHelper context) {
        StructureTemplate bow = piece(context, "bow");
        StructureTemplate stern = piece(context, "stern");
        for (Vec3i size : new Vec3i[]{bow.getSize(), stern.getSize()}) {
            context.assertTrue(size.getX() == 23 && size.getY() == 24 && size.getZ() <= 48, "piece size " + size);
        }
        context.assertTrue(bow.getSize().getZ() + stern.getSize().getZ() == 72, "the ark should be 72 long");
        context.assertTrue(count(bow, ModBlocks.Antha_Spawn_Block) + count(stern, ModBlocks.Antha_Spawn_Block) == 1, "one spawn block");
        var spawnBlock = stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ModBlocks.Antha_Spawn_Block).get(0);
        context.assertTrue(spawnBlock.pos().equals(new BlockPos(11, 10, 0)), "on top of the deck, at " + spawnBlock.pos());
        context.assertTrue(stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.POLISHED_BLACKSTONE).stream()
                .anyMatch(info -> info.pos().equals(new BlockPos(11, 9, 0))), "deck under it");
        for (Rotation rotation : Rotation.values()) {
            var turned = stern.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings().setRotation(rotation), ModBlocks.Antha_Spawn_Block).get(0);
            context.assertTrue(turned.state().getValue(AnthaSpawnBlock.FACING) == rotation.rotate(Direction.NORTH), "should face the bow");
        }
        context.assertTrue(count(bow, Blocks.NETHER_BRICK_FENCE) > 20 && count(stern, Blocks.NETHER_BRICK_FENCE) > 20, "railing");
        context.assertTrue(count(bow, Blocks.LADDER) + count(stern, Blocks.LADDER) + /*? if >=26.1 {*//*count(bow, Blocks.IRON_CHAIN) + count(stern, Blocks.IRON_CHAIN)*//*?} else {*/count(bow, Blocks.CHAIN) + count(stern, Blocks.CHAIN)/*?}*/ == 0, "no way up");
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

    /**
     * Tells the game that half an ark is high above the test, out of the way of other tests, without building it.
     * Returns a spot on its deck with a plank as the floor.
     */
    private static BlockPos arkAbove(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        BlockPos corner = context.absolutePos(new BlockPos(0, 80, 0));
        Structure ark = world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ARK);
        ArkPiece piece = new ArkPiece(world.getStructureManager(), Antha.id("ark/bow"), Rotation.NONE, corner);
        BlockPos spot = corner.offset(2, 10, 2);
        ChunkPos chunk = new ChunkPos(spot);
        world.getChunk(chunk.x, chunk.z).setStartForStructure(ark, new StructureStart(ark, chunk, 0, new PiecesContainer(List.of(piece))));
        world.getChunk(chunk.x, chunk.z).addReferenceForStructure(ark, chunk.toLong());
        world.setBlockAndUpdate(spot.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        return spot;
    }

    private static void useOnTop(Player player, ItemStack stack, BlockPos floor) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false)));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arkCannotBeChanged(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        BlockPos spot = arkAbove(context);
        BlockPos floor = spot.below();
        BlockPos elsewhere = context.absolutePos(new BlockPos(2, 3, 2));
        world.setBlockAndUpdate(elsewhere.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        Player player = AnthaGameTests.player(context);
        context.assertTrue(StructureProtection.isProtected(world, spot) && !StructureProtection.isProtected(world, elsewhere), "where the ark is");

        useOnTop(player, new ItemStack(Items.STONE, 5), floor);
        context.assertTrue(world.getBlockState(spot).isAir() && player.getMainHandItem().getCount() == 5, "no placing on the ark");
        useOnTop(player, new ItemStack(Items.FLINT_AND_STEEL), floor);
        context.assertTrue(world.getBlockState(spot).isAir(), "no fires on the ark");
        context.assertFalse(player.mayUseItemAt(spot, Direction.UP, new ItemStack(Items.WATER_BUCKET)), "no buckets on the ark");
        context.assertTrue(player.blockActionRestricted(world, floor, GameType.SURVIVAL), "no breaking on the ark");

        useOnTop(player, new ItemStack(Items.STONE, 5), elsewhere.below());
        context.assertTrue(world.getBlockState(elsewhere).is(Blocks.STONE), "placing works elsewhere");
        context.assertFalse(player.blockActionRestricted(world, elsewhere, GameType.SURVIVAL), "breaking works elsewhere");

        player.getAbilities().instabuild = true;
        context.assertFalse(player.blockActionRestricted(world, floor, GameType.CREATIVE), "creative players may break");
        useOnTop(player, new ItemStack(Items.STONE, 5), floor);
        context.assertTrue(world.getBlockState(spot).is(Blocks.STONE), "creative players may build");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "ark_found")
    public void standingOnTheArkIsAnAdvancement(GameTestHelper context) {
        BlockPos spot = arkAbove(context);
        ServerPlayer player = AnthaFightGameTest.join(context, GameType.SURVIVAL, 0, 0, 0);
        // The game does this every second.
        CriteriaTriggers.LOCATION.trigger(player);
        context.assertFalse(AdvancementGameTest.has(player, "find_ark"), "not there yet");
        player.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
        CriteriaTriggers.LOCATION.trigger(player);
        context.assertTrue(AdvancementGameTest.has(player, "find_ark"), "on the ark");
        AnthaFightGameTest.finish(context);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arkKeepsOutSnowFireAndExplosions(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        BlockPos spot = arkAbove(context);
        BlockPos horns = spot.atY(context.absolutePos(new BlockPos(0, 80 + 24, 0)).getY());
        world.setBlockAndUpdate(horns.below(), Blocks.BLACKSTONE.defaultBlockState());
        BlockPos elsewhere = context.absolutePos(new BlockPos(2, 3, 2));
        world.setBlockAndUpdate(elsewhere.below(), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        for (Block block : new Block[]{Blocks.SNOW, Blocks.FIRE}) {
            context.assertFalse(block.defaultBlockState().canSurvive(world, spot), block + " on the deck");
            context.assertTrue(block.defaultBlockState().canSurvive(world, elsewhere), block + " elsewhere");
        }
        context.assertFalse(StructureProtection.isProtected(world, horns), "the horns should end below this");
        context.assertFalse(Blocks.SNOW.defaultBlockState().canSurvive(world, horns), "snow on the horns");

        world.explode(null, spot.getX() + 0.5, spot.getY() + 0.5, spot.getZ() + 0.5, 3, Level.ExplosionInteraction.TNT);
        context.assertTrue(world.getBlockState(spot.below()).is(Blocks.DARK_OAK_PLANKS), "the deck should survive explosions");
        world.explode(null, elsewhere.getX() + 0.5, elsewhere.getY() + 0.5, elsewhere.getZ() + 0.5, 3, Level.ExplosionInteraction.TNT);
        context.assertTrue(world.getBlockState(elsewhere.below()).isAir(), "explosions work elsewhere");
        context.succeed();
    }

    /** Runs the real overworld generator, without building any chunks. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 400)
    public void arkFloatsAboveSnowyGround(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        RegistryAccess registries = world.registryAccess();
        Structure ark = registries.registryOrThrow(Registries.STRUCTURE).get(ARK);
        var set = registries.registryOrThrow(Registries.STRUCTURE_SET).get(Antha.id("arks"));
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
                context.assertTrue(start.getPieces().size() == 2 && box.getXSpan() * box.getZSpan() == 23 * 72, "two joined halves: " + box);
                BlockPos eyeTarget = EyeOfAnthaItem.aboveSpawnBlock(start);
                context.assertTrue(box.isInside(eyeTarget) && eyeTarget.getY() == box.minY() + 11, "eyes should fly to the deck, not " + eyeTarget);
            }
        }
        context.assertTrue(found >= 12, "only " + found + " arks in " + tried + " snowy spots");
        context.succeed();
    }
}
