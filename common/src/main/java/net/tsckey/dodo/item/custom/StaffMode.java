package net.tsckey.dodo.item.custom;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
//? if >=1.21 {
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
//?}
import net.minecraft.util.StringRepresentable;

public enum StaffMode implements StringRepresentable {
    THROW("throw"),
    /** Saved under its old name, so that staffs from older versions keep their mode. */
    LAUNCH("riptide");

    public static final EnumCodec<StaffMode> CODEC = StringRepresentable.fromEnum(StaffMode::values);
    //? if >=1.21 {
    public static final StreamCodec<ByteBuf, StaffMode> PACKET_CODEC =
            ByteBufCodecs.BOOL.map(launch -> launch ? LAUNCH : THROW, mode -> mode == LAUNCH);
    //?}

    private final String id;

    StaffMode(String id) {
        this.id = id;
    }

    public StaffMode next() {
        return this == THROW ? LAUNCH : THROW;
    }

    public Component getDisplayText() {
        return Component.translatable("item.antha.antha_staff.mode", Component.translatable("item.antha.antha_staff.mode." + id));
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
