package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** The way from the city into Kalkabot's nest, dug after the nest was placed. */
public class NestTunnelPiece extends StructurePiece {
    private static final double HALF_WIDTH = 2.4;
    private static final int HEIGHT = 4;
    private static final int MARGIN = 4;
    /** Where it starts inside the nest, so that it goes through the whole wall. */
    private static final double START = 17.0;
    private static final float WEBS = 0.1F;

    /** On the lowest layer of air: the middle of the nest and the edge of the city. */
    private final BlockPos nest;
    private final BlockPos city;

    public NestTunnelPiece(BlockPos nest, BlockPos city) {
        super(ModStructures.NEST_TUNNEL_PIECE, 0, findBox(nest, city));
        this.nest = nest;
        this.city = city;
    }

    public NestTunnelPiece(CompoundTag nbt) {
        super(ModStructures.NEST_TUNNEL_PIECE, nbt);
        nest = BlockPos.of(nbt.getLong("Nest"));
        city = BlockPos.of(nbt.getLong("City"));
    }

    private static BoundingBox findBox(BlockPos nest, BlockPos city) {
        double start = START / Math.sqrt(nest.distSqr(city));
        BlockPos inside = nest.offset((int) ((city.getX() - nest.getX()) * start), 0, (int) ((city.getZ() - nest.getZ()) * start));
        return BoundingBox.fromCorners(inside.offset(-MARGIN, -1, -MARGIN), city.offset(MARGIN, HEIGHT, MARGIN))
                .encapsulate(BoundingBox.fromCorners(inside.offset(MARGIN, -1, MARGIN), city.offset(-MARGIN, HEIGHT, -MARGIN)));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag nbt) {
        nbt.putLong("Nest", nest.asLong());
        nbt.putLong("City", city.asLong());
    }

    @Override
    public void postProcess(WorldGenLevel world, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunk, BlockPos pivot) {
        double length = Math.sqrt(nest.distSqr(city));
        double dirX = (city.getX() - nest.getX()) / length;
        double dirZ = (city.getZ() - nest.getZ()) / length;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), boundingBox.minX()); x <= Math.min(box.maxX(), boundingBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), boundingBox.minZ()); z <= Math.min(box.maxZ(), boundingBox.maxZ()); z++) {
                double along = (x - nest.getX()) * dirX + (z - nest.getZ()) * dirZ;
                double aside = Math.abs((x - nest.getX()) * dirZ - (z - nest.getZ()) * dirX);
                if (along < START || along > length || aside > HALF_WIDTH + 1) {
                    continue;
                }
                // Lower at its sides. Beyond them it only keeps water and lava out.
                int top = aside > HALF_WIDTH ? -1 : aside > HALF_WIDTH - 1 ? HEIGHT - 2 : HEIGHT - 1;
                for (int y = -1; y <= HEIGHT; y++) {
                    pos.set(x, nest.getY() + y, z);
                    BlockState current = world.getBlockState(pos);
                    boolean partOfNest = KalkabotNestStructure.isInside(x - nest.getX(), y, z - nest.getZ());
                    if (y >= 0 && y <= top) {
                        if (partOfNest || canDig(current)) {
                            // None inside the nest, where nobody could cut them.
                            boolean web = !partOfNest && random.nextFloat() < WEBS;
                            world.setBlock(pos, (web ? Blocks.COBWEB : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    } else if (!partOfNest && (!current.getFluidState().isEmpty() || y < 0 && aside <= HALF_WIDTH
                            && (current.isAir() || canDig(current) && random.nextInt(3) > 0))) {
                        world.setBlock(pos, Blocks.SCULK.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    /** Leaves the city's buildings alone. */
    private static boolean canDig(BlockState state) {
        return state.isAir() || !state.getFluidState().isEmpty() || state.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || state.is(Blocks.SCULK)
                || state.is(Blocks.SCULK_VEIN);
    }
}
