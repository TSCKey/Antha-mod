package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.Identifier;

public final class BeaconRenderer {
    public static final Identifier BEAM_LOCATION = net.minecraft.client.renderer.blockentity.BeaconRenderer.BEAM_LOCATION;

    private BeaconRenderer() {
    }

    public static void renderBeaconBeam(PoseStack matrices, MultiBufferSource buffers, Identifier texture, float tickDelta, float textureScale,
                                        long time, int from, int height, int color, float radius, float glowRadius) {
        net.minecraft.client.renderer.blockentity.BeaconRenderer.submitBeaconBeam(matrices, ((Recorder) buffers).collector, texture, textureScale,
                Math.floorMod(time, 40) + tickDelta, from, height, color, radius, glowRadius);
    }
}
