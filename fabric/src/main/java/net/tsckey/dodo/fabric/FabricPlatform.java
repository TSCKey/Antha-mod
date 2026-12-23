package net.tsckey.dodo.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//? if <1.21 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.SharedConstants;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.tsckey.dodo.network.ShowTitlePayload;
import net.tsckey.dodo.network.StaffKeysPayload;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.platform.AnthaPlatform;

import java.util.function.BiFunction;

public class FabricPlatform implements AnthaPlatform {
    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        //? if >=1.21 {
        return type.build();
        //?} else {
        /*// Vanilla looks up save upgrades for the name, which no mod has, and stops a development game over it.
        boolean check = SharedConstants.CHECK_DATA_FIXER_SCHEMA;
        SharedConstants.CHECK_DATA_FIXER_SCHEMA = false;
        try {
            return type.build(name);
        } finally {
            SharedConstants.CHECK_DATA_FIXER_SCHEMA = check;
        }
        *///?}
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntity(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return BlockEntityType.Builder.of(factory::apply, blocks).build(null);
    }

    @Override
    public void showTitleCard(ServerPlayer player, TitleCard card) {
        if (ServerPlayNetworking.canSend(player, ShowTitlePayload.ID)) {
            ServerPlayNetworking.send(player, /*? if >=1.21 {*/new ShowTitlePayload(card)/*?} else {*//*ShowTitlePayload.ID, PacketByteBufs.create().writeEnum(card)*//*?}*/);
        }
    }

    @Override
    public boolean sendToServer(StaffKeysPayload message) {
        return Client.send(message);
    }

    /** A server doesn't have these classes. */
    private static final class Client {
        static boolean send(StaffKeysPayload message) {
            if (!ClientPlayNetworking.canSend(StaffKeysPayload.ID)) {
                return false;
            }
            //? if >=1.21 {
            ClientPlayNetworking.send(message);
            //?} else {
            /*net.minecraft.network.FriendlyByteBuf buffer = PacketByteBufs.create();
            message.write(buffer);
            ClientPlayNetworking.send(StaffKeysPayload.ID, buffer);
            *///?}
            return true;
        }
    }
}
