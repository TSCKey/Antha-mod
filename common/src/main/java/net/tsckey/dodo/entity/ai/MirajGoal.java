package net.tsckey.dodo.entity.ai;

import net.tsckey.dodo.entity.custom.MirajEntity;

/** An attack of Al-Mi'raj's. */
abstract class MirajGoal extends JumpingGoal {
    private static final int REST_TICKS = 25;

    protected final MirajEntity miraj;

    MirajGoal(MirajEntity miraj) {
        super(miraj);
        this.miraj = miraj;
    }

    @Override
    public void stop() {
        super.stop();
        miraj.setFlying(false);
        miraj.rest(REST_TICKS);
    }
}
