package net.tsckey.dodo.item.custom;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
//? if >=1.21 {
import net.minecraft.world.level.chunk.status.ChunkStatus;
//?} else {
/*import net.minecraft.world.level.chunk.ChunkStatus;
*///?}
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import net.tsckey.dodo.world.ArkPiece;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Thrown, it flies towards the nearest ark. Used on the ark's spawn block, it summons Antha (see AnthaSpawnBlock). */
public class EyeOfAnthaItem extends Item {
    public static final TagKey<Structure> LOCATED = TagKey.create(Registries.STRUCTURE, Antha.id("eye_of_antha_located"));
    /** The same reach as an Eye of Ender. */
    private static final int SEARCH_RADIUS = 100;

    public EyeOfAnthaItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(world, user, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.BLOCK && world.getBlockState(hit.getBlockPos()).is(ModBlocks.Antha_Spawn_Block)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!(world instanceof ServerLevel serverWorld)) {
            return InteractionResultHolder.consume(stack);
        }
        BlockPos ark = findArk(serverWorld, user.blockPosition());
        if (ark == null) {
            user.displayClientMessage(Component.translatable("item.antha.eye_of_antha.no_ark"), true);
            return InteractionResultHolder.consume(stack);
        }
        EyeOfAnthaEntity eye = EyeOfAnthaEntity.launch(serverWorld, user.getX(), user.getY(0.5), user.getZ(), stack, ark);
        world.gameEvent(GameEvent.PROJECTILE_SHOOT, eye.position(), GameEvent.Context.of(user));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL,
                1.0F, Mth.lerp(world.getRandom().nextFloat(), 0.33F, 0.5F));
        if (!user.getAbilities().instabuild) {
            stack.shrink(1);
        }
        user.awardStat(Stats.ITEM_USED.get(this));
        user.swing(hand, true);
        return InteractionResultHolder.success(stack);
    }

    /** Just above the spawn block of the nearest ark. The game itself only gives a corner at y 0, far below the ark. */
    @Nullable
    public static BlockPos findArk(ServerLevel world, BlockPos from) {
        Optional<HolderSet.Named<Structure>> arks = world.registryAccess().registryOrThrow(Registries.STRUCTURE)./*? if >=26.1 {*//*get*//*?} else {*/getTag/*?}*/(LOCATED);
        if (arks.isEmpty() || !world.getServer()./*? if >=26.1 {*//*getWorldGenSettings().options()*//*?} else {*/getWorldData().worldGenOptions()/*?}*/.generateStructures()) {
            return null;
        }
        Pair<BlockPos, Holder<Structure>> found = world.getChunkSource().getGenerator()
                .findNearestMapStructure(world, arks.get(), from, SEARCH_RADIUS, false);
        if (found == null) {
            return null;
        }
        BlockPos corner = found.getFirst();
        StructureStart start = world.getChunk(corner.getX() >> 4, corner.getZ() >> 4, ChunkStatus.STRUCTURE_STARTS)
                .getStartForStructure(found.getSecond().value());
        return start != null && start.isValid() ? aboveSpawnBlock(start) : corner;
    }

    /** So the eye never drops inside the hull. */
    public static BlockPos aboveSpawnBlock(StructureStart ark) {
        for (StructurePiece piece : ark.getPieces()) {
            if (piece instanceof ArkPiece half) {
                for (var block : half.template().filterBlocks(half.templatePosition(), half.placeSettings(), ModBlocks.Antha_Spawn_Block)) {
                    return block.pos().above();
                }
            }
        }
        return ark.getBoundingBox().getCenter();
    }
}
