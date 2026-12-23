package net.tsckey.dodo.iram.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.CollapseEntity;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.iram.Iram;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Iram comes apart and spirals into a staff or its own heart. Its blocks disappear in this player's game, which is about to forget
 * them anyway, and copies of them fly.
 */
public final class CollapseScene {
    /** Everything that belongs to Iram, from the middle of its floor. */
    private static final int RADIUS = 36;
    private static final int DOWN = 24;
    private static final int UP = 32;
    /** More than this at once would make the game stutter. The others just disappear. */
    private static final int MOST_PIECES = 2200;
    private static final int REMOVE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int LOOK_TICKS = 26;

    @Nullable
    private static CollapseEntity collapse;
    private static boolean floating;
    private static Vec3 eyes = Vec3.ZERO;
    private static float startYaw;
    private static float startPitch;

    /** In the order in which they come loose. */
    private static List<Piece> pieces = List.of();
    private static int loose;

    private CollapseScene() {
    }

    /** A block on its way into the staff, seen from the collapse's own position. */
    record Piece(BlockPos pos, BlockState state, boolean shown, int light, float start, float x, float y, float z, float spin) {
    }

    // Every tick

    static void tick(Minecraft client, LocalPlayer player) {
        CollapseEntity found = null;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof CollapseEntity other && !other.isRemoved()) {
                found = other;
            }
        }
        if (found != collapse) {
            collapse = found;
            pieces = List.of();
            loose = 0;
            eyes = player.position().add(0, player.getEyeHeight(), 0);
            startYaw = player.getYRot();
            startPitch = player.getXRot();
        }
        if (collapse != null) {
            // The floor disappears under them, but only for them.
            floating = true;
            player.setNoGravity(true);
            player.setDeltaMovement(Vec3.ZERO);
        } else if (floating) {
            floating = false;
            player.setNoGravity(false);
        }
        if (collapse == null) {
            return;
        }
        if (collapse.tickCount >= CollapseEntity.FIRST_PIECE - 2 && pieces.isEmpty() && collapse.tickCount < CollapseEntity.LAST_PIECE) {
            pieces = cut(client.level, collapse);
        }
        while (loose < pieces.size() && pieces.get(loose).start <= collapse.tickCount) {
            client.level.setBlock(pieces.get(loose++).pos, Blocks.AIR.defaultBlockState(), REMOVE);
        }
        showSparks(client.level, collapse);
    }

    static void forget() {
        collapse = null;
        floating = false;
        pieces = List.of();
        loose = 0;
    }

    static boolean isActive() {
        return collapse != null;
    }

    private static List<Piece> cut(ClientLevel world, CollapseEntity collapse) {
        BlockPos middle = Iram.getMiddle(Math.round((float) collapse.getX() / Iram.SPACING));
        RandomSource random = RandomSource.create(77);
        Vec3 center = collapse.position();
        List<Piece> found = new ArrayList<>();
        int visible = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-RADIUS, -DOWN, -RADIUS), middle.offset(RADIUS, UP, RADIUS))) {
            BlockState state = world.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            boolean shown = state.getRenderShape() == RenderShape.MODEL && isVisible(world, pos);
            visible += shown ? 1 : 0;
            Vec3 from = Vec3.atLowerCornerOf(pos).add(0.5, 0.5, 0.5).subtract(center);
            // The edge first. For now this is how far it is, with a little disorder.
            float order = (float) (from.horizontalDistance() + Math.abs(from.y) * 0.25 + random.nextFloat() * 4.5);
            found.add(new Piece(pos.immutable(), state, shown, shown ? getLight(world, pos) : 0, order,
                    (float) from.x, (float) from.y, (float) from.z, random.nextFloat() * 2.0F - 1.0F));
        }
        found.sort(Comparator.comparingDouble(piece -> -piece.start));
        float keep = Math.min(1.0F, MOST_PIECES / (float) Math.max(1, visible));
        List<Piece> cut = new ArrayList<>(found.size());
        for (int i = 0; i < found.size(); i++) {
            Piece piece = found.get(i);
            float start = CollapseEntity.FIRST_PIECE + (CollapseEntity.LAST_PIECE - CollapseEntity.FIRST_PIECE) * i / (float) found.size();
            cut.add(new Piece(piece.pos, piece.state, piece.shown && random.nextFloat() < keep, piece.light, start, piece.x, piece.y, piece.z, piece.spin));
        }
        return Collections.unmodifiableList(cut);
    }

    private static boolean isVisible(ClientLevel world, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (!world.getBlockState(next).isSolidRender(world, next)) {
                return true;
            }
        }
        return false;
    }

    /** The brightest light on any of its sides. */
    private static int getLight(ClientLevel world, BlockPos pos) {
        int block = 5;
        int sky = 0;
        for (Direction side : Direction.values()) {
            int light = LevelRenderer.getLightColor(world, pos.relative(side));
            block = Math.max(block, LightTexture.block(light));
            sky = Math.max(sky, LightTexture.sky(light));
        }
        return LightTexture.pack(block, sky);
    }

    private static void showSparks(ClientLevel world, CollapseEntity collapse) {
        int ticks = collapse.tickCount;
        RandomSource random = world.getRandom();
        Vec3 staff = collapse.position().add(collapse.getStaffOffset(0.0F));
        boolean pulling = ticks > CollapseEntity.RISE_TICKS / 2 && ticks < CollapseEntity.CHANGE_TICK - 8;
        for (int i = 0; i < (pulling ? 4 : 1); i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            double distance = pulling ? 0.8 + random.nextDouble() * 1.6 : 0.3 + random.nextDouble() * 0.3;
            double x = Mth.cos(angle) * distance;
            double z = Mth.sin(angle) * distance;
            double y = random.nextDouble() * 2.4 - 1.2;
            if (random.nextInt(3) == 0) {
                // Inwards, and around it.
                world.addParticle(ParticleTypes.FLAME, staff.x + x, staff.y + y, staff.z + z, pulling ? (-x - z) * 0.06 : 0, pulling ? 0 : 0.02, pulling ? (-z + x) * 0.06 : 0);
            } else {
                world.addParticle(NasnasEntity.VIOLET, staff.x + x, staff.y + y, staff.z + z, 0, 0, 0);
            }
        }
    }

    // For drawing

    static List<Piece> getPieces(CollapseEntity entity) {
        return entity == collapse ? pieces : List.of();
    }

    static int getLoose() {
        return loose;
    }

    /** From 0 to 1 while the sky of Iram winds up. */
    static float getSkyProgress(float tickDelta) {
        return !isActive() ? 0.0F : Mth.clamp((collapse.tickCount + tickDelta - CollapseEntity.FIRST_PIECE)
                / (CollapseEntity.CHANGE_TICK - 6.0F - CollapseEntity.FIRST_PIECE), 0.0F, 1.0F);
    }

    /** Its fog goes dark with the sky. */
    @Nullable
    static JathoomScene.Fog getFog(float tickDelta) {
        float strength = getSkyProgress(tickDelta);
        return strength <= 0.0F ? null : new JathoomScene.Fog(30.0F, 90.0F, 0.008F, 0.005F, 0.018F, strength);
    }

    static JathoomScene.View getView(float tickDelta, float headX, float headY) {
        float ticks = collapse.tickCount + tickDelta;
        Vec3 way = collapse.position().add(0, CollapseEntity.STAFF_HEIGHT, 0).subtract(eyes);
        float yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG);
        float turn = JathoomModel.smooth(ticks / LOOK_TICKS);
        // The ground trembles until there is none.
        float shake = 0.5F * JathoomModel.smooth((ticks - 15.0F) / 20.0F) * (1.0F - JathoomModel.smooth((ticks - 105.0F) / 20.0F));
        return new JathoomScene.View(eyes,
                startYaw + Mth.wrapDegrees(yaw - startYaw) * turn + headX * 80.0F * turn + shake * Mth.sin(ticks * 2.1F),
                Mth.lerp(turn, startPitch, pitch) + headY * 45.0F * turn + shake * Mth.cos(ticks * 2.7F));
    }

    static float getBlackness(float tickDelta) {
        return JathoomModel.smooth((collapse.tickCount + tickDelta - CollapseEntity.FADE_TICK) / (CollapseEntity.END - 3.0F - CollapseEntity.FADE_TICK));
    }

    /** The moment the last of it is gone. */
    static float getFlash(float tickDelta) {
        float ticks = collapse.tickCount + tickDelta - CollapseEntity.CHANGE_TICK;
        return ticks < 0.0F ? 0.0F : 0.85F * (1.0F - Mth.clamp(ticks / 9.0F, 0.0F, 1.0F));
    }
}
