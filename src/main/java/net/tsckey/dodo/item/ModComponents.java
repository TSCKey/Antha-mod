package net.tsckey.dodo.item;

import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.item.custom.StaffMode;

public class ModComponents {
    public static final ComponentType<StaffMode> STAFF_MODE = Registry.register(Registries.DATA_COMPONENT_TYPE,
            Identifier.of(Antha.MOD_ID, "staff_mode"),
            ComponentType.<StaffMode>builder().codec(StaffMode.CODEC).packetCodec(StaffMode.PACKET_CODEC).build());
}
