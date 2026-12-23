package net.tsckey.dodo;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.GoatRenderer;
//? if <26.1 {
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.client.AnthaModel;
import net.tsckey.dodo.entity.client.AnthaRenderer;
import net.tsckey.dodo.entity.client.AnthaStaffProjectileRenderer;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.entity.client.DevilGoatRenderer;
import net.tsckey.dodo.entity.client.EyeOfAnthaRenderer;
import net.tsckey.dodo.entity.client.KalkabotBodyRenderer;
import net.tsckey.dodo.entity.client.KalkabotModel;
import net.tsckey.dodo.entity.client.KalkabotRenderer;
import net.tsckey.dodo.entity.client.KalkabotSpawnRenderer;
import net.tsckey.dodo.entity.client.MirajBodyRenderer;
import net.tsckey.dodo.entity.client.MirajHareModel;
import net.tsckey.dodo.entity.client.MirajModel;
import net.tsckey.dodo.entity.client.MirajRenderer;
import net.tsckey.dodo.entity.client.SlayedBodyRenderer;
import net.tsckey.dodo.entity.client.SlayedModel;
import net.tsckey.dodo.entity.client.SlayedRenderer;
import net.tsckey.dodo.entity.client.StaffShadowRenderer;
import net.tsckey.dodo.entity.client.ToxinRenderer;
import net.tsckey.dodo.iram.client.CollapseRenderer;
import net.tsckey.dodo.iram.client.JathoomModel;
import net.tsckey.dodo.iram.client.JathoomRenderer;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.iram.client.NasnasModel;
import net.tsckey.dodo.iram.client.NasnasRenderer;
import net.tsckey.dodo.iram.client.NasnasShadowRenderer;
//? if <26.1 {
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.client.StaffPieces;
//?}
import net.tsckey.dodo.item.client.StaffKeyMappings;
import net.tsckey.dodo.item.client.StaffTwirl;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** What the client needs from the mod. Each loader hooks these up in its own way. */
public final class AnthaClient {
    private AnthaClient() {
    }

    public static void registerRenderers(RendererRegistrar registrar) {
        registrar.register(ModEntities.Antha_Staff, AnthaStaffProjectileRenderer::new);
        registrar.register(ModEntities.STAFF_SHADOW, StaffShadowRenderer::new);
        registrar.register(ModEntities.ANTHA, AnthaRenderer::new);
        registrar.register(ModEntities.ANTHA_GOAT, GoatRenderer::new);
        registrar.register(ModEntities.EYE_OF_ANTHA, EyeOfAnthaRenderer::new);
        registrar.register(ModEntities.SLAYED, SlayedRenderer::new);
        registrar.register(ModEntities.SLAYED_BODY, SlayedBodyRenderer::new);
        registrar.register(ModEntities.DEVIL_GOAT, DevilGoatRenderer::new);
        registrar.register(ModEntities.KALKABOT, KalkabotRenderer::new);
        registrar.register(ModEntities.KALKABOT_BODY, KalkabotBodyRenderer::new);
        registrar.register(ModEntities.KALKABOT_SPAWN, KalkabotSpawnRenderer::new);
        registrar.register(ModEntities.TOXIN, ToxinRenderer::new);
        registrar.register(ModEntities.MIRAJ, MirajRenderer::new);
        registrar.register(ModEntities.MIRAJ_BODY, MirajBodyRenderer::new);
        registrar.register(ModEntities.JATHOOM, JathoomRenderer::new);
        registrar.register(ModEntities.NASNAS, NasnasRenderer::new);
        registrar.register(ModEntities.NASNAS_SHADOW, NasnasShadowRenderer::new);
        registrar.register(ModEntities.COLLAPSE, CollapseRenderer::new);
    }

    public static void registerModelLayers(BiConsumer<ModelLayerLocation, Supplier<LayerDefinition>> registrar) {
        registrar.accept(AnthaModel.LAYER, AnthaModel::getTexturedModelData);
        registrar.accept(SlayedModel.LAYER, SlayedModel::getTexturedModelData);
        registrar.accept(KalkabotModel.LAYER, KalkabotModel::getTexturedModelData);
        registrar.accept(MirajModel.LAYER, MirajModel::getTexturedModelData);
        registrar.accept(MirajHareModel.LAYER, MirajHareModel::getTexturedModelData);
        registrar.accept(JathoomModel.LAYER, JathoomModel::getTexturedModelData);
        registrar.accept(NasnasModel.LAYER, NasnasModel::getTexturedModelData);
    }

    //? if <26.1 {
    /** Lets a staff's model switch to its throwing pose while the staff is being charged. */
    public static void registerItemProperties(ItemPropertyRegistrar registrar) {
        for (Item staff : ModItems.STAFFS) {
            registrar.register(staff, Antha.vanillaId("throwing"),
                    (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        }
        for (Item staff : new Item[]{ModItems.Kalkabot_Staff, ModItems.Miraj_Staff}) {
            registrar.register(staff, Antha.id("piece"), (stack, world, entity, seed) -> StaffPieces.getProperty(seed));
        }
    }

    //?}

    public static void registerKeys(Consumer<KeyMapping> registrar) {
        registrar.accept(StaffKeyMappings.SWITCH_MODE);
        registrar.accept(StaffKeyMappings.DIVE);
    }

    public static void endTick(Minecraft client) {
        AnthaTitleCard.tick(client);
        StaffKeyMappings.tick(client);
        StaffTwirl.tick(client);
        JathoomScene.tick(client);
    }

    @FunctionalInterface
    public interface RendererRegistrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> renderer);
    }

    //? if <26.1 {
    @FunctionalInterface
    public interface ItemPropertyRegistrar {
        void register(Item item, ResourceLocation id, ClampedItemPropertyFunction property);
    }
    //?}
}
