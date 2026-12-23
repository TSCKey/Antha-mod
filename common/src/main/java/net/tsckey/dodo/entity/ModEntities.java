package net.tsckey.dodo.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.goat.Goat;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;
import net.tsckey.dodo.entity.custom.AnthaGoatEntity;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.CollapseEntity;
import net.tsckey.dodo.entity.custom.DevilGoatEntity;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import net.tsckey.dodo.entity.custom.JathoomEntity;
import net.tsckey.dodo.entity.custom.KalkabotBodyEntity;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import net.tsckey.dodo.entity.custom.KalkabotSpawnEntity;
import net.tsckey.dodo.entity.custom.MirajBodyEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;
import net.tsckey.dodo.entity.custom.SlayedBodyEntity;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import net.tsckey.dodo.entity.custom.StaffShadowEntity;
import net.tsckey.dodo.entity.custom.ToxinEntity;
import net.tsckey.dodo.platform.AnthaPlatform;

import java.util.List;
import java.util.function.BiConsumer;

public class ModEntities {
    public static final float ANTHA_EYE_HEIGHT = 2.2F;
    public static final float SLAYED_EYE_HEIGHT = 3.5F;
    public static final float KALKABOT_EYE_HEIGHT = 1.5F;

    public static final EntityType<AnthaStaffProjectileEntity> Antha_Staff =
            AnthaPlatform.INSTANCE.build("antha_staff", EntityType.Builder.<AnthaStaffProjectileEntity>of(AnthaStaffProjectileEntity::new, MobCategory.MISC)
                    .sized(0.5f, 1.15f).fireImmune());

    public static final EntityType<StaffShadowEntity> STAFF_SHADOW =
            AnthaPlatform.INSTANCE.build("staff_shadow", EntityType.Builder.<StaffShadowEntity>of(StaffShadowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).fireImmune().noSave().noSummon().updateInterval(1));

    public static final EntityType<AnthaEntity> ANTHA =
            AnthaPlatform.INSTANCE.build("antha", EntityType.Builder.<AnthaEntity>of(AnthaEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.6F)/*? if >=1.21 {*/.eyeHeight(ANTHA_EYE_HEIGHT)/*?}*/.fireImmune().clientTrackingRange(10)/*? if >=26.1 {*//*.notInPeaceful()*//*?}*/);

    public static final EntityType<AnthaGoatEntity> ANTHA_GOAT =
            AnthaPlatform.INSTANCE.build("antha_goat", EntityType.Builder.<AnthaGoatEntity>of(AnthaGoatEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F).clientTrackingRange(10));

    public static final EntityType<SlayedEntity> SLAYED =
            AnthaPlatform.INSTANCE.build("slayed", EntityType.Builder.<SlayedEntity>of(SlayedEntity::new, MobCategory.MONSTER)
                    .sized(1.4F, 4.0F)/*? if >=1.21 {*/.eyeHeight(SLAYED_EYE_HEIGHT)/*?}*/.fireImmune().clientTrackingRange(10));

    /** Only its middle. The rest of him can be clicked too (see SlayedBodyEntity). */
    public static final EntityType<SlayedBodyEntity> SLAYED_BODY =
            AnthaPlatform.INSTANCE.build("slayed_body", EntityType.Builder.<SlayedBodyEntity>of(SlayedBodyEntity::new, MobCategory.MISC)
                    .sized(1.4F, 0.8F).fireImmune().clientTrackingRange(10));

    public static final EntityType<DevilGoatEntity> DEVIL_GOAT =
            AnthaPlatform.INSTANCE.build("devil_goat", EntityType.Builder.<DevilGoatEntity>of(DevilGoatEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F).fireImmune().clientTrackingRange(10));

    public static final EntityType<KalkabotEntity> KALKABOT =
            AnthaPlatform.INSTANCE.build("kalkabot", EntityType.Builder.<KalkabotEntity>of(KalkabotEntity::new, MobCategory.MONSTER)
                    .sized(KalkabotEntity.WIDTH, KalkabotEntity.HEIGHT)/*? if >=1.21 {*/.eyeHeight(KALKABOT_EYE_HEIGHT)/*?}*/.fireImmune().clientTrackingRange(10));

    public static final EntityType<KalkabotBodyEntity> KALKABOT_BODY =
            AnthaPlatform.INSTANCE.build("kalkabot_body", EntityType.Builder.<KalkabotBodyEntity>of(KalkabotBodyEntity::new, MobCategory.MISC)
                    .sized(2.2F, 1.4F).fireImmune().clientTrackingRange(10));

    public static final EntityType<KalkabotSpawnEntity> KALKABOT_SPAWN =
            AnthaPlatform.INSTANCE.build("kalkabot_spawn", EntityType.Builder.<KalkabotSpawnEntity>of(KalkabotSpawnEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 0.6F)/*? if >=1.21 {*/.eyeHeight(0.4F)/*?}*/.clientTrackingRange(8)/*? if >=26.1 {*//*.notInPeaceful()*//*?}*/);

