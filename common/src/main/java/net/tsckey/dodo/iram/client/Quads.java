package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Corners of flat shapes, which each version of the game wants written differently. */
final class Quads {
    private Quads() {
    }

    /** For render types of entities: always at full brightness. */
    static void textured(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float alpha) {
        //? if >=1.21 {
        buffer.addVertex(pose, x, y, z).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        //?} else {
        /*buffer.vertex(pose.pose(), x, y, z).color(1.0F, 1.0F, 1.0F, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        *///?}
    }

    static void colored(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float red, float green, float blue, float alpha) {
        //? if >=1.21 {
        buffer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha);
        //?} else {
        /*buffer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha).endVertex();
        *///?}
    }
}
