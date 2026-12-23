package net.tsckey.dodo.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What used to be the ReceivingLevelScreen. */
@Mixin(LevelLoadingScreen.class)
public abstract class ReceivingLevelScreenMixin {
    // On the way to Iram and back there is only the dark.
    @Inject(method = {"extractRenderState", "extractBackground"}, at = @At("HEAD"), cancellable = true)
    private void antha$stayDark(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (JathoomScene.hidesLoading()) {
            graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
            info.cancel();
        }
    }
}