    public static final EntityType<ToxinEntity> TOXIN =
            AnthaPlatform.INSTANCE.build("kalkabot_toxin", EntityType.Builder.<ToxinEntity>of(ToxinEntity::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).clientTrackingRange(8).updateInterval(2));

    /** His size changes with what he does (see MirajEntity). */
    public static final EntityType<MirajEntity> MIRAJ =
            AnthaPlatform.INSTANCE.build("miraj", EntityType.Builder.<MirajEntity>of(MirajEntity::new, MobCategory.MONSTER)
                    .sized(MirajEntity.WIDTH, MirajEntity.HEIGHT).fireImmune().clientTrackingRange(10));

    /** Only the horn. The other parts lie around it (see MirajBodyEntity). */
    public static final EntityType<MirajBodyEntity> MIRAJ_BODY =
            AnthaPlatform.INSTANCE.build("miraj_body", EntityType.Builder.<MirajBodyEntity>of(MirajBodyEntity::new, MobCategory.MISC)
                    .sized(0.9F, 1.8F).fireImmune().clientTrackingRange(10));

    /** Never saved: a fight doesn't survive the game being closed (see Nightmares). */
    public static final EntityType<NasnasEntity> NASNAS =
            AnthaPlatform.INSTANCE.build("nasnas", EntityType.Builder.<NasnasEntity>of(NasnasEntity::new, MobCategory.MONSTER)
                    .sized(NasnasEntity.WIDTH, NasnasEntity.HEIGHT)/*? if >=1.21 {*/.eyeHeight(ANTHA_EYE_HEIGHT)/*?}*/.fireImmune().noSave().clientTrackingRange(10)/*? if >=26.1 {*//*.notInPeaceful()*//*?}*/);

    public static final EntityType<NasnasShadowEntity> NASNAS_SHADOW =
            AnthaPlatform.INSTANCE.build("nasnas_shadow", EntityType.Builder.<NasnasShadowEntity>of(NasnasShadowEntity::new, MobCategory.MONSTER)
                    .sized(NasnasEntity.WIDTH, NasnasEntity.HEIGHT).fireImmune().noSave().noSummon().clientTrackingRange(10)/*? if >=26.1 {*//*.notInPeaceful()*//*?}*/);

    public static final EntityType<JathoomEntity> JATHOOM =
            AnthaPlatform.INSTANCE.build("jathoom", EntityType.Builder.<JathoomEntity>of(JathoomEntity::new, MobCategory.MISC)
                    .sized(0.9F, 3.0F).fireImmune().noSave().noSummon().clientTrackingRange(4));

    public static final EntityType<CollapseEntity> COLLAPSE =
            AnthaPlatform.INSTANCE.build("collapse", EntityType.Builder.<CollapseEntity>of(CollapseEntity::new, MobCategory.MISC)
                    .sized(0.6F, 3.0F).fireImmune().noSave().noSummon().clientTrackingRange(10));

    public static final EntityType<EyeOfAnthaEntity> EYE_OF_ANTHA =
            AnthaPlatform.INSTANCE.build("eye_of_antha", EntityType.Builder.<EyeOfAnthaEntity>of(EyeOfAnthaEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4));

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha_staff"), Antha_Staff);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("staff_shadow"), STAFF_SHADOW);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha"), ANTHA);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha_goat"), ANTHA_GOAT);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("eye_of_antha"), EYE_OF_ANTHA);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("slayed"), SLAYED);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("slayed_body"), SLAYED_BODY);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("devil_goat"), DEVIL_GOAT);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("kalkabot"), KALKABOT);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("kalkabot_body"), KALKABOT_BODY);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("kalkabot_spawn"), KALKABOT_SPAWN);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("kalkabot_toxin"), TOXIN);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("miraj"), MIRAJ);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("miraj_body"), MIRAJ_BODY);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("nasnas"), NASNAS);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("nasnas_shadow"), NASNAS_SHADOW);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("jathoom"), JATHOOM);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("collapse"), COLLAPSE);
    }

    public static void createAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> attributes) {
        attributes.accept(ANTHA, AnthaEntity.createAnthaAttributes().build());
        attributes.accept(SLAYED, SlayedEntity.createSlayedAttributes().build());
        attributes.accept(KALKABOT, KalkabotEntity.createKalkabotAttributes().build());
        attributes.accept(MIRAJ, MirajEntity.createMirajAttributes().build());
        attributes.accept(NASNAS, NasnasEntity.createNasnasAttributes().build());
        attributes.accept(NASNAS_SHADOW, NasnasShadowEntity.createShadowAttributes().build());
        attributes.accept(KALKABOT_SPAWN, KalkabotSpawnEntity.createSpawnAttributes().build());
        for (var goat : List.of(ANTHA_GOAT, DEVIL_GOAT)) {
            attributes.accept(goat, Goat.createAttributes()
                    .add(Attributes.FOLLOW_RANGE, AnthaFight.ARENA_RADIUS).build());
        }
    }
}
