package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.iram.client.PlaceName;
import net.tsckey.dodo.network.TitleCard;

/** Shows a boss's name in Arabic calligraphy. An image, because the game only joins Arabic letters when its language is Arabic. */
public class AnthaTitleCard {
    private static final int FADE_IN_TICKS = 25;
    private static final int FADE_OUT_TICKS = 25;

    /** The card on the screen, or null. */
    private static TitleCard card;
    /** Ticks since it appeared. */
    private static int age;

    public static void show(TitleCard shown) {
        card = shown;
        age = 0;
        if (card == TitleCard.IRAM) {
            JathoomScene.land();
        }
    }

    public static void hide() {
        card = null;
    }

    public static void tick(Minecraft client) {
        if (card != null && !client.isPaused()) {
            if (++age >= getTotalTicks()) {
                hide();
            } else if (card == TitleCard.IRAM) {
                PlaceName.tick(client, age);
            }
        }
    }

    private static int getTotalTicks() {
        return FADE_IN_TICKS + card.holdTicks + FADE_OUT_TICKS;
    }

    public static void render(GuiGraphics context, float tickDelta) {
        if (Minecraft.getInstance().options.hideGui) {
            return;
        }
        JathoomScene.render(context, tickDelta);
        if (card == null) {
            return;
        }
        float time = age + tickDelta;
        if (card == TitleCard.IRAM) {
            PlaceName.render(context, time);
            return;
        }
        float alpha = Mth.clamp(Math.min(time / FADE_IN_TICKS, (getTotalTicks() - time) / FADE_OUT_TICKS), 0.0F, 1.0F);
        int height = Math.round(card.size * Math.min(context.guiHeight(), (float) context.guiWidth() * card.height / card.width));
        int width = height * card.width / card.height;
        int x = (context.guiWidth() - width) / 2;
        int y = Math.max(0, Math.round(context.guiHeight() * card.place - height / 2.0F));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setColor(1.0F, 1.0F, 1.0F, alpha);
        context.blit(card.texture, x, y, width, height, 0.0F, 0.0F, card.width, card.height, card.width, card.height);
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
