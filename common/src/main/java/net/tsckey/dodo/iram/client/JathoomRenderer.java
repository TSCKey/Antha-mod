package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.JathoomEntity;

/** Al-jathoom with his aura, the hole he sinks into, and what his victim sees while falling. */
public class JathoomRenderer extends EntityRenderer<JathoomEntity> {
    static final ResourceLocation TEXTURE = Antha.id("textures/entity/nasnas/jathoom.png");
    static final RenderType EYES = RenderType.eyes(Antha.id("textures/entity/nasnas/jathoom_eyes.png"));
    /** He is 44 pixels tall, which makes 3 blocks. */
    static final float SCALE = 1.09F;
    private static final float HOLE_SIZE = 1.7F;
    private static final int EYES_OPEN_AT = 8;
    private static final int EYES_CLOSE_AT = 15;
    private static final int STREAKS = 90;

    private final JathoomModel<JathoomEntity> model;

    public JathoomRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new JathoomModel<>(context.bakeLayer(JathoomModel.LAYER));
    }

    @Override
    public ResourceLocation getTextureLocation(JathoomEntity jathoom) {
        return TEXTURE;
    }

    /** While falling he is drawn somewhere else than where he is. */
    @Override
    public boolean shouldRender(JathoomEntity jathoom, Frustum frustum, double x, double y, double z) {
        return jathoom.getScene() == JathoomEntity.Scene.FALL || super.shouldRender(jathoom, frustum, x, y, z);
    }

    @Override
    public void render(JathoomEntity jathoom, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        float ticks = jathoom.getSceneTicks() + tickDelta;
        float time = jathoom.tickCount + tickDelta;
        switch (jathoom.getScene()) {
            case EYES -> {
                if (ticks > EYES_OPEN_AT) {
                    draw(jathoom, jathoom.getYRot(), time, 0.0F, 1.0F, matrices, buffers, light);
                }
            }
            case STAND, HAND -> draw(jathoom, jathoom.getYRot(), time, 1.0F, 1.0F, matrices, buffers, light);
            case LEAVE -> draw(jathoom, jathoom.getYRot(), time, 1.0F - ticks / 12.0F, ticks < EYES_CLOSE_AT ? 1.0F : 0.0F, matrices, buffers, light);
            case SINK -> {
                Aura.drawHole(HOLE_SIZE * JathoomModel.smooth(ticks / 8.0F), ticks * 1.5F, matrices, buffers);
                matrices.pushPose();
                matrices.translate(0.0F, -JathoomScene.getSinkDepth(ticks), 0.0F);
                draw(jathoom, jathoom.getYRot(), time, 1.0F, 1.0F, matrices, buffers, light);
                matrices.popPose();
            }
            case FALL -> {
                if (Minecraft.getInstance().player != null && jathoom.isAfter(Minecraft.getInstance().player)) {
                    drawFall(jathoom, ticks, time, tickDelta, matrices, buffers);
                }
            }
        }
        super.render(jathoom, yaw, tickDelta, matrices, buffers, light);
    }

    private void draw(JathoomEntity jathoom, float yaw, float time, float strength, float eyes, PoseStack matrices, MultiBufferSource buffers, int light) {
        float alpha = Mth.clamp(strength, 0.0F, 1.0F);
        if (alpha > 0.0F) {
            Aura.draw(entityRenderDispatcher.camera.getYRot(), time, alpha, matrices, buffers);
        }
        matrices.pushPose();
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        matrices.scale(-SCALE, -SCALE, SCALE);
        matrices.translate(0.0F, -1.501F, 0.0F);
        model.setupAnim(jathoom, 0.0F, 0.0F, time, 0.0F, 0.0F);
        if (alpha > 0.0F) {
            // Just enough light to tell him from the dark.
            int dim = LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
            Aura.drawModel(model, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), alpha, matrices, dim);
        }
        if (eyes > 0.0F) {
            model.renderToBuffer(matrices, buffers.getBuffer(EYES), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY/*? if <1.21 {*//*, 1.0F, 1.0F, 1.0F, 1.0F*//*?}*/);
        }
        matrices.popPose();
    }

    // Falling. Everything is placed around the camera.

    private void drawFall(JathoomEntity jathoom, float ticks, float time, float tickDelta, PoseStack matrices, MultiBufferSource buffers) {
        Vec3 camera = entityRenderDispatcher.camera.getPosition().subtract(jathoom.getPosition(tickDelta));
        matrices.pushPose();
        matrices.translate(camera.x, camera.y, camera.z);

        matrices.pushPose();
        // Tilted, or they would only see the boards below it.
        matrices.translate(0.0F, 3.6F + ticks * 0.3F, -2.2F - ticks * 0.16F);
        matrices.mulPose(Axis.ZP.rotationDegrees(-12.0F - ticks * 0.8F));
        matrices.mulPose(Axis.XP.rotationDegrees(105.0F + ticks * 0.5F));
        Minecraft.getInstance().getItemRenderer().renderStatic(JathoomScene.getBed(), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, matrices, buffers, jathoom.level(), 0);
        matrices.popPose();

        float gone = Math.max(0.0F, ticks - JathoomScene.LET_GO_AT);
        if (gone < 14.0F) {
            matrices.pushPose();
            matrices.translate(0.0F, -4.7F - 0.03F * gone * gone, -1.35F);
            draw(jathoom, 0.0F, time, 1.0F - gone / 14.0F, gone < 6.0F ? 1.0F : 0.0F, matrices, buffers, LightTexture.pack(10, 0));
            matrices.popPose();
        }
        drawStreaks(ticks, 1.0F - JathoomModel.smooth((ticks - 50.0F) / 20.0F), matrices, buffers);
        matrices.popPose();
    }

    /** Light that rushes past. */
    private static void drawStreaks(float ticks, float strength, PoseStack matrices, MultiBufferSource buffers) {
        if (strength <= 0.0F) {
            return;
        }
        VertexConsumer vertices = buffers.getBuffer(RenderType.lightning());
        PoseStack.Pose pose = matrices.last();
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < STREAKS; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float distance = 2.5F + random.nextFloat() * 13.0F;
            float length = 1.0F + random.nextFloat() * 3.0F;
            float y = (random.nextFloat() * 50.0F + ticks * (1.0F + random.nextFloat())) % 50.0F - 25.0F;
            float x = Mth.cos(angle) * distance;
            float z = Mth.sin(angle) * distance;
            float half = 0.012F + 0.0025F * distance;
            float sideX = -Mth.sin(angle) * half;
            float sideZ = Mth.cos(angle) * half;
            float alpha = (0.25F + 0.5F * random.nextFloat()) * strength;
            float white = random.nextFloat() * 0.4F;
            Quads.colored(vertices, pose, x - sideX, y, z - sideZ, 0.45F + white, 0.38F + white, 0.9F, alpha);
            Quads.colored(vertices, pose, x + sideX, y, z + sideZ, 0.45F + white, 0.38F + white, 0.9F, alpha);
            Quads.colored(vertices, pose, x + sideX, y + length, z + sideZ, 0.45F + white, 0.38F + white, 0.9F, 0.0F);
            Quads.colored(vertices, pose, x - sideX, y + length, z - sideZ, 0.45F + white, 0.38F + white, 0.9F, 0.0F);
        }
    }
}
