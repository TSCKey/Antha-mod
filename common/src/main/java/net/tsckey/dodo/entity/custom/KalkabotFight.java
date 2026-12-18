package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.network.TitleCard;

/** The rules of Kalkabot's fight. He sleeps in a shell, and has only two phases. */
public class KalkabotFight extends SealedFight {
    public static final int MAX_SPAWN = 6;

    private final KalkabotEntity kalkabot;

    KalkabotFight(KalkabotEntity kalkabot) {
        super(kalkabot, "bossbar.antha.kalkabot");
        this.kalkabot = kalkabot;
    }

    @Override
    protected AnthaAction getSleepAction() {
        return AnthaAction.SHELLED;
    }

    @Override
    protected SoundEvent getSleepSound() {
        return SoundEvents.SCULK_CATALYST_BLOOM;
    }

    @Override
    protected MutableComponent getDiscovery() {
        return Component.translatable("entity.antha.kalkabot.discovered");
    }

    @Override
    protected int getPhaseAt(float health) {
        return health <= 0.5F ? 2 : 1;
    }

    /** His spawn come from the start. */
    @Override
    protected boolean hasPowers() {
        return true;
    }

    @Override
    protected void tickPowers(ServerLevel world) {
        tickHelpers(world);
    }

    @Override
    protected EntityType<? extends Mob> getHelperType() {
        return ModEntities.KALKABOT_SPAWN;
    }

    @Override
    protected int getMaxHelpers() {
        return MAX_SPAWN;
    }

    @Override
    protected SoundEvent getHelperSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected void showRoar(ServerLevel world) {
        Vec3 pos = kalkabot.position();
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            world.sendParticles(ParticleTypes.SNEEZE, pos.x + Math.cos(angle), pos.y + 0.4, pos.z + Math.sin(angle), 0,
                    Math.cos(angle), 0.05, Math.sin(angle), 0.5);
        }
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return getPhase() == 1 ? BossEvent.BossBarColor.GREEN : BossEvent.BossBarColor.PURPLE;
    }

    @Override
    protected TitleCard getTitleCard() {
        return TitleCard.KALKABOT;
    }
}
