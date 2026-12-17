package net.tsckey.dodo.network;

//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.tsckey.dodo.Antha;

/** Tells a client to show a boss's title card. */
public record ShowTitlePayload(TitleCard card) implements CustomPacketPayload {
    public static final Type<ShowTitlePayload> ID = new Type<>(Antha.id("show_title"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShowTitlePayload> CODEC = StreamCodec.of(
            (buffer, payload) -> buffer.writeEnum(payload.card()), buffer -> new ShowTitlePayload(buffer.readEnum(TitleCard.class)));

    @Override
    public Type<ShowTitlePayload> type() {
        return ID;
    }
}
//?} else {
/*import net.minecraft.resources.ResourceLocation;
import net.tsckey.dodo.Antha;

// Tells a client to show a boss's title card. Each loader sends which one in its own way.
public final class ShowTitlePayload {
    public static final ResourceLocation ID = Antha.id("show_title");

    private ShowTitlePayload() {
    }
}
*///?}
