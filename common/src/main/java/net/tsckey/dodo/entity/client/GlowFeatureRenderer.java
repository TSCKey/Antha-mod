package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Draws a second texture over a mob that shines in the dark. */
public class GlowFeatureRenderer<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
    private final RenderType glow;

    public GlowFeatureRenderer(RenderLayerParent<T, M> context, ResourceLocation texture) {
        super(context);
        glow = RenderType.eyes(texture);
    }

    @Override
    public RenderType renderType() {
        return glow;
    }
}
