package net.tsckey.dodo.entity.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;

/** Like the Eye of Ender's, but evenly lit: the game darkens items seen from the side, which would hide this dark eye. */
public class EyeOfAnthaRenderer extends EntityRenderer<EyeOfAnthaEntity> {
    private final ItemRenderer itemRenderer;

    public EyeOfAnthaRenderer(EntityRendererFactory.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    protected int getBlockLight(EyeOfAnthaEntity eye, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(EyeOfAnthaEntity eye, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        // Just thrown, it would fill the thrower's screen.
        if (eye.age < 2 && dispatcher.camera.getFocusedEntity().squaredDistanceTo(eye) < 12.25) {
            return;
        }
        matrices.push();
        matrices.multiply(dispatcher.getRotation());
        // Shades the side facing the camera as if it faced the sky.
        matrices.peek().getNormalMatrix().rotationX(-MathHelper.HALF_PI);
        itemRenderer.renderItem(eye.getStack(), ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV,
                matrices, vertexConsumers, eye.getWorld(), eye.getId());
        matrices.pop();
        super.render(eye, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(EyeOfAnthaEntity eye) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
