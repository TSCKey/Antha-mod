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

/** The middle of the arena. It keeps the Slain chained on top of it. It can't be broken in survival. */
public class SlayedSealBlock extends Block implements EntityBlock {
    public SlayedSealBlock(Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SlayedSealBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlocks.SLAYED_SEAL_ENTITY) {
            return null;
        }
        return (world, pos, current, seal) -> ((SlayedSealBlockEntity) seal).tick((ServerLevel) world);
    }
}
