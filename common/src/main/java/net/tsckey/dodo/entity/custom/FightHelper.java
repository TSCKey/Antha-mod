package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** A mob that a boss calls for help. It lasts as long as the fight. */
public interface FightHelper {
    /** Time for the boss to load as well after the world is opened. */
    int OWNER_GRACE_TICKS = 40;

    @Nullable
    UUID getBoss();

    void setBoss(@Nullable UUID boss);

    default void setOwner(AnthaEntity boss) {
        setBoss(boss.getUUID());
    }

    default boolean isOwnedBy(AnthaEntity boss) {
        return boss.getUUID().equals(getBoss());
    }

    default void vanishIfAlone() {
        Mob self = (Mob) this;
        if (getBoss() != null && self.tickCount > OWNER_GRACE_TICKS
                && !(((ServerLevel) self.level()).getEntity(getBoss()) instanceof AnthaEntity boss && boss.isAlive())) {
            vanish();
        }
    }

    default void vanish() {
        Mob self = (Mob) this;
        if (self.level() instanceof ServerLevel world) {
            world.sendParticles(ParticleTypes.CLOUD, self.getX(), self.getY(0.5), self.getZ(), 15, 0.4, 0.4, 0.4, 0.02);
        }
        self.discard();
    }

    default void saveBoss(CompoundTag nbt) {
        if (getBoss() != null) {
            /*? if >=26.1 {*//*nbt.store("Owner", net.minecraft.core.UUIDUtil.CODEC, getBoss())*//*?} else {*/nbt.putUUID("Owner", getBoss())/*?}*/;
        }
    }

    default void loadBoss(CompoundTag nbt) {
        setBoss(/*? if >=26.1 {*//*nbt.read("Owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null)*//*?} else {*/nbt.hasUUID("Owner") ? nbt.getUUID("Owner") : null/*?}*/);
    }
}
