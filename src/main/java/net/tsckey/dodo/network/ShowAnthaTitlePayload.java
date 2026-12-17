package net.tsckey.dodo.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.tsckey.dodo.Antha;

/** Tells a client to show Antha's title card. */
public record ShowAnthaTitlePayload() implements CustomPayload {
    public static final ShowAnthaTitlePayload INSTANCE = new ShowAnthaTitlePayload();
    public static final Id<ShowAnthaTitlePayload> ID = new Id<>(Identifier.of(Antha.MOD_ID, "show_antha_title"));
    public static final PacketCodec<RegistryByteBuf, ShowAnthaTitlePayload> CODEC = PacketCodec.unit(INSTANCE);

    public static void register() {
        PayloadTypeRegistry.playS2C().register(ID, CODEC);
    }

    @Override
    public Id<ShowAnthaTitlePayload> getId() {
        return ID;
    }
}
