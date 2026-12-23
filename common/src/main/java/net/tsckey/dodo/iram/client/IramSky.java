package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
//? if <26.1 {
import com.mojang.blaze3d.vertex.BufferUploader;
//?}
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
//? if <26.1 {
import net.minecraft.client.renderer.GameRenderer;
//?} else {
/*import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.tsckey.dodo.Antha;
*///?}
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** A violet void, brighter around the horizon and behind the gate, with small stars. */
public final class IramSky {
    private static final float DISTANCE = 100.0F;
    private static final int COLUMNS = 32;
    private static final int ROWS = 20;
    private static final float[] DEEP = {0.022F, 0.014F, 0.052F};
    private static final float[] TOP = {0.036F, 0.022F, 0.086F};
    private static final float[] HORIZON = {0.17F, 0.105F, 0.33F};
    private static final Star[] STARS = createStars();
    //? if >=26.1 {
    /*/^* Behind everything, so it needs no depth. ^/
    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(Antha.id("pipeline/iram_sky"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .build();
    private static final RenderType LAYER = RenderType.create("iram_sky", RenderSetup.builder(PIPELINE).createRenderSetup());
    *///?}

    private IramSky() {
    }

    /** @param tickDelta for how far the sky has gone into a staff, at the end */
    public static void render(PoseStack matrices, float time, float tickDelta) {
        float gone = CollapseScene.getSkyProgress(tickDelta);
        float light = 1.0F - JathoomModel.smooth(gone * 1.1F);
        //? if <26.1 {
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        //?}
        PoseStack.Pose pose = matrices.last();
        //? if >=1.21 {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        //?} else {
        /*BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        *///?}
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                corner(buffer, pose, column, row, gone, light);
                corner(buffer, pose, column + 1, row, gone, light);
                corner(buffer, pose, column + 1, row + 1, gone, light);
                corner(buffer, pose, column, row + 1, gone, light);
            }
        }
        for (Star star : STARS) {
            // They go round, and up to where the sky closes.
            float turn = gone * gone * (4.0F + star.speed * 60.0F);
            float cos = Mth.cos(turn);
            float sin = Mth.sin(turn);
            float in = 1.0F - 0.95F * gone * gone;
            float alpha = (1.0F - gone * gone * gone) * star.bright * (0.75F + 0.25F * Mth.sin(time * star.speed + star.speed * 900.0F));
            for (int i = 0; i < 4; i++) {
                float right = (i == 0 || i == 3 ? -1 : 1) * star.size;
                float up = (i < 2 ? -1 : 1) * star.size;
                float x = star.x * in + star.rightX * right + star.upX * up;
                float z = star.z * in + star.rightZ * right + star.upZ * up;
                Quads.colored(buffer, pose, x * cos - z * sin, Mth.lerp(gone * gone, star.y, DISTANCE * 0.9F) + star.upY * up, x * sin + z * cos, 0.78F, 0.74F, 1.0F, alpha);
            }
        }
        //? if >=26.1 {
        /*LAYER.draw(buffer.buildOrThrow());
        *///?} else {
        BufferUploader.drawWithShader(buffer./*? if >=1.21 {*/buildOrThrow()/*?} else {*//*end()*//*?}*/);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        //?}
    }

    private static void corner(BufferBuilder buffer, PoseStack.Pose pose, int column, int row, float gone, float light) {
        float yaw = Mth.TWO_PI * column / COLUMNS;
        float up = Mth.PI * row / ROWS - Mth.HALF_PI;
        float across = Mth.cos(up);
        // The gate is to the north.
        float gate = 0.8F + 0.45F * Math.max(0.0F, -Mth.cos(yaw));
        float away = (up - 0.06F) / 0.42F;
        // A spiral of the glow along the horizon.
        float swirl = gone * 0.9F * Mth.sin(yaw * 3.0F + up * 7.0F + gone * gone * 26.0F);
        float glow = (float) Math.exp(-away * away) * gate * (1.0F + swirl) + 0.5F * Math.max(0.0F, swirl) * Math.max(0.0F, Mth.sin(up));
        float[] far = up > 0 ? TOP : DEEP;
        Quads.colored(buffer, pose, Mth.sin(yaw) * across * DISTANCE, Mth.sin(up) * DISTANCE, Mth.cos(yaw) * across * DISTANCE,
                Mth.lerp(glow, far[0], HORIZON[0]) * light, Mth.lerp(glow, far[1], HORIZON[1]) * light, Mth.lerp(glow, far[2], HORIZON[2]) * light, 1.0F);
    }

    private static Star[] createStars() {
        RandomSource random = RandomSource.create(1001);
        Star[] stars = new Star[650];
        for (int i = 0; i < stars.length; i++) {
            float yaw = random.nextFloat() * Mth.TWO_PI;
            float up = (float) Math.asin(random.nextFloat() * 1.6F - 0.6F);
            float across = Mth.cos(up);
            float sinYaw = Mth.sin(yaw);
            float cosYaw = Mth.cos(yaw);
            float size = 0.09F + 0.16F * random.nextFloat() * random.nextFloat();
            stars[i] = new Star(sinYaw * across * DISTANCE * 0.98F, Mth.sin(up) * DISTANCE * 0.98F, cosYaw * across * DISTANCE * 0.98F,
                    cosYaw, -sinYaw, -sinYaw * Mth.sin(up), across, -cosYaw * Mth.sin(up), size, 0.25F + 0.65F * random.nextFloat(), 0.02F + 0.06F * random.nextFloat());
        }
        return stars;
    }

    private record Star(float x, float y, float z, float rightX, float rightZ, float upX, float upY, float upZ, float size, float bright, float speed) {
    }
}
