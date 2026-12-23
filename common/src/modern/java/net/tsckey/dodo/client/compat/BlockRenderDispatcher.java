package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.world.level.block.state.BlockState;

/** Draws blocks, but only from within an EntityRenderer. */
public final class BlockRenderDispatcher {
    public static final BlockRenderDispatcher INSTANCE = new BlockRenderDispatcher();
    private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();

    private BlockRenderDispatcher() {
    }

    public void renderSingleBlock(BlockState block, PoseStack matrices, MultiBufferSource buffers, int light, int overlay) {
        Recorder recorder = (Recorder) buffers;
        BlockModelRenderState model = new BlockModelRenderState();
        Minecraft.getInstance().getBlockModelResolver().update(model, block, CONTEXT);
        model.submit(matrices, recorder.collector, light, overlay, recorder.outline);
    }
}
