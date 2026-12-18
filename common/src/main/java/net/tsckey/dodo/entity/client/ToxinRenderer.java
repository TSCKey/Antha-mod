package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.ToxinEntity;

/** A glowing green blob that always faces the camera. */
public class ToxinRenderer extends EntityRenderer<ToxinEntity> {
    private static final ResourceLocation TEXTURE = Antha.id("textures/entity/kalkabot/toxin.png");
    private static final RenderType LAYER = RenderType.entityCutoutNoCull(TEXTURE);
    private static final float HALF = 0.45F;

    public ToxinRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ToxinEntity toxin, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();
        matrices.translate(0, toxin.getBbHeight() / 2, 0);
        matrices.mulPose(entityRenderDispatcher.cameraOrientation());
        VertexConsumer vertices = vertexConsumers.getBuffer(LAYER);
        vertex(vertices, matrices, -HALF, -HALF, 0, 1);
        vertex(vertices, matrices, HALF, -HALF, 1, 1);
        vertex(vertices, matrices, HALF, HALF, 1, 0);
        vertex(vertices, matrices, -HALF, HALF, 0, 0);
        matrices.popPose();
        super.render(toxin, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static void vertex(VertexConsumer vertices, PoseStack matrices, float x, float y, float u, float v) {
        //? if >=1.21 {
        vertices.addVertex(matrices.last(), x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(matrices.last(), 0, 1, 0);
        //?} else {
        /*vertices.vertex(matrices.last().pose(), x, y, 0).color(-1).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(matrices.last().normal(), 0, 1, 0).endVertex();
        *///?}
    }

    @Override
    public ResourceLocation getTextureLocation(ToxinEntity toxin) {
        return TEXTURE;
    }
}
