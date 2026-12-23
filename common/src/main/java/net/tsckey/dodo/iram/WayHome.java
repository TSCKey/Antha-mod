package net.tsckey.dodo.iram;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Objects;

/** The bed someone was dragged out of. It is saved with them before anything happens, so they can always get back. */
public record WayHome(ResourceKey<Level> level, BlockPos bed) {
    private static final int SEARCH = 4;

    CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("Level", level.location().toString());
        nbt.putLong("Bed", bed.asLong());
        return nbt;
    }

    @Nullable
    static WayHome fromNbt(CompoundTag nbt) {
        ResourceLocation level = ResourceLocation.tryParse(nbt.getString("Level"));
        return level == null || !nbt.contains("Bed") ? null
                : new WayHome(ResourceKey.create(Registries.DIMENSION, level), BlockPos.of(nbt.getLong("Bed")));
    }

    /** For someone who never came by bed: where they would come back to life. */
    static WayHome ofSpawnPoint(ServerPlayer player) {
        //? if >=26.1 {
        /*ServerPlayer.RespawnConfig config = player.getRespawnConfig();
        net.minecraft.world.level.storage.LevelData.RespawnData point = config != null ? config.respawnData() : player.level().getRespawnData();
        return new WayHome(point.dimension(), point.pos());
        *///?} else {
        BlockPos point = player.getRespawnPosition();
        return point == null ? new WayHome(Level.OVERWORLD, player.level().getServer().overworld().getSharedSpawnPos()) : new WayHome(player.getRespawnDimension(), point);
        //?}
    }

    /** Beside the bed, or beside where it stood, or else at the world's spawn. */
    Place find(MinecraftServer server) {
        ServerLevel world = server.getLevel(level);
        if (world != null && !Iram.is(world)) {
            Vec3 beside = findBeside(world, bed);
            if (beside != null) {
                return new Place(world, beside, getYaw(beside));
            }
        }
        ServerLevel overworld = server.overworld();
        BlockPos spawn = overworld./*? if >=26.1 {*//*getRespawnData().pos()*//*?} else {*/getSharedSpawnPos()/*?}*/;
        overworld.getChunk(spawn);
        Vec3 beside = findSafe(overworld, spawn);
        if (beside == null) {
            BlockPos top = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
            beside = findSafe(overworld, top);
            if (beside == null) {
                beside = Vec3.atBottomCenterOf(top);
            }
        }
        return new Place(overworld, beside, overworld./*? if >=26.1 {*//*getRespawnData().yaw()*//*?} else {*/getSharedSpawnAngle()/*?}*/);
    }

    private float getYaw(Vec3 from) {
        Vec3 way = Vec3.atBottomCenterOf(bed).subtract(from);
        return way.horizontalDistanceSqr() < 0.01 ? 0.0F : (float) Math.toDegrees(Math.atan2(way.z, way.x)) - 90.0F;
    }

    @Nullable
    private static Vec3 findBeside(ServerLevel world, BlockPos bed) {
        BlockState state = world.getBlockState(bed);
        if (state.getBlock() instanceof BedBlock) {
            Vec3 beside = BedBlock.findStandUpPosition(EntityType.PLAYER, world, bed, state.getValue(BedBlock.FACING), 0.0F).orElse(null);
            if (beside != null) {
                return beside;
            }
        }
        return findSafe(world, bed);
    }

    /** The closest place with a floor and room for a player, and nothing that hurts. */
    @Nullable
    private static Vec3 findSafe(ServerLevel world, BlockPos around) {
        return BlockPos.betweenClosedStream(around.offset(-SEARCH, -SEARCH, -SEARCH), around.offset(SEARCH, SEARCH, SEARCH)).map(BlockPos::immutable)
                .sorted(Comparator.comparingDouble(pos -> pos.distSqr(around)))
                .map(pos -> DismountHelper.findSafeDismountLocation(EntityType.PLAYER, world, pos, true))
                .filter(Objects::nonNull).findFirst().orElse(null);
    }

    record Place(ServerLevel world, Vec3 pos, float yaw) {
    }
}
