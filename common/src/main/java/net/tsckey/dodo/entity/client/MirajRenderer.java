package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.MirajWakeGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** Draws the hare or the beast, and how one becomes the other. */
public class MirajRenderer extends MobRenderer<MirajEntity, EntityModel<MirajEntity>> {
    static final ResourceLocation TEXTURE = Antha.id("textures/entity/miraj/miraj.png");
    private static final ResourceLocation HARE_TEXTURE = Antha.id("textures/entity/miraj/hare.png");
    private static final RenderType GLOW = RenderType.eyes(Antha.id("textures/entity/miraj/miraj_glow.png"));
    private static final RenderType CRACKS = RenderType.entityTranslucentEmissive(Antha.id("textures/entity/miraj/miraj_cracks.png"));
    static final float SCALE = 1.7F;
    /** The beast is as big as the hare when he starts to grow. */
    private static final float START_SCALE = 0.35F;

    private final MirajModel beast;
    private final MirajHareModel hare;

    public MirajRenderer(EntityRendererProvider.Context context) {
        super(context, new MirajHareModel(context.bakeLayer(MirajHareModel.LAYER)), 0.3F);
        hare = (MirajHareModel) model;
        beast = new MirajModel(context.bakeLayer(MirajModel.LAYER));
        addLayer(new Light(this));
    }

    @Override
    public void render(MirajEntity miraj, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        model = miraj.isHare() ? hare : beast;
        shadowRadius = miraj.isHare() ? 0.3F : miraj.isBurrowed() ? 0.0F : 1.3F;
        super.render(miraj, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MirajEntity miraj) {
        return miraj.isHare() ? HARE_TEXTURE : TEXTURE;
    }

    /** There is no light on the island. */
    @Override
    protected int getBlockLightLevel(MirajEntity miraj, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(miraj, pos), 6);
    }

    @Override
    protected void scale(MirajEntity miraj, PoseStack matrices, float tickDelta) {
        if (miraj.isHare()) {
            return;
        }
        float scale = SCALE;
        if (miraj.getAction() == AnthaAction.CHANGE) {
            scale *= Mth.lerp(getGrowth(MirajModel.getTicks(miraj, AnthaAction.CHANGE, miraj.tickCount + tickDelta)), START_SCALE / SCALE, 1.0F);
        }
        matrices.scale(scale, scale, scale);
    }

    /** From 0 to 1 in jerks that each last three ticks. */
    private static float getGrowth(float ticks) {
        float length = MirajWakeGoal.GROW_TICKS / (float) MirajWakeGoal.JERKS;
        float jerk = Mth.floor(ticks / length);
        return Mth.clamp((jerk + Mth.clamp((ticks - jerk * length) / 3.0F, 0.0F, 1.0F)) / MirajWakeGoal.JERKS, 0.0F, 1.0F);
    }

    /** Amber cracks all over him, more or less bright. */
    static void drawCracks(EntityModel<?> model, float strength, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        VertexConsumer vertices = vertexConsumers.getBuffer(CRACKS);
        //? if >=1.21 {
        model.renderToBuffer(matrices, vertices, light, OverlayTexture.NO_OVERLAY, Mth.floor(Mth.clamp(strength, 0.0F, 1.0F) * 255) << 24 | 0xFFFFFF);
        //?} else {
        /*model.renderToBuffer(matrices, vertices, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, Mth.clamp(strength, 0.0F, 1.0F));
        *///?}
    }

    static void drawEyes(EntityModel<?> model, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        model.renderToBuffer(matrices, vertexConsumers.getBuffer(GLOW), light, OverlayTexture.NO_OVERLAY/*? if <1.21 {*//*, 1.0F, 1.0F, 1.0F, 1.0F*//*?}*/);
    }

    /** What shines in the dark. The hare doesn't. */
    private static class Light extends RenderLayer<MirajEntity, EntityModel<MirajEntity>> {
        Light(RenderLayerParent<MirajEntity, EntityModel<MirajEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, MirajEntity miraj, float limbAngle, float limbDistance,
                           float tickDelta, float time, float headYaw, float headPitch) {
            if (miraj.isHare()) {
                return;
            }
            drawEyes(getParentModel(), matrices, vertexConsumers, light);
            if (miraj.getAction() == AnthaAction.CHANGE) {
                float ticks = MirajModel.getTicks(miraj, AnthaAction.CHANGE, time);
                drawCracks(getParentModel(), Math.min(1.0F, (MirajWakeGoal.GROW_TICKS - ticks) / 15.0F), matrices, vertexConsumers, light);
            }
        }
    }
}
