package net.tsckey.dodo.forge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.tsckey.dodo.AnthaClient;
import net.tsckey.dodo.entity.client.AnthaTitleCard;

public final class AnthaForgeClient {
    private AnthaForgeClient() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> AnthaClient.registerRenderers(event::registerEntityRenderer));
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> AnthaClient.registerModelLayers(event::registerLayerDefinition));
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                () -> AnthaClient.registerItemProperties(ItemProperties::register)));
        modBus.addListener((RegisterGuiOverlaysEvent event) -> event.registerAboveAll("title_card",
                (gui, graphics, tickDelta, width, height) -> AnthaTitleCard.render(graphics, tickDelta)));
        modBus.addListener((RegisterKeyMappingsEvent event) -> AnthaClient.registerKeys(event::register));
        modBus.addListener(HauntedBlockModel::replace);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                AnthaClient.endTick(Minecraft.getInstance());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> AnthaTitleCard.hide());
    }
}
