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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;

/** Draws the thrown staff with its item model, so it always looks like the one in the player's hand. */
public class AnthaStaffProjectileRenderer extends EntityRenderer<AnthaStaffProjectileEntity> {
    /** Makes the 3 block long item model 1.8 blocks long, the same as when held. */
    private static final float SCALE = 0.6F;
    /** How far a stuck staff sticks out, so only its tip is buried. */
    private static final float STUCK_OFFSET = 0.6F;

    private final ItemRenderer itemRenderer;

    public AnthaStaffProjectileRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(AnthaStaffProjectileEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        if(!entity.isGrounded()) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw())));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(entity.getRenderingRotation() * 5f));
        } else {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(groundedYaw(entity.getLandedSide())));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(groundedPitch(entity.getLandedSide())));
            matrices.translate(0, STUCK_OFFSET, 0);
        }

        matrices.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderItem(entity.getDisplayedStack(), ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV,
                matrices, vertexConsumers, entity.getWorld(), entity.getId());

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static float groundedPitch(Direction side) {
        return switch (side) {
            case UP -> 20f;
            case DOWN -> 160f;
            default -> 70f;
        };
    }

    private static float groundedYaw(Direction side) {
        return switch (side) {
            case NORTH -> 180f;
            case EAST -> 90f;
            case WEST -> -90f;
            default -> 0f;
        };
    }

    @Override
    public Identifier getTexture(AnthaStaffProjectileEntity entity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
    }
}
