package net.tsckey.dodo.entity.client;

import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GoatRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.GoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.tsckey.dodo.Antha;

public class DevilGoatRenderer extends GoatRenderer {
    private static final Identifier TEXTURE = Antha.id("textures/entity/slayed/devil_goat.png");
    private static final RenderType GLOW = RenderTypes.eyes(Antha.id("textures/entity/slayed/devil_goat_glow.png"));

    public DevilGoatRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new EyesLayer<GoatRenderState, GoatModel>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    /** There are no young ones, whose model needs another texture. */
    @Override
    public Identifier getTextureLocation(GoatRenderState goat) {
        return TEXTURE;
    }
}
