package net.tsckey.dodo.entity.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Makes Antha's eye glow in the dark. */
public class AnthaEyeFeatureRenderer extends EyesFeatureRenderer<AnthaEntity, AnthaModel> {
    private static final RenderLayer EYE = RenderLayer.getEyes(Identifier.of(Antha.MOD_ID, "textures/entity/antha/antha_eye.png"));

    public AnthaEyeFeatureRenderer(FeatureRendererContext<AnthaEntity, AnthaModel> context) {
        super(context);
    }

    @Override
    public RenderLayer getEyesTexture() {
        return EYE;
    }
}
