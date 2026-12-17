package net.tsckey.dodo.item.custom;

import com.mojang.datafixers.util.Pair;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.structure.StructureStart;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.gen.structure.Structure;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Thrown, it flies towards the nearest ark. Used on the ark's spawn block, it summons Antha (see AnthaSpawnBlock). */
public class EyeOfAnthaItem extends Item {
    public static final TagKey<Structure> LOCATED = TagKey.of(RegistryKeys.STRUCTURE, Identifier.of(Antha.MOD_ID, "eye_of_antha_located"));
    /** The same reach as an Eye of Ender. */
    private static final int SEARCH_RADIUS = 100;
    /** From the middle of the ark's height to just above its spawn block, so the eye never drops inside the hull. */
    private static final int ABOVE_DECK = 5;

    public EyeOfAnthaItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.NONE);
        if (hit.getType() == HitResult.Type.BLOCK && world.getBlockState(hit.getBlockPos()).isOf(ModBlocks.Antha_Spawn_Block)) {
            return TypedActionResult.pass(stack);
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.consume(stack);
        }
        BlockPos ark = findArk(serverWorld, user.getBlockPos());
        if (ark == null) {
            user.sendMessage(Text.translatable("item.antha.eye_of_antha.no_ark"), true);
            return TypedActionResult.consume(stack);
        }
        EyeOfAnthaEntity eye = EyeOfAnthaEntity.launch(serverWorld, user.getX(), user.getBodyY(0.5), user.getZ(), stack, ark);
        world.emitGameEvent(GameEvent.PROJECTILE_SHOOT, eye.getPos(), GameEvent.Emitter.of(user));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ENDER_EYE_LAUNCH, SoundCategory.NEUTRAL,
                1.0F, MathHelper.lerp(world.random.nextFloat(), 0.33F, 0.5F));
        stack.decrementUnlessCreative(1, user);
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        user.swingHand(hand, true);
        return TypedActionResult.success(stack);
    }

    /** Just above the spawn block of the nearest ark. The game itself only gives a corner at y 0, far below the ark. */
    @Nullable
    public static BlockPos findArk(ServerWorld world, BlockPos from) {
        Optional<RegistryEntryList.Named<Structure>> arks = world.getRegistryManager().get(RegistryKeys.STRUCTURE).getEntryList(LOCATED);
        if (arks.isEmpty() || !world.getServer().getSaveProperties().getGeneratorOptions().shouldGenerateStructures()) {
            return null;
        }
        Pair<BlockPos, RegistryEntry<Structure>> found = world.getChunkManager().getChunkGenerator()
                .locateStructure(world, arks.get(), from, SEARCH_RADIUS, false);
        if (found == null) {
            return null;
        }
        BlockPos corner = found.getFirst();
        StructureStart start = world.getChunk(corner.getX() >> 4, corner.getZ() >> 4, ChunkStatus.STRUCTURE_STARTS)
                .getStructureStart(found.getSecond().value());
        return start != null && start.hasChildren() ? start.getBoundingBox().getCenter().up(ABOVE_DECK) : corner;
    }
}
