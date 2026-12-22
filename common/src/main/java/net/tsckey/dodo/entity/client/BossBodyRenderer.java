package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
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
import net.tsckey.dodo.entity.custom.BossBodyEntity;

/** Draws a boss falling and lying, and the staff that absorbs him. */
public abstract class BossBodyRenderer<T extends BossBodyEntity> extends EntityRenderer<T> {
    /** How far the body turns while it is drawn into the staff. */
    private static final float SWIRL_DEGREES = 540.0F;

    private final ResourceLocation texture;
    private final float size;
    private final ItemRenderer items;

    public BossBodyRenderer(EntityRendererProvider.Context context, ResourceLocation texture, float size) {
        super(context);
        this.texture = texture;
        this.size = size;
        items = context.getItemRenderer();
        shadowRadius = 1.0F;
    }

    /** His model, this many ticks after he was beaten. */
    protected abstract EntityModel<?> pose(float ticks);

    @Override
    public ResourceLocation getTextureLocation(T body) {
        return texture;
    }

    /** He and the staff reach far out of his box. */
    @Override
    public boolean shouldRender(T body, Frustum frustum, double x, double y, double z) {
        return body.shouldRender(x, y, z) && frustum.isVisible(body.getBoundingBox().inflate(3.0));
    }

    @Override
    public void render(T body, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        float time = body.getAbsorbTime(tickDelta);
        float gone = Mth.clamp((time - BossBodyEntity.RISE_TICKS) / (BossBodyEntity.CHANGE_TICK - BossBodyEntity.RISE_TICKS), 0.0F, 1.0F);
        if (gone < 1.0F) {
            drawBody(body, tickDelta, gone * gone, matrices, vertexConsumers, light);
        }
        if (body.isAbsorbed()) {
            drawStaff(body, time, matrices, vertexConsumers);
        }
        super.render(body, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void drawBody(T body, float tickDelta, float gone, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();
        matrices.translate(0, BossBodyEntity.STAFF_HEIGHT * gone, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - body.getYRot() + SWIRL_DEGREES * gone));
        // As in LivingEntityRenderer.
        float scale = size * (1.0F - gone);
        matrices.scale(-scale, -scale, scale);
        matrices.translate(0.0F, -1.501F, 0.0F);
        EntityModel<?> model = pose(body.getFallTime(tickDelta));
        model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(texture)), light, OverlayTexture.NO_OVERLAY
                /*? if <1.21 {*//*, 1.0F, 1.0F, 1.0F, 1.0F*//*?}*/);
        matrices.popPose();
    }

    /** Rises out of him, then spins faster and faster until it has changed. */
    private void drawStaff(T body, float time, PoseStack matrices, MultiBufferSource vertexConsumers) {
        float risen = Mth.sin(Math.min(1.0F, time / BossBodyEntity.RISE_TICKS) * Mth.HALF_PI);
        float spinning = Math.min(time, BossBodyEntity.CHANGE_TICK);
        float slowing = time - spinning;
        matrices.pushPose();
        matrices.translate(0, Mth.lerp(risen, 1.0F, BossBodyEntity.STAFF_HEIGHT), 0);
        matrices.mulPose(Axis.YP.rotationDegrees(spinning * spinning * 0.3F + slowing * 12.0F));
        float scale = AnthaStaffProjectileRenderer.SCALE;
        matrices.scale(scale, scale, scale);
        items.renderStatic(body.getStaff(), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                matrices, vertexConsumers, body.level(), body.getId());
        matrices.popPose();
    }
}
