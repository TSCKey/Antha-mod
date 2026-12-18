package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.entity.custom.KalkabotSpawnEntity;

public class KalkabotSpawnRenderer extends MobRenderer<KalkabotSpawnEntity, KalkabotModel<KalkabotSpawnEntity>> {
    private static final float SCALE = 0.42F;

    public KalkabotSpawnRenderer(EntityRendererProvider.Context context) {
        super(context, new KalkabotModel<>(context.bakeLayer(KalkabotModel.LAYER)), 0.5F);
        addLayer(new GlowFeatureRenderer<>(this, KalkabotRenderer.GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(KalkabotSpawnEntity spawn) {
        return KalkabotRenderer.TEXTURE;
    }

    @Override
    protected void scale(KalkabotSpawnEntity spawn, PoseStack matrices, float tickDelta) {
        matrices.scale(SCALE, SCALE, SCALE);
    }

    /** Spiders land on their backs. */
    @Override
    protected float getFlipDegrees(KalkabotSpawnEntity spawn) {
        return 180.0F;
    }
}
