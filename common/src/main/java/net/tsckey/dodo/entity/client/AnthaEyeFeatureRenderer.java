package net.tsckey.dodo.entity.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Makes Antha's eye glow in the dark. */
public class AnthaEyeFeatureRenderer extends EyesLayer<AnthaEntity, AnthaModel> {
    private static final RenderType EYE = RenderType.eyes(Antha.id("textures/entity/antha/antha_eye.png"));

    public AnthaEyeFeatureRenderer(RenderLayerParent<AnthaEntity, AnthaModel> context) {
        super(context);
    }

    @Override
    public RenderType renderType() {
        return EYE;
    }
}
