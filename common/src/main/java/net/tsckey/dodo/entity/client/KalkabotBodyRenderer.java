package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.tsckey.dodo.entity.custom.KalkabotBodyEntity;

/** His eyes no longer glow. */
public class KalkabotBodyRenderer extends BossBodyRenderer<KalkabotBodyEntity> {
    private final KalkabotModel<?> model;

    public KalkabotBodyRenderer(EntityRendererProvider.Context context) {
        super(context, KalkabotRenderer.TEXTURE, KalkabotRenderer.SCALE);
        model = new KalkabotModel<>(context.bakeLayer(KalkabotModel.LAYER));
    }

    @Override
    protected EntityModel<?> pose(float ticks) {
        model.showFall(ticks);
        return model;
    }
}
