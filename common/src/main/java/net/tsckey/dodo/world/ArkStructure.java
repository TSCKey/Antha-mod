package net.tsckey.dodo.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * A ship floating above the ground, made of a bow and a stern that join end to end. Vanilla's jigsaw structure only
 * measures the ground under its center and gets cut off at the build limit, so this one picks its own height.
 */
public class ArkStructure extends Structure implements ProtectedStructure {
    public static final MapCodec<ArkStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            ResourceLocation.CODEC.fieldOf("bow").forGetter(structure -> structure.bow),
            ResourceLocation.CODEC.fieldOf("stern").forGetter(structure -> structure.stern),
            /*? if >=26.1 {*//*net.minecraft.util.valueproviders.IntProviders*//*?} else {*/IntProvider/*?}*/.codec(0, 256).fieldOf("clearance").forGetter(structure -> structure.clearance)
    ).apply(instance, ArkStructure::new));

    /** Measuring the ground is slow, so it is done every few blocks under the hull. */
    private static final int GROUND_STEP = 4;

    private final ResourceLocation bow;
    private final ResourceLocation stern;
    private final IntProvider clearance;

    public ArkStructure(StructureSettings config, ResourceLocation bow, ResourceLocation stern, IntProvider clearance) {
        super(config);
        this.bow = bow;
        this.stern = stern;
        this.clearance = clearance;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        StructureTemplateManager manager = context.structureTemplateManager();
        StructureTemplate bowTemplate = manager.getOrCreate(bow);
        StructureTemplate sternTemplate = manager.getOrCreate(stern);
        Rotation rotation = Rotation.getRandom(context.random());
        StructurePlaceSettings placement = new StructurePlaceSettings().setRotation(rotation);
        BlockPos sternOffset = StructureTemplate.calculateRelativePosition(placement, new BlockPos(0, 0, bowTemplate.getSize().getZ()));

        BlockPos corner = context.chunkPos().getWorldPosition();
        BoundingBox hull = bowTemplate.getBoundingBox(placement, corner)
                .encapsulate(sternTemplate.getBoundingBox(placement, corner.offset(sternOffset)));

        // Biomes on the ground reach up to the sky. The game checks the one on the ground itself after this method.
        if (!EarlyBiomeCheck.passes(context, hull.getCenter().atY(context.heightAccessor().getMaxBuildHeight()))) {
            return Optional.empty();
        }

        BlockPos center = hull.getCenter().atY(groundAt(context, hull.getCenter().getX(), hull.getCenter().getZ()));
        // When someone looks for an ark, the game asks for its place twice, but builds it only once. So the slow part waits until then.
        return Optional.of(new GenerationStub(center, collector -> {
            OptionalInt bottom = hullBottom(highestGround(context, hull), clearance.sample(context.random()), hull.getYSpan(),
                    context.heightAccessor().getMaxBuildHeight());
            if (bottom.isEmpty()) {
                // The game drops a structure without pieces.
                return;
            }
            BlockPos bowPos = corner.atY(bottom.getAsInt());
            collector.addPiece(new ArkPiece(manager, bow, rotation, bowPos));
            collector.addPiece(new ArkPiece(manager, stern, rotation, bowPos.offset(sternOffset)));
        }));
    }

    private static int highestGround(GenerationContext context, BoundingBox hull) {
        int highest = context.heightAccessor().getMinBuildHeight();
        for (int x = hull.minX(); x <= hull.maxX(); x += GROUND_STEP) {
            for (int z = hull.minZ(); z <= hull.maxZ(); z += GROUND_STEP) {
                highest = Math.max(highest, groundAt(context, x, z));
            }
        }
        return highest;
    }

    private static int groundAt(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    }

    /** The lowest layer of the ship, or empty if the ship would stick out of the top of the world. */
    public static OptionalInt hullBottom(int highestGround, int clearance, int height, int topY) {
        int bottom = highestGround + clearance;
        return bottom + height <= topY ? OptionalInt.of(bottom) : OptionalInt.empty();
    }

    @Override
    public String getProtectedMessage() {
        return "structure.antha.ark.protected";
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.ARK;
    }
}
