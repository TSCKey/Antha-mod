package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajEntity;

/** The hare eats its carrot, freezes, and grows into something else. */
public class MirajWakeGoal extends AnthaGoal {
    private static final int EAT_TICKS = 20;
    private static final int FREEZE_TICKS = 10;
    public static final int GROW_TICKS = 60;
    /** He grows in this many jerks. */
    public static final int JERKS = 6;

    private final MirajEntity miraj;

    public MirajWakeGoal(MirajEntity miraj) {
        super(miraj);
        this.miraj = miraj;
    }

    @Override
    public boolean canUse() {
        return miraj.getFight().isWaking();
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        int time = miraj.getFight().nextEntranceTick();
        int grown = time - EAT_TICKS - FREEZE_TICKS;
        miraj.setAction(grown < 0 ? AnthaAction.EAT : AnthaAction.CHANGE);
        if (time <= EAT_TICKS) {
            if (time % 4 == 0) {
                miraj.playSound(SoundEvents.GENERIC_EAT/*? if >=26.1 {*//*.value()*//*?}*/, 1.0F, 1.4F);
                world().sendParticles(new ItemParticleOption(ParticleTypes.ITEM, /*? if >=26.1 {*//*Items.GOLDEN_CARROT*//*?} else {*/new ItemStack(Items.GOLDEN_CARROT)/*?}*/),
                        miraj.getX(), miraj.getY() + 0.4, miraj.getZ(), 5, 0.1, 0.1, 0.1, 0.03);
            }
        } else if (grown == 0) {
            miraj.getFight().showTitle(world());
            miraj.getFight().banishEndermen(world());
            miraj.playSound(SoundEvents.RABBIT_DEATH, 2.0F, 0.5F);
        } else if (grown >= GROW_TICKS) {
            miraj.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 1.2F);
            miraj.playSound(SoundEvents.RABBIT_DEATH, 3.0F, 0.5F);
            miraj.getFight().finishEntering();
        } else if (grown > 0 && grown % (GROW_TICKS / JERKS) == 0) {
            miraj.playSound(SoundEvents.BONE_BLOCK_BREAK, 3.0F, 1.1F - grown * 0.01F);
            miraj.playSound(SoundEvents.TURTLE_EGG_CRACK, 3.0F, 0.6F);
            double height = 0.4 + 2.0 * grown / GROW_TICKS;
            world().sendParticles(ParticleTypes.WAX_ON, miraj.getX(), miraj.getY() + height, miraj.getZ(), 25, height * 0.4, height * 0.3, height * 0.4, 0);
        }
    }
}
