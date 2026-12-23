package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Draws items, but only from within an EntityRenderer. */
public final class ItemRenderer {
    public static final ItemRenderer INSTANCE = new ItemRenderer();

    private ItemRenderer() {
    }

    public void renderStatic(ItemStack stack, ItemDisplayContext mode, int light, int overlay, PoseStack matrices, MultiBufferSource buffers, Level world, int seed) {
        Recorder recorder = (Recorder) buffers;
        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, stack, mode, world, null, seed);
        item.submit(matrices, recorder.collector, light, overlay, recorder.outline);
    }
}
