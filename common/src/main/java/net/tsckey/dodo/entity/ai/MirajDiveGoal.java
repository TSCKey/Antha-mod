package net.tsckey.dodo.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Screams everyone away, leaps from rib to rib, marks a circle under someone and dives into it. */
public class MirajDiveGoal extends MirajGoal {
    public static final int SCREAM_TICKS = 30;
    private static final int SCREAM_HIT_TICK = 10;
    private static final double SCREAM_RADIUS = 16.0;
    private static final double SCREAM_THROW = 0.9;

    private static final int LEAP_TICKS = 12;
    private static final double LEAP_HEIGHT = 2.5;
    /** Never longer than 1.5 seconds on one rib, even on the last one. */
    private static final int PERCH_TICKS = 9;
    private static final int AIM_TICKS = 8;
    private static final int MARK_TICKS = 20;
    private static final int MIN_RIB_HEIGHT = 4;
    private static final int MAX_RIB_HEIGHT = 9;
    private static final double RIB_DISTANCE = 15.0;

    private static final int DIVE_TICKS = 6;
    private static final double RADIUS = 2.5;
    private static final double THROW = 1.0;
    private static final int DAZED_TICKS = 30;
    private static final int COOLDOWN_TICKS = 260;

    private long nextDive;
    private int leapsLeft;
    @Nullable
    private Vec3 rib;
    @Nullable
    private Vec3 mark;

    public MirajDiveGoal(MirajEntity miraj) {
        super(miraj);
    }

    @Override
    public boolean canUse() {
        return miraj.getFight().getPhase() >= 3 && miraj.isReady() && miraj.level().getGameTime() >= nextDive;
    }

    @Override
    public void start() {
        super.start();
        nextDive = miraj.level().getGameTime() + COOLDOWN_TICKS;
        leapsLeft = miraj.getRandom().nextIntBetweenInclusive(2, 3);
        rib = null;
        mark = null;
        begin(AnthaAction.SCREAM, SoundEvents.RABBIT_DEATH, 4.0F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        switch (miraj.getAction()) {
            case SCREAM -> scream();
            case LEAP -> {
                if (fly()) {
                    miraj.setDeltaMovement(Vec3.ZERO);
                    begin(AnthaAction.PERCH, SoundEvents.BONE_BLOCK_HIT, 3.0F, 0.6F);
                }
            }
            case PERCH -> perch();
            case DIVE -> dive();
            default -> finished = ticks >= DAZED_TICKS;
        }
    }

    private void scream() {
        if (ticks == SCREAM_HIT_TICK) {
            miraj.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 1.3F);
            world().sendParticles(ParticleTypes.SONIC_BOOM, miraj.getX(), miraj.getEyeY(), miraj.getZ(), 1, 0, 0, 0, 0);
            for (ServerPlayer player : miraj.getFight().fighters(world())) {
                if (player.closerThan(miraj, SCREAM_RADIUS) && miraj.hasLineOfSight(player)) {
                    turnAway(player);
                    miraj.throwBack(player, SCREAM_THROW);
                }
            }
        }
        if (ticks >= SCREAM_TICKS) {
            miraj.setFlying(true);
            leap();
        }
    }

