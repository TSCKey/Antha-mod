package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** The nest, placed from a structure file. The file also has the air inside, which hollows out the rock. */
public class KalkabotNestPiece extends TemplateStructurePiece {
    public KalkabotNestPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos pos) {
        super(ModStructures.KALKABOT_NEST_PIECE, 0, manager, template, template.toString(), placement(), pos);
    }

    public KalkabotNestPiece(StructureTemplateManager manager, CompoundTag nbt) {
        super(ModStructures.KALKABOT_NEST_PIECE, nbt, manager, id -> placement());
    }

    private static StructurePlaceSettings placement() {
        return new StructurePlaceSettings().addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void handleDataMarker(String metadata, BlockPos pos, ServerLevelAccessor world, RandomSource random, BoundingBox box) {
    }
}
