package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.tsckey.dodo.entity.custom.SlayedEntity;

import java.util.function.Consumer;

/** The small fires burning in his chest and on what is left of his feet. */
public class SlayedFireFeatureRenderer extends RenderLayer<SlayedEntity, SlayedModel> {
    private final BlockRenderDispatcher blocks;

    public SlayedFireFeatureRenderer(RenderLayerParent<SlayedEntity, SlayedModel> context, BlockRenderDispatcher blocks) {
        super(context);
        this.blocks = blocks;
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, SlayedEntity slayed, float limbAngle,
                       float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (slayed.isInvisible()) {
            return;
        }
        burn(matrices, vertexConsumers, 0.14F, 0.8F, 2, getParentModel()::toChest);
        burn(matrices, vertexConsumers, 0.1F, -1, 2.5F, getParentModel()::toChest);
        burn(matrices, vertexConsumers, 0.1F, 0, 3, pose -> getParentModel().toFoot(pose, true));
        burn(matrices, vertexConsumers, 0.1F, 0, 3, pose -> getParentModel().toFoot(pose, false));
    }

    private void burn(PoseStack matrices, MultiBufferSource vertexConsumers, float size, float pixelsToLeft, float pixelsInFront, Consumer<PoseStack> place) {
        matrices.pushPose();
        place.accept(matrices);
        matrices.translate(pixelsToLeft / 16.0F, 0, -pixelsInFront / 16.0F);
        // Models are upside down.
        matrices.mulPose(Axis.XP.rotationDegrees(180));
        matrices.scale(size, size, size);
        matrices.translate(-0.5F, 0, -0.5F);
        blocks.renderSingleBlock(Blocks.FIRE.defaultBlockState(), matrices, vertexConsumers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        matrices.popPose();
    }
}
