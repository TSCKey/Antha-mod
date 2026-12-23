package net.tsckey.dodo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if >=1.21 {
//? if >=1.21 <26.1 {
import net.minecraft.world.ItemInteractionResult;
//?}
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;
import net.tsckey.dodo.item.ModItems;
import org.joml.Vector3f;

/** Where players summon Antha with an Eye of Antha. It can't be broken in survival. */
public class AnthaSpawnBlock extends Block {
    /** On between the lightning and Antha appearing, so a second Eye isn't used up. */
    public static final BooleanProperty SUMMONING = BooleanProperty.create("summoning");
    /** Where the first line of the inscription faces. The others follow clockwise, so it reads right to left. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final int SUMMON_DELAY = 10;
    private static final DustParticleOptions EMBERS = new DustParticleOptions(new Vector3f(0.6F, 0.03F, 0.05F), 0.8F);

    public AnthaSpawnBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SUMMONING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SUMMONING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    //? if >=26.1 {
    /*@Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = summon(stack, state, world, pos, player);
        return result == InteractionResult.PASS ? InteractionResult.TRY_WITH_EMPTY_HAND : result;
    }
    *///?} elif >=1.21 {
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return switch (summon(stack, state, world, pos, player)) {
            case SUCCESS -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            default -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return summon(player.getItemInHand(hand), state, world, pos, player);
    }
    *///?}

    private InteractionResult summon(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player) {
        if (!stack.is(ModItems.Antha_Eye)) {
            return InteractionResult.PASS;
        }
        if (!(world instanceof ServerLevel serverWorld)) {
            return InteractionResult.SUCCESS;
        }
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            player.displayClientMessage(Component.translatable("block.antha.antha_spawn_block.peaceful"), true);
            return InteractionResult.CONSUME;
        }
        if (state.getValue(SUMMONING) || AnthaEntity.isActiveAt(serverWorld, pos)) {
            player.displayClientMessage(Component.translatable("block.antha.antha_spawn_block.active"), true);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        world.setBlockAndUpdate(pos, state.setValue(SUMMONING, true));
        world.scheduleTick(pos, this, SUMMON_DELAY);
        AnthaFight.showLightning(serverWorld, Vec3.atBottomCenterOf(pos.above()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (state.getValue(SUMMONING)) {
            world.setBlockAndUpdate(pos, state.setValue(SUMMONING, false));
            if (!AnthaEntity.isActiveAt(world, pos)) {
                AnthaEntity.summon(world, pos);
            }
        }
    }

    /** Black smoke and red embers drifting off the horns. */
    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 2; i++) {
            Vec3 across = Vec3.atLowerCornerOf(state.getValue(FACING).getClockWise().getNormal()).scale((random.nextBoolean() ? 1 : -1) * (0.2 + random.nextDouble() * 0.3));
            double x = pos.getX() + 0.5 + across.x + (random.nextDouble() - 0.5) * 0.15;
            double y = pos.getY() + 1.05 + random.nextDouble() * 0.5;
            double z = pos.getZ() + 0.5 + across.z + (random.nextDouble() - 0.5) * 0.15;
            if (random.nextInt(3) == 0) {
                world.addParticle(EMBERS, x, y, z, 0, 0.02, 0);
            } else if (random.nextBoolean()) {
                world.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0.01, 0);
            }
        }
    }
}
