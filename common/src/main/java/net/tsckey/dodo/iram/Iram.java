package net.tsckey.dodo.iram;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;

/** The dimension, and the arenas in it: one for every fight, far away from each other. See tools/build_iram.py. */
public final class Iram {
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, Antha.id("iram"));
    static final ResourceLocation STRUCTURE = Antha.id("iram");
    public static final int SPACING = 1000;
    /** The first layer of air. */
    public static final int FLOOR_Y = 100;
    /** Below this, someone has fallen off. The island itself reaches 17 blocks down. */
    static final int FALLEN_Y = FLOOR_Y - 26;
    /** From a corner of the structure to its middle, on the floor. */
    private static final BlockPos MIDDLE = new BlockPos(34, 22, 34);
    /** Where players land: on the crack, across from the gate. */
    private static final BlockPos LANDING = new BlockPos(1, 0, 18);
    private static final BlockPos GATE = new BlockPos(0, 0, -14);
    /** Facing the gate. */
    static final float LANDING_YAW = 180.0F;

    //? if >=26.1 {
    /*private static final TicketType TICKET = new TicketType(TicketType.NO_TIMEOUT, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE);

    public static void register(net.tsckey.dodo.ModContent.Registrar registrar) {
        registrar.register(net.minecraft.core.registries.BuiltInRegistries.TICKET_TYPE, net.tsckey.dodo.Antha.id("iram"), TICKET);
    }
    *///?} else {
    private static final TicketType<ChunkPos> TICKET = TicketType.create("antha_iram", (a, b) -> Long.compare(a.toLong(), b.toLong()));
    //?}
    /** Enough for everything in the arena to move. */
    private static final int TICKET_DISTANCE = 6;

    private Iram() {
    }

    public static boolean is(Level world) {
        return world.dimension() == LEVEL;
    }

    /** The middle of the floor. */
    public static BlockPos getMiddle(int slot) {
        return new BlockPos(slot * SPACING, FLOOR_Y, 0);
    }

    public static Vec3 getLanding(int slot) {
        return Vec3.atBottomCenterOf(getMiddle(slot).offset(LANDING));
    }

    /** In front of the gate. */
    public static BlockPos getGate(int slot) {
        return getMiddle(slot).offset(GATE);
    }

    static AABB getArea(int slot) {
        BlockPos middle = getMiddle(slot);
        return new AABB(middle).inflate(200, 0, 200).setMinY(-200).setMaxY(400);
    }

    static void keepLoaded(ServerLevel world, int slot, boolean loaded) {
        ChunkPos middle = new ChunkPos(getMiddle(slot));
        if (loaded) {
            world.getChunkSource()./*? if >=26.1 {*//*addTicketWithRadius(TICKET, middle, TICKET_DISTANCE)*//*?} else {*/addRegionTicket(TICKET, middle, TICKET_DISTANCE, middle)/*?}*/;
        } else {
            world.getChunkSource()./*? if >=26.1 {*//*removeTicketWithRadius(TICKET, middle, TICKET_DISTANCE)*//*?} else {*/removeRegionTicket(TICKET, middle, TICKET_DISTANCE, middle)/*?}*/;
        }
    }

    /** Whether what lies in the arena can be found. The game loads entities later than blocks. */
    static boolean isReady(ServerLevel world, int slot) {
        BoundingBox box = getBox(world, slot);
        return ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4))
                .allMatch(chunk -> world.areEntitiesLoaded(chunk.toLong()));
    }

    private static BoundingBox getBox(ServerLevel world, int slot) {
        return world.getStructureManager().getOrCreate(STRUCTURE).getBoundingBox(new StructurePlaceSettings(), getMiddle(slot).subtract(MIDDLE));
    }

    public static void build(ServerLevel world, int slot) {
        clear(world, slot);
        BlockPos corner = getMiddle(slot).subtract(MIDDLE);
        world.getStructureManager().getOrCreate(STRUCTURE).placeInWorld(world, corner, corner,
                new StructurePlaceSettings().setKnownShape(true), RandomSource.create(slot), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    public static void clear(ServerLevel world, int slot) {
        BoundingBox box = getBox(world, slot);
        for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (!world.getBlockState(pos).isAir()) {
                world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
    }
}
