package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if <26.1 {
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
//?}
import net.tsckey.dodo.item.client.StaffTwirl;
import org.lwjgl.glfw.GLFW;

/** Takes the controls away. The mouse only turns the head a little, and sneaking skips the scene if the server allows it. */
class NightmareScreen extends Screen {
    private boolean sneaking;
    private float mouseX = 0.5F;
    private float mouseY = 0.5F;

    NightmareScreen() {
        super(Component.empty());
    }

    @Override
    protected void init() {
        setCursor(GLFW.GLFW_CURSOR_HIDDEN);
    }

    @Override
    public void removed() {
        sneak(false);
        setCursor(GLFW.GLFW_CURSOR_NORMAL);
    }

    private void setCursor(int mode) {
        var window = minecraft.getWindow();
        InputConstants.grabOrReleaseMouse(window.getWindow(), mode, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
    }

    @Override
    public void tick() {
        JathoomScene.look(mouseX * 2.0F - 1.0F, mouseY * 2.0F - 1.0F);
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        draw(new GuiGraphics(graphics), mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return press(event.key(), minecraft.options.keyShift.matches(event));
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return release(minecraft.options.keyShift.matches(event));
    }
    *///?} else {
    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        draw(context, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return press(key, minecraft.options.keyShift.matches(key, scanCode));
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        return release(minecraft.options.keyShift.matches(key, scanCode));
    }
    //?}

    private void draw(GuiGraphics context, int mouseX, int mouseY) {
        this.mouseX = mouseX / (float) Math.max(1, width);
        this.mouseY = mouseY / (float) Math.max(1, height);
        JathoomScene.render(context, StaffTwirl.getTickDelta());
    }

    private boolean press(int key, boolean sneak) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            // They can always leave the game.
            Minecraft client = minecraft;
            client.setScreen(null);
            client.pauseGame(false);
            return true;
        }
        if (sneak) {
            sneak(true);
        }
        return sneak;
    }

    private boolean release(boolean sneak) {
        if (sneak) {
            sneak(false);
        }
        return sneak;
    }

    private void sneak(boolean pressed) {
        if (sneaking != pressed && minecraft.player != null) {
            sneaking = pressed;
            //? if >=26.1 {
            /*minecraft.player.connection.send(new ServerboundPlayerInputPacket(new Input(false, false, false, false, false, pressed, false)));
            *///?} else {
            minecraft.player.connection.send(new ServerboundPlayerCommandPacket(minecraft.player,
                    pressed ? ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY : ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
            //?}
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
