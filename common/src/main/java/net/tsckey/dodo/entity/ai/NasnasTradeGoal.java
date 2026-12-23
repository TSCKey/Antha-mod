package net.tsckey.dodo.entity.ai;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;

/** Phase 2: it gets dark, and afterwards there are two of him. Only the one with the burning eye is real. */
public class NasnasTradeGoal extends NasnasGoal {
    public static final int CALL_TICKS = 24;
    private static final int GONE_TICKS = 12;
    /** Neither of them can be seen while they move. */
    private static final int MOVE_TICK = 4;
    private static final int COOLDOWN_TICKS = 460;
    private static final double DISTANCE = 6.0;

    private long nextTrade;

    public NasnasTradeGoal(NasnasEntity nasnas) {
        super(nasnas);
    }

    @Override
    public boolean canUse() {
        return nasnas.getFight().getPhase() == 2 && nasnas.isReady() && isLate(nextTrade);
    }

    @Override
    public void start() {
        super.start();
        nextTrade = nasnas.level().getGameTime() + COOLDOWN_TICKS;
        nasnas.getFight().dismissShadow();
        nasnas.getFight().darken(world());
        begin(AnthaAction.TRADE, SoundEvents.ILLUSIONER_PREPARE_MIRROR, 3.0F, 0.5F);
        nasnas.playSound(SoundEvents.WITCH_CELEBRATE, 3.0F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        nasnas.setDeltaMovement(0, -0.1, 0);
        if (nasnas.getAction() == AnthaAction.TRADE) {
            nasnas.getFight().smoke(world(), nasnas.position(), 3);
            if (ticks >= CALL_TICKS) {
                nasnas.getFight().smoke(world(), nasnas.position(), 40);
                begin(AnthaAction.HIDDEN, SoundEvents.ILLUSIONER_MIRROR_MOVE, 3.0F, 0.6F);
            }
            return;
        }
        if (ticks == MOVE_TICK) {
            trade();
        }
        if (ticks >= GONE_TICKS) {
            nasnas.getFight().smoke(world(), nasnas.position(), 30);
            finished = true;
        }
    }

    /** On opposite sides of the one they are after. Nobody can tell from where they stood before. */
    private void trade() {
        LivingEntity target = nasnas.getTarget();
        Vec3 center = target == null ? nasnas.position() : target.position();
        Vec3 way = Vec3.directionFromRotation(0, nasnas.getRandom().nextFloat() * 360.0F).scale(DISTANCE);
        nasnas.appearAt(center.add(way));
        nasnas.turnTowards(center);
        Vec3 other = nasnas.getFight().keepInside(center.subtract(way));
        nasnas.getFight().disguise(world(), other);
        nasnas.getFight().smoke(world(), other, 30);
    }

    @Override
    public void stop() {
        super.stop();
        nasnas.rest(15);
    }
}
