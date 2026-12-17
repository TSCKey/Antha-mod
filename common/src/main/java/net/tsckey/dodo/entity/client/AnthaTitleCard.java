package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.tsckey.dodo.Antha;

/** "The Deceiver" in Arabic calligraphy. An image, because the game only joins Arabic letters when its language is Arabic. */
public class AnthaTitleCard {
    private static final ResourceLocation TEXTURE = Antha.id("textures/gui/the_deceiver.png");
    private static final int TEXTURE_WIDTH = 704;
    private static final int TEXTURE_HEIGHT = 640;

    private static final int FADE_IN_TICKS = 25;
    private static final int HOLD_TICKS = 70;
    private static final int FADE_OUT_TICKS = 25;
    private static final int TOTAL_TICKS = FADE_IN_TICKS + HOLD_TICKS + FADE_OUT_TICKS;

    /** Ticks since the card appeared, or {@link #TOTAL_TICKS} when it isn't showing. */
    private static int age = TOTAL_TICKS;

    public static void show() {
        age = 0;
    }

    public static void hide() {
        age = TOTAL_TICKS;
    }

    public static void tick(Minecraft client) {
        if (age < TOTAL_TICKS && !client.isPaused()) {
            age++;
        }
    }

    public static void render(GuiGraphics context, DeltaTracker tickCounter) {
        if (age >= TOTAL_TICKS || Minecraft.getInstance().options.hideGui) {
            return;
        }
        float time = age + tickCounter.getGameTimeDeltaPartialTick(false);
        float alpha = Mth.clamp(Math.min(time / FADE_IN_TICKS, (TOTAL_TICKS - time) / FADE_OUT_TICKS), 0.0F, 1.0F);
        int height = Math.min(context.guiHeight() * 3 / 4, context.guiWidth() * 3 / 4 * TEXTURE_HEIGHT / TEXTURE_WIDTH);
        int width = height * TEXTURE_WIDTH / TEXTURE_HEIGHT;
        int x = (context.guiWidth() - width) / 2;
        int y = (context.guiHeight() - height) / 2;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setColor(1.0F, 1.0F, 1.0F, alpha);
        context.blit(TEXTURE, x, y, width, height, 0.0F, 0.0F, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
