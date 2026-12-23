package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.CollapseEntity;

import java.util.List;

/** The staff or the heart, and everything that is on its way into it. See CollapseScene. */
public class CollapseRenderer extends EntityRenderer<CollapseEntity> {
    private static final float STAFF_SCALE = 0.85F;
    private static final float SPIN = 0.16F;
    /** How far a piece goes around the staff on its way. */
    private static final float TURNS = 1.35F;
    /** What is left goes round above the staff before it falls in, so that nothing flies through the camera. */
    private static final float FUNNEL = 0.62F;

    private final ItemRenderer items;
    private final BlockRenderDispatcher blocks;

    public CollapseRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public ResourceLocation getTextureLocation(CollapseEntity collapse) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    /** It is all around the camera. */
    @Override
    public boolean shouldRender(CollapseEntity collapse, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(CollapseEntity collapse, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        float time = collapse.tickCount + tickDelta;
        Vec3 staff = collapse.getStaffOffset(tickDelta);
        drawPieces(collapse, staff, time, matrices, buffers);
        drawStaff(collapse, staff, time, matrices, buffers);
        super.render(collapse, yaw, tickDelta, matrices, buffers, light);
    }

    private void drawPieces(CollapseEntity collapse, Vec3 staff, float time, PoseStack matrices, MultiBufferSource buffers) {
        List<CollapseScene.Piece> pieces = CollapseScene.getPieces(collapse);
        Vec3 eyes = entityRenderDispatcher.camera.getPosition().subtract(collapse.position());
        for (int i = Math.min(CollapseScene.getLoose(), pieces.size()) - 1; i >= 0; i--) {
            CollapseScene.Piece piece = pieces.get(i);
            float progress = (time - piece.start()) / CollapseEntity.FLIGHT_TICKS;
            if (progress >= 1.0F) {
                // Everything before this one is even further.
                break;
            }
            if (!piece.shown()) {
                continue;
            }
            progress = Math.max(0.0F, progress);
            float speed = progress * progress * (1.6F - 0.6F * progress);
            float distance = Mth.sqrt(piece.x() * piece.x() + piece.z() * piece.z()) * (1.0F - speed);
            float angle = (float) Mth.atan2(piece.z(), piece.x()) + Mth.TWO_PI * TURNS * speed;
            float level = (float) staff.y + FUNNEL * distance;
            float y = Mth.lerp(JathoomModel.smooth(progress * 1.5F), piece.y(), level);
            float x = Mth.cos(angle) * distance;
            float z = Mth.sin(angle) * distance;
            // Nothing flies into anyone's face.
            float away = (float) eyes.distanceTo(new Vec3(x, y, z));
            float size = Mth.lerp(progress * progress, 1.0F, 0.1F) * Mth.lerp(Math.min(1.0F, progress * 6.0F), 1.0F, Mth.clamp((away - 1.0F) / 2.2F, 0.0F, 1.0F));
            if (size <= 0.02F) {
                continue;
            }
            matrices.pushPose();
            matrices.translate(x, y, z);
            matrices.mulPose(Axis.YP.rotationDegrees(-360.0F * TURNS * speed));
            matrices.mulPose(Axis.XP.rotationDegrees(420.0F * piece.spin() * speed));
            matrices.mulPose(Axis.ZP.rotationDegrees(300.0F * piece.spin() * speed));
            matrices.scale(size, size, size);
            matrices.translate(-0.5F, -0.5F, -0.5F);
            blocks.renderSingleBlock(piece.state(), matrices, buffers, piece.light(), OverlayTexture.NO_OVERLAY);
            matrices.popPose();
        }
    }

    /** Turns faster and faster until it has everything, and then slows down to be looked at. */
    private void drawStaff(CollapseEntity collapse, Vec3 staff, float time, PoseStack matrices, MultiBufferSource buffers) {
        float spinning = Math.min(time, CollapseEntity.CHANGE_TICK);
        float after = time - spinning;
        // Its face to the one it belongs to, once it stands still.
        float whirl = CollapseEntity.CHANGE_TICK * CollapseEntity.CHANGE_TICK * SPIN;
        float rest = Mth.ceil((whirl + 200.0F) / 360.0F) * 360.0F - whirl;
        float slowed = Mth.clamp(after / (rest / (CollapseEntity.CHANGE_TICK * SPIN)), 0.0F, 1.0F);
        float turn = spinning * spinning * SPIN + rest * (1.0F - (1.0F - slowed) * (1.0F - slowed));
        float hit = after <= 0.0F ? 0.0F : 0.35F * (1.0F - JathoomModel.smooth(after / 10.0F));
        float scale = STAFF_SCALE * (0.6F + 0.4F * JathoomModel.smooth(time / CollapseEntity.RISE_TICKS)) * (1.0F + hit + 0.35F * JathoomModel.smooth(after / 4.0F));
        matrices.pushPose();
        matrices.translate(staff.x, staff.y + 0.04F * Mth.sin(time * 0.15F), staff.z);
        matrices.mulPose(Axis.YP.rotationDegrees(-collapse.getYRot() + turn));
        matrices.scale(scale, scale, scale);
        items.renderStatic(collapse.getCenter(), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                matrices, buffers, collapse.level(), collapse.getId());
        matrices.popPose();
    }
}
