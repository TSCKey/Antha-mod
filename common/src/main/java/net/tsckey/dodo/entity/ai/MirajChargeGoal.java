package net.tsckey.dodo.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** Lowers his horn and runs straight ahead. If he hits a rib of the dragon, he is stuck there for a while. */
public class MirajChargeGoal extends MirajGoal {
    private static final int LOWER_TICKS = 20;
    private static final int MAX_RUN_TICKS = 26;
    private static final int STUCK_TICKS = 60;
    private static final int COOLDOWN_TICKS = 140;
    private static final double SPEED = 1.1;
    private static final double MIN_DISTANCE = 4.0;
    private static final double MAX_DISTANCE = 24.0;
    private static final double THROW = 1.0;

    private long nextCharge;
    private Vec3 direction = Vec3.ZERO;

    public MirajChargeGoal(MirajEntity miraj) {
        super(miraj);
    }

    @Override
    public boolean canUse() {
        return miraj.isReady() && miraj.level().getGameTime() >= nextCharge
                && !miraj.closerThan(miraj.getTarget(), MIN_DISTANCE) && miraj.closerThan(miraj.getTarget(), MAX_DISTANCE);
    }

    @Override
    public void start() {
        super.start();
        nextCharge = miraj.level().getGameTime() + COOLDOWN_TICKS;
        begin(AnthaAction.WIND_UP, SoundEvents.RAVAGER_AMBIENT, 3.0F, 0.7F);
    }

    @Override
    public void tick() {
        super.tick();
        switch (miraj.getAction()) {
            case WIND_UP -> lower();
            case CHARGE -> run();
            default -> finished = ticks >= STUCK_TICKS;
        }
    }

    private void lower() {
        LivingEntity target = miraj.getTarget();
        if (target == null) {
            finished = true;
            return;
        }
        miraj.turnTowards(target.position());
        if (ticks >= LOWER_TICKS) {
            direction = target.position().subtract(miraj.position()).multiply(1, 0, 1).normalize();
            begin(AnthaAction.CHARGE, SoundEvents.RAVAGER_ROAR, 2.0F, 1.5F);
        }
    }

    private void run() {
        if (ticks > 1 && miraj.horizontalCollision) {
            if (hitsRib()) {
                miraj.setDeltaMovement(Vec3.ZERO);
                begin(AnthaAction.STUCK, SoundEvents.BONE_BLOCK_BREAK, 3.0F, 0.5F);
                miraj.playSound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
                Vec3 horn = miraj.position().add(direction.scale(2.0));
                world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                        horn.x, horn.y + 2, horn.z, 40, 0.3, 0.4, 0.3, 0.1);
            } else {
                finished = true;
            }
            return;
        }
        Vec3 next = miraj.position().add(direction.scale(SPEED));
        if (ticks > MAX_RUN_TICKS || !miraj.getFight().keepInside(next).equals(next)) {
            finished = true;
            return;
        }
        miraj.setDeltaMovement(direction.x * SPEED, miraj.getDeltaMovement().y, direction.z * SPEED);
        miraj.turnTowards(next);
        for (ServerPlayer player : miraj.getFight().fighters(world())) {
            if (miraj.getBoundingBox().inflate(0.6).intersects(player.getBoundingBox())) {
                if (miraj.strike(player, AnthaAction.CHARGE)) {
                    miraj.throwBack(player, THROW);
                }
                miraj.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 2.0F, 0.5F);
                finished = true;
            }
        }
    }

    /** Ribs stand upright. The spine and the skull lie along the island. */
    private boolean hitsRib() {
        AABB ahead = miraj.getBoundingBox().move(direction.scale(1.0));
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(ahead.minX, ahead.minY + 1.5, ahead.minZ), BlockPos.containing(ahead.maxX, ahead.maxY, ahead.maxZ))) {
            BlockState state = world().getBlockState(pos);
            if (state.is(Blocks.BONE_BLOCK) && state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.X) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void stop() {
        super.stop();
        miraj.setDeltaMovement(miraj.getDeltaMovement().multiply(0.2, 1, 0.2));
    }
}
