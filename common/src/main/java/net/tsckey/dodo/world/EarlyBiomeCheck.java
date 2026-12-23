package net.tsckey.dodo.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.structure.Structure;

/** The game only checks a structure's biome after looking for its place. Checking it first skips the slow part in most places. */
final class EarlyBiomeCheck {
    private EarlyBiomeCheck() {
    }

    static boolean passes(Structure.GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()),
                QuartPos.fromBlock(pos.getZ()), context.randomState().sampler()));
    }
}
