package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.tsckey.dodo.entity.custom.StaffShadowEntity;

/** The staff without any light on it, spinning like the thrown one. */
public class StaffShadowRenderer extends EntityRenderer<StaffShadowEntity> {
    private static final float DEGREES_PER_TICK = 40.0F;

    private final ItemRenderer itemRenderer;

    public StaffShadowRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(StaffShadowEntity shadow, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(shadow.getYRot()));
        matrices.mulPose(Axis.XP.rotationDegrees((shadow.tickCount + tickDelta) * DEGREES_PER_TICK));
        matrices.scale(AnthaStaffProjectileRenderer.SCALE, AnthaStaffProjectileRenderer.SCALE, AnthaStaffProjectileRenderer.SCALE);
        itemRenderer.renderStatic(shadow.getStack(), ItemDisplayContext.NONE, 0, OverlayTexture.NO_OVERLAY, matrices, buffers,
                shadow.level(), shadow.getId());
        matrices.popPose();
        super.render(shadow, yaw, tickDelta, matrices, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(StaffShadowEntity shadow) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
