package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** Digs in, follows someone under the ground, stops, and bursts out. */
public class MirajBurrowGoal extends MirajGoal {
    public static final int DIG_TICKS = 16;
    private static final int MIN_FOLLOW_TICKS = 40;
    private static final int MAX_FOLLOW_TICKS = 100;
    private static final int STOP_TICKS = 15;
    public static final int BURST_TICKS = 16;
    private static final int COOLDOWN_TICKS = 240;
    /** Sprinting is 0.28. */
    private static final double SPEED = 0.24;
    private static final double RADIUS = 2.5;
    private static final double THROW = 0.8;

    private long nextBurrow;
    /** When he stopped following, or -1 before that. */
    private int stopped;

    public MirajBurrowGoal(MirajEntity miraj) {
        super(miraj);
    }

    @Override
    public boolean canUse() {
        return miraj.getFight().getPhase() >= 2 && miraj.isReady() && miraj.level().getGameTime() >= nextBurrow
                && Math.abs(miraj.getY() - miraj.getFight().getDeck().y) < 0.5;
    }

    @Override
    public void start() {
        super.start();
        nextBurrow = miraj.level().getGameTime() + COOLDOWN_TICKS;
        stopped = -1;
        begin(AnthaAction.DIG, SoundEvents.RAVAGER_AMBIENT, 2.0F, 1.2F);
    }

    @Override
    public void tick() {
        super.tick();
        switch (miraj.getAction()) {
            case DIG -> {
                if (ticks % 3 == 0) {
                    miraj.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.7F);
                }
                if (ticks >= DIG_TICKS) {
                    begin(AnthaAction.BURROW, SoundEvents.RAVAGER_STEP, 2.0F, 0.5F);
                    // The ribs don't stop him down there.
                    miraj.setFlying(true);
                }
            }
            case BURROW -> follow();
            default -> finished = ticks >= BURST_TICKS;
        }
    }

    private void follow() {
        miraj.setDeltaMovement(Vec3.ZERO);
        if (stopped < 0) {
            LivingEntity target = miraj.getTarget();
            Vec3 way = target == null ? Vec3.ZERO : miraj.getFight().keepInside(target.position()).subtract(miraj.position()).multiply(1, 0, 1);
            double distance = way.length();
            if (target == null || ticks >= MAX_FOLLOW_TICKS || ticks >= MIN_FOLLOW_TICKS && distance < 0.5) {
                stopped = ticks;
                miraj.playSound(SoundEvents.RABBIT_AMBIENT, 3.0F, 0.5F);
                return;
            }
            if (distance > 0.01) {
                miraj.setDeltaMovement(way.scale(Math.min(SPEED, distance) / distance));
                miraj.turnTowards(miraj.position().add(way));
            }
            if (ticks % 4 == 0) {
                miraj.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.6F);
            }
        } else if (ticks - stopped >= STOP_TICKS) {
            burst();
        }
    }

    private void burst() {
        // He sank in a little when he dug.
        Vec3 place = new Vec3(miraj.getX(), miraj.getFight().getDeck().y, miraj.getZ());
        begin(AnthaAction.BURST, SoundEvents.RAVAGER_ROAR, 3.0F, 1.3F);
        miraj.playSound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 1.0F, 1.2F);
        world().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()),
                place.x, place.y + 0.5, place.z, 150, 1.2, 0.8, 1.2, 0.3);
        miraj.strikeAround(place, RADIUS, AnthaAction.BURST, THROW);
        miraj.land(place);
    }
}
