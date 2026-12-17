package net.tsckey.dodo.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//? if <1.21 {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.SharedConstants;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import net.tsckey.dodo.platform.AnthaPlatform;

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
    public void showTitleCard(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, ShowAnthaTitlePayload.ID)) {
            ServerPlayNetworking.send(player, /*? if >=1.21 {*/ShowAnthaTitlePayload.INSTANCE/*?} else {*//*ShowAnthaTitlePayload.ID, PacketByteBufs.empty()*//*?}*/);
        }
    }
}
