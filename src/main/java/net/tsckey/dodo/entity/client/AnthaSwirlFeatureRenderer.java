package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.TridentRiptideFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** The trident's riptide swirl around Antha while he charges. Vanilla's own version only works on players. */
public class AnthaSwirlFeatureRenderer extends FeatureRenderer<AnthaEntity, AnthaModel> {
    private final ModelPart swirl;

    public AnthaSwirlFeatureRenderer(FeatureRendererContext<AnthaEntity, AnthaModel> context, EntityModelLoader loader) {
        super(context);
        swirl = loader.getModelPart(EntityModelLayers.SPIN_ATTACK).getChild(TridentRiptideFeatureRenderer.BOX);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, AnthaEntity antha, float limbAngle,
                       float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (antha.getAction() != AnthaAction.CHARGE) {
            return;
        }
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TridentRiptideFeatureRenderer.TEXTURE));
        for (int layer = 1; layer <= 2; layer++) {
            matrices.push();
            // Around his chest, pointing the way he runs.
            matrices.translate(0.0F, 0.0F, -0.3F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(animationProgress * -(45 + layer * 5)));
            float scale = 0.6F + 0.6F * layer;
            matrices.scale(scale, scale, scale);
            swirl.render(matrices, vertices, light, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        }
    }
}
