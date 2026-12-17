package net.tsckey.dodo.entity.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaEntity;

public class AnthaRenderer extends MobEntityRenderer<AnthaEntity, AnthaModel> {
    private static final Identifier TEXTURE = Identifier.of(Antha.MOD_ID, "textures/entity/antha/antha.png");

    public AnthaRenderer(EntityRendererFactory.Context context) {
        super(context, new AnthaModel(context.getPart(AnthaModel.LAYER)), 0.7F);
        addFeature(new AnthaEyeFeatureRenderer(this));
        addFeature(new AnthaSwirlFeatureRenderer(this, context.getModelLoader()));
    }

    @Override
    public Identifier getTexture(AnthaEntity antha) {
        return TEXTURE;
    }
}
