package net.tsckey.dodo.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Kalkabot's cave at the edge of an ancient city. Its structure set has the same placement as the city's, so that both
 * start in the same chunk; this then lays out the city again to see where its buildings are.
 */
public class KalkabotNestStructure extends Structure {
    public static final MapCodec<KalkabotNestStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("template").forGetter(structure -> structure.template)
    ).apply(instance, KalkabotNestStructure::new));

    /** Layers of the structure file below the first layer of air. */
    public static final int FLOOR = 4;
    public static final double RADIUS = 23.5;
    private static final double HEIGHT = 19.5;
    private static final int HALF = 23;

    /** The game only builds the parts of a structure that are at most 8 chunks from where it starts. */
    private static final int LOWEST = -8 * 16 + HALF;
    private static final int HIGHEST = 9 * 16 - 1 - HALF;
    private static final int STEP = 3;
    /** Between the outside of the nest and the nearest building. */
    private static final double GAP = 6.0;

    private final ResourceLocation template;

    public KalkabotNestStructure(StructureSettings config, ResourceLocation template) {
        super(config);
        this.template = template;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Structure city = context.registryAccess().registryOrThrow(Registries.STRUCTURE)./*? if >=26.1 {*//*getValue*//*?} else {*/get/*?}*/(BuiltinStructures.ANCIENT_CITY);
        if (city == null) {
            return Optional.empty();
        }
        StructureStart start = city.generate(/*? if >=26.1 {*//*context.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(city), net.minecraft.world.level.Level.OVERWORLD, *//*?}*/context.registryAccess(), context.chunkGenerator(), context.biomeSource(), context.randomState(),
                context.structureTemplateManager(), context.seed(), context.chunkPos(), 0, context.heightAccessor(), city.biomes()::contains);
        if (!start.isValid()) {
            return Optional.empty();
        }
        List<BoundingBox> buildings = start.getPieces().stream().map(StructurePiece::getBoundingBox).toList();
        // The first building is the portal in the middle. The ground of the city is level with its second layer.
        int floor = buildings.get(0).minY() + 1;
        BlockPos corner = context.chunkPos().getWorldPosition();
        BlockPos center = findCenter(corner, buildings, context.random().nextInt(STEP), context.random().nextInt(STEP), floor);
        if (center == null) {
            return Optional.empty();
        }
        BlockPos entrance = nearestPoint(center, nearest(center, buildings));
        return Optional.of(new GenerationStub(center, collector -> {
            collector.addPiece(new KalkabotNestPiece(context.structureTemplateManager(), template, center.offset(-HALF, -FLOOR, -HALF)));
            collector.addPiece(new NestTunnelPiece(center, entrance));
        }));
    }

    /** As close to a building as it can be without touching any. */
    @Nullable
    private static BlockPos findCenter(BlockPos corner, List<BoundingBox> buildings, int shiftX, int shiftZ, int floor) {
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (int x = LOWEST + shiftX; x <= HIGHEST; x += STEP) {
            for (int z = LOWEST + shiftZ; z <= HIGHEST; z += STEP) {
                BlockPos center = new BlockPos(corner.getX() + x, floor, corner.getZ() + z);
                double distance = distance(center, nearest(center, buildings));
                if (distance >= RADIUS + GAP && distance < closest) {
                    closest = distance;
                    best = center;
                }
            }
        }
        return best;
    }

    private static BoundingBox nearest(BlockPos center, List<BoundingBox> buildings) {
        BoundingBox nearest = null;
        double closest = Double.MAX_VALUE;
        for (BoundingBox building : buildings) {
            double distance = distance(center, building);
            if (distance < closest) {
                closest = distance;
                nearest = building;
            }
        }
        return nearest;
    }

    /** Asked hundreds of thousands of times for one nest, so it doesn't create any objects. */
    private static double distance(BlockPos center, BoundingBox building) {
        double x = center.getX() - Mth.clamp(center.getX(), building.minX(), building.maxX());
        double z = center.getZ() - Mth.clamp(center.getZ(), building.minZ(), building.maxZ());
        return Math.sqrt(x * x + z * z);
    }

    private static BlockPos nearestPoint(BlockPos center, BoundingBox building) {
        return new BlockPos(Mth.clamp(center.getX(), building.minX(), building.maxX()), center.getY(),
                Mth.clamp(center.getZ(), building.minZ(), building.maxZ()));
    }

    /** Whether a point this far from the middle of the lowest layer of air belongs to the nest. */
    public static boolean isInside(int x, int y, int z) {
        double distance = (x * x + z * z) / (RADIUS * RADIUS);
        return y >= -FLOOR && distance + Math.max(0, y) * Math.max(0, y) / (HEIGHT * HEIGHT) <= 1;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.KALKABOT_NEST;
    }
}
