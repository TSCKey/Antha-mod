package net.tsckey.dodo.client.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public final class GuiGraphics {
    private final GuiGraphicsExtractor graphics;
    /** Only pictures are drawn in this color. */
    private int color = -1;

    public GuiGraphics(GuiGraphicsExtractor graphics) {
        this.graphics = graphics;
    }

    public int guiWidth() {
        return graphics.guiWidth();
    }

    public int guiHeight() {
        return graphics.guiHeight();
    }

    public void setColor(float red, float green, float blue, float alpha) {
        color = ARGB.colorFromFloat(alpha, red, green, blue);
    }

    public void blit(Identifier texture, int x, int y, int width, int height, float u, float v, int partWidth, int partHeight, int textureWidth, int textureHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, partWidth, partHeight, textureWidth, textureHeight, color);
    }

    public void fill(int fromX, int fromY, int toX, int toY, int color) {
        graphics.fill(fromX, fromY, toX, toY, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        graphics.centeredText(font, text, x, y, color);
    }

    public Matrices pose() {
        return new Matrices();
    }

    /** The interface is flat now. */
    public final class Matrices {
        public void pushPose() {
            graphics.pose().pushMatrix();
        }

        public void popPose() {
            graphics.pose().popMatrix();
        }

        public void translate(float x, float y, float z) {
            graphics.pose().translate(x, y);
        }

        public void scale(float x, float y, float z) {
            graphics.pose().scale(x, y);
        }
    }
}
