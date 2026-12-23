package net.tsckey.dodo.iram.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.JathoomEntity;
import net.tsckey.dodo.iram.BedScene;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.iram.Nightmare;
import org.jetbrains.annotations.Nullable;

/** What al-jathoom's victim sees, from their bed to Iram. The server moves the story along by what his entity does. */
public final class JathoomScene {
    static final int LET_GO_AT = 58;
    private static final int SINK_TICKS = BedScene.END - BedScene.SINK_AT;
    /** How long the screen stays black at most, if something goes wrong on the way. */
    private static final int LONGEST_COVER = 200;
    private static final int FADE_TICKS = 25;
    private static final ResourceLocation HAND = Antha.id("textures/gui/jathoom_hand.png");
    private static final ResourceLocation GLOW = Antha.id("textures/gui/jathoom_glow.png");
    private static final int HAND_SIZE = 128;
    private static final int GLOW_SIZE = 64;

    @Nullable
    private static JathoomEntity shadow;
    private static Vec3 pillow = Vec3.ZERO;
    private static float feetYaw;
    @Nullable
    private static ItemStack bed;
    /** The view the player had before, which can't be from outside now. */
    @Nullable
    private static CameraType oldView;
    @Nullable
    private static SoundInstance wind;

    /** Ticks for which the screen stays black between the bed and Iram. */
    private static int cover;
    /** Whether the server knows that Iram can be seen now. */
    private static boolean ready;
    /** Counts down while the world appears out of the black. */
    private static int fade;
    private static boolean inIram;

    // Where the player turns their head to, from -1 to 1
    private static float lookX, lookY, lastLookX, lastLookY;

    private JathoomScene() {
    }

