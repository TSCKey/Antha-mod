package net.tsckey.dodo.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

/** A round island in the End, alone over the void, where a hare sits among the bones of a dragon. */
public class DragonIslandStructure extends Structure implements ProtectedStructure {
    public static final MapCodec<DragonIslandStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("template").forGetter(structure -> structure.template)
    ).apply(instance, DragonIslandStructure::new));

    /** Layers of the structure file below the first layer of air. */
    public static final int FLOOR = 12;
    public static final double RADIUS = 23.5;

    /** Where the floor may be. Even its lowest rock is above the small islands around it. */
    private static final int LOWEST = 84;
    private static final int HIGHEST = 92;

    /** To the next big island. */
    private static final double GAP = 9;

    private final ResourceLocation template;

    public DragonIslandStructure(StructureSettings config, ResourceLocation template) {
        super(config);
        this.template = template;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureTemplateManager manager = context.structureTemplateManager();
        Vec3i size = manager.getOrCreate(template).getSize();
        BlockPos corner = context.chunkPos().getWorldPosition();
        BlockPos center = corner.offset(size.getX() / 2, context.random().nextIntBetweenInclusive(LOWEST, HIGHEST), size.getZ() / 2);
        if (!EarlyBiomeCheck.passes(context, center) || !floatsAlone(context, center)) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(center, collector ->
                collector.addPiece(new DragonIslandPiece(manager, template, corner.atY(center.getY() - FLOOR)))));
    }

    /** Whether there is only void below it and around it. */
    private static boolean floatsAlone(GenerationContext context, BlockPos center) {
        for (double distance : new double[]{0, RADIUS * 0.7, RADIUS + GAP}) {
            for (int angle = 0; angle < 360; angle += distance == 0 ? 360 : 30) {
                int x = center.getX() + (int) Math.round(Math.cos(Math.toRadians(angle)) * distance);
                int z = center.getZ() + (int) Math.round(Math.sin(Math.toRadians(angle)) * distance);
                if (context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()) > context.heightAccessor().getMinBuildHeight()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Not the corners of the box, so that players can build a bridge to it. */
    @Override
    public boolean covers(StructureStart start, BlockPos pos) {
        BoundingBox box = start.getPieces().isEmpty() ? null : start.getPieces().get(0).getBoundingBox();
        if (box == null || !box.isInside(pos)) {
            return false;
        }
        int x = pos.getX() - box.getCenter().getX();
        int z = pos.getZ() - box.getCenter().getZ();
        return x * x + z * z <= RADIUS * RADIUS;
    }

    @Override
    public String getProtectedMessage() {
        return "structure.antha.dragon_island.protected";
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.DRAGON_ISLAND;
    }
}
