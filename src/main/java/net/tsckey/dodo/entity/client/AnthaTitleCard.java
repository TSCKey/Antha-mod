package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;

/** "The Deceiver" in Arabic calligraphy. An image, because the game only joins Arabic letters when its language is Arabic. */
public class AnthaTitleCard {
    private static final Identifier TEXTURE = Identifier.of(Antha.MOD_ID, "textures/gui/the_deceiver.png");
    private static final int TEXTURE_WIDTH = 704;
    private static final int TEXTURE_HEIGHT = 640;

    private static final int FADE_IN_TICKS = 25;
    private static final int HOLD_TICKS = 70;
    private static final int FADE_OUT_TICKS = 25;
    private static final int TOTAL_TICKS = FADE_IN_TICKS + HOLD_TICKS + FADE_OUT_TICKS;

    /** Ticks since the card appeared, or {@link #TOTAL_TICKS} when it isn't showing. */
    private static int age = TOTAL_TICKS;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ShowAnthaTitlePayload.ID, (payload, context) -> age = 0);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> age = TOTAL_TICKS);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (age < TOTAL_TICKS && !client.isPaused()) {
                age++;
            }
        });
        HudRenderCallback.EVENT.register(AnthaTitleCard::render);
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (age >= TOTAL_TICKS || MinecraftClient.getInstance().options.hudHidden) {
            return;
        }
        float time = age + tickCounter.getTickDelta(false);
        float alpha = MathHelper.clamp(Math.min(time / FADE_IN_TICKS, (TOTAL_TICKS - time) / FADE_OUT_TICKS), 0.0F, 1.0F);
        int height = Math.min(context.getScaledWindowHeight() * 3 / 4, context.getScaledWindowWidth() * 3 / 4 * TEXTURE_HEIGHT / TEXTURE_WIDTH);
        int width = height * TEXTURE_WIDTH / TEXTURE_HEIGHT;
        int x = (context.getScaledWindowWidth() - width) / 2;
        int y = (context.getScaledWindowHeight() - height) / 2;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        context.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        context.drawTexture(TEXTURE, x, y, width, height, 0.0F, 0.0F, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
