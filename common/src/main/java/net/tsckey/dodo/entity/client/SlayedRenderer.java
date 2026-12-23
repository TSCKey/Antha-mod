package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.SlayedPullGoal;
import net.tsckey.dodo.entity.ai.SlayedWakeGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Also draws his chains and what comes out of his eye. */
public class SlayedRenderer extends MobRenderer<SlayedEntity, SlayedModel> {
    static final ResourceLocation TEXTURE = Antha.id("textures/entity/slayed/slayed.png");
    private static final RenderType CHAIN = RenderType.entityCutoutNoCull(Antha.vanillaId("textures/block/chain.png"));
    static final float SCALE = 1.3F;
    /** Where his chains are fixed to the ground: to each side of him and in front of him. */
    private static final double ANCHOR_SIDE = 4.0;
    private static final double ANCHOR_FRONT = 2.0;
    private static final float MILLIS_PER_TICK = 50.0F;

    public SlayedRenderer(EntityRendererProvider.Context context) {
        super(context, new SlayedModel(context.bakeLayer(SlayedModel.LAYER)), 1.0F);
        addLayer(new GlowFeatureRenderer<>(this, Antha.id("textures/entity/slayed/slayed_glow.png")));
        addLayer(new SlayedFireFeatureRenderer(this, context.getBlockRenderDispatcher()));
    }

    @Override
    public ResourceLocation getTextureLocation(SlayedEntity slayed) {
        return TEXTURE;
    }

