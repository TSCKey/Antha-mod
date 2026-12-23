package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ai.NasnasEnterGoal;
import net.tsckey.dodo.entity.ai.NasnasFuseGoal;
import net.tsckey.dodo.entity.ai.NasnasJathoomGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;

/** Half of him with a trace of the other half, or both halves once they are one. */
public class NasnasRenderer extends MobRenderer<NasnasEntity, NasnasModel<NasnasEntity>> {
    static final ResourceLocation TEXTURE = Antha.id("textures/entity/nasnas/nasnas.png");
    private static final RenderType GLOW = RenderType.eyes(Antha.id("textures/entity/nasnas/nasnas_glow.png"));
    static final RenderType GHOST = RenderType.entityTranslucentEmissive(TEXTURE);
    static final float GHOST_ALPHA = 0.24F;
    static final int LIGHT = 8;
    static final float DEPTH = 3.6F;
    private static final float HOLE_SIZE = 1.4F;
    /** How long he takes to get bigger. */
    private static final float GROW_TICKS = 8.0F;

    public NasnasRenderer(EntityRendererProvider.Context context) {
        super(context, new NasnasModel<>(context.bakeLayer(NasnasModel.LAYER)), 0.6F);
        addLayer(new Light(this));
    }

    @Override
    public ResourceLocation getTextureLocation(NasnasEntity nasnas) {
        return TEXTURE;
    }

