package net.tsckey.dodo.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;
import net.tsckey.dodo.item.ModItems;
import org.joml.Vector3f;

/** Where players summon Antha with an Eye of Antha. It can't be broken in survival. */
public class AnthaSpawnBlock extends Block {
    /** On between the lightning and Antha appearing, so a second Eye isn't used up. */
    public static final BooleanProperty SUMMONING = BooleanProperty.of("summoning");
    /** Where the first line of the inscription faces. The others follow clockwise, so it reads right to left. */
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    private static final int SUMMON_DELAY = 10;
    private static final DustParticleEffect EMBERS = new DustParticleEffect(new Vector3f(0.6F, 0.03F, 0.05F), 0.8F);

    public AnthaSpawnBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(SUMMONING, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, SUMMONING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return state.rotate(mirror.getRotation(state.get(FACING)));
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!stack.isOf(ModItems.Antha_Eye)) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return ItemActionResult.SUCCESS;
        }
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            player.sendMessage(Text.translatable("block.antha.antha_spawn_block.peaceful"), true);
            return ItemActionResult.CONSUME;
        }
        if (state.get(SUMMONING) || AnthaEntity.isActiveAt(serverWorld, pos)) {
            player.sendMessage(Text.translatable("block.antha.antha_spawn_block.active"), true);
            return ItemActionResult.CONSUME;
        }
        stack.decrementUnlessCreative(1, player);
        world.setBlockState(pos, state.with(SUMMONING, true));
        world.scheduleBlockTick(pos, this, SUMMON_DELAY);
        AnthaFight.showLightning(serverWorld, pos.up().toBottomCenterPos());
        return ItemActionResult.SUCCESS;
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (state.get(SUMMONING)) {
            world.setBlockState(pos, state.with(SUMMONING, false));
            if (!AnthaEntity.isActiveAt(world, pos)) {
                AnthaEntity.summon(world, pos);
            }
        }
    }

    /** Black smoke and red embers drifting off the horns. */
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        for (int i = 0; i < 2; i++) {
            Vec3d across = Vec3d.of(state.get(FACING).rotateYClockwise().getVector()).multiply((random.nextBoolean() ? 1 : -1) * (0.2 + random.nextDouble() * 0.3));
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
