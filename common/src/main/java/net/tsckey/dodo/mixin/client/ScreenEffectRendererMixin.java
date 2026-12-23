package net.tsckey.dodo.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    // The floor they sink through would fill the screen.
    @Inject(method = "renderScreenEffect", at = @At("HEAD"), cancellable = true)
    private static void antha$seeThroughFloor(Minecraft client, PoseStack matrices, CallbackInfo info) {
        if (JathoomScene.isActive()) {
            info.cancel();
        }
    }
}
