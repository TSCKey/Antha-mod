package net.tsckey.dodo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.tsckey.dodo.block.client.HauntedBlockModel;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.client.AnthaModel;
import net.tsckey.dodo.entity.client.AnthaRenderer;
import net.tsckey.dodo.entity.client.AnthaStaffProjectileRenderer;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.entity.client.EyeOfAnthaRenderer;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.GoatEntityRenderer;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.client.StaffTwirl;


public class AnthaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        EntityRendererRegistry.register(ModEntities.Antha_Staff, AnthaStaffProjectileRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(AnthaModel.LAYER, AnthaModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.ANTHA, AnthaRenderer::new);
        EntityRendererRegistry.register(ModEntities.ANTHA_GOAT, GoatEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.EYE_OF_ANTHA, EyeOfAnthaRenderer::new);
        HauntedBlockModel.register();
        AnthaTitleCard.register();
        StaffTwirl.register();

        // Lets the item model switch to its throwing pose while the staff is being charged.
        ModelPredicateProviderRegistry.register(ModItems.Antha_Staff, Identifier.ofVanilla("throwing"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F);

    }
}
