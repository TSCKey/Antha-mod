package net.tsckey.dodo.item.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * Draws one piece of a staff that is being reforged. The staff's item model switches to the model of a piece,
 * and is told which one by the seed it is drawn with. tools/build_staffs.py writes those models.
 */
public final class StaffPieces {
    // Kalkabot's
    public static final int SHAFT = 1;
    public static final int BODY = 2;
    public static final int LEGS = 3;
    public static final int CROWN = 4;
    // Al-Mi'raj's
    public static final int HIDE = 1;
    public static final int STONE = 2;
    public static final int HORNS = 3;
    public static final int SPIRE = 4;

    private static final int STEPS = 8;
    /** Nothing else is drawn with seeds like these. */
    private static final int FIRST_SEED = Integer.MIN_VALUE;

    private StaffPieces() {
    }

    public static void draw(ItemRenderer items, ItemStack staff, int piece, PoseStack matrices, MultiBufferSource vertexConsumers, Level world) {
        items.renderStatic(staff, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, world, FIRST_SEED + piece);
    }

    /** What the item model asks for: 0 for the whole staff. */
    public static float getProperty(int seed) {
        return seed < FIRST_SEED + STEPS ? (seed - FIRST_SEED) / (float) STEPS : 0.0F;
    }
}
