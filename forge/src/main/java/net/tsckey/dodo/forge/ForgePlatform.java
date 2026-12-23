package net.tsckey.dodo.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.client.AnthaTitleCard;
import net.tsckey.dodo.item.custom.StaffKeys;
import net.tsckey.dodo.network.ShowTitlePayload;
import net.tsckey.dodo.network.StaffKeysPayload;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.platform.AnthaPlatform;

import java.util.function.BiFunction;

public class ForgePlatform implements AnthaPlatform {
    private static final String PROTOCOL = "1";
    /** Optional on both sides: without it, only the title cards and the keys for staffs are missing. */
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(ShowTitlePayload.ID,
            () -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

    static void registerMessages() {
        CHANNEL.messageBuilder(ShowTitle.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buffer) -> buffer.writeEnum(message.card()))
                .decoder(buffer -> new ShowTitle(buffer.readEnum(TitleCard.class)))
                .consumerMainThread((message, context) -> AnthaTitleCard.show(message.card()))
                .add();
        CHANNEL.messageBuilder(StaffKeysPayload.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(StaffKeysPayload::write)
                .decoder(StaffKeysPayload::read)
                .consumerMainThread((message, context) -> StaffKeys.receive(context.get().getSender(), message.keys(), message.press()))
                .add();
    }

    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        return type.build(Antha.id(name).toString());
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntity(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }

    @Override
    public void showTitleCard(ServerPlayer player, TitleCard card) {
        if (CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.sendTo(new ShowTitle(card), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
        }
    }

    @Override
    public boolean sendToServer(StaffKeysPayload message) {
        return Client.send(message);
    }

    /** A server doesn't have these classes. */
    private static final class Client {
        static boolean send(StaffKeysPayload message) {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null || !CHANNEL.isRemotePresent(connection.getConnection())) {
                return false;
            }
            CHANNEL.sendToServer(message);
            return true;
        }
    }

    private record ShowTitle(TitleCard card) {
    }
}
