package net.tsckey.dodo.block;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers whether the boss is here, and when he comes back after he was beaten. */
public class BossSealBlockEntity extends BlockEntity {
    /** 20 minutes. */
    public static final int RETURN_TICKS = 24000;
    private static final int OCCUPIED = -1;

    /** A world time, so it also passes while nobody is near. */
    private long returnTime;

    public BossSealBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BOSS_SEAL_ENTITY, pos, state);
    }

    void tick(ServerLevel world) {
        if (returnTime == OCCUPIED || world.getGameTime() < returnTime || world.getGameTime() % 20 != 0) {
            return;
        }
        if (getBlockState().getBlock() instanceof BossSealBlock seal && seal.getOccupant().settle(world, worldPosition)) {
            returnTime = OCCUPIED;
            setChanged();
        }
    }

    /** He is gone, and comes back after this many ticks. */
    public void release(ServerLevel world, int ticks) {
        returnTime = world.getGameTime() + ticks;
        setChanged();
    }

    public long getReturnTime() {
        return returnTime;
    }

    //? if >=26.1 {
    /*@Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("ReturnTime", returnTime);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        returnTime = input.getLongOr("ReturnTime", 0);
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag nbt/*? if >=1.21 {*/, HolderLookup.Provider registries/*?}*/) {
        super.saveAdditional(nbt/*? if >=1.21 {*/, registries/*?}*/);
        nbt.putLong("ReturnTime", returnTime);
    }

    @Override
    /*? if >=1.21 {*/protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries)/*?} else {*//*public void load(CompoundTag nbt)*//*?}*/ {
        super./*? if >=1.21 {*/loadAdditional(nbt, registries)/*?} else {*//*load(nbt)*//*?}*/;
        returnTime = nbt.getLong("ReturnTime");
    }
    //?}
}
