package net.tsckey.dodo.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

/** A round arena in the Nether under a dome of air, where the Slain is chained up. */
public class SlayedArenaStructure extends Structure implements ProtectedStructure {
    public static final MapCodec<SlayedArenaStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("template").forGetter(structure -> structure.template)
    ).apply(instance, SlayedArenaStructure::new));

    /** Layers of the structure file below the first layer of air. */
    public static final int FLOOR = 9;
    public static final double RADIUS = 23.5;
    private static final double WALL_HEIGHT = 5.0;
    private static final double DOME_HEIGHT = 14.0;

    /** Where the floor may be: above the sea of lava, with room for the dome under the roof of the Nether. */
    private static final int LOWEST = 42;
    private static final int HIGHEST = 80;
    private static final int DEFAULT = 50;

    private final ResourceLocation template;

    public SlayedArenaStructure(StructureSettings config, ResourceLocation template) {
        super(config);
        this.template = template;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureTemplateManager manager = context.structureTemplateManager();
        Vec3i size = manager.getOrCreate(template).getSize();
        BlockPos corner = context.chunkPos().getWorldPosition();
        int x = corner.getX() + size.getX() / 2;
        int z = corner.getZ() + size.getZ() / 2;
        NoiseColumn ground = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        BlockPos center = new BlockPos(x, findFloor(ground, context.random().nextIntBetweenInclusive(LOWEST, HIGHEST)), z);
        return Optional.of(new GenerationStub(center, collector ->
                collector.addPiece(new SlayedArenaPiece(manager, template, corner.atY(center.getY() - FLOOR)))));
    }

    /** The first layer of air of the arena: on a cave floor if there is one, so that it can often be walked to. */
    private static int findFloor(NoiseColumn ground, int from) {
        for (int y = from; y >= LOWEST; y--) {
            if (ground.getBlock(y).isAir() && ground.getBlock(y + 4).isAir() && ground.getBlock(y - 1).canOcclude()) {
                return y;
            }
        }
        return DEFAULT;
    }

    /** Whether a point this far from the middle of the lowest layer of air belongs to the arena. */
    public static boolean isInside(int x, int y, int z) {
        double distance = (x * x + z * z) / (RADIUS * RADIUS);
        return distance <= 1 && y < WALL_HEIGHT + DOME_HEIGHT * Math.sqrt(1 - distance);
    }

    /** Not the corners of the box, so that players can dig their way in. */
    @Override
    public boolean covers(StructureStart start, BlockPos pos) {
        BoundingBox box = start.getPieces().isEmpty() ? null : start.getPieces().get(0).getBoundingBox();
        return box != null && box.isInside(pos)
                && isInside(pos.getX() - box.getCenter().getX(), pos.getY() - box.minY() - FLOOR, pos.getZ() - box.getCenter().getZ());
    }

    @Override
    public String getProtectedMessage() {
        return "structure.antha.slayed_arena.protected";
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SLAYED_ARENA;
    }
}
