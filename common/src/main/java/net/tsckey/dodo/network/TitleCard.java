package net.tsckey.dodo.network;

import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;

/** The bosses' names in Arabic calligraphy, shown when their fight starts. The pictures have to be these sizes. */
public enum TitleCard {
    ANTHA("the_deceiver", 704, 640, 70, 0.75F, 0.5F),
    /** He wakes quickly, so this one is gone sooner and leaves room to see him. */
    SLAIN("the_slain", 1152, 640, 35, 0.5F, 0.3F),
    KALKABOT("kalkabot", 1344, 640, 35, 0.5F, 0.3F),
    /** A plain one until there is a picture. */
    MIRAJ("miraj", 1152, 640, 35, 0.5F, 0.3F),
    /** A plain one until there is a picture. */
    NASNAS("nasnas", 1152, 640, 35, 0.5F, 0.3F),
    /** Not a boss but a place, in both languages. It moves in a way of its own (see PlaceName). */
    IRAM("iram", 512, 256, 60, 0.5F, 0.3F);

    public final ResourceLocation texture;
    public final int width;
    public final int height;
    /** How long it stays between fading in and out. */
    public final int holdTicks;
    /** The most of the screen's width and height it takes. */
    public final float size;
    /** Where its middle is, from 0 at the top of the screen to 1 at the bottom. */
    public final float place;

    TitleCard(String texture, int width, int height, int holdTicks, float size, float place) {
        this.texture = Antha.id("textures/gui/" + texture + ".png");
        this.width = width;
        this.height = height;
        this.holdTicks = holdTicks;
        this.size = size;
        this.place = place;
    }
}
