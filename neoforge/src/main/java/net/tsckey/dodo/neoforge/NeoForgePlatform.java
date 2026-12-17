package net.tsckey.dodo.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import net.tsckey.dodo.platform.AnthaPlatform;

public class NeoForgePlatform implements AnthaPlatform {
    @Override
    public <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type) {
        return type.build(Antha.id(name).toString());
    }

    @Override
    public void showTitleCard(ServerPlayer player) {
        if (player.connection.hasChannel(ShowAnthaTitlePayload.ID)) {
            PacketDistributor.sendToPlayer(player, ShowAnthaTitlePayload.INSTANCE);
        }
    }
}
