package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.tsckey.dodo.iram.client.JathoomScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    //? if >=1.21 {
    @WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private boolean antha$hideInterface(Gui gui, GuiGraphics context, net.minecraft.client.DeltaTracker tracker) {
        return !JathoomScene.isActive();
    }
    //?} else {
    /*@WrapWithCondition(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;F)V"))
    private boolean antha$hideInterface(Gui gui, GuiGraphics context, float tickDelta) {
        return !JathoomScene.isActive();
    }
    *///?}
}
