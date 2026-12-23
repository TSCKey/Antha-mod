package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;

/** Al-jathoom, whole and dark, or in the Nasnas' shape with the wrong eye. */
public class NasnasShadowRenderer extends MobRenderer<NasnasShadowEntity, EntityModel<NasnasShadowEntity>> {
    private static final RenderType DISGUISE_GLOW = RenderType.eyes(Antha.id("textures/entity/nasnas/disguise_glow.png"));
    private static final float HOLE_SIZE = 1.2F;

    private final JathoomModel<NasnasShadowEntity> whole;
    private final NasnasModel<NasnasShadowEntity> disguise;

    public NasnasShadowRenderer(EntityRendererProvider.Context context) {
        super(context, new JathoomModel<>(context.bakeLayer(JathoomModel.LAYER)), 0.0F);
        whole = (JathoomModel<NasnasShadowEntity>) model;
        disguise = new NasnasModel<>(context.bakeLayer(NasnasModel.LAYER));
        addLayer(new Light(this));
    }

    @Override
    public ResourceLocation getTextureLocation(NasnasShadowEntity shadow) {
        return shadow.isDisguised() ? NasnasRenderer.TEXTURE : JathoomRenderer.TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(NasnasShadowEntity shadow, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(shadow, pos), NasnasRenderer.LIGHT);
    }

    @Override
    public void render(NasnasShadowEntity shadow, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        float time = shadow.tickCount + tickDelta;
        float ticks = shadow.getActionTicks() + tickDelta;
        float above = JathoomModel.smooth(switch (shadow.getAction()) {
            case APPEAR -> ticks / NasnasShadowEntity.RISE_TICKS;
            case SINK -> 1.0F - ticks / NasnasShadowEntity.SINK_TICKS;
            default -> 1.0F;
        });
        if (above < 1.0F) {
            Aura.drawHole(HOLE_SIZE * Math.min(1.0F, (1.0F - above) * 5.0F), time * 3.0F, matrices, buffers);
        }
        if (above <= 0.0F) {
            return;
        }
        model = shadow.isDisguised() ? disguise : whole;
        disguise.show(true, false);
        Aura.draw(entityRenderDispatcher.camera.getYRot(), time, above, matrices, buffers);
        matrices.pushPose();
        matrices.translate(0.0F, -NasnasRenderer.DEPTH * (1.0F - above), 0.0F);
        super.render(shadow, yaw, tickDelta, matrices, buffers, light);
        matrices.popPose();
    }

    @Override
    protected void scale(NasnasShadowEntity shadow, PoseStack matrices, float tickDelta) {
        matrices.scale(JathoomRenderer.SCALE, JathoomRenderer.SCALE, JathoomRenderer.SCALE);
    }

    private static class Light extends RenderLayer<NasnasShadowEntity, EntityModel<NasnasShadowEntity>> {
        Light(RenderLayerParent<NasnasShadowEntity, EntityModel<NasnasShadowEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack matrices, MultiBufferSource buffers, int light, NasnasShadowEntity shadow, float limbAngle, float limbDistance,
                           float tickDelta, float time, float headYaw, float headPitch) {
            Aura.drawModel(getParentModel(), buffers.getBuffer(shadow.isDisguised() ? DISGUISE_GLOW : JathoomRenderer.EYES), 1.0F, matrices, LightTexture.FULL_BRIGHT);
            if (getParentModel() instanceof NasnasModel<?> disguise) {
                NasnasRenderer.drawGhost(disguise, matrices, buffers);
            }
        }
    }
}
