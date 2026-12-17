package net.tsckey.dodo.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import net.tsckey.dodo.platform.AnthaPlatform;

public class ForgePlatform implements AnthaPlatform {
    private static final String PROTOCOL = "1";
    /** Optional on both sides: without it, only the title card is missing. */
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ShowAnthaTitlePayload.ID,
            () -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    static void registerMessages() {
        CHANNEL.messageBuilder(ShowTitle.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buffer) -> {
                })
                .decoder(buffer -> new ShowTitle())
                .consumerMainThread((message, context) -> AnthaTitleCard.show())
                .add();
    }

    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        return type.build(Antha.id(name).toString());
    }

    @Override
    public void showTitleCard(ServerPlayer player) {
        if (CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.sendTo(new ShowTitle(), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
        }
    }

    private record ShowTitle() {
    }
}
