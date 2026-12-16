package net.tsckey.dodo.item.custom;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

public enum StaffMode implements StringIdentifiable {
    THROW("throw"),
    RIPTIDE("riptide");

    public static final Codec<StaffMode> CODEC = StringIdentifiable.createCodec(StaffMode::values);
    public static final PacketCodec<ByteBuf, StaffMode> PACKET_CODEC =
            PacketCodecs.BOOL.xmap(riptide -> riptide ? RIPTIDE : THROW, mode -> mode == RIPTIDE);

    private final String id;

    StaffMode(String id) {
        this.id = id;
    }

    public StaffMode next() {
        return this == THROW ? RIPTIDE : THROW;
    }

    public Text getDisplayText() {
        return Text.translatable("item.antha.antha_staff.mode", Text.translatable("item.antha.antha_staff.mode." + id));
    }

    @Override
    public String asString() {
        return id;
    }
}
