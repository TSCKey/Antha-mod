package net.tsckey.dodo.network;

import net.minecraft.network.FriendlyByteBuf;
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.item.custom.StaffKeys;

/** Tells the server which keys a player has chosen for their staffs, and when they press one. */
public record StaffKeysPayload(StaffKeys keys, StaffKeys.Press press)/*? if >=1.21 {*/ implements CustomPacketPayload/*?}*/ {
    //? if >=1.21 {
    public static final Type<StaffKeysPayload> ID = new Type<>(Antha.id("staff_keys"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StaffKeysPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> payload.write(buffer), StaffKeysPayload::read);

    @Override
    public Type<StaffKeysPayload> type() {
        return ID;
    }
    //?} else {
    /*public static final ResourceLocation ID = Antha.id("staff_keys");
    *///?}

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(keys.switchKey());
        buffer.writeBoolean(keys.diveKey());
        buffer.writeEnum(press);
    }

    public static StaffKeysPayload read(FriendlyByteBuf buffer) {
        return new StaffKeysPayload(new StaffKeys(buffer.readBoolean(), buffer.readBoolean()), buffer.readEnum(StaffKeys.Press.class));
    }
}
