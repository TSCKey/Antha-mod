package net.tsckey.dodo.network;

//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.tsckey.dodo.Antha;

/** Tells a client to show Antha's title card. */
public record ShowAnthaTitlePayload() implements CustomPacketPayload {
    public static final ShowAnthaTitlePayload INSTANCE = new ShowAnthaTitlePayload();
    public static final Type<ShowAnthaTitlePayload> ID = new Type<>(Antha.id("show_antha_title"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShowAnthaTitlePayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<ShowAnthaTitlePayload> type() {
        return ID;
    }
}
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;

// Tells a client to show Antha's title card. There is nothing in it, so each loader sends an empty message.
public final class ShowAnthaTitlePayload {
    public static final ResourceLocation ID = Antha.id("show_antha_title");

    private ShowAnthaTitlePayload() {
    }
}
*///?}
