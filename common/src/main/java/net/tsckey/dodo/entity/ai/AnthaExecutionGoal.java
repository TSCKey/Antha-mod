package net.tsckey.dodo.entity.ai;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;
import org.jetbrains.annotations.Nullable;

/** Creative players don't get to fight: he binds one to the ground, says what he thinks of them, and charges. */
public class AnthaExecutionGoal extends AnthaGoal {
    private static final int WIND_UP_TICKS = 40;
    private static final int MAX_DASH_TICKS = 30;
    private static final double SPEED = 1.8;

    @Nullable
    private ServerPlayer cheater;

    public AnthaExecutionGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canUse() {
        if (antha.getFight().isEntering()) {
            return false;
        }
        cheater = antha.getFight().findCheater(world());
        return cheater != null;
    }

    /** Ends when the cheater is dead, or got away by leaving, changing game mode or changing the game rule. */
    @Override
    public boolean canContinueToUse() {
        return cheater != null && antha.getFight().isBound(cheater) && cheater.isAlive() && AnthaFight.isCheater(world(), cheater);
    }

    @Override
    public boolean isInterruptable() {
        return false;
    }

    @Override
    public void start() {
        super.start();
        antha.setAction(AnthaAction.WIND_UP);
        antha.getFight().bindCheater(world(), cheater);
        antha.playSound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 3.0F, 0.4F);
        Component line = Component.translatable("chat.type.text", antha.getDisplayName(), Component.translatable("entity.antha.antha.cheater"));
        world().getPlayers(antha.getFight()::isInArena).forEach(player -> player.sendSystemMessage(line));
    }

    @Override
    public void tick() {
        super.tick();
        antha.turnTowards(cheater.position());
        if (ticks < WIND_UP_TICKS) {
            return;
        }
        if (ticks == WIND_UP_TICKS) {
            antha.setAction(AnthaAction.CHARGE);
            antha.setFlying(true);
            antha.playSound(SoundEvents.TRIDENT_RIPTIDE_3/*? if >=1.21 {*/.value()/*?}*/, 3.0F, 0.6F);
        }
        Vec3 path = cheater.position().subtract(antha.position());
        antha.setDeltaMovement(path.length() > SPEED ? path.normalize().scale(SPEED) : path);
        if (path.length() < 1.5 || ticks > WIND_UP_TICKS + MAX_DASH_TICKS) {
            antha.playSound(SoundEvents.GOAT_SCREAMING_RAM_IMPACT, 3.0F, 0.5F);
            Vec3 movement = cheater.getDeltaMovement();
            antha.hit(cheater, ModDamageTypes.ANTHA_EXECUTION, Float.MAX_VALUE);
            // Older games have no damage without knockback.
            cheater.setDeltaMovement(movement);
            if (cheater.isAlive()) {
                cheater.kill(/*? if >=26.1 {*//*(net.minecraft.server.level.ServerLevel) cheater.level()*//*?}*/);
            }
        }
    }

    @Override
    public void stop() {
        super.stop();
        antha.getFight().releaseCheater();
        antha.setFlying(false);
        antha.setDeltaMovement(Vec3.ZERO);
        if (!world().noCollision(antha)) {
            antha.getFight().returnToDeck(world());
        }
        cheater = null;
    }
}
