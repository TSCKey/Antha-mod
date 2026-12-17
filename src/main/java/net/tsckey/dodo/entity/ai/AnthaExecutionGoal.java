package net.tsckey.dodo.entity.ai;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import org.jetbrains.annotations.Nullable;

/** Creative players don't get to fight: he binds one to the ground, says what he thinks of them, and charges. */
public class AnthaExecutionGoal extends AnthaGoal {
    private static final int WIND_UP_TICKS = 40;
    private static final int MAX_DASH_TICKS = 30;
    private static final double SPEED = 1.8;

    @Nullable
    private ServerPlayerEntity cheater;

    public AnthaExecutionGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canStart() {
        if (antha.getFight().isHovering()) {
            return false;
        }
        cheater = antha.getFight().findCheater(world());
        return cheater != null;
    }

    /** Ends when the cheater is dead, or got away by leaving or changing game mode. */
    @Override
    public boolean shouldContinue() {
        return cheater != null && antha.getFight().isBound(cheater) && cheater.isAlive() && cheater.isCreative();
    }

    @Override
    public boolean canStop() {
        return false;
    }

    @Override
    public void start() {
        super.start();
        antha.setAction(AnthaAction.WIND_UP);
        antha.getFight().bindCheater(world(), cheater);
        antha.playSound(SoundEvents.ENTITY_GOAT_SCREAMING_PREPARE_RAM, 3.0F, 0.4F);
        Text line = Text.translatable("chat.type.text", antha.getDisplayName(), Text.translatable("entity.antha.antha.cheater"));
        world().getPlayers(antha.getFight()::isInArena).forEach(player -> player.sendMessage(line));
    }

    @Override
    public void tick() {
        super.tick();
        antha.turnTowards(cheater.getPos());
        if (ticks < WIND_UP_TICKS) {
            return;
        }
        if (ticks == WIND_UP_TICKS) {
            antha.setAction(AnthaAction.CHARGE);
            antha.setFlying(true);
            antha.playSound(SoundEvents.ITEM_TRIDENT_RIPTIDE_3.value(), 3.0F, 0.6F);
        }
        Vec3d path = cheater.getPos().subtract(antha.getPos());
        antha.setVelocity(path.length() > SPEED ? path.normalize().multiply(SPEED) : path);
        if (path.length() < 1.5 || ticks > WIND_UP_TICKS + MAX_DASH_TICKS) {
            antha.playSound(SoundEvents.ENTITY_GOAT_SCREAMING_RAM_IMPACT, 3.0F, 0.5F);
            antha.hit(cheater, ModDamageTypes.ANTHA_EXECUTION, Float.MAX_VALUE);
            if (cheater.isAlive()) {
                cheater.kill();
            }
        }
    }

    @Override
    public void stop() {
        super.stop();
        antha.getFight().releaseCheater();
        antha.setFlying(false);
        antha.setVelocity(Vec3d.ZERO);
        if (!world().isSpaceEmpty(antha)) {
            antha.getFight().returnToDeck(world());
        }
        cheater = null;
    }
}
