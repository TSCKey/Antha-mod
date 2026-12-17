package net.tsckey.dodo.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import net.tsckey.dodo.platform.AnthaPlatform;

public class FabricPlatform implements AnthaPlatform {
    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        return type.build();
    }

    @Override
    public void showTitleCard(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, ShowAnthaTitlePayload.ID)) {
            ServerPlayNetworking.send(player, ShowAnthaTitlePayload.INSTANCE);
        }
    }
}
