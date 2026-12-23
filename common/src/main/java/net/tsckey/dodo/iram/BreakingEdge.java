package net.tsckey.dodo.iram;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.block.IramFlameBlock;
import net.tsckey.dodo.block.ModBlocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** The last phase: the edge of Iram cracks and shakes, and then falls into the void. What stays is in tools/build_iram.py too. */
public class BreakingEdge {
    public static final int WARNING_TICKS = 60;
    /** From the outermost blocks to the new edge. */
    public static final int BREAK_TICKS = 30;
    public static final double LAST_RADIUS = 15.5;
    /** The pillars that stand across the new edge go completely. The two inner ones end before it. */
    private static final double LAST_PILLARS = 14.6;
    private static final int OUTER_RADIUS = 25;
    private static final int LOWEST = -20;
    private static final int HIGHEST = 27;
    private static final int CRACKS = 160;
    private static final int FALLING_PER_TICK = 7;
    private static final int REMOVE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private final ServerLevel world;
    private final BlockPos middle;
    private final List<BlockPos> cracks = new ArrayList<>();
    /** By how far out they are. */
    private final List<List<BlockPos>> rings = new ArrayList<>();
    private final Random random = new Random(5);
    private int ticks;

    /** @param middle the first block of air above the middle of the floor */
    public BreakingEdge(ServerLevel world, BlockPos middle) {
        this.world = world;
        this.middle = middle;
        for (int i = 0; i < BREAK_TICKS; i++) {
            rings.add(new ArrayList<>());
        }
        for (int x = -OUTER_RADIUS; x <= OUTER_RADIUS; x++) {
            for (int z = -OUTER_RADIUS; z <= OUTER_RADIUS; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= LAST_PILLARS || distance > OUTER_RADIUS) {
                    continue;
                }
                double in = 1 - (distance - LAST_PILLARS) / (OUTER_RADIUS - LAST_PILLARS);
                int ring = Math.min(BREAK_TICKS - 1, (int) ((in * 0.8 + 0.2 * random.nextDouble()) * BREAK_TICKS));
                for (int y = distance > LAST_RADIUS ? LOWEST : 0; y <= HIGHEST; y++) {
                    rings.get(ring).add(middle.offset(x, y, z));
                }
                if (distance > LAST_RADIUS && isSolid(middle.offset(x, -1, z))) {
                    cracks.add(middle.offset(x, -1, z));
                }
            }
        }
        Collections.shuffle(cracks, random);
    }

    private boolean isSolid(BlockPos pos) {
        return !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
    }

    public boolean isOver() {
        return ticks >= WARNING_TICKS + BREAK_TICKS;
    }

    public void tick() {
        if (isOver()) {
            return;
        }
        if (ticks < WARNING_TICKS) {
            shake();
        } else {
            fall(rings.get(ticks - WARNING_TICKS));
        }
        ticks++;
        if (isOver()) {
            burn();
        }
    }

    private void sound(SoundEvent sound, float pitch) {
        double angle = random.nextDouble() * Math.PI * 2;
        world.playSound(null, middle.getX() + Math.cos(angle) * 14, middle.getY(), middle.getZ() + Math.sin(angle) * 14, sound, SoundSource.HOSTILE, 3.0F, pitch);
    }

    private void shake() {
        int stage = ticks * 10 / WARNING_TICKS;
        if (ticks % 6 == 0) {
            for (int i = 0; i < Math.min(CRACKS, cracks.size()); i++) {
                // No entity has a number like this.
                world.destroyBlockProgress(crackId(i), cracks.get(i), stage);
            }
            sound(SoundEvents.DEEPSLATE_BREAK, 0.5F);
        }
        if (ticks % 20 == 0) {
            sound(SoundEvents.WARDEN_DIG, 0.6F);
        }
        for (int i = 0; i < 6 && !cracks.isEmpty(); i++) {
            BlockPos pos = cracks.get(random.nextInt(cracks.size()));
            world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(pos)),
                    pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 8, 0.4, 0.1, 0.4, 0.15);
        }
    }

    private int crackId(int index) {
        return -1000 - Iram.SPACING * (middle.getX() / Iram.SPACING) - index;
    }

    private void fall(List<BlockPos> ring) {
        if (ticks == WARNING_TICKS) {
            for (int i = 0; i < Math.min(CRACKS, cracks.size()); i++) {
                world.destroyBlockProgress(crackId(i), cracks.get(i), -1);
            }
        }
        if (ticks % 5 == 0) {
            sound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 0.5F);
        }
        // Not all of them fall as entities, or the game would stutter.
        List<BlockPos> seen = new ArrayList<>();
        for (BlockPos pos : ring) {
            BlockState state = world.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            if (!state.is(ModBlocks.Iram_Flame) && world.getBlockState(pos.above()).isAir()) {
                seen.add(pos);
            }
        }
        Collections.shuffle(seen, random);
        List<BlockState> states = seen.stream().map(world::getBlockState).toList();
        for (BlockPos pos : ring) {
            if (!world.getBlockState(pos).isAir()) {
                world.setBlock(pos, Blocks.AIR.defaultBlockState(), REMOVE);
            }
        }
        for (int i = 0; i < Math.min(FALLING_PER_TICK, seen.size()); i++) {
            FallingBlockEntity falling = FallingBlockEntity.fall(world, seen.get(i), states.get(i));
            falling.dropItem = false;
            falling.disableDrop();
            falling.setDeltaMovement((random.nextDouble() - 0.5) * 0.1, -0.1 * random.nextDouble(), (random.nextDouble() - 0.5) * 0.1);
        }
    }

    /** The flames come back at the new edge. */
    private void burn() {
        for (int x = -16; x <= 16; x++) {
            for (int z = -16; z <= 16; z++) {
                BlockPos pos = middle.offset(x, 0, z);
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= LAST_RADIUS - 1 || distance > LAST_RADIUS || !world.getBlockState(pos).isAir() || !isSolid(pos.below()) || random.nextInt(8) == 0) {
                    continue;
                }
                boolean fire = x > 4 && Math.sin(Math.atan2(z, x) * 13) > 0.55;
                boolean tall = random.nextInt(3) == 0;
                BlockState flame = ModBlocks.Iram_Flame.defaultBlockState().setValue(IramFlameBlock.FIRE, fire);
                world.setBlock(pos, flame.setValue(IramFlameBlock.PART, tall ? IramFlameBlock.Part.BOTTOM : IramFlameBlock.Part.TOP), REMOVE);
                if (tall) {
                    world.setBlock(pos.above(), flame.setValue(IramFlameBlock.PART, IramFlameBlock.Part.TOP), REMOVE);
                }
            }
        }
        Vec3 center = Vec3.atBottomCenterOf(middle);
        world.playSound(null, center.x, center.y, center.z, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 4.0F, 0.5F);
    }
}
