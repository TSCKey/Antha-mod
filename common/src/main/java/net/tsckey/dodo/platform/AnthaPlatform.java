package net.tsckey.dodo.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.tsckey.dodo.network.StaffKeysPayload;
import net.tsckey.dodo.network.TitleCard;

import java.util.ServiceLoader;
import java.util.function.BiFunction;

/** What shared code needs from the mod loader it runs on. */
public interface AnthaPlatform {
    AnthaPlatform INSTANCE = ServiceLoader.load(AnthaPlatform.class, AnthaPlatform.class.getClassLoader())
            .findFirst().orElseThrow(() -> new IllegalStateException("No platform for Antha found"));

    /** NeoForge wants a name here, while Fabric would log an error about missing save upgrades if it got one. */
    <T extends Entity> EntityType<T> build(String name, EntityType.Builder<T> type);

    /** The game keeps the constructor of these to itself, and the loaders open it up. */
    <T extends BlockEntity> BlockEntityType<T> blockEntity(BiFunction<BlockPos, BlockState, T> factory, Block... blocks);

    /** Shows a boss's title card on a player's screen, if their game can. */
    void showTitleCard(ServerPlayer player, TitleCard card);

    /** Only for clients. Returns false if the server can't be told, or not yet. */
    boolean sendToServer(StaffKeysPayload message);
}
