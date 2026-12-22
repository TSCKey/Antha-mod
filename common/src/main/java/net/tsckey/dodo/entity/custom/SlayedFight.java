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

/** The rules of the Slain's fight. He sleeps in chains. */
public class SlayedFight extends SealedFight {
    private final SlayedEntity slayed;

    SlayedFight(SlayedEntity slayed) {
        super(slayed, "bossbar.antha.slayed");
        this.slayed = slayed;
    }

    @Override
    protected AnthaAction getSleepAction() {
        return AnthaAction.CHAINED;
    }

    @Override
    protected SoundEvent getSleepSound() {
        return SoundEvents.CHAIN_PLACE;
    }

    @Override
    protected MutableComponent getDiscovery() {
        return Component.translatable("entity.antha.slayed.discovered");
    }

    @Override
    public boolean canCharge() {
        return true;
    }

    @Override
    protected void tickPowers(ServerLevel world) {
        tickHelpers(world);
    }

    @Override
    protected void showRoar(ServerLevel world) {
        Vec3 pos = slayed.position();
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            world.sendParticles(getPhase() == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    pos.x + Math.cos(angle), pos.y + 0.3, pos.z + Math.sin(angle), 0, Math.cos(angle), 0.05, Math.sin(angle), 0.4);
        }
    }

    @Override
    protected EntityType<? extends Mob> getHelperType() {
        return ModEntities.DEVIL_GOAT;
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return switch (getPhase()) {
            case 1 -> BossEvent.BossBarColor.RED;
            case 2 -> BossEvent.BossBarColor.PURPLE;
            default -> BossEvent.BossBarColor.BLUE;
        };
    }

    @Override
    protected TitleCard getTitleCard() {
        return TitleCard.SLAIN;
    }
}
