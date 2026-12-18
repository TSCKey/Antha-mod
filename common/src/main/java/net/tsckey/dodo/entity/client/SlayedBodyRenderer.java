package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.tsckey.dodo.entity.custom.SlayedBodyEntity;

/** His fires have gone out. */
public class SlayedBodyRenderer extends BossBodyRenderer<SlayedBodyEntity> {
    private final SlayedModel model;

    public SlayedBodyRenderer(EntityRendererProvider.Context context) {
        super(context, SlayedRenderer.TEXTURE, SlayedRenderer.SCALE);
        model = new SlayedModel(context.bakeLayer(SlayedModel.LAYER));
    }

    @Override
    protected EntityModel<?> pose(float ticks) {
        model.showFall(ticks);
        return model;
    }
}
