package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.tsckey.dodo.entity.custom.SlayedBodyEntity;

/** Draws the Slain falling and lying, and the staff that absorbs him. His fires have gone out. */
public class SlayedBodyRenderer extends EntityRenderer<SlayedBodyEntity> {
    /** How far the body turns while it is drawn into the staff. */
    private static final float SWIRL_DEGREES = 540.0F;

    private final SlayedModel model;
    private final ItemRenderer items;

    public SlayedBodyRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new SlayedModel(context.bakeLayer(SlayedModel.LAYER));
        items = context.getItemRenderer();
        shadowRadius = 1.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(SlayedBodyEntity body) {
        return SlayedRenderer.TEXTURE;
    }

    /** He and the staff reach far out of his box. */
    @Override
    public boolean shouldRender(SlayedBodyEntity body, Frustum frustum, double x, double y, double z) {
        return body.shouldRender(x, y, z) && frustum.isVisible(body.getBoundingBox().inflate(3.0));
    }

    @Override
    public void render(SlayedBodyEntity body, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        float time = body.getAbsorbTime(tickDelta);
        float gone = Mth.clamp((time - SlayedBodyEntity.RISE_TICKS) / (SlayedBodyEntity.CHANGE_TICK - SlayedBodyEntity.RISE_TICKS), 0.0F, 1.0F);
        if (gone < 1.0F) {
            drawBody(body, tickDelta, gone * gone, matrices, vertexConsumers, light);
        }
        if (body.isAbsorbed()) {
            drawStaff(body, time, matrices, vertexConsumers);
        }
        super.render(body, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void drawBody(SlayedBodyEntity body, float tickDelta, float gone, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();
        matrices.translate(0, SlayedBodyEntity.STAFF_HEIGHT * gone, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - body.getYRot() + SWIRL_DEGREES * gone));
        // As in LivingEntityRenderer.
        float scale = SlayedRenderer.SCALE * (1.0F - gone);
        matrices.scale(-scale, -scale, scale);
        matrices.translate(0.0F, -1.501F, 0.0F);
        model.showFall(body.getFallTime(tickDelta));
        model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(SlayedRenderer.TEXTURE)), light, OverlayTexture.NO_OVERLAY
                /*? if <1.21 {*//*, 1.0F, 1.0F, 1.0F, 1.0F*//*?}*/);
        matrices.popPose();
    }

    /** Rises out of him, then spins faster and faster until it has changed. */
    private void drawStaff(SlayedBodyEntity body, float time, PoseStack matrices, MultiBufferSource vertexConsumers) {
        float risen = Mth.sin(Math.min(1.0F, time / SlayedBodyEntity.RISE_TICKS) * Mth.HALF_PI);
        float spinning = Math.min(time, SlayedBodyEntity.CHANGE_TICK);
        float slowing = time - spinning;
        matrices.pushPose();
        matrices.translate(0, Mth.lerp(risen, 1.0F, SlayedBodyEntity.STAFF_HEIGHT), 0);
        matrices.mulPose(Axis.YP.rotationDegrees(spinning * spinning * 0.3F + slowing * 12.0F));
        float scale = AnthaStaffProjectileRenderer.SCALE;
        matrices.scale(scale, scale, scale);
        items.renderStatic(body.getStaff(), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                matrices, vertexConsumers, body.level(), body.getId());
        matrices.popPose();
    }
}
