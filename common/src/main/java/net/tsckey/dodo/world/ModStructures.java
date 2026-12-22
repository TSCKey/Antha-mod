package net.tsckey.dodo.world;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;

public class ModStructures {
    public static final StructureType<ArkStructure> ARK = () -> ArkStructure.CODEC/*? if <1.21 {*//*.codec()*//*?}*/;
    public static final StructurePieceType ARK_PIECE = (StructurePieceType.StructureTemplateType) ArkPiece::new;

    public static final StructureType<SlayedArenaStructure> SLAYED_ARENA = () -> SlayedArenaStructure.CODEC/*? if <1.21 {*//*.codec()*//*?}*/;
    public static final StructurePieceType SLAYED_ARENA_PIECE = (StructurePieceType.StructureTemplateType) SlayedArenaPiece::new;

    public static final StructureType<KalkabotNestStructure> KALKABOT_NEST = () -> KalkabotNestStructure.CODEC/*? if <1.21 {*//*.codec()*//*?}*/;
    public static final StructurePieceType KALKABOT_NEST_PIECE = (StructurePieceType.StructureTemplateType) KalkabotNestPiece::new;
    public static final StructurePieceType NEST_TUNNEL_PIECE = (StructurePieceType.ContextlessType) NestTunnelPiece::new;

    public static final StructureType<DragonIslandStructure> DRAGON_ISLAND = () -> DragonIslandStructure.CODEC/*? if <1.21 {*//*.codec()*//*?}*/;
    public static final StructurePieceType DRAGON_ISLAND_PIECE = (StructurePieceType.StructureTemplateType) DragonIslandPiece::new;

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.STRUCTURE_TYPE, Antha.id("ark"), ARK);
        registrar.register(BuiltInRegistries.STRUCTURE_PIECE, Antha.id("ark_piece"), ARK_PIECE);
        registrar.register(BuiltInRegistries.STRUCTURE_TYPE, Antha.id("slayed_arena"), SLAYED_ARENA);
        registrar.register(BuiltInRegistries.STRUCTURE_PIECE, Antha.id("slayed_arena_piece"), SLAYED_ARENA_PIECE);
        registrar.register(BuiltInRegistries.STRUCTURE_TYPE, Antha.id("kalkabot_nest"), KALKABOT_NEST);
        registrar.register(BuiltInRegistries.STRUCTURE_PIECE, Antha.id("kalkabot_nest_piece"), KALKABOT_NEST_PIECE);
        registrar.register(BuiltInRegistries.STRUCTURE_PIECE, Antha.id("nest_tunnel_piece"), NEST_TUNNEL_PIECE);
        registrar.register(BuiltInRegistries.STRUCTURE_TYPE, Antha.id("dragon_island"), DRAGON_ISLAND);
        registrar.register(BuiltInRegistries.STRUCTURE_PIECE, Antha.id("dragon_island_piece"), DRAGON_ISLAND_PIECE);
    }
}
