package net.tsckey.dodo.iram.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.tsckey.dodo.iram.Iram;

/** Sand pours over the pale edge into the void. */
final class IramAmbience {
    private static final float RADIUS = 23.9F;
    private static final int GRAINS = 5;

    private IramAmbience() {
    }

    static void tick(ClientLevel world, LocalPlayer player) {
        if (CollapseScene.getSkyProgress(0.0F) > 0.0F) {
            // The edge it falls from is gone.
            return;
        }
        BlockPos middle = Iram.getMiddle(Math.round((float) player.getX() / Iram.SPACING));
        RandomSource random = world.getRandom();
        for (int i = 0; i < GRAINS; i++) {
            // A few places where it always falls, and some that come and go. The pale half is the one with the larger x.
            float angle = random.nextInt(3) == 0 ? (random.nextFloat() - 0.5F) * 2.7F : -1.2F + 0.48F * random.nextInt(6) + 0.05F * random.nextFloat();
            double x = middle.getX() + 0.5 + Mth.cos(angle) * RADIUS;
            double z = middle.getZ() + 0.5 + Mth.sin(angle) * RADIUS;
            world.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), true,/*? if >=26.1 {*//* false,*//*?}*/
                    x, middle.getY() - 0.3 - random.nextFloat() * 6, z, 0, 0, 0);
        }
    }
}
