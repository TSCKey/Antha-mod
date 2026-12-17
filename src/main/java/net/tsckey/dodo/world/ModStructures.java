package net.tsckey.dodo.world;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;
import net.tsckey.dodo.Antha;

public class ModStructures {
    public static final StructureType<ArkStructure> ARK = Registry.register(Registries.STRUCTURE_TYPE,
            Identifier.of(Antha.MOD_ID, "ark"), () -> ArkStructure.CODEC);

    public static final StructurePieceType ARK_PIECE = Registry.register(Registries.STRUCTURE_PIECE,
            Identifier.of(Antha.MOD_ID, "ark_piece"), (StructurePieceType.ManagerAware) ArkPiece::new);

    public static void registerModStructures() {
        Antha.LOGGER.info("Registering Mod Structures for " + Antha.MOD_ID);
    }
}