    /** Iram is dark, and he has to be seen. */
    @Override
    protected int getBlockLightLevel(NasnasEntity nasnas, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(nasnas, pos), LIGHT);
    }

    @Override
    public boolean shouldRender(NasnasEntity nasnas, Frustum frustum, double x, double y, double z) {
        return nasnas.getAction() == AnthaAction.REACH || nasnas.getAction() == AnthaAction.DRAG || super.shouldRender(nasnas, frustum, x, y, z);
    }

    @Override
    public void render(NasnasEntity nasnas, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        if (nasnas.isDeadOrDying()) {
            drawDying(nasnas, tickDelta, matrices, buffers, light);
            return;
        }
        AnthaAction action = nasnas.getAction();
        float time = nasnas.tickCount + tickDelta;
        float ticks = NasnasModel.getTicks(nasnas, time);
        shadowRadius = nasnas.isGone() ? 0.0F : 0.6F;
        if (action == AnthaAction.HIDDEN) {
            return;
        }
        if (action == AnthaAction.SUNK) {
            Aura.drawHole((float) NasnasJathoomGoal.RADIUS * (1.0F + 0.06F * Mth.sin(time * 0.5F)), time * 4.0F, matrices, buffers);
            return;
        }
        float above = switch (action) {
            case RISE -> ticks / NasnasEnterGoal.RISE_TICKS;
            case APPEAR -> ticks / (NasnasJathoomGoal.RISE_TICKS - 4.0F);
            case SINK -> 1.0F - ticks / NasnasJathoomGoal.SINK_TICKS;
            default -> 1.0F;
        };
        above = JathoomModel.smooth(above);
        if (above < 1.0F) {
            Aura.drawHole(HOLE_SIZE * Math.min(1.0F, (1.0F - above) * 5.0F), time * 3.0F, matrices, buffers);
        }
        float size = getSize(nasnas, time);
        float facing = entityRenderDispatcher.camera.getYRot();
        if (nasnas.isFused()) {
            Aura.drawSplit(facing, time, above, size, Mth.rotLerp(tickDelta, nasnas.yBodyRotO, nasnas.yBodyRot), matrices, buffers);
        } else {
            Aura.draw(facing, time, above, matrices, buffers);
        }
        model.setScale(JathoomRenderer.SCALE * size);
        model.show(true, nasnas.isFused());
        matrices.pushPose();
        matrices.translate(0.0F, -DEPTH * size * (1.0F - above), 0.0F);
        super.render(nasnas, yaw, tickDelta, matrices, buffers, light);
        matrices.popPose();
    }

    /** The two halves come apart. The shadow's fades, and his own falls to the side it was on. */
    private void drawDying(NasnasEntity nasnas, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        float ticks = Math.max(0.0F, nasnas.deathTime - 1 + tickDelta);
        float time = nasnas.tickCount + tickDelta;
        float size = nasnas.isFused() ? NasnasEntity.FUSED_SCALE : 1.0F;
        float yaw = Mth.rotLerp(tickDelta, nasnas.yBodyRotO, nasnas.yBodyRot);
        float torn = JathoomModel.smooth((ticks - NasnasEntity.BURST_TICK) / 26.0F);
        shadowRadius = 0.6F * (1.0F - torn);
        model.setScale(JathoomRenderer.SCALE * size);
        model.setupAnim(nasnas, 0.0F, 0.0F, time, 0.0F, 0.0F);
        if (torn <= 0.0F) {
            Aura.drawSplit(entityRenderDispatcher.camera.getYRot(), time * 2.0F, 1.0F, size, yaw, matrices, buffers);
        }

        // Faster and faster, and a little bounce at the end.
        float falling = Mth.clamp((ticks - NasnasEntity.BURST_TICK - 8.0F) / (NasnasEntity.FALLEN_TICK - NasnasEntity.BURST_TICK - 8.0F), 0.0F, 1.0F);
        float bounce = Mth.sin(Mth.clamp((ticks - NasnasEntity.FALLEN_TICK) / 7.0F, 0.0F, 1.0F) * Mth.PI) * 6.0F;
        float taken = JathoomModel.smooth((ticks - NasnasEntity.TAKEN_TICK) / (NasnasEntity.DEATH_TICKS - 2.0F - NasnasEntity.TAKEN_TICK));
        if (taken < 1.0F) {
            matrices.pushPose();
            stand(matrices, yaw, size * (1.0F - taken));
            // Around his foot, towards the half that is gone.
            matrices.translate(0.0F, 1.5F, 0.0F);
            matrices.mulPose(Axis.ZP.rotationDegrees(-(88.0F * falling * falling - bounce)));
            matrices.translate(0.0F, -1.5F - 0.12F * falling, 0.0F);
            model.show(true, nasnas.isFused() && torn <= 0.0F);
            Aura.drawModel(model, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), 1.0F, matrices, light);
            // The light in him flickers, and goes out.
            if (ticks < NasnasEntity.FALLEN_TICK || ticks < NasnasEntity.FALLEN_TICK + 16.0F && Mth.sin(ticks * 2.3F) > 0.0F) {
                Aura.drawModel(model, buffers.getBuffer(GLOW), 1.0F, matrices, LightTexture.FULL_BRIGHT);
            }
            matrices.popPose();
        }
        if ((torn > 0.0F || !nasnas.isFused()) && torn < 1.0F) {
            matrices.pushPose();
            stand(matrices, yaw, size);
            // Up and away, and longer like smoke.
            matrices.translate(-1.7F * torn, -1.3F * torn, 0.5F * torn);
            matrices.mulPose(Axis.ZP.rotationDegrees(-24.0F * torn));
            matrices.scale(1.0F, 1.0F + 0.5F * torn, 1.0F);
            model.show(false, true);
            Aura.drawModel(model, buffers.getBuffer(GHOST), (nasnas.isFused() ? 0.95F : Mth.lerp(Math.min(1.0F, ticks / NasnasEntity.BURST_TICK), GHOST_ALPHA, 0.8F)) * (1.0F - torn),
                    matrices, LightTexture.FULL_BRIGHT);
            matrices.popPose();
        }
        model.show(true, false);
    }

    /** As in LivingEntityRenderer. */
    private static void stand(PoseStack matrices, float yaw, float size) {
        float scale = JathoomRenderer.SCALE * size;
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        matrices.scale(-scale, -scale, scale);
        matrices.translate(0.0F, -1.501F, 0.0F);
    }

    private static float getSize(NasnasEntity nasnas, float time) {
        if (!nasnas.isFused()) {
            return 1.0F;
        }
        float grown = nasnas.getAction() == AnthaAction.FUSE ? (NasnasModel.getTicks(nasnas, time) - NasnasFuseGoal.FUSE_TICK) / GROW_TICKS : 1.0F;
        return Mth.lerp(JathoomModel.smooth(grown), 1.0F, NasnasEntity.FUSED_SCALE);
    }

    @Override
    protected void scale(NasnasEntity nasnas, PoseStack matrices, float tickDelta) {
        float scale = JathoomRenderer.SCALE * getSize(nasnas, nasnas.tickCount + tickDelta);
        matrices.scale(scale, scale, scale);
    }

    /** His eye, the glow in the cut or the seam, and a trace of what he is missing. */
    private static class Light extends RenderLayer<NasnasEntity, NasnasModel<NasnasEntity>> {
        Light(RenderLayerParent<NasnasEntity, NasnasModel<NasnasEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack matrices, MultiBufferSource buffers, int light, NasnasEntity nasnas, float limbAngle, float limbDistance,
                           float tickDelta, float time, float headYaw, float headPitch) {
            NasnasModel<NasnasEntity> model = getParentModel();
            Aura.drawModel(model, buffers.getBuffer(GLOW), 1.0F, matrices, LightTexture.FULL_BRIGHT);
            if (!nasnas.isFused()) {
                drawGhost(model, matrices, buffers);
            }
        }
    }

    static void drawGhost(NasnasModel<?> model, PoseStack matrices, MultiBufferSource buffers) {
        model.show(false, true);
        Aura.drawModel(model, buffers.getBuffer(GHOST), GHOST_ALPHA, matrices, LightTexture.FULL_BRIGHT);
        model.show(true, false);
    }
}
