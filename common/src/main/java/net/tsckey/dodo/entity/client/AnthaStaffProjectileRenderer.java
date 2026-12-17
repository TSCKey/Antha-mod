package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;

/** Draws the thrown staff with its item model, so it always looks like the one in the player's hand. */
public class AnthaStaffProjectileRenderer extends EntityRenderer<AnthaStaffProjectileEntity> {
    /** Makes the 3 block long item model 1.8 blocks long, the same as when held. */
    private static final float SCALE = 0.6F;
    /** How far a stuck staff sticks out, so only its tip is buried. */
    private static final float STUCK_OFFSET = 0.6F;

    private final ItemRenderer itemRenderer;

    public AnthaStaffProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(AnthaStaffProjectileEntity entity, float yaw, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light) {
        matrices.pushPose();

        if(!entity.isGrounded()) {
            matrices.mulPose(Axis.YP.rotationDegrees(Mth.lerp(tickDelta, entity.yRotO, entity.getYRot())));
            matrices.mulPose(Axis.XP.rotationDegrees(entity.getRenderingRotation() * 5f));
        } else {
            matrices.mulPose(Axis.YP.rotationDegrees(groundedYaw(entity.getLandedSide())));
            matrices.mulPose(Axis.XP.rotationDegrees(groundedPitch(entity.getLandedSide())));
            matrices.translate(0, STUCK_OFFSET, 0);
        }

        matrices.scale(SCALE, SCALE, SCALE);
        itemRenderer.renderStatic(entity.getDisplayedStack(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                matrices, vertexConsumers, entity.level(), entity.getId());

        matrices.popPose();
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
    public ResourceLocation getTextureLocation(AnthaStaffProjectileEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
