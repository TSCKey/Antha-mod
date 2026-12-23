package net.tsckey.dodo.iram;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.JathoomEntity;

/** Al-jathoom at someone's bed. He either drags them through the floor, or only looks at them. */
public class BedScene {
    public static final int STAND_AT = 40;
    public static final int HAND_AT = 80;
    public static final int SINK_AT = 125;
    public static final int END = 160;
    /** When he only looks. */
    public static final int LEAVE_AT = 85;
    public static final int STARE_END = 105;

    private final ServerPlayer player;
    private final boolean drags;
    private final Direction feet;
    private final Vec3 pillow;
    private final Vec3 beside;
    private final JathoomEntity shadow;
    private int time;
    /** Someone who sneaked into bed doesn't want to skip anything yet. */
    private boolean released;

    BedScene(ServerPlayer player, boolean drags) {
        this.player = player;
        this.drags = drags;
        ServerLevel world = player.serverLevel();
        Direction head = player.getBedOrientation();
        feet = head == null ? Direction.SOUTH : head.getOpposite();
        pillow = player.position();
        beside = findSpot(world, new double[][]{{1.1, 1.2}, {1.1, -1.2}, {0.2, 1.2}, {0.2, -1.2}, {2.2, 0}});
        shadow = JathoomEntity.appear(world, findSpot(world, new double[][]{{4.5, 2.5}, {4.5, -2.5}, {3.5, 2}, {3.5, -2}, {4.5, 0}, {2.5, 1.5}, {2.5, -1.5}, {2.2, 0}}),
                player, JathoomEntity.Scene.EYES, Dream.of(player).seen && drags);
        shadow.playSound(SoundEvents.WARDEN_NEARBY_CLOSEST, 0.8F, 0.5F);
    }

    /** The first place that can be seen from the pillow. Places are (towards the feet, to the side). */
    private Vec3 findSpot(ServerLevel world, double[][] places) {
        Vec3 along = Vec3.atLowerCornerOf(feet.getNormal());
        Vec3 side = Vec3.atLowerCornerOf(feet.getClockWise().getNormal());
        Vec3 eyes = pillow.add(0, 0.6, 0);
        for (double[] place : places) {
            Vec3 spot = pillow.add(along.scale(place[0])).add(side.scale(place[1]));
            boolean seen = world.clip(new ClipContext(eyes, spot.add(0, 1.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
            if (seen) {
                return findFloor(world, spot);
            }
        }
        return findFloor(world, pillow.add(along.scale(1.5)));
    }

    /** Beds stand half a block above the floor, or anywhere else. */
    private static Vec3 findFloor(ServerLevel world, Vec3 spot) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(spot.x, spot.y + 0.4, spot.z).mutable();
        for (int i = 0; i < 4; i++) {
            BlockPos below = pos.below();
            double top = world.getBlockState(below).getCollisionShape(world, below).max(Direction.Axis.Y);
            if (top > 0) {
                return new Vec3(spot.x, below.getY() + top, spot.z);
            }
            pos.move(Direction.DOWN);
        }
        return spot;
    }

    /** Returns false once it is over. */
    boolean tick() {
        time++;
        released |= !player.isShiftKeyDown();
        if (time == STAND_AT) {
            shadow.moveTo(beside.x, beside.y, beside.z);
            shadow.setScene(JathoomEntity.Scene.STAND);
            shadow.playSound(SoundEvents.WARDEN_LISTENING, 1.0F, 0.5F);
        }
        return drags ? tickDragging() : tickStaring();
    }

    private boolean tickStaring() {
        if (time == LEAVE_AT) {
            player.sendSystemMessage(Component.translatable("entity.antha.jathoom.nothing").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            shadow.setScene(JathoomEntity.Scene.LEAVE);
        }
        return time < STARE_END;
    }

    private boolean tickDragging() {
        if (time == HAND_AT) {
            shadow.setScene(JathoomEntity.Scene.HAND);
            shadow.playSound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.6F);
        } else if (time > HAND_AT && time < SINK_AT && (time - HAND_AT) % 12 == 0) {
            shadow.playSound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 0.6F);
        } else if (time == SINK_AT) {
            shadow.setScene(JathoomEntity.Scene.SINK);
            shadow.playSound(SoundEvents.WARDEN_DIG, 1.0F, 0.7F);
            player.stopSleeping();
            player.serverLevel().updateSleepingPlayerList();
        }
        if (time > SINK_AT) {
            // Over the hole first, then down. Their own game shows them more smoothly than this.
            float progress = (time - SINK_AT) / (float) (END - SINK_AT);
            Vec3 at = pillow.lerp(beside, Mth.clamp(progress * 2, 0, 1)).add(0, -3.5 * Math.max(0, progress - 0.5) * 2, 0);
            hold(player, at);
        } else if (!player.isSleeping()) {
            // Someone broke the bed. It doesn't matter anymore.
            hold(player, pillow);
        }
        return time < END;
    }

    static void hold(ServerPlayer player, Vec3 at) {
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.connection.teleport(at.x, at.y, at.z, player.getYRot(), player.getXRot());
    }

    boolean isDragging() {
        return drags;
    }

    boolean wantsToSkip() {
        return released && drags && Dream.of(player).seen && player.isShiftKeyDown();
    }

    void end() {
        shadow.discard();
        Dream.of(player).scene = null;
    }
}
