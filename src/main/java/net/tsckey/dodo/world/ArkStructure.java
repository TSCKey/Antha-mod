package net.tsckey.dodo.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeCoords;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * A ship floating above the ground, made of a bow and a stern that join end to end. Vanilla's jigsaw structure only
 * measures the ground under its center and gets cut off at the build limit, so this one picks its own height.
 */
public class ArkStructure extends Structure {
    public static final MapCodec<ArkStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            configCodecBuilder(instance),
            Identifier.CODEC.fieldOf("bow").forGetter(structure -> structure.bow),
            Identifier.CODEC.fieldOf("stern").forGetter(structure -> structure.stern),
            IntProvider.createValidatingCodec(0, 256).fieldOf("clearance").forGetter(structure -> structure.clearance)
    ).apply(instance, ArkStructure::new));

    /** Measuring the ground is slow, so it is done every few blocks under the hull. */
    private static final int GROUND_STEP = 4;

    private final Identifier bow;
    private final Identifier stern;
    private final IntProvider clearance;

    public ArkStructure(Config config, Identifier bow, Identifier stern, IntProvider clearance) {
        super(config);
        this.bow = bow;
        this.stern = stern;
        this.clearance = clearance;
    }

    @Override
    protected Optional<StructurePosition> getStructurePosition(Context context) {
        StructureTemplateManager manager = context.structureTemplateManager();
        StructureTemplate bowTemplate = manager.getTemplateOrBlank(bow);
        StructureTemplate sternTemplate = manager.getTemplateOrBlank(stern);
        BlockRotation rotation = BlockRotation.random(context.random());
        StructurePlacementData placement = new StructurePlacementData().setRotation(rotation);
        BlockPos sternOffset = StructureTemplate.transform(placement, new BlockPos(0, 0, bowTemplate.getSize().getZ()));

        BlockPos corner = context.chunkPos().getStartPos();
        BlockBox hull = bowTemplate.calculateBoundingBox(placement, corner)
                .encompass(sternTemplate.calculateBoundingBox(placement, corner.add(sternOffset)));

        // Vanilla only checks the biome after this method. Checking it first skips the slow part in most places.
        BlockPos center = hull.getCenter().withY(groundAt(context, hull.getCenter().getX(), hull.getCenter().getZ()));
        if (!context.biomePredicate().test(context.biomeSource().getBiome(BiomeCoords.fromBlock(center.getX()), BiomeCoords.fromBlock(center.getY()),
                BiomeCoords.fromBlock(center.getZ()), context.noiseConfig().getMultiNoiseSampler()))) {
            return Optional.empty();
        }

        int highestGround = highestGround(context, hull);
        OptionalInt bottom = hullBottom(highestGround, clearance.get(context.random()), hull.getBlockCountY(), context.world().getTopY());
        if (bottom.isEmpty()) {
            return Optional.empty();
        }

        BlockPos bowPos = corner.withY(bottom.getAsInt());
        return Optional.of(new StructurePosition(center, collector -> {
            collector.addPiece(new ArkPiece(manager, bow, rotation, bowPos));
            collector.addPiece(new ArkPiece(manager, stern, rotation, bowPos.add(sternOffset)));
        }));
    }

    private static int highestGround(Context context, BlockBox hull) {
        int highest = context.world().getBottomY();
        for (int x = hull.getMinX(); x <= hull.getMaxX(); x += GROUND_STEP) {
            for (int z = hull.getMinZ(); z <= hull.getMaxZ(); z += GROUND_STEP) {
                highest = Math.max(highest, groundAt(context, x, z));
            }
        }
        return highest;
    }

    private static int groundAt(Context context, int x, int z) {
        return context.chunkGenerator().getHeightInGround(x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig());
    }

    /** The lowest layer of the ship, or empty if the ship would stick out of the top of the world. */
    public static OptionalInt hullBottom(int highestGround, int clearance, int height, int topY) {
        int bottom = highestGround + clearance;
        return bottom + height <= topY ? OptionalInt.of(bottom) : OptionalInt.empty();
    }

    @Override
    public StructureType<?> getType() {
        return ModStructures.ARK;
    }
}
