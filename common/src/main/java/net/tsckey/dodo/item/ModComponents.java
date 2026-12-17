//? if >=1.21 {
package net.tsckey.dodo.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;
import net.tsckey.dodo.item.custom.StaffMode;

public class ModComponents {
    public static final DataComponentType<StaffMode> STAFF_MODE = DataComponentType.<StaffMode>builder()
            .persistent(StaffMode.CODEC).networkSynchronized(StaffMode.PACKET_CODEC).build();

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Antha.id("staff_mode"), STAFF_MODE);
    }
}
//?}
