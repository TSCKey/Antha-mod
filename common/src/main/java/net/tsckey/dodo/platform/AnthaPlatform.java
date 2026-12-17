package net.tsckey.dodo.platform;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.ServiceLoader;

/** What shared code needs from the mod loader it runs on. */
public interface AnthaPlatform {
    AnthaPlatform INSTANCE = ServiceLoader.load(AnthaPlatform.class, AnthaPlatform.class.getClassLoader())
            .findFirst().orElseThrow(() -> new IllegalStateException("No platform for Antha found"));

    /** NeoForge wants a name here, while Fabric would log an error about missing save upgrades if it got one. */
    <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type);

    /** Shows Antha's title card on a player's screen, if their game can. */
    void showTitleCard(ServerPlayer player);
}
