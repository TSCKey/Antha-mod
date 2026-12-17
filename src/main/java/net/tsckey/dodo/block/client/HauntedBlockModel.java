package net.tsckey.dodo.block.client;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import net.tsckey.dodo.block.ModBlocks;

import java.util.function.Supplier;

/** The spawn block's model, with the faces marked by a tint index shining in the dark. JSON models can't do that alone. */
public class HauntedBlockModel extends ForwardingBakedModel {
    private static final int GLOW_TINT_INDEX = 1;

    private final RenderMaterial glow;

    private HauntedBlockModel(BakedModel model, RenderMaterial glow) {
        wrapped = model;
        this.glow = glow;
    }

    public static void register() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.Antha_Spawn_Block, RenderLayer.getCutoutMipped());
        Identifier block = Registries.BLOCK.getId(ModBlocks.Antha_Spawn_Block);
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) -> {
            ModelIdentifier id = context.topLevelId();
            if (model == null || id == null || !id.id().equals(block) || !RendererAccess.INSTANCE.hasRenderer()) {
                return model;
            }
            return new HauntedBlockModel(model, RendererAccess.INSTANCE.getRenderer().materialFinder()
                    .emissive(true).disableDiffuse(true).ambientOcclusion(TriState.FALSE).blendMode(BlendMode.CUTOUT).find());
        }));
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockRenderView view, BlockState state, BlockPos pos, Supplier<Random> random, RenderContext context) {
        pushGlow(context);
        super.emitBlockQuads(view, state, pos, random, context);
        context.popTransform();
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<Random> random, RenderContext context) {
        pushGlow(context);
        super.emitItemQuads(stack, random, context);
        context.popTransform();
    }

    private void pushGlow(RenderContext context) {
        context.pushTransform(quad -> {
            if (quad.colorIndex() == GLOW_TINT_INDEX) {
                quad.material(glow).colorIndex(-1);
            }
            return true;
        });
    }
}
