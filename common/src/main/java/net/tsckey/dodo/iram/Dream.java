package net.tsckey.dodo.iram;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.tsckey.dodo.effect.ModEffects;
import org.jetbrains.annotations.Nullable;

/** What every player carries around because of al-jathoom. Saved with them. */
public class Dream {
    /** How long someone sleeps before he comes. */
    public static final int SLEEP_TICKS = 60;

    /** Set from the moment he comes until they are back. */
    @Nullable
    WayHome wayHome;
    /** Whether they got as far as Iram this time. Turning back before that costs nothing. */
    boolean arrived;
    /** They beat him, and Iram will go into their staff. Set until it has. */
    boolean owed;
    /** Whether they have seen the whole scene once. Then it can be skipped. */
    boolean seen;
    /** Dread that a death took away. The new body can only get it back once it is in the world. */
    private boolean dreadPending;

    /** What is going on at their bed right now. */
    @Nullable
    BedScene scene;
    /** He has already looked at them this night, and found nothing. */
    boolean stared;

    public static Dream of(ServerPlayer player) {
        return ((Dreamer) player).antha$getDream();
    }

    /** Whether al-jathoom is at the bed, or about to come. The night has to wait for him. */
    public static boolean holdsNight(ServerPlayer player) {
        Dream dream = of(player);
        return dream.scene != null || !dream.stared && ModEffects.hasDread(player) && player.level().getDifficulty() != Difficulty.PEACEFUL;
    }

    /** Sleep paralysis. */
    public static boolean isHeld(ServerPlayer player) {
        return of(player).scene != null && !player.hasDisconnected();
    }

    public boolean hasSeenAll() {
        return seen;
    }

    public void tick(ServerPlayer player) {
        if (dreadPending && player.isAlive()) {
            dreadPending = false;
            ModEffects.giveDread(player);
        }
        if (!player.isSleeping()) {
            stared = false;
        }
    }

    /** The body loses its effects before the new one is made. */
    public void rememberDread(ServerPlayer dying) {
        dreadPending |= ModEffects.hasDread(dying);
    }

    /** The same player in a new body. */
    public void copyFrom(ServerPlayer old) {
        Dream dream = of(old);
        seen = dream.seen;
        wayHome = dream.wayHome;
        arrived = dream.arrived;
        owed = dream.owed;
        dreadPending = dream.dreadPending || ModEffects.hasDread(old);
    }

    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putBoolean("Seen", seen);
        nbt.putBoolean("Arrived", arrived);
        nbt.putBoolean("Owed", owed);
        nbt.putBoolean("DreadPending", dreadPending);
        if (wayHome != null) {
            nbt.put("WayHome", wayHome.toNbt());
        }
        return nbt;
    }

    public void readNbt(CompoundTag nbt) {
        seen = nbt.getBoolean("Seen");
        arrived = nbt.getBoolean("Arrived");
        owed = nbt.getBoolean("Owed");
        dreadPending = nbt.getBoolean("DreadPending");
        wayHome = nbt.contains("WayHome") ? WayHome.fromNbt(nbt.getCompound("WayHome")) : null;
    }

    /** Every player on a server is one. */
    public interface Dreamer {
        Dream antha$getDream();
    }
}
