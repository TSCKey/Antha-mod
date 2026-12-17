package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** The arena's blocks, placed from a structure file after the dome above them was hollowed out. */
public class SlayedArenaPiece extends TemplateStructurePiece {
    public SlayedArenaPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos pos) {
        super(ModStructures.SLAYED_ARENA_PIECE, 0, manager, template, template.toString(), placement(), pos);
    }

    public SlayedArenaPiece(StructureTemplateManager manager, CompoundTag nbt) {
        super(ModStructures.SLAYED_ARENA_PIECE, nbt, manager, id -> placement());
    }

    private static StructurePlaceSettings placement() {
        return new StructurePlaceSettings().addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
    }

    @Override
    public void postProcess(WorldGenLevel world, StructureManager structures, ChunkGenerator generator, RandomSource random,
                            BoundingBox box, ChunkPos chunk, BlockPos pivot) {
        int floor = boundingBox.minY() + SlayedArenaStructure.FLOOR;
        BlockPos middle = boundingBox.getCenter();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), boundingBox.minX()); x <= Math.min(box.maxX(), boundingBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), boundingBox.minZ()); z <= Math.min(box.maxZ(), boundingBox.maxZ()); z++) {
                for (int y = floor; SlayedArenaStructure.isInside(x - middle.getX(), y - floor, z - middle.getZ()); y++) {
                    if (!world.isEmptyBlock(pos.set(x, y, z))) {
                        world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        super.postProcess(world, structures, generator, random, box, chunk, pivot);
    }

    @Override
    protected void handleDataMarker(String metadata, BlockPos pos, ServerLevelAccessor world, RandomSource random, BoundingBox box) {
    }
}
