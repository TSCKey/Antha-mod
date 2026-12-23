package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.tsckey.dodo.iram.Iram;
import org.jetbrains.annotations.Nullable;

/** Keeps arks, the Slain's arenas, Dragon Islands and all of Iram the way they were made: only creative players can change them, and nothing can blow them up. */
public class StructureProtection {
    /** Only servers know where structures are, so on a client this is only ever true in Iram. */
    public static boolean isProtected(LevelReader world, BlockPos pos) {
        return getProtectedMessage(world, pos) != null;
    }

    @Nullable
    private static String getProtectedMessage(LevelReader world, BlockPos pos) {
        if (world instanceof Level level && Iram.is(level)) {
            return "structure.antha.iram.protected";
        }
        ProtectedStructure structure = find(world, pos);
        return structure == null ? null : structure.getProtectedMessage();
    }

    @Nullable
    private static ProtectedStructure find(LevelReader world, BlockPos pos) {
        StructureManager structures;
        if (world instanceof ServerLevel server) {
            structures = server.structureManager();
        } else if (world instanceof WorldGenRegion region) {
            structures = region.getLevel().structureManager().forWorldGenRegion(region);
        } else {
            return null;
        }
        for (StructureStart start : structures.startsForStructure(new ChunkPos(pos), structure -> structure instanceof ProtectedStructure)) {
            if (start.getStructure() instanceof ProtectedStructure structure && structure.covers(start, pos)) {
                return structure;
            }
        }
        return null;
    }

    /** Whether this player must leave the block alone. Tells them why. */
    public static boolean stops(Player player, Level world, BlockPos pos) {
        if (player.getAbilities().instabuild) {
            return false;
        }
        String message = getProtectedMessage(world, pos);
        if (message == null) {
            return false;
        }
        player.displayClientMessage(Component.translatable(message), true);
        return true;
    }
}
