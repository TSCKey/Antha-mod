package net.tsckey.dodo.fabric.client;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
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
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.Antha_Spawn_Block, RenderType.cutoutMipped());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.Iram_Flame, RenderType.translucent());
        ResourceLocation block = BuiltInRegistries.BLOCK.getKey(ModBlocks.Antha_Spawn_Block);
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake().register((model, context) -> {
            //? if >=1.21 {
            ModelResourceLocation id = context.topLevelId();
            boolean ours = id != null && id.id().equals(block);
            //?} else {
            /*boolean ours = context.id() instanceof ModelResourceLocation id
                    && id.getNamespace().equals(block.getNamespace()) && id.getPath().equals(block.getPath());
            *///?}
            if (model == null || !ours || !RendererAccess.INSTANCE.hasRenderer()) {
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
    public void emitBlockQuads(BlockAndTintGetter view, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        pushGlow(context);
        super.emitBlockQuads(view, state, pos, random, context);
        context.popTransform();
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext context) {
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
