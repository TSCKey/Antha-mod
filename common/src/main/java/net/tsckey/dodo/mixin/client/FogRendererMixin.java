package net.tsckey.dodo.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The room gets dark around the bed. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("RETURN"))
    private static void antha$darken(Camera camera, float tickDelta, ClientLevel world, int distance, float bossDarkness, CallbackInfo info) {
        JathoomScene.Fog fog = JathoomScene.getFog(tickDelta);
        if (fog != null) {
            fogRed = Mth.lerp(fog.strength(), fogRed, fog.red());
            fogGreen = Mth.lerp(fog.strength(), fogGreen, fog.green());
            fogBlue = Mth.lerp(fog.strength(), fogBlue, fog.blue());
            RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
        }
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private static void antha$closeIn(Camera camera, FogRenderer.FogMode mode, float viewDistance, boolean thick, float tickDelta, CallbackInfo info) {
        JathoomScene.Fog fog = JathoomScene.getFog(tickDelta);
        if (fog != null) {
            RenderSystem.setShaderFogStart(Mth.lerp(fog.strength(), RenderSystem.getShaderFogStart(), fog.start()));
            RenderSystem.setShaderFogEnd(Mth.lerp(fog.strength(), RenderSystem.getShaderFogEnd(), fog.end()));
        }
    }
}
