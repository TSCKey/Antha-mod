package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** One half of the ark, placed from a structure file. */
public class ArkPiece extends TemplateStructurePiece {
    public ArkPiece(StructureTemplateManager manager, ResourceLocation template, Rotation rotation, BlockPos pos) {
        super(ModStructures.ARK_PIECE, 0, manager, template, template.toString(), placement(rotation), pos);
    }

    public ArkPiece(StructureTemplateManager manager, CompoundTag nbt) {
        super(ModStructures.ARK_PIECE, nbt, manager, id -> placement(Rotation.valueOf(nbt.getString("Rot"))));
    }

    private static StructurePlaceSettings placement(Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation)
                .addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag nbt) {
        super.addAdditionalSaveData(context, nbt);
        nbt.putString("Rot", placeSettings.getRotation().name());
    }

    @Override
    protected void handleDataMarker(String metadata, BlockPos pos, ServerLevelAccessor world, RandomSource random, BoundingBox box) {
    }
}
