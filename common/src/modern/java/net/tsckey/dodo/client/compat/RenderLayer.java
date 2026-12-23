package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;

public abstract class RenderLayer<T extends Entity, M extends EntityModel<T>> {
    private final RenderLayerParent<T, M> parent;

    protected RenderLayer(RenderLayerParent<T, M> parent) {
        this.parent = parent;
    }

    public M getParentModel() {
        return parent.getModel();
    }

    public abstract void render(PoseStack matrices, MultiBufferSource buffers, int light, T entity, float limbAngle, float limbDistance,
                                float tickDelta, float time, float headYaw, float headPitch);
}
