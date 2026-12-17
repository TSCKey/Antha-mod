package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
//? if <1.21 {
/*import com.mojang.math.Axis;
*///?}
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;

/** Like the Eye of Ender's, but evenly lit: the game darkens items seen from the side, which would hide this dark eye. */
public class EyeOfAnthaRenderer extends EntityRenderer<EyeOfAnthaEntity> {
    private final ItemRenderer itemRenderer;

    public EyeOfAnthaRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    protected int getBlockLightLevel(EyeOfAnthaEntity eye, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(EyeOfAnthaEntity eye, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        // Just thrown, it would fill the thrower's screen.
        if (eye.tickCount < 2 && entityRenderDispatcher.camera.getEntity().distanceToSqr(eye) < 12.25) {
            return;
        }
        matrices.pushPose();
        matrices.mulPose(entityRenderDispatcher.cameraOrientation());
        //? if <1.21 {
        /*matrices.mulPose(Axis.YP.rotationDegrees(180.0F));
        *///?}
        // Shades the side facing the camera as if it faced the sky.
        matrices.last().normal().rotationX(-Mth.HALF_PI);
        itemRenderer.renderStatic(eye.getItem(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY,
                matrices, vertexConsumers, eye.level(), eye.getId());
        matrices.popPose();
        super.render(eye, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(EyeOfAnthaEntity eye) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
