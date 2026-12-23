package net.tsckey.dodo.entity.ai;

import net.tsckey.dodo.entity.custom.NasnasEntity;

/** An attack of the Nasnas'. */
abstract class NasnasGoal extends JumpingGoal {
    private static final int REST_TICKS = 25;

    protected final NasnasEntity nasnas;

    NasnasGoal(NasnasEntity nasnas) {
        super(nasnas);
        this.nasnas = nasnas;
    }

    protected boolean isLate(long since) {
        return nasnas.level().getGameTime() >= since;
    }

    @Override
    public void stop() {
        super.stop();
        nasnas.setPrey(null);
        nasnas.setFlying(false);
        nasnas.rest(REST_TICKS);
    }
}