    /** Once. Everything else about them stays, also how fast they move. */
    private void turnAway(ServerPlayer player) {
        Vec3 away = player.position().subtract(miraj.position());
        float yaw = (float) Math.toDegrees(Math.atan2(-away.x, away.z));
        //? if >=26.1 {
        /*player.connection.teleport(new net.minecraft.world.entity.PositionMoveRotation(Vec3.ZERO, Vec3.ZERO, yaw, 0.0F),
                EnumSet.of(Relative.X, Relative.Y, Relative.Z, Relative.X_ROT, Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z));
        *///?} else {
        player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, player.getXRot(),
                EnumSet.of(RelativeMovement.X, RelativeMovement.Y, RelativeMovement.Z, RelativeMovement.X_ROT));
        //?}
    }

    /** To another rib. Without any he jumps straight up. */
    private void leap() {
        leapsLeft--;
        List<Vec3> ribs = findRibs();
        ribs.removeIf(place -> rib != null && place.distanceTo(rib) < 3.0);
        rib = ribs.isEmpty() ? new Vec3(miraj.getX(), miraj.getFight().getDeck().y + 6, miraj.getZ()) : ribs.get(miraj.getRandom().nextInt(ribs.size()));
        begin(AnthaAction.LEAP, SoundEvents.RABBIT_JUMP, 3.0F, 0.5F);
        jump(rib, LEAP_HEIGHT, LEAP_TICKS);
    }

    /** On top of every bone that stands high enough. */
    private List<Vec3> findRibs() {
        List<Vec3> ribs = new ArrayList<>();
        BlockPos deck = BlockPos.containing(miraj.getFight().getDeck());
        int reach = (int) RIB_DISTANCE;
        for (BlockPos pos : BlockPos.betweenClosed(deck.offset(-reach, MIN_RIB_HEIGHT, -reach), deck.offset(reach, MAX_RIB_HEIGHT, reach))) {
            if (pos.closerThan(deck.atY(pos.getY()), RIB_DISTANCE) && world().getBlockState(pos).is(Blocks.BONE_BLOCK) && world().isEmptyBlock(pos.above())) {
                ribs.add(Vec3.atBottomCenterOf(pos.above()));
            }
        }
        return ribs;
    }

    private void perch() {
        miraj.setDeltaMovement(Vec3.ZERO);
        LivingEntity target = miraj.getTarget();
        if (target != null) {
            miraj.turnTowards(target.position());
        }
        if (leapsLeft > 0) {
            if (ticks >= PERCH_TICKS) {
                leap();
            }
            return;
        }
        if (ticks < AIM_TICKS) {
            return;
        }
        if (mark == null) {
            mark = target == null ? miraj.getFight().getDeck() : findGround(target);
            world().playSound(null, mark.x, mark.y, mark.z, SoundEvents.RABBIT_ATTACK, miraj.getSoundSource(), 3.0F, 0.5F);
        }
        showMark();
        if (ticks >= AIM_TICKS + MARK_TICKS) {
            begin(AnthaAction.DIVE, SoundEvents.PHANTOM_SWOOP, 3.0F, 0.7F);
            jump(mark, 0, DIVE_TICKS);
        }
    }

    /** Under someone who may be in the air. */
    private Vec3 findGround(LivingEntity target) {
        Vec3 place = target.position();
        if (!miraj.getFight().isOnIsland(place)) {
            return miraj.getFight().keepInside(place);
        }
        for (BlockPos pos = target.blockPosition(); pos.getY() > miraj.getFight().getDeck().y; pos = pos.below()) {
            if (!world().getBlockState(pos.below()).getCollisionShape(world(), pos.below()).isEmpty()) {
                return new Vec3(place.x, pos.getY(), place.z);
            }
        }
        return new Vec3(place.x, miraj.getFight().getDeck().y, place.z);
    }

    private void showMark() {
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2 * (i + ticks % 2 * 0.5) / 24;
            world().sendParticles(ParticleTypes.FLAME, mark.x + Math.cos(angle) * RADIUS, mark.y + 0.15, mark.z + Math.sin(angle) * RADIUS, 1, 0, 0, 0, 0);
        }
    }

    private void dive() {
        if (!fly()) {
            return;
        }
        miraj.strikeAround(mark, RADIUS, AnthaAction.DIVE, THROW);
        world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()), mark.x, mark.y + 0.3, mark.z, 120, 1.4, 0.3, 1.4, 0.2);
        world().sendParticles(ParticleTypes.EXPLOSION, mark.x, mark.y + 0.5, mark.z, 3, 0.8, 0.2, 0.8, 0);
        miraj.playSound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 2.0F, 0.8F);
        begin(AnthaAction.DAZED, SoundEvents.RAVAGER_STUNNED, 2.0F, 1.2F);
        miraj.land(mark);
    }
}
