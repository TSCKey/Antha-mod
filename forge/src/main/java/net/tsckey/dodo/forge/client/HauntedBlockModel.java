package net.tsckey.dodo.forge.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import net.tsckey.dodo.block.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The spawn block's model, with the faces marked by a tint index shining in the dark. JSON models can't do that alone. */
public class HauntedBlockModel extends BakedModelWrapper<BakedModel> {
    private static final int GLOW_TINT_INDEX = 1;
    private static final ChunkRenderTypeSet CUTOUT = ChunkRenderTypeSet.of(RenderType.cutoutMipped());

    private HauntedBlockModel(BakedModel model) {
        super(model);
    }

    public static void replace(ModelEvent.ModifyBakingResult event) {
        ResourceLocation block = BuiltInRegistries.BLOCK.getKey(ModBlocks.Antha_Spawn_Block);
        event.getModels().replaceAll((id, model) -> id instanceof ModelResourceLocation
                && id.getNamespace().equals(block.getNamespace()) && id.getPath().equals(block.getPath()) ? new HauntedBlockModel(model) : model);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return glow(super.getQuads(state, side, random));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        return glow(super.getQuads(state, side, random, data, renderType));
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        return CUTOUT;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
        return List.of(this);
    }

    private static List<BakedQuad> glow(List<BakedQuad> quads) {
        return quads.stream().map(quad -> quad.getTintIndex() == GLOW_TINT_INDEX ? glow(quad) : quad).toList();
    }

    private static BakedQuad glow(BakedQuad quad) {
        BakedQuad glowing = new BakedQuad(quad.getVertices().clone(), -1, quad.getDirection(), quad.getSprite(), false, false);
        QuadTransformers.settingMaxEmissivity().processInPlace(glowing);
        return glowing;
    }
}
