package net.tsckey.dodo.iram;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.CollapseEntity;
import net.tsckey.dodo.entity.custom.JathoomEntity;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.HeartOfIramItem;
import net.tsckey.dodo.mixin.AbstractArrowInvoker;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.platform.AnthaPlatform;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** One visit to Iram, from the beds of those who are dragged in until the last of them is awake again. */
public class Nightmare {
    /** Falling through the void. */
    public static final int FALL_TICKS = 80;
    /** From landing until he appears. The name of the place is gone by then. */
    public static final int BOSS_DELAY = 115;
    /** Longer than this, nobody is held up in the void. */
    private static final int LONGEST_LOADING = 300;
    private static final int BUILD_AT = 20;
    /** How long the heart floats where he fell before it goes to those who beat him. */
    public static final int HEART_SHOWN = 40;
    /** How often they are told what it is for. */
    private static final int HEART_REMINDER = 300;

    static final float FALL_COST = 8.0F;
    private static final float LOST_HEALTH = 6.0F;
    private static final int WEAKNESS_TICKS = 3 * 60 * 20;

    final int slot;
    private final MinecraftServer server;
    private final ServerLevel iram;
    /** Where the first bed stands. Others who sleep near it are dragged into the same nightmare. */
    private final WayHome origin;
    private final Map<UUID, Dreamer> dreamers = new LinkedHashMap<>();
    private WayHome lastHome;
    private int age;
    private boolean built;
    private int bossTimer;
    @Nullable
    private NasnasEntity boss;
    private boolean fought;
    /** He has been beaten. Nothing can happen to anyone from here on. */
    private boolean won;
    /** Who dealt the last hit, if anyone did. */
    @Nullable
    private UUID killer;
    /** Whose staff Iram goes into once someone uses the heart. */
    @Nullable
    private UUID winner;
    @Nullable
    private CollapseEntity collapse;
    @Nullable
    private ItemEntity heart;
    private int heartTicks;
    /** The win already counts for the staff of someone who has left the game. */
    private boolean given;

    Nightmare(MinecraftServer server, ServerLevel iram, int slot, WayHome origin) {
        this.server = server;
        this.iram = iram;
        this.slot = slot;
        this.origin = origin;
        lastHome = origin;
        Iram.keepLoaded(iram, slot, true);
    }

    // Who is in it

    void drag(ServerPlayer player) {
        Dream dream = Dream.of(player);
        dream.wayHome = new WayHome(player.level().dimension(), player.getSleepingPos().orElse(player.blockPosition()));
        dream.arrived = false;
        dreamers.put(player.getUUID(), new Dreamer(dream.wayHome));
        dream.scene = new BedScene(player, true);
    }

    /** New sleepers can still come along while the others are on their way. */
    boolean canJoin(ServerPlayer player, double distance) {
        return !fought && boss == null && dreamers.values().stream().noneMatch(dreamer -> dreamer.stage == Stage.AWAKE)
                && player.level().dimension() == origin.level() && player.blockPosition().closerThan(origin.bed(), distance);
    }

    boolean has(ServerPlayer player) {
        return dreamers.containsKey(player.getUUID());
    }

    /** Nothing can happen to someone who isn't fighting yet, or not anymore. */
    boolean protects(ServerPlayer player) {
        Dreamer dreamer = dreamers.get(player.getUUID());
        return dreamer != null && (won || dreamer.stage != Stage.AWAKE || dreamer.outcome != null);
    }

    boolean isOver() {
        return dreamers.isEmpty();
    }

    WayHome getLastHome() {
        return lastHome;
    }

    public int getSlot() {
        return slot;
    }

    @Nullable
    public NasnasEntity getBoss() {
        return boss;
    }

    // What happens

