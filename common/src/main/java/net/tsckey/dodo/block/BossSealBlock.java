package net.tsckey.dodo.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The middle of an arena. A boss waits on top of it. It can't be broken in survival. */
public class BossSealBlock extends Block implements EntityBlock {
    private final Occupant occupant;

    public BossSealBlock(Properties settings, Occupant occupant) {
        super(settings);
        this.occupant = occupant;
    }

    Occupant getOccupant() {
        return occupant;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BossSealBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlocks.BOSS_SEAL_ENTITY) {
            return null;
        }
        return (world, pos, current, seal) -> ((BossSealBlockEntity) seal).tick((ServerLevel) world);
    }

    /** Puts a boss to sleep on top of a seal. Returns false if that didn't work. */
    @FunctionalInterface
    public interface Occupant {
        boolean settle(ServerLevel world, BlockPos seal);
    }
}