    /** He is on fire, so he is never dark. */
    @Override
    protected int getBlockLightLevel(SlayedEntity slayed, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(slayed, pos), 12);
    }

    @Override
    protected void scale(SlayedEntity slayed, PoseStack matrices, float tickDelta) {
        matrices.scale(SCALE, SCALE, SCALE);
    }

    /** His chains and his beam can be on the screen while he isn't. */
    @Override
    public boolean shouldRender(SlayedEntity slayed, Frustum frustum, double x, double y, double z) {
        return switch (slayed.getAction()) {
            case CHAINED, BREAK_FREE, PULL, HOLD, AIM, LOCK, BEAM -> true;
            default -> super.shouldRender(slayed, frustum, x, y, z);
        };
    }

    @Override
    public void render(SlayedEntity slayed, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        super.render(slayed, yaw, tickDelta, matrices, vertexConsumers, light);
        if (slayed.isDeadOrDying() || slayed.isInvisible()) {
            return;
        }
        float time = /*? if >=26.1 {*//*net.tsckey.dodo.client.compat.KeyframeAnimations.getMillis(slayed.getAnimation(slayed.getAction()), slayed.tickCount + tickDelta)*//*?} else {*/slayed.getAnimation(slayed.getAction()).getAccumulatedTime()/*?}*/ / MILLIS_PER_TICK;
        switch (slayed.getAction()) {
            case CHAINED -> drawBonds(slayed, tickDelta, matrices, vertexConsumers, light);
            case BREAK_FREE -> {
                if (time < SlayedWakeGoal.SNAP_TICK) {
                    drawBonds(slayed, tickDelta, matrices, vertexConsumers, light);
                }
            }
            case PULL, HOLD -> {
                Entity prey = slayed.getPrey();
                if (prey != null) {
                    Vec3 wrist = find(slayed, tickDelta, pose -> getModel().toWrist(pose, true));
                    Vec3 end = prey.getPosition(tickDelta).subtract(slayed.getPosition(tickDelta)).add(0, prey.getBbHeight() * 0.6, 0);
                    float thrown = slayed.getAction() == AnthaAction.HOLD ? 1.0F
                            : Mth.clamp((time - SlayedPullGoal.THROW_TICK) / (SlayedPullGoal.CATCH_TICK - SlayedPullGoal.THROW_TICK), 0.05F, 1.0F);
                    drawChain(matrices, vertexConsumers, wrist, wrist.lerp(end, thrown), light);
                    if (slayed.getAction() == AnthaAction.HOLD) {
                        drawChain(matrices, vertexConsumers, find(slayed, tickDelta, pose -> getModel().toWrist(pose, false)), end, light);
                    }
                }
            }
            case AIM, LOCK -> drawBeam(slayed, tickDelta, matrices, vertexConsumers, slayed.getAction() == AnthaAction.LOCK ? 0.035F : 0.015F);
            case BEAM -> drawBeam(slayed, tickDelta, matrices, vertexConsumers, 0.25F * Math.min(1.0F, time / 2.0F + 0.2F));
            default -> {
            }
        }
    }

    /** Where a spot on the model is right now, measured from his feet. Only works after the model was drawn. */
    private Vec3 find(SlayedEntity slayed, float tickDelta, Consumer<PoseStack> spot) {
        PoseStack pose = new PoseStack();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(tickDelta, slayed.yBodyRotO, slayed.yBodyRot)));
        // As in LivingEntityRenderer.
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0.0F, -1.501F, 0.0F);
        spot.accept(pose);
        return new Vec3(pose.last().pose().transformPosition(new Vector3f()));
    }

    private void drawBonds(SlayedEntity slayed, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        Vec3 front = Vec3.directionFromRotation(0, slayed.yBodyRot);
        Vec3 right = new Vec3(-front.z, 0, front.x);
        for (boolean side : new boolean[]{true, false}) {
            Vec3 anchor = front.scale(ANCHOR_FRONT).add(right.scale(side ? ANCHOR_SIDE : -ANCHOR_SIDE));
            drawChain(matrices, vertexConsumers, find(slayed, tickDelta, pose -> getModel().toWrist(pose, side)), anchor, light);
        }
    }

    /** Two crossed strips of the chain block's texture, as on the block itself. */
    private static void drawChain(PoseStack matrices, MultiBufferSource vertexConsumers, Vec3 from, Vec3 to, int light) {
        float length = (float) to.subtract(from).length();
        if (length < 0.05F) {
            return;
        }
        matrices.pushPose();
        pointAlong(matrices, from, to);
        VertexConsumer vertices = vertexConsumers.getBuffer(CHAIN);
        float half = 1.5F / 16.0F;
        for (int strip = 0; strip < 2; strip++) {
            float left = strip * 3 / 16.0F;
            float right = left + 3 / 16.0F;
            vertex(vertices, matrices, -half, 0, left, 0, light);
            vertex(vertices, matrices, half, 0, right, 0, light);
            vertex(vertices, matrices, half, length, right, length, light);
            vertex(vertices, matrices, -half, length, left, length, light);
            matrices.mulPose(Axis.YP.rotationDegrees(90));
        }
        matrices.popPose();
    }

    private static void vertex(VertexConsumer vertices, PoseStack matrices, float x, float y, float u, float v, int light) {
        //? if >=1.21 {
        vertices.addVertex(matrices.last(), x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(matrices.last(), 0, 0, 1);
        //?} else {
        /*vertices.vertex(matrices.last().pose(), x, y, 0).color(-1).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(matrices.last().normal(), 0, 0, 1).endVertex();
        *///?}
    }

    /** Makes "up" point from one place to another. */
    private static void pointAlong(PoseStack matrices, Vec3 from, Vec3 to) {
        matrices.translate(from.x, from.y, from.z);
        matrices.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), to.subtract(from).normalize().toVector3f()));
    }

    private void drawBeam(SlayedEntity slayed, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, float radius) {
        Vec3 eye = find(slayed, tickDelta, getModel()::toEye);
        Vec3 end = slayed.getGaze();
        float length = (float) end.subtract(eye).length();
        if (length < 0.1F) {
            return;
        }
        matrices.pushPose();
        pointAlong(matrices, eye, end);
        // Beacon beams are a whole number of blocks long and stand in the middle of a block.
        int blocks = Math.max(1, Mth.ceil(length));
        matrices.scale(1.0F, length / blocks, 1.0F);
        matrices.translate(-0.5F, 0.0F, -0.5F);
        BeaconRenderer.renderBeaconBeam(matrices, vertexConsumers, BeaconRenderer.BEAM_LOCATION, tickDelta, 1.0F, slayed.level().getGameTime() * 4,
                0, blocks, /*? if >=1.21 {*/0xFF4FC8FF/*?} else {*//*new float[]{0.31F, 0.78F, 1.0F}*//*?}*/, radius, radius * 1.7F);
        matrices.popPose();
    }
}
