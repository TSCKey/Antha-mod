package net.tsckey.dodo.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GoatRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.goat.Goat;
import net.tsckey.dodo.Antha;

public class DevilGoatRenderer extends GoatRenderer {
    private static final ResourceLocation TEXTURE = Antha.id("textures/entity/slayed/devil_goat.png");

    public DevilGoatRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new GlowFeatureRenderer<>(this, Antha.id("textures/entity/slayed/devil_goat_glow.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(Goat goat) {
        return TEXTURE;
    }
}
