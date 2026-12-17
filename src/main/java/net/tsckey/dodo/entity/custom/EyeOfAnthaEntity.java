package net.tsckey.dodo.entity.custom;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.ModEntities;

/** A thrown Eye of Antha, on its way to the nearest ark. Flies like an Eye of Ender but shatters into its own pieces. */
public class EyeOfAnthaEntity extends EyeOfEnderEntity {
    /** One tick before vanilla would end the flight with the Eye of Ender's green shards. */
    public static final int FLIGHT_TICKS = 80;
    private static final int BREAK_CHANCE = 5;

    private static final double CLIMB_SPEED = 0.4;

    private boolean breaks;
    /** How high to climb when the ark is right overhead. Vanilla barely rises then, which wouldn't show the way. */
    private double climbTo = Double.NEGATIVE_INFINITY;

    public EyeOfAnthaEntity(EntityType<? extends EyeOfAnthaEntity> type, World world) {
        super(type, world);
    }

    public static EyeOfAnthaEntity launch(ServerWorld world, double x, double y, double z, ItemStack stack, BlockPos target) {
        EyeOfAnthaEntity eye = new EyeOfAnthaEntity(ModEntities.EYE_OF_ANTHA, world);
        eye.setPosition(x, y, z);
        eye.setItem(stack);
        eye.initTargetPos(target);
        eye.breaks = world.random.nextInt(BREAK_CHANCE) == 0;
        world.spawnEntity(eye);
        return eye;
    }

    public void setBreaks(boolean breaks) {
        this.breaks = breaks;
    }

    @Override
    public void initTargetPos(BlockPos target) {
        super.initTargetPos(target);
        boolean overhead = Math.hypot(target.getX() - getX(), target.getZ() - getZ()) <= 12
                && target.getY() - getY() > 8;
        climbTo = overhead ? target.getY() : Double.NEGATIVE_INFINITY;
    }

    @Override
    public void tick() {
        if (getWorld() instanceof ServerWorld world && age >= FLIGHT_TICKS) {
            endFlight(world);
        } else {
            super.tick();
            if (!getWorld().isClient && getY() < climbTo) {
                setVelocity(getVelocity().x, CLIMB_SPEED, getVelocity().z);
            }
        }
    }

    private void endFlight(ServerWorld world) {
        playSound(SoundEvents.ENTITY_ENDER_EYE_DEATH, 1.0F, 1.0F);
        if (breaks) {
            world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, getStack()), getX(), getY(), getZ(), 12, 0.1, 0.1, 0.1, 0.1);
        } else {
            world.spawnEntity(new ItemEntity(world, getX(), getY(), getZ(), getStack()));
        }
        discard();
    }
}