    void tick() {
        age++;
        if (!built && age >= BUILD_AT) {
            build();
        }
        // Someone who wakes up is taken out of the map.
        for (Map.Entry<UUID, Dreamer> entry : List.copyOf(dreamers.entrySet())) {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.hasDisconnected()) {
                // Their way home is saved with them. See Nightmares for what happens when they are back.
                drop(entry.getKey(), entry.getValue());
            } else {
                tick(player, entry.getValue());
            }
        }
        if (!dreamers.isEmpty()) {
            tickFight();
        }
    }

    private void build() {
        built = true;
        Iram.build(iram, slot);
    }

    private void tick(ServerPlayer player, Dreamer dreamer) {
        dreamer.time++;
        switch (dreamer.stage) {
            case BED -> {
                BedScene scene = Dream.of(player).scene;
                if (scene == null || !scene.tick()) {
                    fall(player, dreamer);
                } else if (scene.wantsToSkip()) {
                    dreamer.skips = true;
                    fall(player, dreamer);
                }
            }
            case FALL -> {
                if (!Iram.is(player.level())) {
                    forget(player, dreamer);
                    return;
                }
                dreamer.released |= !player.isShiftKeyDown();
                Vec3 landing = Iram.getLanding(slot);
                if (player.position().distanceToSqr(landing) > 0.01) {
                    BedScene.hold(player, landing);
                }
                if (dreamer.shadow == null && !dreamer.skips) {
                    // Their game still loads Iram, and they would miss the fall.
                    if (canSeeIram(player) || dreamer.time >= LONGEST_LOADING) {
                        dreamer.time = 0;
                        dreamer.shadow = JathoomEntity.appear(iram, landing, player, JathoomEntity.Scene.FALL, Dream.of(player).seen);
                    }
                } else if (dreamer.skips ? canSeeIram(player) || dreamer.time >= LONGEST_LOADING
                        : dreamer.time >= FALL_TICKS || dreamer.released && Dream.of(player).seen && player.isShiftKeyDown()) {
                    land(player, dreamer);
                }
            }
            case AWAKE -> {
                if (dreamer.outcome != null) {
                    wake(player, dreamer);
                } else if (!Iram.is(player.level())) {
                    // Someone got them out in another way, such as a command.
                    forget(player, dreamer);
                } else {
                    keepOnIsland(player, dreamer);
                }
            }
        }
    }

    /** Through the floor and into the void. */
    private void fall(ServerPlayer player, Dreamer dreamer) {
        if (!built) {
            build();
        }
        Dream dream = Dream.of(player);
        if (dream.scene != null) {
            dream.scene.end();
        }
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        dreamer.stage = Stage.FALL;
        dreamer.time = 0;
        travel(player, iram, Iram.getLanding(slot), Iram.LANDING_YAW);
        player.setSprinting(false);
    }

    /** Nobody can sprint while al-jathoom holds them, so their game says this way that its loading screen is gone. See JathoomScene. */
    private static boolean canSeeIram(ServerPlayer player) {
        return !player.isChangingDimension() && player.isSprinting();
    }

    private void land(ServerPlayer player, Dreamer dreamer) {
        dreamer.stage = Stage.AWAKE;
        dreamer.time = 0;
        if (dreamer.shadow != null) {
            dreamer.shadow.discard();
        }
        player.setSprinting(false);
        Dream dream = Dream.of(player);
        dream.arrived = true;
        dream.seen = true;
        player.removeEffect(ModEffects.dread());
        player.resetFallDistance();
        AnthaPlatform.INSTANCE.showTitleCard(player, TitleCard.IRAM);
    }

    /** Falling off costs health, and they drop back in from above. */
    private void keepOnIsland(ServerPlayer player, Dreamer dreamer) {
        if (dreamer.dropping) {
            player.resetFallDistance();
            dreamer.dropping = !player.onGround();
        }
        if (player.getY() >= Iram.FALLEN_Y || player.isSpectator() || player.getAbilities().flying) {
            return;
        }
        player.hurt(ModDamageTypes.of(iram, ModDamageTypes.IRAM_VOID), FALL_COST);
        if (dreamer.outcome != null) {
            return;
        }
        BlockPos middle = Iram.getMiddle(slot);
        Vec3 center = Vec3.atBottomCenterOf(middle);
        Vec3 out = player.position().subtract(center).multiply(1, 0, 1);
        Vec3 back = center.add(out.lengthSqr() < 1 ? Vec3.ZERO : out.normalize().scale(7)).add(0, 14, 0);
        dreamer.dropping = true;
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.teleportTo(back.x, back.y, back.z);
        iram.playSound(null, back.x, back.y, back.z, SoundEvents.ENDERMAN_TELEPORT, player.getSoundSource(), 1.0F, 0.5F);
    }

    // The fight

    private void tickFight() {
        if (!won && server.getWorldData().getDifficulty() == Difficulty.PEACEFUL) {
            wakeAll(Outcome.CALLED_OFF);
        } else if (dreamers.values().stream().anyMatch(dreamer -> dreamer.stage != Stage.AWAKE)) {
            bossTimer = 0;
        } else if (!fought && boss == null) {
            if (++bossTimer >= BOSS_DELAY) {
                boss = NasnasEntity.summon(iram, Iram.getGate(slot), Iram.getMiddle(slot).below());
                fought = true;
            }
        } else if (won) {
            tickEnding();
        } else if (boss != null && boss.isDeadOrDying()) {
            win();
        } else if (boss == null || boss.isRemoved()) {
            wakeAll(Outcome.CALLED_OFF);
        }
        if (age % 10 == 0) {
            Nightmares.liftItems(iram, slot);
        }
    }

    // The ending

    private void win() {
        won = true;
        List<ServerPlayer> players = getPlayers();
        for (ServerPlayer player : players) {
            // From now on, leaving the game doesn't lose anything.
            Dream.of(player).arrived = false;
            player.removeEffect(MobEffects.DARKNESS);
            player.clearFire();
            player.closeContainer();
            giveBackThrown(player);
        }
        killer = boss.getKillCredit() instanceof ServerPlayer player ? player.getUUID() : null;
        chooseWinner(players);
        // Not even a crash.
        server.saveEverything(true, false, false);
    }

    private List<ServerPlayer> getPlayers() {
        return dreamers.entrySet().stream().filter(entry -> entry.getValue().outcome == null).map(entry -> server.getPlayerList().getPlayer(entry.getKey()))
                .filter(player -> player != null && !player.hasDisconnected() && Iram.is(player.level())).toList();
    }

    /** Whoever dealt the last hit, or else the closest one with a staff, if there is anyone. */
    private void chooseWinner(List<ServerPlayer> players) {
        ServerPlayer chosen = players.stream().filter(Nightmares::hasStaff)
                .min(Comparator.comparingDouble(player -> player.getUUID().equals(killer) ? -1 : player.distanceToSqr(boss))).orElse(null);
        winner = chosen == null ? null : chosen.getUUID();
        players.forEach(player -> Dream.of(player).owed = player == chosen);
    }

    /** Until the heart is used, the staff can change hands, or its owner can leave the game. */
    private void checkWinner(List<ServerPlayer> players) {
        // Their staff is upgraded when they are back. That was the one for this win.
        given |= winner != null && players.stream().noneMatch(player -> player.getUUID().equals(winner));
        if (!given) {
            chooseWinner(players);
        }
    }

    private void tickEnding() {
        if (collapse != null) {
            if (collapse.isOver() || collapse.isRemoved()) {
                wakeAll(Outcome.WON);
            }
        } else if (heart != null) {
            tickHeart();
        } else if (boss.isRemoved() || boss.deathTime >= NasnasEntity.TAKEN_TICK) {
            leaveHeart();
        }
    }

    /** They only watch from now on. */
    private void settle(List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            player.stopUsingItem();
            player.setDeltaMovement(Vec3.ZERO);
            if (!player.onGround()) {
                // The floor is still there for the server, and nobody should seem to float above it.
                Vec3 floor = boss.getFight().findSpot(player.position());
                player.teleportTo(floor.x, floor.y, floor.z);
            }
        }
    }

    private void leaveHeart() {
        Vec3 place = boss.getFight().keepInside(boss.position());
        heart = HeartOfIramItem.leave(iram, place.add(0, 1, 0));
        iram.sendParticles(NasnasEntity.VIOLET, place.x, place.y + 1.2, place.z, 60, 0.4, 0.4, 0.4, 0);
        iram.playSound(null, place.x, place.y, place.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    /** It goes to everyone who is still here, and stays with them until one of them uses it. */
    private void tickHeart() {
        List<ServerPlayer> players = getPlayers();
        if (age % 10 == 0) {
            checkWinner(players);
        }
        heartTicks++;
        if (heartTicks < HEART_SHOWN && !heart.isRemoved()) {
            if (heartTicks % 4 == 0) {
                iram.sendParticles(NasnasEntity.VIOLET, heart.getX(), heart.getY() + 0.3, heart.getZ(), 2, 0.25, 0.25, 0.25, 0);
                iram.sendParticles(ParticleTypes.FLAME, heart.getX(), heart.getY() + 0.3, heart.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
            }
            return;
        }
        if (!heart.isRemoved()) {
            // It flies to the closest one, and the others find it with them as well.
            players.stream().min(Comparator.comparingDouble(player -> player.distanceToSqr(heart))).ifPresent(player -> player.take(heart, 1));
        }
        discardHearts();
        for (ServerPlayer player : players) {
            boolean missing = !hasHeart(player);
            if (missing) {
                giveHeart(player, dreamers.get(player.getUUID()));
            }
            if (missing || heartTicks % HEART_REMINDER == 0) {
                player.displayClientMessage(Component.translatable("item.antha.heart_of_iram.use"), true);
            }
        }
    }

    private static boolean hasHeart(ServerPlayer player) {
        return player.getInventory().countItem(ModItems.Heart_Of_Iram) > 0 || player.containerMenu.getCarried().is(ModItems.Heart_Of_Iram)
                || player.inventoryMenu.getCraftSlots().countItem(ModItems.Heart_Of_Iram) > 0;
    }

    /** Whether or not there is room for it. */
    private void giveHeart(ServerPlayer player, Dreamer dreamer) {
        ItemStack stack = new ItemStack(ModItems.Heart_Of_Iram);
        Inventory inventory = player.getInventory();
        if (inventory.getFreeSlot() >= 0) {
            inventory.add(stack);
            return;
        }
        if (player.getOffhandItem().isEmpty()) {
            player.setItemInHand(InteractionHand.OFF_HAND, stack);
            return;
        }
        int slot = Inventory.INVENTORY_SIZE - 1;
        while (slot > 0 && inventory.getItem(slot).getItem() instanceof AnthaStaff) {
            slot--;
        }
        ItemEntity displaced = new ItemEntity(iram, player.getX(), player.getY() + 0.2, player.getZ(), inventory.getItem(slot).copy(), 0, 0.1, 0);
        displaced.setTarget(player.getUUID());
        displaced.setUnlimitedLifetime();
        displaced.setDefaultPickUpDelay();
        iram.addFreshEntity(displaced);
        dreamer.displaced = displaced;
        inventory.setItem(slot, stack);
    }

    /** Iram goes into the winner's staff, or into its own heart if there is none. Returns false if it isn't time for that. */
    boolean useHeart(ServerPlayer player) {
        if (heart == null || collapse != null) {
            return false;
        }
        List<ServerPlayer> players = getPlayers();
        for (ServerPlayer other : players) {
            takeHeart(other, dreamers.get(other.getUUID()));
        }
        discardHearts();
        checkWinner(players);
        settle(players);
        ServerPlayer owner = given ? null : players.stream().filter(other -> other.getUUID().equals(winner)).findFirst().orElse(null);
        if (owner == null) {
            collapse = CollapseEntity.start(player, new ItemStack(ModItems.Heart_Of_Iram));
        } else {
            Dream.of(owner).owed = false;
            collapse = CollapseEntity.start(owner, CollapseEntity.findStaff(owner));
        }
        return true;
    }

    /** Those that lie or float around. */
    private void discardHearts() {
        iram.getEntitiesOfClass(ItemEntity.class, Iram.getArea(slot), item -> item.getItem().is(ModItems.Heart_Of_Iram)).forEach(ItemEntity::discard);
    }

    /** And gives back what is on its way to them, a thrown staff before anything else. */
    private void takeHeart(ServerPlayer player, Dreamer dreamer) {
        player.closeContainer();
        removeHearts(player);
        giveBackThrown(player);
        if (dreamer.displaced != null && dreamer.displaced.isAlive()) {
            player.getInventory().add(dreamer.displaced.getItem());
            if (dreamer.displaced.getItem().isEmpty()) {
                dreamer.displaced.discard();
            }
        }
        dreamer.displaced = null;
    }

    private static void removeHearts(ServerPlayer player) {
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(ModItems.Heart_Of_Iram), -1, player.inventoryMenu.getCraftSlots());
    }

    private void wakeAll(Outcome outcome) {
        dreamers.values().forEach(dreamer -> {
            if (dreamer.outcome == null) {
                dreamer.outcome = outcome;
            }
        });
    }

    /** Someone would die. Instead, they are about to wake up. */
    void lose(ServerPlayer player) {
        dreamers.get(player.getUUID()).outcome = won ? Outcome.WON : Outcome.LOST;
        player.setHealth(LOST_HEALTH);
    }

    // Waking up

    private void wake(ServerPlayer player, Dreamer dreamer) {
        takeHeart(player, dreamer);
        forget(player, dreamer);
        sendHome(player, dreamer.home, dreamer.outcome);
    }

    private void forget(ServerPlayer player, Dreamer dreamer) {
        Dream dream = Dream.of(player);
        if (dream.scene != null) {
            dream.scene.end();
        }
        dream.wayHome = null;
        drop(player.getUUID(), dreamer);
    }

    private void drop(UUID player, Dreamer dreamer) {
        if (dreamer.shadow != null) {
            dreamer.shadow.discard();
        }
        dreamers.remove(player);
        lastHome = dreamer.home;
    }

    /** A staff that is still in the air would stay behind. */
    private void giveBackThrown(ServerPlayer player) {
        for (Projectile thrown : iram.getEntitiesOfClass(Projectile.class, Iram.getArea(slot), projectile -> projectile.getOwner() == player)) {
            if (thrown instanceof AbstractArrow arrow && (arrow instanceof ThrownTrident || arrow instanceof AnthaStaffProjectileEntity)
                    && arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
                ItemStack stack = ((AbstractArrowInvoker) arrow).antha$getPickupItem().copy();
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
            thrown.discard();
        }
    }

    static void sendHome(ServerPlayer player, WayHome home, Outcome outcome) {
        WayHome.Place place = home.find(player.level().getServer());
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.clearFire();
        travel(player, place.world(), place.pos(), place.yaw());
        // For someone who left the game with it.
        removeHearts(player);
        Dream dream = Dream.of(player);
        dream.wayHome = null;
        dream.arrived = false;
        if (outcome == Outcome.LOST) {
            // Whatever he did to them stays in the dream, or it would kill them in bed.
            List<MobEffectInstance> effects = new ArrayList<>(player.getActiveEffects());
            for (MobEffectInstance effect : effects) {
                if (!(effect.getEffect()/*? if >=1.21 {*/.value()/*?}*/).isBeneficial()) {
                    player.removeEffect(effect.getEffect());
                }
            }
            player.setHealth(LOST_HEALTH);
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WEAKNESS_TICKS));
            place.world().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, player.getSoundSource(), 2.0F, 0.8F);
        } else if (outcome == Outcome.CALLED_OFF) {
            ModEffects.giveDread(player);
        }
    }

    static void travel(ServerPlayer player, ServerLevel world, Vec3 pos, float yaw) {
        if (player.isPassenger()) {
            player.stopRiding();
        }
        player.teleportTo(world, pos.x, pos.y, pos.z, /*? if >=26.1 {*//*java.util.Set.of(), *//*?}*/yaw, 0.0F/*? if >=26.1 {*//*, true*//*?}*/);
        //? if <1.21 {
        /*// This game forgets to tell the player about these again.
        player.onUpdateAbilities();
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetExperiencePacket(player.experienceProgress, player.totalExperience, player.experienceLevel));
        player.getActiveEffects().forEach(effect -> player.connection.send(
                new net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket(player.getId(), effect)));
        *///?}
    }

    private enum Stage {
        BED, FALL, AWAKE
    }

    enum Outcome {
        WON,
        /** Woken by what would have killed them. */
        LOST,
        /** It ended without a winner. They can sleep again for another try. */
        CALLED_OFF
    }

    private static class Dreamer {
        private final WayHome home;
        private Stage stage = Stage.BED;
        private int time;
        /** They have seen it before, and don't want to see it again. */
        private boolean skips;
        private boolean released;
        private boolean dropping;
        /** What had to make room for the heart. It lies on the floor until the heart is gone. */
        @Nullable
        private ItemEntity displaced;
        @Nullable
        private JathoomEntity shadow;
        /** Set once they are about to wake up. */
        @Nullable
        private Outcome outcome;

        private Dreamer(WayHome home) {
            this.home = home;
        }
    }
}
