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

/** Keeps arks the way they were generated: only creative players can change them, and nothing can blow them up. */
public class ArkProtection {
    /** Only servers know where arks are, so this is always false on a client. */
    public static boolean isArk(LevelReader world, BlockPos pos) {
        StructureManager structures;
        if (world instanceof ServerLevel server) {
            structures = server.structureManager();
        } else if (world instanceof WorldGenRegion region) {
            structures = region.getLevel().structureManager().forWorldGenRegion(region);
        } else {
            return false;
        }
        for (StructureStart ark : structures.startsForStructure(new ChunkPos(pos), structure -> structure instanceof ArkStructure)) {
            if (structures.structureHasPieceAt(pos, ark)) {
                return true;
            }
        }
        return false;
    }

    /** Whether this player must leave the block alone. Tells them why. */
    public static boolean stops(Player player, Level world, BlockPos pos) {
        if (player.getAbilities().instabuild || !isArk(world, pos)) {
            return false;
        }
        player.displayClientMessage(Component.translatable("structure.antha.ark.protected"), true);
        return true;
    }
}
