package net.tsckey.dodo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.client.AnthaStaffProjectileModel;
import net.tsckey.dodo.entity.client.AnthaStaffProjectileRenderer;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.item.ModItems;


public class AnthaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        EntityModelLayerRegistry.registerModelLayer(AnthaStaffProjectileModel.Antha_Staff,AnthaStaffProjectileModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.Antha_Staff, AnthaStaffProjectileRenderer::new);

        // Lets the item model switch to its throwing pose while the staff is being charged.
        ModelPredicateProviderRegistry.register(ModItems.Antha_Staff, Identifier.ofVanilla("throwing"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F);

    }
}
