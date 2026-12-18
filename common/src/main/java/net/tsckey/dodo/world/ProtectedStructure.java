package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/** A structure that stays the way it was generated. See {@link StructureProtection}. */
public interface ProtectedStructure {
    /** Whether a block near this structure belongs to it. */
    default boolean covers(StructureStart start, BlockPos pos) {
        return start.getPieces().stream().anyMatch(piece -> piece.getBoundingBox().isInside(pos));
    }

    /** What players read when they try to change it. */
    String getProtectedMessage();
}
