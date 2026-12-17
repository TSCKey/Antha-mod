package net.tsckey.dodo.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.renderer.item.ItemProperties;
import net.tsckey.dodo.AnthaClient;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;

public class AnthaFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AnthaClient.registerRenderers(EntityRendererRegistry::register);
        AnthaClient.registerModelLayers((layer, model) -> EntityModelLayerRegistry.registerModelLayer(layer, model::get));
        AnthaClient.registerItemProperties(ItemProperties::register);
        HauntedBlockModel.register();

        ClientTickEvents.END_CLIENT_TICK.register(AnthaClient::endTick);
        //? if >=1.21 {
        HudRenderCallback.EVENT.register((graphics, tracker) -> AnthaTitleCard.render(graphics, tracker.getGameTimeDeltaPartialTick(false)));
        ClientPlayNetworking.registerGlobalReceiver(ShowAnthaTitlePayload.ID, (payload, context) -> AnthaTitleCard.show());
        //?} else {
        /*HudRenderCallback.EVENT.register(AnthaTitleCard::render);
        ClientPlayNetworking.registerGlobalReceiver(ShowAnthaTitlePayload.ID,
                (client, handler, buffer, sender) -> client.execute(AnthaTitleCard::show));
        *///?}
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AnthaTitleCard.hide());
    }
}
