package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;

/** Walks up to his target and punches or kicks it. */
public class AnthaMeleeGoal extends AnthaGoal {
    private static final int PUNCH_TICKS = 14;
    private static final int PUNCH_HIT_TICK = 6;
    private static final int KICK_TICKS = 20;
    private static final int KICK_HIT_TICK = 9;
    private static final int REST_TICKS = 26;
    private static final float KICK_CHANCE = 0.35F;
    private static final double KICK_KNOCKBACK = 1.5;
    private static final double REACH = 1.5;
    /** A little more than his reach, so a half-step back isn't enough to dodge. */
    private static final double HIT_REACH = 1.9;

    private final float kickChance;
    private int attackTicks;
    private int rest;

    public AnthaMeleeGoal(AnthaEntity antha) {
        this(antha, KICK_CHANCE);
    }

    public AnthaMeleeGoal(AnthaEntity antha, float kickChance) {
        super(antha);
        this.kickChance = kickChance;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = antha.getTarget();
        return !antha.getFight().isEntering() && target != null && target.isAlive();
    }

    @Override
    public void start() {
        super.start();
        attackTicks = 0;
        rest = 5;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = antha.getTarget();
        if (target == null) {
            return;
        }
        if (antha.getAction() != AnthaAction.IDLE) {
            tickAttack(target);
            return;
        }
        antha.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boolean inReach = isWithin(target, REACH);
        if (inReach) {
            antha.getNavigation().stop();
        } else if (ticks % 5 == 1 && !antha.getNavigation().moveTo(target, 1.0)) {
            antha.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
        }
        if (--rest <= 0 && inReach) {
            attackTicks = 0;
            antha.turnTowards(target.position());
            antha.setAction(antha.getRandom().nextFloat() < kickChance ? AnthaAction.KICK : AnthaAction.PUNCH);
        }
    }

    private void tickAttack(LivingEntity target) {
        attackTicks++;
        boolean kick = antha.getAction() == AnthaAction.KICK;
        if (attackTicks == (kick ? KICK_HIT_TICK : PUNCH_HIT_TICK)) {
            antha.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
            if (isWithin(target, HIT_REACH) && antha.strike(target, antha.getAction())) {
                antha.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.7F);
                if (kick) {
                    antha.knockBack(target, KICK_KNOCKBACK);
                }
            }
        }
        if (attackTicks >= (kick ? KICK_TICKS : PUNCH_TICKS)) {
            antha.setAction(AnthaAction.IDLE);
            rest = REST_TICKS;
        }
    }

    private boolean isWithin(LivingEntity target, double reach) {
        return antha.getBoundingBox().inflate(reach, 0.5, reach).intersects(target.getBoundingBox());
    }
}
