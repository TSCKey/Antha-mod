package net.tsckey.dodo.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;
import net.tsckey.dodo.entity.custom.AnthaGoatEntity;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;

public class ModEntities {
    public static final EntityType<AnthaStaffProjectileEntity> Antha_Staff = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Antha.MOD_ID, "antha_staff"),
            EntityType.Builder.<AnthaStaffProjectileEntity>create(AnthaStaffProjectileEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5f, 1.15f).build());

    public static final EntityType<AnthaEntity> ANTHA = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Antha.MOD_ID, "antha"),
            EntityType.Builder.<AnthaEntity>create(AnthaEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.95F, 2.6F).eyeHeight(2.2F).makeFireImmune().maxTrackingRange(10).build());

    public static final EntityType<AnthaGoatEntity> ANTHA_GOAT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Antha.MOD_ID, "antha_goat"),
            EntityType.Builder.<AnthaGoatEntity>create(AnthaGoatEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.9F, 1.3F).maxTrackingRange(10).build());

    public static final EntityType<EyeOfAnthaEntity> EYE_OF_ANTHA = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Antha.MOD_ID, "eye_of_antha"),
            EntityType.Builder.<EyeOfAnthaEntity>create(EyeOfAnthaEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25F, 0.25F).maxTrackingRange(4).trackingTickInterval(4).build());

    public static void registerModEntities() {
        Antha.LOGGER.info("Registering Mod Entities for " + Antha.MOD_ID);
        FabricDefaultAttributeRegistry.register(ANTHA, AnthaEntity.createAnthaAttributes());
        FabricDefaultAttributeRegistry.register(ANTHA_GOAT, GoatEntity.createGoatAttributes()
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, AnthaFight.ARENA_RADIUS));
    }
}