    // Every tick

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            end(client);
            CollapseScene.forget();
            cover = fade = 0;
            inIram = false;
            return;
        }
        if (client.isPaused()) {
            return;
        }
        JathoomEntity found = null;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof JathoomEntity jathoom && jathoom.isAfter(player) && !jathoom.isRemoved()) {
                found = jathoom;
            }
        }
        if (found != null) {
            if (shadow == null) {
                begin(client, player);
            }
            if (found.getScene() == JathoomEntity.Scene.FALL && wind == null) {
                wind = SimpleSoundInstance.forUI(SoundEvents.ELYTRA_FLYING, 0.8F, 0.5F);
                client.getSoundManager().play(wind);
            }
            cover = 0;
        } else if (shadow != null) {
            // Gone from the bed: to Iram. He stays behind if he found nothing, and lets go at the end of the fall.
            if (shadow.getScene() == JathoomEntity.Scene.FALL) {
                fade = shadow.getSceneTicks() < Nightmare.FALL_TICKS - 15 ? FADE_TICKS : 0;
            } else if (shadow.getScene() != JathoomEntity.Scene.LEAVE) {
                cover = LONGEST_COVER;
                ready = false;
            }
        }
        shadow = found;

        CollapseScene.tick(client, player);
        if (CollapseScene.isActive()) {
            lookAhead(client);
        }

        if (cover > 0) {
            if (!ready && Iram.is(client.level) && !(client.screen instanceof ReceivingLevelScreen)) {
                // Now the fall can begin. See Nightmare.
                ready = true;
                player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
            }
            if (--cover == 0) {
                fade = FADE_TICKS;
            }
        }
        if (fade > 0 && !(client.screen instanceof ReceivingLevelScreen)) {
            fade--;
        }
        if (inIram != Iram.is(client.level)) {
            inIram = !inIram;
            if (!inIram) {
                // Awake again.
                fade = FADE_TICKS * 2;
            }
        }

        if (isActive()) {
            if (client.screen == null || client.screen instanceof InBedChatScreen) {
                client.setScreen(new NightmareScreen());
            }
        } else {
            end(client);
        }
        lastLookX = lookX;
        lastLookY = lookY;
        if (inIram && shadow == null) {
            IramAmbience.tick(client.level, player);
        }
    }

    /** They stand in Iram, whether or not they saw the fall. */
    public static void land() {
        if (cover > 0) {
            cover = 0;
            fade = FADE_TICKS;
        }
    }

    private static void lookAhead(Minecraft client) {
        if (oldView == null) {
            oldView = client.options.getCameraType();
            client.options.setCameraType(CameraType.FIRST_PERSON);
        }
    }

    private static void begin(Minecraft client, LocalPlayer player) {
        lookAhead(client);
        Direction head = player.getBedOrientation();
        if (!Iram.is(client.level)) {
            pillow = player.position();
            feetYaw = head == null ? player.getYRot() : head.toYRot() - 180.0F;
            player.getSleepingPos().ifPresent(pos -> {
                ItemStack stack = new ItemStack(client.level.getBlockState(pos).getBlock());
                if (!stack.isEmpty()) {
                    bed = stack;
                }
            });
        }
    }

    private static void end(Minecraft client) {
        shadow = null;
        if (oldView != null) {
            client.options.setCameraType(oldView);
            oldView = null;
        }
        if (wind != null) {
            client.getSoundManager().stop(wind);
            wind = null;
        }
        if (client.screen instanceof NightmareScreen) {
            client.setScreen(null);
        }
        lookX = lookY = lastLookX = lastLookY = 0.0F;
    }

    /** Where the player wants to look, each from -1 to 1. */
    static void look(float x, float y) {
        lookX = Mth.lerp(0.3F, lookX, Mth.clamp(x, -1.0F, 1.0F));
        lookY = Mth.lerp(0.3F, lookY, Mth.clamp(y, -1.0F, 1.0F));
    }

    /** Whether the player only watches. Then there is no interface and no hand, and the camera has a will of its own. */
    public static boolean isActive() {
        return shadow != null || cover > 0 || CollapseScene.isActive();
    }

    /** The game shows the player their own body in bed. On the way down it would float in front of them. */
    public static boolean hidesBody(Entity entity) {
        return entity == Minecraft.getInstance().player && (cover > 0 || shadow != null && shadow.getScene().ordinal() >= JathoomEntity.Scene.SINK.ordinal()
                && shadow.getScene() != JathoomEntity.Scene.LEAVE);
    }

    /** Whether a loading screen would be in the way of the story. */
    public static boolean hidesLoading() {
        return isActive() || inIram;
    }

    static ItemStack getBed() {
        return bed == null ? new ItemStack(Items.RED_BED) : bed;
    }

    static float getSinkDepth(float ticks) {
        return 3.9F * JathoomModel.smooth(ticks / (SINK_TICKS * 0.72F));
    }

    // The camera

    @Nullable
    public static View getView(float tickDelta) {
        float headX = Mth.lerp(tickDelta, lastLookX, lookX);
        float headY = Mth.lerp(tickDelta, lastLookY, lookY);
        if (shadow == null) {
            return CollapseScene.isActive() ? CollapseScene.getView(tickDelta, headX, headY) : null;
        }
        float ticks = shadow.getSceneTicks() + tickDelta;
        Vec3 eyes = pillow.add(0, 0.5, 0);
        Vec3 face = shadow.position().add(0, 2.35, 0);
        Vec3 way = face.subtract(eyes);
        float faceYaw = feetYaw + Mth.wrapDegrees((float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F - feetYaw);
        float facePitch = (float) -(Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG);
        return switch (shadow.getScene()) {
            case EYES -> new View(eyes, feetYaw + headX * 75.0F, -6.0F + headY * 45.0F);
            case STAND, LEAVE -> {
                // Their eyes find him by themselves.
                float turn = 0.85F * JathoomModel.smooth(ticks / 16.0F);
                yield new View(eyes, Mth.lerp(turn, feetYaw, faceYaw) + headX * Mth.lerp(turn, 75.0F, 35.0F),
                        Mth.lerp(turn, -6.0F, facePitch) + headY * Mth.lerp(turn, 45.0F, 20.0F));
            }
            case HAND -> {
                float held = JathoomModel.smooth(ticks / 12.0F);
                float turn = Mth.lerp(held, 0.85F, 1.0F);
                yield new View(eyes, Mth.lerp(turn, feetYaw, faceYaw) + headX * Mth.lerp(held, 35.0F, 7.0F),
                        Mth.lerp(turn, -6.0F, facePitch) + headY * Mth.lerp(held, 20.0F, 5.0F));
            }
            case SINK -> {
                float progress = Mth.clamp(ticks / SINK_TICKS, 0.0F, 1.0F);
                Vec3 hole = shadow.position();
                // Close to him at first, and over the hole once he is gone in it.
                double distance = eyes.subtract(hole).horizontalDistance();
                double near = Math.max(0.0, 1.0 - 1.25 / Math.max(distance, 0.1));
                double along = Mth.lerp(JathoomModel.smooth((progress - 0.42F) / 0.35F), near * JathoomModel.smooth(progress * 3.0F), 1.0);
                double y = Mth.lerp(JathoomModel.smooth((progress - 0.45F) / 0.55F), eyes.y + 0.25 * JathoomModel.smooth(progress * 3.0F), hole.y + 0.2);
                yield new View(new Vec3(Mth.lerp(along, eyes.x, hole.x), y, Mth.lerp(along, eyes.z, hole.z)),
                        faceYaw + headX * 7.0F, Mth.lerp(JathoomModel.smooth(progress * 1.9F), facePitch, 68.0F) + headY * 5.0F);
            }
            case FALL -> {
                float down = JathoomModel.smooth((ticks - 22.0F) / 18.0F);
                float ahead = JathoomModel.smooth((ticks - LET_GO_AT) / 18.0F);
                float pitch = Mth.lerp(ahead, Mth.lerp(down, -62.0F, 56.0F), 0.0F);
                float free = 1.0F - ahead;
                yield new View(shadow.position().add(0, 1.62 + getHeight(ticks), 0), 180.0F + headX * 12.0F * free, pitch + headY * 8.0F * free);
            }
        };
    }

    /** Fast at first, and soft at the end. */
    private static float getHeight(float ticks) {
        float left = 1.0F - Mth.clamp(ticks / Nightmare.FALL_TICKS, 0.0F, 1.0F);
        return 85.0F * left * left;
    }

    public record View(Vec3 pos, float yaw, float pitch) {
    }

    // The dark

    @Nullable
    public static Fog getFog(float tickDelta) {
        if (shadow == null) {
            return CollapseScene.getFog(tickDelta);
        }
        float ticks = shadow.getSceneTicks() + tickDelta;
        return switch (shadow.getScene()) {
            case EYES -> new Fog(1.5F, 10.0F, 0.008F, 0.006F, 0.018F, JathoomModel.smooth(ticks / 25.0F));
            case LEAVE -> new Fog(1.5F, 10.0F, 0.008F, 0.006F, 0.018F, 1.0F - JathoomModel.smooth(ticks / 20.0F));
            case FALL -> new Fog(0.0F, 28.0F, 0.05F, 0.032F, 0.11F, 1.0F - JathoomModel.smooth((ticks - 40.0F) / 30.0F));
            default -> new Fog(1.5F, 10.0F, 0.008F, 0.006F, 0.018F, 1.0F);
        };
    }

    /** @param strength 0 for the world's own fog, 1 for only this one */
    public record Fog(float start, float end, float red, float green, float blue, float strength) {
    }

    // Over the picture

    private static float getBlackness(float tickDelta) {
        if (cover > 0) {
            return 1.0F;
        }
        if (shadow != null) {
            float ticks = shadow.getSceneTicks() + tickDelta;
            return switch (shadow.getScene()) {
                case SINK -> JathoomModel.smooth((ticks / SINK_TICKS - 0.72F) / 0.25F);
                case FALL -> 1.0F - Mth.clamp(ticks / 12.0F, 0.0F, 1.0F);
                default -> 0.0F;
            };
        }
        if (CollapseScene.isActive()) {
            return CollapseScene.getBlackness(tickDelta);
        }
        return Mth.clamp((fade - tickDelta) / FADE_TICKS, 0.0F, 1.0F);
    }

    public static void render(GuiGraphics context, float tickDelta) {
        int width = context.guiWidth();
        int height = context.guiHeight();
        if (shadow != null) {
            float ticks = shadow.getSceneTicks() + tickDelta;
            if (shadow.getScene() == JathoomEntity.Scene.HAND) {
                drawHand(context, JathoomModel.smooth(ticks / 16.0F), ticks, tickDelta);
            } else if (shadow.getScene() == JathoomEntity.Scene.SINK) {
                drawHand(context, 1.0F - JathoomModel.smooth(ticks / 9.0F), ticks, tickDelta);
            }
        }
        if (CollapseScene.isActive()) {
            int flash = Mth.floor(CollapseScene.getFlash(tickDelta) * 255);
            if (flash > 0) {
                context.fill(0, 0, width, height, flash << 24 | 0xF2E9FF);
            }
        }
        int black = Mth.floor(getBlackness(tickDelta) * 255);
        if (black > 0) {
            context.fill(0, 0, width, height, black << 24);
        }
        if (shadow != null && shadow.isSkippable()) {
            context.drawCenteredString(Minecraft.getInstance().font, Component.translatable("entity.antha.jathoom.skip"), width / 2, height - 24, 0x80B4AACF);
        }
    }

    /** His hand closes over their eyes. His own stay between the fingers. */
    private static void drawHand(GuiGraphics context, float closed, float ticks, float tickDelta) {
        if (closed <= 0.0F) {
            return;
        }
        int width = context.guiWidth();
        int height = context.guiHeight();
        float headX = Mth.lerp(tickDelta, lastLookX, lookX);
        float headY = Mth.lerp(tickDelta, lastLookY, lookY);
        context.fill(0, 0, width, height, Mth.floor(closed * 235) << 24 | 0x040208);
        float size = height * 1.2F * Mth.lerp(closed, 1.9F, 1.0F) * (1.0F + 0.012F * Mth.sin(ticks * 0.5F));
        float pixel = size / HAND_SIZE;
        float left = (width - size) / 2.0F - headX * 14.0F;
        float top = (height - size) / 2.0F + height * 0.09F - headY * 10.0F + (1.0F - closed) * height * 0.25F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        glow(context, width / 2.0F, height * 0.45F, height * 1.5F, 0.36F, 0.28F, 0.8F, 0.75F * closed);
        for (float x : new float[]{43.5F, 83.0F}) {
            float eyeX = left + x * pixel + headX * 6.0F;
            float eyeY = top + 42.0F * pixel + headY * 4.0F;
            float open = JathoomModel.smooth((closed - 0.75F) / 0.25F);
            glow(context, eyeX, eyeY, 34.0F * pixel, 0.62F, 0.62F, 1.0F, 0.8F * open);
            context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            square(context, eyeX, eyeY, 5.0F * pixel, open, 0xA9B4EE);
            square(context, eyeX, eyeY, 2.4F * pixel, open, 0xFFFFFF);
        }
        context.setColor(1.0F, 1.0F, 1.0F, Math.min(1.0F, closed * 1.7F));
        blit(context, HAND, left, top, size, HAND_SIZE);
        context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static void square(GuiGraphics context, float x, float y, float half, float alpha, int color) {
        context.fill(Math.round(x - half), Math.round(y - half), Math.round(x + half), Math.round(y + half), Mth.floor(alpha * 255) << 24 | color);
        RenderSystem.enableBlend();
    }

    private static void glow(GuiGraphics context, float x, float y, float size, float red, float green, float blue, float alpha) {
        context.setColor(red, green, blue, alpha);
        blit(context, GLOW, x - size / 2.0F, y - size / 2.0F, size, GLOW_SIZE);
    }

    static void blit(GuiGraphics context, ResourceLocation texture, float x, float y, float size, int pixels) {
        context.blit(texture, Math.round(x), Math.round(y), Math.round(size), Math.round(size), 0.0F, 0.0F, pixels, pixels, pixels, pixels);
    }
}
