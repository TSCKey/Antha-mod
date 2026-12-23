package net.tsckey.dodo.neoforge.client;

import net.minecraft.client.Minecraft;
//? if <26.1 {
import net.minecraft.client.renderer.item.ItemProperties;
//?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
//? if <26.1 {
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//?}
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
//? if >=26.1 {
/*import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
*///?}
import net.neoforged.neoforge.common.NeoForge;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.AnthaClient;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
//? if >=26.1 {
/*import net.tsckey.dodo.client.compat.GuiGraphics;
import net.tsckey.dodo.iram.client.IramSky;
import net.tsckey.dodo.item.client.StaffKeyMappings;
import net.tsckey.dodo.item.client.StaffPieceProperty;
*///?}

@Mod(value = Antha.MOD_ID, dist = Dist.CLIENT)
public class AnthaNeoForgeClient {
    public AnthaNeoForgeClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> AnthaClient.registerRenderers(event::registerEntityRenderer));
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> AnthaClient.registerModelLayers(event::registerLayerDefinition));
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            /*? if >=26.1 {*//*event.registerCategory(StaffKeyMappings.CATEGORY);*//*?}*/
            AnthaClient.registerKeys(event::register);
        });
        //? if >=26.1 {
        /*modBus.addListener((RegisterRangeSelectItemModelPropertyEvent event) -> event.register(Antha.id("piece"), StaffPieceProperty.CODEC));
        modBus.addListener((RegisterRenderPipelinesEvent event) -> event.registerPipeline(IramSky.PIPELINE));
        // The type of Iram's dimension asks for it.
        modBus.addListener((RegisterCustomEnvironmentEffectRendererEvent event) -> event.registerSkyboxRenderer(Antha.id("iram"), new IramSkybox()));
        *///?} else {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(
                () -> AnthaClient.registerItemProperties(ItemProperties::register)));
        modBus.addListener(HauntedBlockModel::replace);
        //?}
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(Antha.id("title_card"),
                (graphics, tracker) -> AnthaTitleCard.render(/*? if >=26.1 {*//*new GuiGraphics(graphics)*//*?} else {*/graphics/*?}*/, tracker.getGameTimeDeltaPartialTick(false))));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> AnthaClient.endTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> AnthaTitleCard.hide());
    }
}
