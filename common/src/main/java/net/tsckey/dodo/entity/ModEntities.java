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
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import net.tsckey.dodo.platform.AnthaPlatform;

import java.util.function.BiConsumer;

public class ModEntities {
    public static final float ANTHA_EYE_HEIGHT = 2.2F;

    public static final EntityType<AnthaStaffProjectileEntity> Antha_Staff =
            AnthaPlatform.INSTANCE.build("antha_staff", EntityType.Builder.<AnthaStaffProjectileEntity>of(AnthaStaffProjectileEntity::new, MobCategory.MISC)
                    .sized(0.5f, 1.15f));

    public static final EntityType<AnthaEntity> ANTHA =
            AnthaPlatform.INSTANCE.build("antha", EntityType.Builder.<AnthaEntity>of(AnthaEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.6F)/*? if >=1.21 {*/.eyeHeight(ANTHA_EYE_HEIGHT)/*?}*/.fireImmune().clientTrackingRange(10));

    public static final EntityType<AnthaGoatEntity> ANTHA_GOAT =
            AnthaPlatform.INSTANCE.build("antha_goat", EntityType.Builder.<AnthaGoatEntity>of(AnthaGoatEntity::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.3F).clientTrackingRange(10));

    public static final EntityType<EyeOfAnthaEntity> EYE_OF_ANTHA =
            AnthaPlatform.INSTANCE.build("eye_of_antha", EntityType.Builder.<EyeOfAnthaEntity>of(EyeOfAnthaEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4));

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha_staff"), Antha_Staff);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha"), ANTHA);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("antha_goat"), ANTHA_GOAT);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, Antha.id("eye_of_antha"), EYE_OF_ANTHA);
    }

    public static void createAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> attributes) {
        attributes.accept(ANTHA, AnthaEntity.createAnthaAttributes().build());
        attributes.accept(ANTHA_GOAT, Goat.createAttributes()
                .add(Attributes.FOLLOW_RANGE, AnthaFight.ARENA_RADIUS).build());
    }
}
