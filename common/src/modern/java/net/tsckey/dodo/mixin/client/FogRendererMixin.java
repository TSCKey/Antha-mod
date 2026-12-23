package net.tsckey.dodo.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.Mth;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The room gets dark around the bed. */
@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void antha$closeIn(Camera camera, int viewDistance, DeltaTracker tracker, float bossDarkness, ClientLevel world, CallbackInfoReturnable<FogData> info) {
        JathoomScene.Fog fog = JathoomScene.getFog(tracker.getGameTimeDeltaPartialTick(false));
        if (fog != null) {
            FogData data = info.getReturnValue();
            data.color.lerp(new Vector4f(fog.red(), fog.green(), fog.blue(), data.color.w), fog.strength());
            data.renderDistanceStart = Mth.lerp(fog.strength(), data.renderDistanceStart, fog.start());
            data.renderDistanceEnd = Mth.lerp(fog.strength(), data.renderDistanceEnd, fog.end());
        }
    }
}
