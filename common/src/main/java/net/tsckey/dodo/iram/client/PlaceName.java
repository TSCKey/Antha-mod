package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.network.TitleCard;

/** Iram's name in both languages, as it appears when someone lands there. Times are ticks since then. */
public final class PlaceName {
    private static final int LINE_AT = 10;
    private static final int NAMES_AT = 24;
    private static final int STAYS_AT = 40;
    private static final int FADES_AT = 90;
    private static final int GONE_AT = 110;
    private static final int VIOLET = 0x9A8AF0;
    private static final int GOLD = 0xFFC062;
    private static final ResourceLocation GLOW = Antha.id("textures/gui/jathoom_glow.png");
    /** The Arabic word is a square on the left of the picture, and each letter of IRAM a smaller one to the right of it. */
    private static final int WORD = 256;
    private static final int LETTER = 64;

    private PlaceName() {
    }

    public static void tick(Minecraft client, int age) {
        if (age == LINE_AT) {
            client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BELL_RESONATE, 0.5F, 0.8F));
        }
    }

    public static void render(GuiGraphics context, float time) {
        if (time < LINE_AT || time > GONE_AT) {
            return;
        }
        int width = context.guiWidth();
        int height = context.guiHeight();
        float middle = width / 2.0F;
        float opened = JathoomModel.smooth((time - LINE_AT) / (NAMES_AT - LINE_AT));
        float risen = JathoomModel.smooth((time - NAMES_AT) / (STAYS_AT - NAMES_AT));
        float leaving = Mth.clamp((time - FADES_AT) / (GONE_AT - FADES_AT), 0.0F, 1.0F);
        float left = 1.0F - JathoomModel.smooth(leaving);
        int lineY = Math.round(height * 0.4F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setColor(0.0F, 0.0F, 0.0F, 0.6F * opened * left);
        int shadeWidth = Math.round(width * 0.8F);
        int shadeHeight = Math.round(height * 0.95F);
        context.blit(GLOW, (width - shadeWidth) / 2, lineY - shadeHeight / 2, shadeWidth, shadeHeight, 0.0F, 0.0F, LETTER, LETTER, LETTER, LETTER);
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        drawLine(context, Math.round(middle), lineY, height * 0.42F * opened, left);
        if (risen > 0.0F) {
            RenderSystem.enableBlend();
            context.setColor(1.0F, 1.0F, 1.0F, risen * left);
            float word = height * 0.34F;
            draw(context, middle - word / 2.0F, lineY - height * 0.025F - word + (1.0F - risen) * height * 0.03F, word, 0, WORD);
            float letter = height * 0.085F;
            float step = letter * 1.12F * (1.0F + 0.45F * leaving * leaving);
            for (int i = 0; i < 4; i++) {
                draw(context, middle + (i - 1.5F) * step - letter / 2.0F, lineY + height * 0.03F - (1.0F - risen) * height * 0.03F, letter, WORD + i * LETTER, LETTER);
            }
        }
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void draw(GuiGraphics context, float x, float y, float size, int u, int pixels) {
        TitleCard card = TitleCard.IRAM;
        var matrices = context.pose();
        matrices.pushPose();
        matrices.translate(x, y, 0.0F);
        matrices.scale(size / pixels, size / pixels, 1.0F);
        context.blit(card.texture, 0, 0, pixels, pixels, u, 0.0F, pixels, pixels, card.width, card.height);
        matrices.popPose();
    }

    /** Violet to the left like the shadow, gold to the right like the seam, with a split diamond between them. */
    private static void drawLine(GuiGraphics context, int middle, int y, float length, float alpha) {
        int steps = 40;
        for (int i = 0; i < steps; i++) {
            int from = Math.round(8 + (length - 8) * i / steps);
            int to = Math.round(8 + (length - 8) * (i + 1) / steps);
            int strength = Mth.floor(255 * alpha * (1.0F - i / (float) steps)) << 24;
            if (to > from && strength >>> 24 > 3) {
                context.fill(middle - to, y, middle - from, y + 1, strength | VIOLET);
                context.fill(middle + from, y, middle + to, y + 1, strength | GOLD);
            }
        }
        int solid = Mth.floor(255 * alpha * Math.min(1.0F, length / 20.0F)) << 24;
        if (solid >>> 24 > 3) {
            for (int row = -4; row <= 4; row++) {
                int half = 5 - Math.abs(row);
                context.fill(middle - half, y + row, middle, y + row + 1, solid | VIOLET);
                context.fill(middle + 1, y + row, middle + 1 + half, y + row + 1, solid | GOLD);
            }
        }
    }
}
