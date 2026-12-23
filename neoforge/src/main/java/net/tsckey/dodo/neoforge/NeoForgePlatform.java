package net.tsckey.dodo.neoforge;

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
import net.neoforged.neoforge.network.PacketDistributor;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.network.ShowTitlePayload;
import net.tsckey.dodo.network.StaffKeysPayload;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.platform.AnthaPlatform;

import java.util.function.BiFunction;

public class NeoForgePlatform implements AnthaPlatform {
    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        return type.build(/*? if >=26.1 {*//*net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Antha.id(name))*//*?} else {*/Antha.id(name).toString()/*?}*/);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntity(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return /*? if >=26.1 {*//*new BlockEntityType<>(factory::apply, blocks)*//*?} else {*/BlockEntityType.Builder.of(factory::apply, blocks).build(null)/*?}*/;
    }

    @Override
    public void showTitleCard(ServerPlayer player, TitleCard card) {
        if (player.connection.hasChannel(ShowTitlePayload.ID)) {
            PacketDistributor.sendToPlayer(player, new ShowTitlePayload(card));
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
            if (connection == null || !connection.hasChannel(StaffKeysPayload.ID)) {
                return false;
            }
            /*? if >=26.1 {*//*net.neoforged.neoforge.client.network.ClientPacketDistributor*//*?} else {*/PacketDistributor/*?}*/.sendToServer(message);
            return true;
        }
    }
}
