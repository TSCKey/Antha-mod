package net.tsckey.dodo.neoforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.AnthaClient;
import net.tsckey.dodo.entity.client.AnthaTitleCard;

@Mod(value = Antha.MOD_ID, dist = Dist.CLIENT)
public class AnthaNeoForgeClient {
    public AnthaNeoForgeClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> AnthaClient.registerRenderers(event::registerEntityRenderer));
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> AnthaClient.registerModelLayers(event::registerLayerDefinition));
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                () -> AnthaClient.registerItemProperties(ItemProperties::register)));
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Antha.id("title_card"),
                (graphics, tracker) -> AnthaTitleCard.render(graphics, tracker.getGameTimeDeltaPartialTick(false))));
        modBus.addListener((RegisterKeyMappingsEvent event) -> AnthaClient.registerKeys(event::register));
        modBus.addListener(HauntedBlockModel::replace);

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> AnthaClient.endTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> AnthaTitleCard.hide());
    }
}
