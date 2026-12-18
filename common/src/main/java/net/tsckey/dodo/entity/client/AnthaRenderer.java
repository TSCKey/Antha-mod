package net.tsckey.dodo.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaEntity;

public class AnthaRenderer extends MobRenderer<AnthaEntity, AnthaModel> {
    private static final ResourceLocation TEXTURE = Antha.id("textures/entity/antha/antha.png");

    public AnthaRenderer(EntityRendererProvider.Context context) {
        super(context, new AnthaModel(context.bakeLayer(AnthaModel.LAYER)), 0.7F);
        addLayer(new GlowFeatureRenderer<>(this, Antha.id("textures/entity/antha/antha_eye.png")));
        addLayer(new AnthaSwirlFeatureRenderer(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(AnthaEntity antha) {
        return TEXTURE;
    }
}
