package net.tsckey.dodo.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.iram.client.IramSky;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    @Nullable
    private ClientLevel level;

    //? if >=1.21 {
    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void antha$renderIramSky(Matrix4f view, Matrix4f projection, float tickDelta, Camera camera, boolean foggy, Runnable setupFog, CallbackInfo info) {
        PoseStack matrices = new PoseStack();
        matrices.mulPose(view);
        antha$render(matrices, tickDelta, info);
    }
    //?} else {
    /*@Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void antha$renderIramSky(PoseStack matrices, Matrix4f projection, float tickDelta, Camera camera, boolean foggy, Runnable setupFog, CallbackInfo info) {
        antha$render(matrices, tickDelta, info);
    }
    *///?}

    @Unique
    private void antha$render(PoseStack matrices, float tickDelta, CallbackInfo info) {
        if (level != null && Iram.is(level)) {
            IramSky.render(matrices, level.getGameTime() % 24000 + tickDelta, tickDelta);
            info.cancel();
        }
    }
}
