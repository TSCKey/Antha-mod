package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
//? if <26.1 {
import net.minecraft.client.model.geom.ModelLayers;
//?} else {
/*import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
*///?}
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SpinAttackEffectLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** The trident's riptide swirl around Antha while he charges. Vanilla's own version only works on players. */
public class AnthaSwirlFeatureRenderer extends RenderLayer<AnthaEntity, AnthaModel> {
    private final ModelPart swirl;

    public AnthaSwirlFeatureRenderer(RenderLayerParent<AnthaEntity, AnthaModel> context, EntityModelSet loader) {
        super(context);
        //? if >=26.1 {
        /*// The game's own boxes have been stretched for players.
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("box", CubeListBuilder.create().addBox(-8.0F, -16.0F, -8.0F, 16.0F, 32.0F, 16.0F), PartPose.ZERO);
        swirl = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("box");
        *///?} else {
        swirl = loader.bakeLayer(ModelLayers.PLAYER_SPIN_ATTACK).getChild(SpinAttackEffectLayer.BOX);
        //?}
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, AnthaEntity antha, float limbAngle,
                       float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (antha.getAction() != AnthaAction.CHARGE) {
            return;
        }
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(SpinAttackEffectLayer.TEXTURE));
        for (int layer = 1; layer <= 2; layer++) {
            matrices.pushPose();
            // Around his chest, pointing the way he runs.
            matrices.translate(0.0F, 0.0F, -0.3F);
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
            matrices.mulPose(Axis.YP.rotationDegrees(animationProgress * -(45 + layer * 5)));
            float scale = 0.6F + 0.6F * layer;
            matrices.scale(scale, scale, scale);
            swirl.render(matrices, vertices, light, OverlayTexture.NO_OVERLAY);
            matrices.popPose();
        }
    }
}
