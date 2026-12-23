package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.entity.ModEntities;

/** A thrown Eye of Antha, on its way to the nearest ark. Flies like an Eye of Ender but shatters into its own pieces. */
public class EyeOfAnthaEntity extends EyeOfEnder {
    /** One tick before vanilla would end the flight with the Eye of Ender's green shards. */
    public static final int FLIGHT_TICKS = 80;
    private static final int BREAK_CHANCE = 5;

    private static final double CLIMB_SPEED = 0.4;

    private boolean breaks;
    /** How high to climb when the ark is right overhead. Vanilla barely rises then, which wouldn't show the way. */
    private double climbTo = Double.NEGATIVE_INFINITY;

    public EyeOfAnthaEntity(EntityType<? extends EyeOfAnthaEntity> type, Level world) {
        super(type, world);
    }

    public static EyeOfAnthaEntity launch(ServerLevel world, double x, double y, double z, ItemStack stack, BlockPos target) {
        EyeOfAnthaEntity eye = new EyeOfAnthaEntity(ModEntities.EYE_OF_ANTHA, world);
        eye.setPos(x, y, z);
        eye.setItem(stack);
        eye.signalTo(target);
        eye.breaks = world.getRandom().nextInt(BREAK_CHANCE) == 0;
        world.addFreshEntity(eye);
        return eye;
    }

    public void setBreaks(boolean breaks) {
        this.breaks = breaks;
    }

    /*? if <26.1 {*/@Override/*?}*/
    public void signalTo(BlockPos target) {
        super.signalTo(/*? if >=26.1 {*//*net.minecraft.world.phys.Vec3.atLowerCornerOf(target)*//*?} else {*/target/*?}*/);
        boolean overhead = Math.hypot(target.getX() - getX(), target.getZ() - getZ()) <= 12
                && target.getY() - getY() > 8;
        climbTo = overhead ? target.getY() : Double.NEGATIVE_INFINITY;
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel world && tickCount >= FLIGHT_TICKS) {
            endFlight(world);
        } else {
            super.tick();
            if (!level().isClientSide() && getY() < climbTo) {
                setDeltaMovement(getDeltaMovement().x, CLIMB_SPEED, getDeltaMovement().z);
            }
        }
    }

    private void endFlight(ServerLevel world) {
        playSound(SoundEvents.ENDER_EYE_DEATH, 1.0F, 1.0F);
        if (breaks) {
            world.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, /*? if >=26.1 {*//*net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(getItem())*//*?} else {*/getItem()/*?}*/), getX(), getY(), getZ(), 12, 0.1, 0.1, 0.1, 0.1);
        } else {
            world.addFreshEntity(new ItemEntity(world, getX(), getY(), getZ(), getItem()));
        }
        discard();
    }
}
