package net.tsckey.dodo.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReceivingLevelScreen.class)
public abstract class ReceivingLevelScreenMixin {
    // On the way to Iram and back there is only the dark.
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void antha$stayDark(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (JathoomScene.hidesLoading()) {
            context.fill(0, 0, context.guiWidth(), context.guiHeight(), 0xFF000000);
            info.cancel();
        }
    }
}
