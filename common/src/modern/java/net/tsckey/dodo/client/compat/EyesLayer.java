package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;

public abstract class EyesLayer<T extends Entity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    protected EyesLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public abstract RenderType renderType();

    @Override
    public void render(PoseStack matrices, MultiBufferSource buffers, int light, T entity, float limbAngle, float limbDistance,
                       float tickDelta, float time, float headYaw, float headPitch) {
        getParentModel().renderToBuffer(matrices, buffers.getBuffer(renderType()), LightCoordsUtil.FULL_SKY, OverlayTexture.NO_OVERLAY);
    }
}
