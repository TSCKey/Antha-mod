package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;

/** What burns around the Nasnas and his shadow, and the hole they come out of. */
final class Aura {
    private static final RenderType VIOLET = RenderType.entityTranslucentEmissive(Antha.id("textures/entity/nasnas/aura.png"));
    private static final RenderType FIRE = RenderType.entityTranslucentEmissive(Antha.id("textures/entity/nasnas/aura_fire.png"));
    private static final RenderType HOLE = RenderType.entityTranslucentEmissive(Antha.id("textures/entity/nasnas/hole.png"));
    private static final int FLAMES = 14;

    private Aura() {
    }

    /** Violet flames that always face the camera, in two rings. */
    static void draw(float cameraYaw, float time, float strength, PoseStack matrices, MultiBufferSource buffers) {
        draw(VIOLET, cameraYaw, time, strength, 1.0F, 0.0F, 0.0F, matrices, buffers);
    }

    /** Fire on his left, and violet flames on the shadow's side. */
    static void drawSplit(float cameraYaw, float time, float strength, float size, float bodyYaw, PoseStack matrices, MultiBufferSource buffers) {
        draw(VIOLET, cameraYaw, time, strength, size, bodyYaw, -1.0F, matrices, buffers);
        draw(FIRE, cameraYaw, time, strength, size, bodyYaw, 1.0F, matrices, buffers);
    }

    /** @param side only the flames on his left for 1 or on his right for -1, or all of them for 0 */
    private static void draw(RenderType type, float cameraYaw, float time, float strength, float size, float bodyYaw, float side,
                             PoseStack matrices, MultiBufferSource buffers) {
        VertexConsumer vertices = buffers.getBuffer(type);
        Vec3 front = Vec3.directionFromRotation(0.0F, bodyYaw);
        for (int i = 0; i < FLAMES; i++) {
            float angle = i * 2.4F;
            float distance = (i % 2 == 0 ? 0.45F : 0.8F) * size;
            float x = Mth.cos(angle) * distance;
            float z = Mth.sin(angle) * distance;
            if (side != 0.0F && (x * front.z - z * front.x) * side < 0.0) {
                continue;
            }
            float height = (i % 2 == 0 ? 2.7F : 1.5F) * (0.85F + 0.2F * Mth.sin(time * 0.13F + i * 1.9F)) * size;
            float half = (i % 2 == 0 ? 0.42F : 0.34F) * size;
            float u = (i + Mth.floor(time / 4.0F)) % 4 / 4.0F;
            matrices.pushPose();
            matrices.translate(x, 0.0F, z);
            matrices.mulPose(Axis.YP.rotationDegrees(-cameraYaw));
            PoseStack.Pose pose = matrices.last();
            float alpha = 0.6F * strength;
            Quads.textured(vertices, pose, -half, 0.0F, 0.0F, u, 1.0F, alpha);
            Quads.textured(vertices, pose, half, 0.0F, 0.0F, u + 0.25F, 1.0F, alpha);
            Quads.textured(vertices, pose, half, height, 0.0F, u + 0.25F, 0.0F, alpha);
            Quads.textured(vertices, pose, -half, height, 0.0F, u, 0.0F, alpha);
            matrices.popPose();
        }
    }

    static void drawHole(float size, float turn, PoseStack matrices, MultiBufferSource buffers) {
        if (size <= 0.0F) {
            return;
        }
        matrices.pushPose();
        matrices.translate(0.0F, 0.02F, 0.0F);
        matrices.mulPose(Axis.YP.rotationDegrees(turn));
        VertexConsumer vertices = buffers.getBuffer(HOLE);
        PoseStack.Pose pose = matrices.last();
        Quads.textured(vertices, pose, -size, 0.0F, size, 0.0F, 1.0F, 1.0F);
        Quads.textured(vertices, pose, size, 0.0F, size, 1.0F, 1.0F, 1.0F);
        Quads.textured(vertices, pose, size, 0.0F, -size, 1.0F, 0.0F, 1.0F);
        Quads.textured(vertices, pose, -size, 0.0F, -size, 0.0F, 0.0F, 1.0F);
        matrices.popPose();
    }

    /** Draws a model more or less see-through. */
    static void drawModel(Model model, VertexConsumer vertices, float alpha, PoseStack matrices, int light) {
        //? if >=1.21 {
        model.renderToBuffer(matrices, vertices, light, OverlayTexture.NO_OVERLAY, Mth.floor(alpha * 255) << 24 | 0xFFFFFF);
        //?} else {
        /*model.renderToBuffer(matrices, vertices, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
        *///?}
    }
}
