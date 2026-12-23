package net.tsckey.dodo.iram;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.CollapseEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.mixin.AbstractArrowInvoker;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Watches every sleeper and everyone in Iram. Nobody who is there without a nightmare stays there. */
public class Nightmares extends SavedData {
    private static final String NAME = "antha_nightmares";
    /** Everyone with Dread who sleeps this close is dragged in together. */
    public static final double TOGETHER = 16.0;
    /** The game may need a moment to load what lies in an arena, but not forever. */
    private static final int CLEANUP_TIMEOUT = 600;

    /** Arenas that have to be cleared, and where to bring what lies in them. Saved, so that a crash can't lose anything. */
    private final Map<Integer, WayHome> used = new TreeMap<>();
    private final List<Nightmare> running = new ArrayList<>();
    private final Map<Integer, Integer> cleanups = new TreeMap<>();
    private boolean started;

    //? if >=26.1 {
    /*private static final net.minecraft.world.level.saveddata.SavedDataType<Nightmares> TYPE = new net.minecraft.world.level.saveddata.SavedDataType<>(
            net.tsckey.dodo.Antha.id(NAME), Nightmares::new, CompoundTag.CODEC.xmap(Nightmares::read, nightmares -> nightmares.save(new CompoundTag())));
    *///?}

    public static Nightmares of(MinecraftServer server) {
        //? if >=26.1 {
        /*return server.overworld().getDataStorage().computeIfAbsent(TYPE);
        *///?} else {
        return server.overworld().getDataStorage().computeIfAbsent(
                //? if >=1.21 {
                new Factory<>(Nightmares::new, (nbt, registries) -> read(nbt), null),
                //?} else {
                /*Nightmares::read, Nightmares::new,
                *///?}
                NAME);
        //?}
    }

    // Every tick

    public static void tick(MinecraftServer server) {
        ServerLevel iram = server.getLevel(Iram.LEVEL);
        if (iram != null) {
            of(server).tick(server, iram);
        }
    }

