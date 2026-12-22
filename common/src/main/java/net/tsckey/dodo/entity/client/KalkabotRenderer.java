package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Also turns him so that he stands on walls and the ceiling. */
public class KalkabotRenderer extends MobRenderer<KalkabotEntity, KalkabotModel<KalkabotEntity>> {
    static final ResourceLocation TEXTURE = Antha.id("textures/entity/kalkabot/kalkabot.png");
    static final ResourceLocation GLOW = Antha.id("textures/entity/kalkabot/kalkabot_glow.png");
    static final float SCALE = 1.5F;

    public KalkabotRenderer(EntityRendererProvider.Context context) {
        super(context, new KalkabotModel<>(context.bakeLayer(KalkabotModel.LAYER)), 1.6F);
        addLayer(new GlowFeatureRenderer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(KalkabotEntity kalkabot) {
        return TEXTURE;
    }

    /** His nest is dark, and on a wall his box is partly inside it. */
    @Override
    protected int getBlockLightLevel(KalkabotEntity kalkabot, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(kalkabot, pos), 8);
    }

    @Override
    protected void scale(KalkabotEntity kalkabot, PoseStack matrices, float tickDelta) {
        matrices.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected void setupRotations(KalkabotEntity kalkabot, PoseStack matrices, float age, float yaw, float tickDelta/*? if >=1.21 {*/, float scale/*?}*/) {
        Quaternionf orientation = kalkabot.getOrientation(tickDelta);
        float upright = Math.abs(orientation.transform(new Vector3f(0, 1, 0)).y);
        matrices.translate(0, KalkabotEntity.HEIGHT / 2, 0);
        matrices.mulPose(orientation);
        // From his middle to the surface he stands on.
        matrices.translate(0, -Mth.lerp(upright, KalkabotEntity.WIDTH, KalkabotEntity.HEIGHT) / 2, 0);
    }
}