    private void tick(MinecraftServer server, ServerLevel iram) {
        if (!started) {
            // The game stopped before these were cleared.
            started = true;
            used.keySet().forEach(slot -> cleanUp(iram, slot));
        }
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            Dream dream = Dream.of(player);
            dream.tick(player);
            if (find(player) != null || !player.isAlive()) {
                continue;
            }
            if (Iram.is(player.level())) {
                comeBack(player, dream);
                continue;
            }
            settle(player, dream);
            dream.wayHome = null;
            dream.arrived = false;
            if (dream.scene != null) {
                stare(player, dream);
            } else if (player.isSleeping() && player.getSleepTimer() >= Dream.SLEEP_TICKS && ModEffects.hasDread(player) && Dream.holdsNight(player)) {
                come(server, iram, player);
            }
        }
        for (Nightmare nightmare : List.copyOf(running)) {
            nightmare.tick();
            if (nightmare.isOver()) {
                running.remove(nightmare);
                used.put(nightmare.slot, nightmare.getLastHome());
                setDirty();
                cleanUp(iram, nightmare.slot);
            }
        }
        tickCleanups(server, iram);
    }

    /** In Iram without a nightmare: they left the game in the middle of it, or got there in a way of their own. */
    private void comeBack(ServerPlayer player, Dream dream) {
        settle(player, dream);
        if (dream.wayHome == null) {
            Nightmare.sendHome(player, WayHome.ofSpawnPoint(player), Nightmare.Outcome.WON);
        } else {
            Nightmare.sendHome(player, dream.wayHome, dream.arrived ? Nightmare.Outcome.LOST : Nightmare.Outcome.WON);
        }
    }

    /** They left while he was dying. The win counts. */
    private static void settle(ServerPlayer player, Dream dream) {
        if (!dream.owed) {
            return;
        }
        dream.owed = false;
        int slot = CollapseEntity.findStaff(player);
        if (slot >= 0) {
            player.getInventory().setItem(slot, AnthaStaff.upgrade(player.getInventory().getItem(slot), ModItems.Nasnas_Staff));
        }
    }

    @Nullable
    public Nightmare find(ServerPlayer player) {
        return running.stream().filter(nightmare -> nightmare.has(player)).findFirst().orElse(null);
    }

    public int count() {
        return running.size();
    }

    /** Whether every arena is empty again. */
    public boolean isClean() {
        return running.isEmpty() && used.isEmpty();
    }

    /** For tests and bug reports. */
    public String describe() {
        return running.size() + " running, used " + used + ", waiting to be cleared " + cleanups;
    }

    // Falling asleep

    private void come(MinecraftServer server, ServerLevel iram, ServerPlayer sleeper) {
        Nightmare nightmare = running.stream().filter(other -> other.canJoin(sleeper, TOGETHER)).findFirst().orElse(null);
        if (nightmare != null) {
            nightmare.drag(sleeper);
            return;
        }
        List<ServerPlayer> sleepers = sleeper.serverLevel().getPlayers(player -> player.isSleeping() && find(player) == null && Dream.of(player).scene == null
                && ModEffects.hasDread(player) && player.blockPosition().closerThan(sleeper.blockPosition(), TOGETHER));
        if (sleepers.stream().noneMatch(Nightmares::hasStaff)) {
            sleepers.stream().filter(player -> !Dream.of(player).stared).forEach(player -> Dream.of(player).scene = new BedScene(player, false));
            return;
        }
        WayHome origin = new WayHome(sleeper.level().dimension(), sleeper.getSleepingPos().orElse(sleeper.blockPosition()));
        int slot = 0;
        while (used.containsKey(slot)) {
            slot++;
        }
        used.put(slot, origin);
        setDirty();
        Nightmare started = new Nightmare(server, iram, slot, origin);
        running.add(started);
        sleepers.forEach(started::drag);
    }

    /** He finds nothing he wants. */
    private static void stare(ServerPlayer player, Dream dream) {
        if (!dream.scene.tick() || !player.isSleeping()) {
            dream.scene.end();
            dream.stared = true;
        }
    }

    public static boolean hasStaff(Player player) {
        return CollapseEntity.findStaff(player) >= 0;
    }

    // Dying

    /** Uses the Heart of Iram. Returns false if it can't be used here. */
    public static boolean leaveIram(ServerPlayer player) {
        Nightmare nightmare = of(player.level().getServer()).find(player);
        return nightmare != null && nightmare.useHeart(player);
    }

    /** Whether nothing can hurt this player right now. */
    public static boolean protects(ServerPlayer player) {
        if (Dream.of(player).scene != null) {
            return true;
        }
        Nightmare nightmare = Iram.is(player.level()) ? of(player.level().getServer()).find(player) : null;
        return nightmare != null && nightmare.protects(player);
    }

    /** Returns true if it was only a nightmare. */
    public static boolean survives(ServerPlayer player) {
        Nightmare nightmare = Iram.is(player.level()) ? of(player.level().getServer()).find(player) : null;
        if (nightmare == null) {
            return false;
        }
        nightmare.lose(player);
        return true;
    }

    // What is left behind

    private void cleanUp(ServerLevel iram, int slot) {
        Iram.keepLoaded(iram, slot, true);
        cleanups.put(slot, 0);
    }

    private void tickCleanups(MinecraftServer server, ServerLevel iram) {
        for (Map.Entry<Integer, Integer> cleanup : List.copyOf(cleanups.entrySet())) {
            int slot = cleanup.getKey();
            int waited = cleanup.getValue();
            // A thrown staff whose owner is gone needs a moment to fall down.
            if (waited < 10 || !Iram.isReady(iram, slot) && waited < CLEANUP_TIMEOUT) {
                cleanups.put(slot, waited + 1);
                continue;
            }
            bringItems(server, iram, slot);
            Iram.clear(iram, slot);
            iram.getEntitiesOfClass(Entity.class, Iram.getArea(slot), entity -> !(entity instanceof Player)).forEach(Entity::discard);
            Iram.keepLoaded(iram, slot, false);
            cleanups.remove(slot);
            used.remove(slot);
            setDirty();
        }
    }

    private void bringItems(MinecraftServer server, ServerLevel iram, int slot) {
        List<ItemStack> left = new ArrayList<>();
        for (Entity entity : iram.getEntitiesOfClass(Entity.class, Iram.getArea(slot), Entity::isAlive)) {
            if (entity instanceof ItemEntity item) {
                if (item.getItem().is(ModItems.Heart_Of_Iram)) {
                    continue;
                }
                left.add(item.getItem().copy());
            } else if (entity instanceof AbstractArrow arrow && (arrow instanceof ThrownTrident || arrow instanceof AnthaStaffProjectileEntity)
                    && arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
                left.add(((AbstractArrowInvoker) arrow).antha$getPickupItem().copy());
            }
        }
        if (left.isEmpty()) {
            return;
        }
        WayHome.Place place = used.get(slot).find(server);
        for (ItemStack stack : left) {
            ItemEntity item = new ItemEntity(place.world(), place.pos().x, place.pos().y + 0.3, place.pos().z, stack);
            item.setDefaultPickUpDelay();
            place.world().addFreshEntity(item);
        }
    }

    /** What falls off the edge would be gone, so it drops back in. */
    static void liftItems(ServerLevel iram, int slot) {
        BlockPos middle = Iram.getMiddle(slot);
        for (ItemEntity item : iram.getEntitiesOfClass(ItemEntity.class, Iram.getArea(slot), item -> item.getY() < Iram.FALLEN_Y)) {
            item.setDeltaMovement(Vec3.ZERO);
            item.teleportTo(middle.getX() + 0.5, middle.getY() + 4, middle.getZ() + 0.5);
        }
    }

    // Saving

    private static Nightmares read(CompoundTag saved) {
        Nightmares nightmares = new Nightmares();
        for (Tag tag : saved.getList("Used", Tag.TAG_COMPOUND)) {
            CompoundTag nbt = (CompoundTag) tag;
            WayHome home = WayHome.fromNbt(nbt.getCompound("WayHome"));
            if (home != null) {
                nightmares.used.put(nbt.getInt("Slot"), home);
            }
        }
        return nightmares;
    }

    /*? if <26.1 {*/@Override/*?}*/
    public CompoundTag save(CompoundTag nbt/*? if >=1.21 <26.1 {*/, net.minecraft.core.HolderLookup.Provider registries/*?}*/) {
        ListTag list = new ListTag();
        used.forEach((slot, home) -> {
            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", slot);
            entry.put("WayHome", home.toNbt());
            list.add(entry);
        });
        nbt.put("Used", list);
        return nbt;
    }
}
