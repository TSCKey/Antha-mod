package net.tsckey.dodo.check;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
//? if <26.1 {
import net.minecraft.world.level.GameRules;
//?}
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.custom.*;
import net.tsckey.dodo.item.ModItems;
import org.slf4j.*;

import java.util.*;
import java.util.function.BooleanSupplier;

/**
 * Plays through the mod in a real client and takes pictures, so that every loader and Minecraft version can be compared.
 * A developer tool that never ships: gradlew :fabric:1.21.1:runClientCheck -Pcheck=staff
 * Scenarios: fight, entrance, entrance_night, eye, looks, ark, staff, staffs, slayed, kalkabot, nests, miraj, miraj_fight, miraj_remains, iram, iram_more. Pictures land in build/client-check/screenshots.
 */
public class ClientCheck {
    static final String SCENARIO = System.getProperty("antha.check", "fight");
    static final String RIPTIDE = /*? if >=1.21 {*/"[antha:staff_mode=riptide]"/*?} else {*//*"{StaffMode:riptide}"*//*?}*/;
    static final String COUNT = /*? if >=1.21 {*/"count:1"/*?} else {*//*"Count:1b"*//*?}*/;
    static final Logger LOG = LoggerFactory.getLogger("CHECK");
    Minecraft mc; boolean started; int tick;
    record Step(BooleanSupplier ready, int timeout, String name, Runnable run) {}
    final Deque<Step> steps = new ArrayDeque<>(); int waited;
    BlockPos spawn; BoundingBox ark; final Map<AnthaAction, Integer> shots = new EnumMap<>(AnthaAction.class);
    String worldName; int outside; AnthaAction last; int actionAge; boolean look = true; boolean watchBolts; int bolts;

    void wait(int n, String name, Runnable r) { int[] c = {0}; steps.add(new Step(() -> ++c[0] >= n, n + 5, name, r)); }
    void until(BooleanSupplier b, int timeout, String name, Runnable r) { steps.add(new Step(b, timeout, name, r)); }
    MinecraftServer server() { return mc.getSingleplayerServer(); }
    ServerLevel world() { return server().getLevel(mc.level == null ? net.minecraft.world.level.Level.OVERWORLD : mc.level.dimension()); }
    ServerPlayer sp() { return server().getPlayerList().getPlayers().get(0); }
    void cmd(String c) { server().execute(() -> server().getCommands().performPrefixedCommand(server().createCommandSourceStack(), c)); }
    void on(Runnable r) { server().execute(() -> { try { r.run(); } catch (Throwable t) { LOG.error("server step", t); } }); }
    void shot(String n) { Screenshot.grab(mc.gameDirectory, n + ".png", mc.getMainRenderTarget(), /*? if >=26.1 {*//*1, *//*?}*/t -> {}); LOG.info("shot {}", n); }
    AnthaEntity antha() { if (mc.level == null) return null; for (Entity e : mc.level.entitiesForRendering()) if (e instanceof AnthaEntity a) return a; return null; }
    AnthaEntity serverAntha() { for (Entity e : world().getAllEntities()) if (e instanceof AnthaEntity a && a.isAlive()) return a; return null; }
    long count(Class<?> c) { long n = 0; for (Entity e : mc.level.entitiesForRendering()) if (c.isInstance(e)) n++; return n; }

    public void message(Component m, boolean overlay) { LOG.info("message{}: {}", overlay ? " (overlay)" : "", m.getString()); }
    public void endTick(Minecraft c) { mc = c; try { tick(); } catch (Throwable t) { LOG.error("driver", t); mc.stop(); } }

    int timeouts;
    float lastHealth; final Map<Float, Integer> hits = new TreeMap<>();
    int camTicks;
    boolean shotDone(AnthaEntity a) { if (++camTicks > 3) { camTicks = 0; return true; } return false; }

    void tick() {
        if (!started) {
            if (mc.screen instanceof AccessibilityOnboardingScreen) { mc.options.onboardAccessibility = false; mc.setScreen(new TitleScreen()); }
            if (mc.screen instanceof TitleScreen && mc.getOverlay() == null && ++tick > 20) {
                started = true; ignoreInput(); mc.options.pauseOnLostFocus = false; mc.options.renderDistance().set(12);
                switch (SCENARIO) { case "fight" -> plan(); case "entrance", "entrance_night", "eye" -> entrance(); case "looks" -> looks(); case "ark" -> arkLooks(); case "staff" -> staff(); case "staffs", "staff_nasnas" -> staffs(); case "abilities" -> abilities(); case "slayed" -> slayed(); case "kalkabot" -> kalkabot(); case "nests" -> nests(); case "miraj", "miraj_fight", "miraj_remains" -> miraj(); case "iram" -> iram(); case "iram_more" -> iramMore(); case "nasnas", "nasnas_last" -> nasnas(); case "ending", "ending_heart" -> ending(); default -> throw new IllegalArgumentException("No such check: " + SCENARIO); }
                String name = worldName = "check" + System.currentTimeMillis();
                mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SPECTATOR, /*? if >=26.1 {*//*new LevelSettings.DifficultySettings(Difficulty.HARD, false, false), true, *//*?} else {*/false, Difficulty.HARD, true, new GameRules(), /*?}*/WorldDataConfiguration.DEFAULT),
                        new WorldOptions(20261216L, true, false), WorldPresets::createNormalWorldDimensions/*? if >=1.21 {*/, mc.screen/*?}*/);
            }
            return;
        }
        if (mc.player == null || mc.level == null) {
            // A question on the way into the world would wait forever
            if (++outside == 400) { shot("outside_the_world"); LOG.error("stuck outside, at screen {} \"{}\"", mc.screen, mc.screen == null ? "" : mc.screen.getTitle().getString()); mc.stop(); }
            return;
        }
        outside = 0;
        float health = mc.player.getHealth(); if (health < lastHealth - 0.5F) hits.merge(Math.round((lastHealth - health) * 2) / 2F, 1, Integer::sum); lastHealth = health;
        AnthaEntity a = antha();
        if (a != null) {
            if (look && mc.player.isAlive()) {
                Vec3 d = a.position().add(0, a.getBbHeight() * 0.6, 0).subtract(mc.player.getEyePosition());
                mc.player.setYRot((float) (Mth.atan2(d.z, d.x) * 57.2957763671875) - 90F);
                mc.player.setXRot((float) -(Mth.atan2(d.y, d.horizontalDistance()) * 57.2957763671875));
            }
            if (a.getAction() != last) { last = a.getAction(); actionAge = 0; } else actionAge++;
            int at = switch (last) { case IDLE -> 12; case HOVER -> 60; case LAND -> 9; case PUNCH -> 6; case KICK -> 9; case WIND_UP -> 15; case CHARGE -> 3; case ROAR -> 18; default -> 999; };
            if (actionAge == at - 2 && shots.getOrDefault(last, 0) < 2) sideCamera(a);
            if (actionAge == at && shots.merge(last, 1, Integer::sum) <= 2) shot("action_" + last + "_" + shots.get(last));
        }
        if (look && mc.getCameraEntity() != mc.player && (a == null || actionAge > 0 && shotDone(a))) mc.setCameraEntity(mc.player);
        if (watchBolts && count(LightningBolt.class) > 0 && bolts++ == 2) shot("bolt");
        Step s = steps.peek();
        if (s == null) { mc.stop(); steps.add(new Step(() -> false, 99999, "end", () -> {})); return; }
        if (s.ready.getAsBoolean() || ++waited > s.timeout) {
            if (waited > s.timeout) { LOG.error("TIMEOUT {}", s.name); if (++timeouts >= 3) { LOG.error("GIVING UP"); LOG.info("ALL DONE"); steps.clear(); return; } } else LOG.info("step {}", s.name);
            waited = 0; steps.poll(); s.run.run();
        }
    }

    void ignoreInput() {
        long w = mc.getWindow()./*? if >=26.1 {*//*handle()*//*?} else {*/getWindow()/*?}*/;
        org.lwjgl.glfw.GLFW.glfwSetKeyCallback(w, null); org.lwjgl.glfw.GLFW.glfwSetCharModsCallback(w, null);
        org.lwjgl.glfw.GLFW.glfwSetMouseButtonCallback(w, null); org.lwjgl.glfw.GLFW.glfwSetScrollCallback(w, null);
        org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback(w, null);
        LOG.info("input ignored");
    }
    void sideCamera(AnthaEntity a) {
        var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, 0, 0, 0);
        Vec3 at = a.position().add(Vec3.directionFromRotation(0, a.yBodyRot + 40).scale(4.5)).add(0, 0.2, 0);
        Vec3 d = a.position().add(0, 1.4, 0).subtract(at.add(0, cam.getEyeHeight(), 0));
        float yaw = (float) (Mth.atan2(d.z, d.x) * 57.2957763671875) - 90F, pitch = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * 57.2957763671875);
        cam.moveTo(at.x, at.y, at.z, yaw, pitch); cam.setYHeadRot(yaw); cam.yHeadRotO = yaw;
        mc.setCameraEntity(cam);
    }

    void findArk() {
        ServerLevel w = world();
        var reg = w.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var entry = reg.getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.tsckey.dodo.Antha.id("ark"))).orElseThrow();
        long t = System.nanoTime();
        var found = w.getChunkSource().getGenerator().findNearestMapStructure(w, HolderSet.direct(entry), w.getSharedSpawnPos(), 100, false);
        LOG.info("locate: {} in {} ms, from {}", found == null ? null : found.getFirst(), (System.nanoTime() - t) / 1_000_000, w.getSharedSpawnPos());
        ChunkPos cp = new ChunkPos(found.getFirst());
        BoundingBox box = w.getChunk(cp.x, cp.z).getStartForStructure(entry.value()).getBoundingBox();
        int highest = -64; Map<String, Integer> blocks = new TreeMap<>();
        for (int x = box.minX(); x <= box.maxX(); x++) for (int z = box.minZ(); z <= box.maxZ(); z++) {
            w.getChunk(x >> 4, z >> 4);
            for (int y = box.minY(); y <= box.maxY() + 1; y++) {
                BlockState st = w.getBlockState(new BlockPos(x, y, z));
                if (!st.isAir()) blocks.merge(st.getBlock().toString(), 1, Integer::sum);
                if (st.is(ModBlocks.Antha_Spawn_Block)) spawn = new BlockPos(x, y, z);
            }
            int y = box.minY() - 1;
            while (y > -64 && (w.getBlockState(new BlockPos(x, y, z)).isAir() || w.getBlockState(new BlockPos(x, y, z)).is(BlockTags.LEAVES) || w.getBlockState(new BlockPos(x, y, z)).is(BlockTags.LOGS))) y--;
            highest = Math.max(highest, y);
        }
        ark = box;
        LOG.info("ark box {} biome {} clearance {} spawn block {} blocks {}", box, w.getBiome(spawn.atY(highest)).unwrapKey().orElseThrow().location(), box.minY() - highest, spawn, blocks);
        LOG.info("above spawn block: {}", w.getBlockState(spawn.above()));
    }

    void use(BlockPos p) { mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p).add(0, .5, 0), Direction.UP, p, false)); }
    void tp(double x, double y, double z, String rest) { cmd("tp @a " + x + " " + y + " " + z + " " + rest); }

    void plan() {
        wait(60, "joined", () -> { cmd("gamerule keepInventory true"); cmd("gamerule doWeatherCycle false"); cmd("weather clear"); cmd("time set 1000"); cmd("gamerule doDaylightCycle false"); on(this::findArk); });
        until(() -> ark != null && spawn != null, 3000, "ark found", () -> {
            boolean alongZ = ark.getZSpan() > ark.getXSpan();
            BlockPos c = ark.getCenter();
            if (alongZ) tp(ark.maxX() + 45, ark.maxY() + 12, c.getZ(), "90 18"); else tp(c.getX(), ark.maxY() + 12, ark.maxZ() + 45, "180 18");
        });
        wait(300, "ark side", () -> { mc.options.hideGui = true; });
        wait(3, "s", () -> { shot("ark_side"); BlockPos c = ark.getCenter(); tp(c.getX() + 35, ark.minY() - 45, c.getZ() + 60, "150 -20"); });
        wait(100, "ark below", () -> { shot("ark_below"); tp(spawn.getX() + .5, spawn.getY() + 14, spawn.getZ() + .5, "0 55"); });
        wait(60, "deck", () -> { shot("ark_deck"); mc.options.hideGui = false;
            tp(spawn.getX() + 3.5, spawn.getY() + 1, spawn.getZ() + .5, "90 30"); cmd("gamemode survival @a");
            for (String s : new String[]{"head diamond_helmet", "chest diamond_chestplate", "legs diamond_leggings", "feet diamond_boots"}) cmd("item replace entity @a armor." + s);
            cmd("effect give @a regeneration infinite 5 true"); cmd("attribute " + mc.player.getScoreboardName() + " generic.max_health base set 1000"); cmd("give @a antha:eye_of_antha 8"); cmd("give @a antha:antha_upgrade_smithing_template"); cmd("give @a antha:antha_head"); cmd("give @a antha:antha_staff"); cmd("give @a antha:antha_spawn_block");
            cmd("setblock " + (spawn.getX() + 3) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + 2) + " smithing_table"); });
        wait(30, "smithing", () -> use(spawn.offset(3, 1, 2)));
        wait(20, "smithing", () -> use(spawn.offset(3, 1, 2)));
        wait(15, "template", () -> on(() -> sp().containerMenu.getSlot(0).setByPlayer(new ItemStack(ModItems.Antha_Upgrade))));
        wait(8, "smithing empty icons", () -> { shot("smithing_1"); });
        wait(34, "smithing empty icons", () -> { shot("smithing_2"); on(() -> { sp().containerMenu.getSlot(1).setByPlayer(new ItemStack(Items.TRIDENT)); sp().containerMenu.getSlot(2).setByPlayer(new ItemStack(ModItems.Antha_Head)); }); });
        wait(10, "smithing result", () -> { shot("smithing_3"); LOG.info("smithing result {}", mc.player.containerMenu.getSlot(3).getItem()); on(() -> { for (int i = 0; i < 3; i++) sp().containerMenu.getSlot(i).setByPlayer(ItemStack.EMPTY); }); mc.player.closeContainer(); });
        wait(5, "clear table", () -> { cmd("setblock " + (spawn.getX() + 3) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + 2) + " air"); mc.player.getInventory().selected = 0; });
        wait(20, "summon", () -> { LOG.info("holding {}", mc.player.getMainHandItem()); use(spawn); });
        wait(4, "summon bolt", () -> { shot("summon"); LOG.info("eyes left {}", mc.player.getMainHandItem()); });
        until(() -> antha() != null, 60, "antha appeared", () -> LOG.info("bar/hover"));
        wait(100, "second eye", () -> use(spawn));
        until(() -> serverAntha() != null && !serverAntha().getFight().isEntering(), 250, "landed", () -> {});
        until(() -> shots.getOrDefault(AnthaAction.PUNCH, 0) >= 1 && shots.getOrDefault(AnthaAction.KICK, 0) >= 1, 1200, "phase 1 attacks", () -> { on(() -> serverAntha().setHealth(130)); watchBolts = false; });
        wait(75, "lightning watch", () -> watchBolts = true);
        wait(250, "goats", () -> { LOG.info("goats {} fire {}", count(AnthaGoatEntity.class), fires()); shot("phase2"); on(() -> serverAntha().setHealth(60)); });
        wait(80, "phase 3", () -> {});
        // Antha only charges from a distance, so keep going back to the open end of the deck.
        for (int i = 0; i < 6; i++) wait(60, "step back", () -> { Vec3 at = Vec3.atBottomCenterOf(spawn).add(Vec3.atLowerCornerOf(mc.level.getBlockState(spawn).getValue(net.tsckey.dodo.block.AnthaSpawnBlock.FACING).getNormal()).scale(12)); tp(at.x, at.y, at.z, ""); });
        until(() -> shots.getOrDefault(AnthaAction.WIND_UP, 0) >= 1, 800, "charge seen", () -> {});
        wait(200, "long phase 3", () -> tp(spawn.getX() + 3.5, spawn.getY() + 1, spawn.getZ() + .5, ""));
        wait(5, "back on deck", () -> { shot("phase3"); LOG.info("goats {} fire {}", count(AnthaGoatEntity.class), fires()); LOG.info("hits taken (hearts x2: times) {}", hits); cmd("gamemode creative @a"); });
        wait(3, "cheater", () -> {});
        wait(12, "cheater bound", () -> { shot("cheater_bound"); mc.player.getAbilities().flying = true; mc.player.onUpdateAbilities(); mc.player.setDeltaMovement(0, 1, 0); });
        wait(8, "tried to fly", () -> { shot("cheater_flying"); LOG.info("flying {} y {}", mc.player.getAbilities().flying, mc.player.getY() - spawn.getY()); });
        until(() -> !mc.player.isAlive(), 100, "cheater dead", () -> {});
        wait(15, "death screen", () -> { shot("cheater_dead"); cmd("gamemode survival @a"); });
        wait(10, "respawn", () -> mc.player.respawn());
        until(() -> mc.player.isAlive(), 100, "respawned", () -> { tp(spawn.getX() + 5.5, spawn.getY() + 1, spawn.getZ() + .5, "90 0"); cmd("effect give @a regeneration infinite 5 true"); });
        wait(40, "kill", () -> { LOG.info("antha still there: {} speed {}", serverAntha() != null, mc.player.getSpeed()); on(() -> serverAntha().hurt(world().damageSources().playerAttack(sp()), 100000)); });
        wait(12, "dying", () -> shot("dying"));
        wait(40, "drop", () -> { shot("drop"); on(() -> { int n = 0; for (Entity e : world().getAllEntities()) if (e instanceof ItemEntity i && i.getItem().is(ModItems.Antha_Head)) n += i.getItem().getCount(); LOG.info("heads on deck {} held {} goats {} fires {}", n, sp().getInventory().countItem(ModItems.Antha_Head), count(AnthaGoatEntity.class), fires()); });
            mc.player.getInventory().selected = 0; LOG.info("holding {}", mc.player.getMainHandItem()); tp(spawn.getX() + 2.5, spawn.getY() + 1, spawn.getZ() + .5, "90 60"); });
        wait(20, "resummon", () -> use(spawn));
        wait(40, "resummoned", () -> { LOG.info("resummoned {}", antha() != null); shot("resummon"); cmd("gamemode spectator @a"); tp(spawn.getX() + 200, spawn.getY(), spawn.getZ(), ""); });
        wait(260, "reset after leaving", () -> { cmd("gamemode survival @a"); tp(spawn.getX() + 4.5, spawn.getY() + 1, spawn.getZ() + .5, "90 20"); });
        wait(40, "reset", () -> { LOG.info("antha after leaving: {}", serverAntha()); int[] same = {0}; on(() -> { Map<String, Integer> now = new TreeMap<>(); for (BlockPos p : BlockPos.betweenClosed(ark.minX(), ark.minY(), ark.minZ(), ark.maxX(), ark.maxY(), ark.maxZ())) { BlockState st = world().getBlockState(p); if (!st.isAir()) now.merge(st.getBlock().toString(), 1, Integer::sum); } LOG.info("ark blocks after {}", now); }); shot("end"); });
        wait(20, "done", () -> LOG.info("ALL DONE"));
    }
    void cam(Vec3 at, Vec3 to) {
        var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, 0, 0, 0);
        double eye = cam.getEyeHeight(); Vec3 d = to.subtract(at);
        float yaw = (float) (Mth.atan2(d.z, d.x) * 57.2957763671875) - 90F, pitch = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * 57.2957763671875);
        cam.moveTo(at.x, at.y - eye, at.z, yaw, pitch); cam.setYHeadRot(yaw); cam.yHeadRotO = yaw; mc.setCameraEntity(cam);
    }
    void headShot(String n, double turn, double dist, double up) {
        wait(2, n, () -> { look = false; AnthaEntity a = antha(); Vec3 h = a.position().add(0, 2.35, 0); cam(h.add(Vec3.directionFromRotation(0, (float) (a.yBodyRot + turn)).scale(dist)).add(0, up, 0), h); });
        wait(3, n, () -> shot(n));
    }
    void creativeTabs() {
        CreativeModeTabs.tryRebuildTabContents(mc.player.connection.enabledFeatures(), false, mc.level.registryAccess());
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            if (tab.getType() != CreativeModeTab.Type.CATEGORY) continue;
            ItemStack before = ItemStack.EMPTY;
            for (ItemStack item : tab.getDisplayItems()) {
                if (item.getItem().getDescriptionId().contains(".antha.")) LOG.info("tab {}: {} after {}", tab.getDisplayName().getString(), item, before);
                before = item;
            }
        }
    }
    /** Across, up and towards the bow, measured from the spawn block. */
    Vec3 fromSpawn(double across, double up, double ahead) {
        Direction bow = world().getBlockState(spawn).getValue(net.tsckey.dodo.block.AnthaSpawnBlock.FACING), right = bow.getClockWise();
        return Vec3.atCenterOf(spawn).add(right.getStepX() * across + bow.getStepX() * ahead, up, right.getStepZ() * across + bow.getStepZ() * ahead);
    }
    void arkShot(String n, double[] at, double[] to) {
        wait(2, n, () -> { mc.setCameraEntity(mc.player); Vec3 p = fromSpawn(at[0], at[1], at[2]); tp(p.x, p.y, p.z, "0 0"); });
        wait(80, n, () -> cam(fromSpawn(at[0], at[1], at[2]), fromSpawn(to[0], to[1], to[2])));
        wait(70, n, () -> shot(n));
    }
    void arkLooks() {
        look = false;
        for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(60, "joined", () -> { mc.options.fov().set(60); mc.options.hideGui = true; cmd("gamerule doWeatherCycle false"); cmd("weather clear"); cmd("time set 3000"); cmd("gamerule doDaylightCycle false"); cmd("gamerule doMobSpawning false"); on(this::findArk); });
        until(() -> ark != null && spawn != null, 3000, "ark found", () -> {});
        double[] middle = {0, 0, 4};
        arkShot("ark_side", new double[]{-58, 8, 4}, middle);
        arkShot("ark_bow", new double[]{-26, 9, 66}, new double[]{0, 0, 26});
        arkShot("ark_front", new double[]{0, 5, 66}, new double[]{0, 2, 30});
        arkShot("ark_stern", new double[]{-34, 18, -48}, middle);
        arkShot("ark_below", new double[]{-36, -24, 40}, middle);
        arkShot("ark_deck", new double[]{0, 5, -21}, new double[]{0, 3, 20});
        arkShot("ark_deck_back", new double[]{0, 5, 20}, new double[]{0, 1, -20});
        wait(2, "survival", () -> { mc.setCameraEntity(mc.player); mc.options.hideGui = false; cmd("gamemode survival @a"); Vec3 p = fromSpawn(0, -0.5, -4); tp(p.x, p.y, p.z, "0 60"); cmd("item replace entity @a weapon.mainhand with stone 5"); });
        wait(40, "place", () -> { use(BlockPos.containing(fromSpawn(0, -1, -6))); LOG.info("holding right after placing: {}", mc.player.getMainHandItem()); });
        wait(10, "break", () -> { LOG.info("placed: {} holding {}", world().getBlockState(BlockPos.containing(fromSpawn(0, 0, -6))), mc.player.getMainHandItem()); shot("ark_protected"); mc.gameMode.startDestroyBlock(BlockPos.containing(fromSpawn(0, -1, -6)), Direction.UP); });
        for (int i = 0; i < 80; i++) wait(1, "mine", () -> mc.gameMode.continueDestroyBlock(BlockPos.containing(fromSpawn(0, -1, -6)), Direction.UP));
        wait(10, "snow", () -> { LOG.info("mined: server {} client {}", world().getBlockState(BlockPos.containing(fromSpawn(0, -1, -6))), mc.level.getBlockState(BlockPos.containing(fromSpawn(0, -1, -6)))); cmd("gamemode spectator @a"); cmd("weather rain"); mc.options.hideGui = true; });
        arkShot("ark_snowing", new double[]{-30, 12, 30}, middle);
        wait(600, "snowed", () -> on(this::findArk));
        wait(40, "night", () -> { cmd("weather clear"); cmd("time set 18000"); });
        arkShot("ark_night", new double[]{-26, 9, 66}, new double[]{0, 0, 26});
        wait(5, "done", () -> LOG.info("ARK DONE"));
    }
    void looks() {
        for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(60, "joined", () -> { cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear"); cmd("gamerule doMobSpawning false");
            cmd("fill -12 199 -12 12 199 12 snow_block"); cmd("gamemode survival @a"); tp(0.5, 200, 6.5, "180 0"); cmd("effect give @a resistance infinite 5 true"); });
        wait(60, "spawn", () -> { cmd("summon antha:antha 0.5 200 0.5 {NoAI:1b,Rotation:[0f,0f]}"); mc.options.hideGui = true; });
        wait(40, "antha", () -> LOG.info("antha {}", antha()));
        headShot("look_front", 0, 2.4, 0); headShot("look_side", 70, 2.6, .2); headShot("look_body", 25, 4.5, -.6);
        wait(2, "roar", () -> { on(() -> serverAntha().setAction(AnthaAction.ROAR)); });
        wait(16, "roar", () -> {}); headShot("look_roar", 25, 3.4, -.3);
        wait(2, "night", () -> cmd("time set 18000"));
        wait(30, "night", () -> {}); headShot("look_night", 15, 3.5, -.3);
        wait(2, "item", () -> { mc.setCameraEntity(mc.player); cmd("time set 6000"); cmd("kill @e[type=antha:antha]"); cmd("item replace entity @a weapon.mainhand with antha:antha_head"); cmd("summon item 0.5 200.5 4.2 {Item:{id:'antha:antha_head'," + COUNT + "},PickupDelay:32767}");
            cmd("setblock 1 201 3 stone"); cmd("setblock 2 201 3 stone"); cmd("summon item_frame 1 201 4 {Facing:3b,Item:{id:'antha:antha_head'," + COUNT + "}}"); mc.options.hideGui = false; tp(0.5, 200, 6.5, "180 10"); });
        wait(50, "held", () -> shot("item_held"));
        wait(3, "third", () -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
        wait(10, "third", () -> { shot("item_third"); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); mc.options.guiScale().set(4); mc.resizeDisplay(); mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); });
        wait(10, "gui", () -> { shot("item_gui"); creativeTabs(); LOG.info("LOOKS DONE"); });
        wait(10, "end", () -> {});
    }
    void view(net.minecraft.client.CameraType p) { mc.options.setCameraType(p); }
    void staff() {
        look = false;
        var first = net.minecraft.client.CameraType.FIRST_PERSON; var back = net.minecraft.client.CameraType.THIRD_PERSON_BACK; var front = net.minecraft.client.CameraType.THIRD_PERSON_FRONT;
        wait(60, "joined", () -> { cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear"); cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false");
            cmd("fill -12 199 -24 12 199 12 snow_block"); cmd("fill -4 199 -14 4 206 -14 stone"); cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 5 true"); tp(0.5, 200, 6.5, "180 0"); });
        wait(80, "held", () -> { cmd("give @a antha:antha_staff"); cmd("give @a antha:antha_staff"); mc.player.getInventory().selected = 0; });
        wait(30, "held", () -> shot("staff_held"));
        wait(1, "held", () -> view(front)); wait(10, "held", () -> { shot("staff_held_third"); view(first); });
        wait(5, "charge", () -> mc.options.keyUse.setDown(true));
        wait(20, "charge", () -> { shot("staff_charge"); view(front); }); wait(6, "charge", () -> { shot("staff_charge_third"); view(first); });
        wait(5, "throw", () -> mc.options.keyUse.setDown(false));
        wait(3, "throw", () -> shot("staff_thrown"));
        wait(25, "stuck", () -> { shot("staff_hit"); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof AnthaStaffProjectileEntity) LOG.info("thrown staff at {}", e.position()); LOG.info("hand after throw {} health {}", mc.player.getMainHandItem(), mc.player.getHealth()); });
        wait(5, "other slot", () -> { mc.player.getInventory().selected = 1; });
        for (int t : new int[]{2, 3, 5}) wait(t, "switch", () -> shot("staff_switch_" + t));
        for (var v : List.of(first, back)) {
            wait(40, "mode", () -> { tp(0.5, 200, 6.5, "180 -20"); cmd("item replace entity @a weapon.mainhand with antha:antha_staff" + RIPTIDE); cmd("weather rain"); view(v); });
            wait(60, "riptide charge", () -> mc.options.keyUse.setDown(true));
            wait(20, "riptide charge", () -> { shot("riptide_charge_" + v); mc.options.keyUse.setDown(false); });
            int[] age = {0};
            for (int t : new int[]{2, 2, 2, 3, 3, 4, 4, 4, 6}) wait(t, "twirl", () -> { age[0] += t; shot("twirl_" + v + "_" + age[0]); LOG.info("twirl {} riptide {} moved {}", age[0], mc.player.isAutoSpinAttack(), mc.player.position().subtract(0.5, 200, 6.5)); });
        }
        wait(20, "sneak", () -> { view(first); tp(0.5, 200, 6.5, "180 0"); mc.options.keyShift.setDown(true); });
        wait(20, "sneak use", () -> mc.options.keyUse.setDown(true)); wait(2, "sneak use", () -> mc.options.keyUse.setDown(false));
        wait(6, "mode", () -> { shot("staff_mode"); LOG.info("mode after sneak-use {}", net.tsckey.dodo.item.custom.AnthaStaff.getMode(mc.player.getMainHandItem())); mc.options.keyShift.setDown(false); });
        wait(10, "gui", () -> { mc.options.guiScale().set(4); mc.resizeDisplay(); mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); });
        wait(10, "gui", () -> { shot("staff_gui"); LOG.info("ALL DONE"); });
        wait(10, "end", () -> {});
    }
    double highest, launchedFrom;
    void bind(int dive, int mode) {
        var type = com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM;
        net.tsckey.dodo.item.client.StaffKeyMappings.DIVE.setKey(type.getOrCreate(dive)); net.tsckey.dodo.item.client.StaffKeyMappings.SWITCH_MODE.setKey(type.getOrCreate(mode));
        net.minecraft.client.KeyMapping.resetMapping();
    }
    /** The weakest launch, the strongest, a dive and the shadow of a thrown Nasnas Staff. */
    void abilities() {
        look = false;
        var back = net.minecraft.client.CameraType.THIRD_PERSON_BACK; var first = net.minecraft.client.CameraType.FIRST_PERSON;
        wait(60, "joined", () -> { cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear"); cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false");
            cmd("fill -12 199 -24 12 199 12 snow_block"); cmd("gamemode survival @a"); tp(0.5, 200, 6.5, "180 -90"); });
        for (String name : List.of("antha_staff", "miraj_staff", "nasnas_staff")) {
            wait(60, name, () -> { cmd("effect give @a instant_health 1 5 true"); tp(0.5, 200, 6.5, "180 -90"); cmd("item replace entity @a weapon.mainhand with antha:" + name + RIPTIDE); highest = 0; });
            wait(20, name, () -> mc.options.keyUse.setDown(true)); wait(15, name, () -> mc.options.keyUse.setDown(false));
            for (int i = 0; i < 40; i++) wait(1, name, () -> highest = Math.max(highest, mc.player.getY() - 200));
            wait(1, name, () -> { LOG.info("CHECK launch with {} reached {} blocks", name, Math.round(highest * 10) / 10.0); cmd("effect give @a slow_falling 3 0 true"); });
            until(() -> mc.player.onGround(), 400, "down", () -> cmd("effect clear @a"));
        }
        // One after another without landing, so the later ones start in a fall.
        wait(40, "again", () -> { cmd("effect give @a resistance infinite 5 true"); cmd("item replace entity @a weapon.mainhand with antha:miraj_staff" + RIPTIDE); tp(0.5, 200, 6.5, "180 -90"); });
        for (int n = 1; n <= 3; n++) {
            int launch = n;
            wait(launch == 1 ? 20 : 1, "again", () -> mc.options.keyUse.setDown(true));
            wait(15, "again", () -> { LOG.info("CHECK launch {} starts at speed {}", launch, mc.player.getDeltaMovement().y); launchedFrom = mc.player.getY(); highest = 0; mc.options.keyUse.setDown(false); });
            for (int i = 0; i < 30; i++) wait(1, "again", () -> highest = Math.max(highest, mc.player.getY() - launchedFrom));
            wait(1, "again", () -> LOG.info("CHECK launch {} gained {} blocks", launch, Math.round(highest * 10) / 10.0));
        }
        wait(1, "again", () -> cmd("effect give @a slow_falling 5 0 true"));
        until(() -> mc.player.onGround(), 400, "down", () -> cmd("effect clear @a"));
        wait(20, "dive", () -> { cmd("item replace entity @a weapon.mainhand with antha:miraj_staff" + RIPTIDE); tp(0.5, 200, 6.5, "180 -90"); cmd("effect give @a instant_health 1 5 true");
            cmd("summon husk 2 200 5 {NoAI:1b,Tags:[\"near\"]}"); cmd("summon husk 7.5 200 3.5 {NoAI:1b,Tags:[\"far\"]}"); });
        wait(20, "dive", () -> mc.options.keyUse.setDown(true)); wait(15, "dive", () -> { mc.options.keyUse.setDown(false); view(back); });
        wait(12, "dive", () -> { shot("ability_up"); LOG.info("CHECK before the dive: y {} health {}", mc.player.getY(), mc.player.getHealth()); mc.player.setXRot(90); mc.options.keyShift.setDown(true); });
        // With any other camera, the game wouldn't tell the server where the player is.
        wait(3, "dive", () -> { LOG.info("CHECK diving {} movement {}", net.tsckey.dodo.item.custom.StaffDive.isDiving(mc.player), mc.player.getDeltaMovement()); });
        wait(1, "dive", () -> shot("ability_dive")); wait(1, "dive", () -> shot("ability_dive_2"));
        until(() -> mc.player.onGround(), 60, "landed", () -> { mc.options.keyShift.setDown(false); LOG.info("CHECK landed at y {}", mc.player.getY()); });
        wait(3, "landed", () -> shot("ability_landed"));
        wait(10, "landed", () -> on(() -> { for (Entity e : world().getAllEntities()) if (e instanceof net.minecraft.world.entity.monster.Husk h) LOG.info("CHECK {} husk health {}", h.getTags(), h.getHealth()); LOG.info("CHECK player health after the dive {} fall distance {}", sp().getHealth(), sp().fallDistance); }));
        // Where they look, first by sneaking, which stays pressed, and then with a key of their own.
        var keys = new net.minecraft.client.KeyMapping[]{net.tsckey.dodo.item.client.StaffKeyMappings.DIVE, net.tsckey.dodo.item.client.StaffKeyMappings.SWITCH_MODE};
        for (boolean key : new boolean[]{false, true}) {
            String name = key ? "ability_key_dive" : "ability_sneak_dive";
            wait(10, name, () -> { if (key) bind(82, 71); cmd("kill @e[type=husk]"); cmd("item replace entity @a weapon.mainhand with antha:nasnas_staff" + RIPTIDE); tp(0.5, 200, 6.5, "180 -90"); view(back); });
            wait(30, name, () -> mc.options.keyUse.setDown(true)); wait(15, name, () -> mc.options.keyUse.setDown(false));
            wait(12, name, () -> { mc.player.setXRot(50); launchedFrom = mc.player.getZ(); if (key) keys[0].setDown(true); else mc.options.keyShift.setDown(true); LOG.info("CHECK {} from {}", name, mc.player.position()); });
            for (int i = 0; i < 6; i++) { int n = i; wait(1, name, () -> { if (n == 3) shot(name); Vec3 p = mc.player.position(); on(() -> LOG.info("CHECK {} diving {}, client at {}, server at {}", name, net.tsckey.dodo.item.custom.StaffDive.isDiving(sp()), p, sp().position())); }); }
            until(() -> mc.player.onGround(), 60, name, () -> { mc.options.keyShift.setDown(false); keys[0].setDown(false); LOG.info("CHECK {} landed at {}, {} blocks ahead", name, mc.player.position(), launchedFrom - mc.player.getZ()); });
            wait(10, name, () -> LOG.info("CHECK {} stands at {} with health {}", name, mc.player.position(), mc.player.getHealth()));
        }
        wait(5, "switch key", () -> { LOG.info("CHECK mode {}", net.tsckey.dodo.item.custom.AnthaStaff.getMode(mc.player.getMainHandItem())); net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(71)); });
        wait(10, "switch key", () -> { LOG.info("CHECK mode after the key {}", net.tsckey.dodo.item.custom.AnthaStaff.getMode(mc.player.getMainHandItem()));
            LOG.info("CHECK tooltip with keys {}", net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, mc.player.getMainHandItem()).stream().map(Component::getString).toList());
            mc.setScreen(new net.minecraft.client.gui.screens./*? if >=1.21 {*/options./*?}*/controls.KeyBindsScreen(null, mc.options)); });
        wait(5, "controls", () -> { for (var child : mc.screen.children()) if (child instanceof net.minecraft.client.gui.components.AbstractSelectionList<?> list) list.setScrollAmount(99999); });
        wait(5, "controls", () -> { shot("controls_bound"); bind(-1, -1); });
        wait(5, "controls", () -> { shot("controls_unbound"); mc.setScreen(null); });
        wait(10, "shadow", () -> { view(first); cmd("kill @e[type=husk]"); cmd("item replace entity @a weapon.mainhand with antha:nasnas_staff"); tp(0.5, 200, 6.5, "180 3"); });
        wait(30, "shadow", () -> { cmd("summon iron_golem 0.5 200 -1.5 {NoAI:1b}"); mc.options.keyUse.setDown(true); });
        wait(20, "shadow", () -> { cam(new Vec3(8.5, 203, 0.5), new Vec3(0.5, 201, -2.5)); mc.options.keyUse.setDown(false); });
        until(() -> count(net.tsckey.dodo.entity.custom.StaffShadowEntity.class) > 0, 60, "shadow", () -> shot("ability_shadow_0"));
        for (int i = 1; i <= 13; i++) { int n = i; wait(1, "shadow", () -> shot("ability_shadow_" + n)); }
        wait(10, "shadow", () -> on(() -> { for (Entity e : world().getAllEntities()) if (e instanceof net.minecraft.world.entity.animal.IronGolem g) LOG.info("CHECK golem health {} of 100, shadows left {}", g.getHealth(), count(net.tsckey.dodo.entity.custom.StaffShadowEntity.class)); }));
        wait(10, "tooltip", () -> { mc.setCameraEntity(mc.player); for (String n : List.of("antha_staff", "slayed_staff", "kalkabot_staff", "miraj_staff", "nasnas_staff")) cmd("give @a antha:" + n); });
        wait(20, "tooltip", () -> { for (ItemStack s : mc.player.getInventory().items) if (!s.isEmpty()) LOG.info("CHECK tooltip {}", net.minecraft.client.gui.screens.Screen.getTooltipFromItem(mc, s).stream().map(Component::getString).toList()); LOG.info("ALL DONE"); });
        wait(10, "end", () -> {});
    }
    /** Every staff variant: held, from the side, up close, thrown and in the inventory. */
    void staffs() {
        look = false;
        var first = net.minecraft.client.CameraType.FIRST_PERSON; var front = net.minecraft.client.CameraType.THIRD_PERSON_FRONT;
        List<String> names = SCENARIO.equals("staff_nasnas") ? List.of("nasnas_staff") : List.of("slayed_staff", "kalkabot_staff", "nasnas_staff", "miraj_staff");
        wait(60, "joined", () -> { cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear"); cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false");
            cmd("fill -12 199 -24 12 199 12 snow_block"); cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 5 true"); tp(0.5, 200, 6.5, "180 0"); });
        for (String name : names) {
            wait(5, name, () -> { cmd("item replace entity @a weapon.mainhand with antha:" + name); view(first); });
            wait(40, name, () -> { shot(name + "_first"); view(front); }); wait(10, name, () -> { shot(name + "_third"); view(first); mc.options.keyUse.setDown(true); });
            wait(20, name, () -> { shot(name + "_charge"); mc.options.keyUse.setDown(false); });
            wait(4, name, () -> shot(name + "_thrown"));
            wait(60, name, () -> LOG.info("{} back in hand: {}", name, mc.player.getMainHandItem()));
        }
        wait(5, "close", () -> { cmd("gamemode spectator @a"); mc.options.hideGui = true; });
        for (int i = 0; i < names.size(); i++) { int x = 40 * i; String name = names.get(i);
            wait(5, name, () -> tp(x + .9, 252.1 - 1.62, 2.4, "160 0"));
            wait(30, name, () -> cmd("summon item_display " + x + " 250 0 {item:{id:\"antha:" + name + "\"," + COUNT + "},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[2f,2f,2f]},brightness:{sky:15,block:0}}"));
            wait(20, name, () -> shot(name + "_close"));
            wait(5, name, () -> tp(x - 1.7, 252.4 - 1.62, 1.8, "223 5")); wait(20, name, () -> shot(name + "_corner"));
            wait(5, name, () -> tp(x + 6.2, 250 - 1.62, 0, "90 0")); wait(20, name, () -> shot(name + "_side"));
        }
        wait(5, "gui", () -> { mc.options.hideGui = false; cmd("gamemode survival @a"); tp(0.5, 200, 6.5, "180 0"); for (String name : names) cmd("give @a antha:" + name); });
        wait(30, "gui", () -> { mc.options.guiScale().set(4); mc.resizeDisplay(); mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)); });
        wait(10, "gui", () -> { shot("staffs_gui"); LOG.info("ALL DONE"); });
        wait(10, "end", () -> {});
    }
    SlayedEntity slayedBoss() { return antha() instanceof SlayedEntity s ? s : null; }
    /** Finds the nearest arena in the Nether and checks that his seal is there. */
    void findArena() {
        ServerLevel w = server().getLevel(net.minecraft.world.level.Level.NETHER);
        var entry = w.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.tsckey.dodo.Antha.id("slayed_arena"))).orElseThrow();
        long t = System.nanoTime();
        var found = w.getChunkSource().getGenerator().findNearestMapStructure(w, HolderSet.direct(entry), BlockPos.ZERO, 100, false);
        LOG.info("locate arena: {} in {} ms", found == null ? null : found.getFirst(), (System.nanoTime() - t) / 1_000_000);
        ChunkPos cp = new ChunkPos(found.getFirst());
        BoundingBox box = w.getChunk(cp.x, cp.z).getStartForStructure(entry.value()).getBoundingBox();
        BlockPos middle = box.getCenter().atY(box.minY() + net.tsckey.dodo.world.SlayedArenaStructure.FLOOR - 1);
        LOG.info("arena {} middle {} is {} in {}", box, middle, w.getBlockState(middle).getBlock(), w.getBiome(middle).unwrapKey().orElseThrow().location());
        spawn = middle; ark = box;
    }
    void nether(double x, double y, double z, String rest) { cmd("execute in minecraft:the_nether run tp @a " + (spawn.getX() + .5 + x) + " " + (spawn.getY() + 1 + y) + " " + (spawn.getZ() + .5 + z) + " " + rest); }
    void arenaCam(double x, double y, double z, double tx, double ty, double tz) { Vec3 o = Vec3.atBottomCenterOf(spawn.above()); cam(o.add(x, y, z), o.add(tx, ty, tz)); }
    /** Looks at him from a direction measured from where he faces. */
    void bossCam(double turn, double dist, double up) { SlayedEntity a = slayedBoss(); Vec3 m = a.position().add(0, 2.2, 0); cam(m.add(Vec3.directionFromRotation(0, (float) (a.yBodyRot + turn)).scale(dist)).add(0, up, 0), m); }
    /** Waits until he does something, then takes pictures at these ages of it. */
    void catchAction(AnthaAction wanted, double turn, double dist, double up, int... ages) {
        until(() -> slayedBoss() != null && slayedBoss().getAction() == wanted, 900, wanted.name(), () -> { mc.options.hideGui = true; on(() -> { sp().clearFire(); sp().setHealth(sp().getMaxHealth()); }); slayedCam(wanted, turn, dist, up); });
        int before = 0;
        for (int age : ages) { wait(Math.max(1, age - before), wanted.name(), () -> { if (slayedBoss() != null) { LOG.info("{} at {}: doing {}, player {} blocks away", wanted, age, slayedBoss().getAction(), slayedBoss().distanceTo(mc.player)); } shot("s_" + wanted.name().toLowerCase(Locale.ROOT) + "_" + age); slayedCam(wanted, turn, dist, up); }); before = age; }
        wait(1, wanted.name(), () -> { mc.setCameraEntity(mc.player); view(net.minecraft.client.CameraType.FIRST_PERSON); });
    }
    /** Away from the player's own eyes their game doesn't move them, so being pulled is filmed from behind them. */
    void slayedCam(AnthaAction wanted, double turn, double dist, double up) {
        if (wanted == AnthaAction.PULL || wanted == AnthaAction.HOLD) { mc.setCameraEntity(mc.player); view(net.minecraft.client.CameraType.THIRD_PERSON_BACK); } else bossCam(turn, dist, up);
    }
    void slayed() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(60, "joined", () -> { mc.options.fov().set(70); cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false"); cmd("gamerule keepInventory true"); on(this::findArena); });
        until(() -> spawn != null, 3000, "arena", () -> nether(0, 8, 15, "180 20"));
        wait(400, "loaded", () -> { mc.options.hideGui = true; arenaCam(0, 11, 21, 0, 1, 0); });
        wait(5, "arena", () -> { shot("s_arena"); arenaCam(-19, 7, 6, 0, 1, 0); });
        wait(5, "arena", () -> { shot("s_arena_side"); arenaCam(1.2, 1.9, 7.5, 0, 1.9, 0); });
        wait(5, "chained", () -> { shot("s_chained"); arenaCam(0.9, 2.4, 4.2, 0, 2.6, 0); });
        wait(5, "chained", () -> { shot("s_face"); arenaCam(5.5, 2.5, -4.5, 0, 1.8, 0); });
        wait(5, "chained", () -> { shot("s_chained_back"); mc.setCameraEntity(mc.player); mc.options.hideGui = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 2 true"); cmd("effect give @a regeneration infinite 3 true"); cmd("effect give @a fire_resistance infinite 0 true");
            cmd("give @a antha:antha_core 2"); nether(0.6, 0, 4.2, "180 -10"); });
        wait(50, "core", () -> { shot("s_player"); LOG.info("core in hand {}", mc.player.getMainHandItem()); mc.gameMode.interact(mc.player, slayedBoss(), InteractionHand.MAIN_HAND); });
        until(() -> slayedBoss().getAction() == AnthaAction.BREAK_FREE, 40, "waking", () -> { LOG.info("core left {}", mc.player.getMainHandItem()); nether(0, 0, 7, "180 -8"); });
        wait(26, "title", () -> { shot("s_title"); cmd("execute as @a run attribute @s minecraft:generic.max_health base set 1000"); bossCam(25, 8, 0); });
        for (int t : new int[]{6, 4, 6, 12}) wait(t, "waking", () -> { shot("s_wake_" + mc.level.getGameTime() % 1000); });
        wait(1, "phase 1", () -> { mc.setCameraEntity(mc.player); nether(0, 0, 10, "180 -5"); });
        until(() -> slayedBoss().getAction() == AnthaAction.IDLE, 60, "walks", () -> bossCam(35, 7, 0));
        wait(12, "walks", () -> shot("s_walk"));
        catchAction(AnthaAction.CHARGE, 60, 8, 0.5, 2, 5);
        catchAction(AnthaAction.PUNCH, 50, 6, 0, 6);
        catchAction(AnthaAction.KICK, 60, 6, 0, 9);
        wait(1, "burning", () -> { LOG.info("burning {} hits so far {}", mc.player.isOnFire(), hits); on(() -> serverAntha().setHealth(190)); });
        catchAction(AnthaAction.ROAR, 20, 7, 0, 16);
        wait(5, "goats", () -> { mc.setCameraEntity(mc.player); nether(0, 0, 13, "150 8"); on(() -> serverAntha().moveTo(spawn.getX() + .5, spawn.getY() + 1, spawn.getZ() + .5)); });
        catchAction(AnthaAction.PULL, 75, 12, 2, 6, 11, 14, 18, 24);
        catchAction(AnthaAction.HOLD, 70, 7, 0, 6, 20, 34);
        wait(20, "goat", () -> { mc.setCameraEntity(mc.player); mc.options.hideGui = false; LOG.info("goats {} hits {}", count(DevilGoatEntity.class), hits); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof DevilGoatEntity g) { Vec3 c = g.position().add(0, .8, 0); cam(c.add(Vec3.directionFromRotation(0, g.yBodyRot + 40).scale(3)).add(0, .6, 0), c); break; } });
        wait(3, "goat", () -> shot("s_goat"));
        until(() -> mc.player.hasEffect(net.minecraft.world.effect.MobEffects.WITHER), 1200, "withered", () -> LOG.info("wither level {}", mc.player.getEffect(net.minecraft.world.effect.MobEffects.WITHER).getAmplifier() + 1));
        wait(5, "phase 3", () -> { mc.setCameraEntity(mc.player); on(() -> serverAntha().setHealth(90)); });
        wait(80, "far", () -> { nether(0, 0, 13, "180 0"); on(() -> serverAntha().moveTo(spawn.getX() + .5, spawn.getY() + 1, spawn.getZ() + .5)); });
        catchAction(AnthaAction.AIM, 40, 8, 1, 20);
        catchAction(AnthaAction.LOCK, 40, 8, 1, 6);
        catchAction(AnthaAction.BEAM, 40, 8, 1, 3, 8);
        wait(5, "again", () -> { mc.setCameraEntity(mc.player); mc.options.hideGui = false; look = true; LOG.info("hits {}", hits); });
        until(() -> slayedBoss().getAction() == AnthaAction.AIM, 900, "aim", () -> {});
        wait(22, "aim", () -> shot("s_aimed_at_player"));
        until(() -> slayedBoss().getAction() == AnthaAction.BEAM, 100, "beam", () -> {});
        wait(3, "beam", () -> shot("s_beam_at_player"));
        wait(10, "beaten", () -> { look = false; mc.options.hideGui = true; cmd("clear @a"); cmd("give @a antha:antha_staff"); cmd("execute as @e[type=antha:slayed] at @s run tp @s " + (spawn.getX() + .5) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + .5)); cmd("kill @e[type=antha:slayed]"); arenaCam(6, 2.5, 5, 0, 1.2, 0); });
        until(() -> body() != null, 40, "falls", () -> {});
        for (int t : new int[]{4, 7, 6, 5, 5, 12}) wait(t, "falls", () -> shot("s_fall_" + body().tickCount));
        wait(2, "lies", () -> { Vec3 f = Vec3.directionFromRotation(0, body().getYRot()), c = body().position(); cam(c.add(f.yRot(1.2F).scale(4.2)).add(0, 1.6, 0), c.add(0, .3, 0)); });
        wait(5, "lies", () -> { shot("s_lies_side"); Vec3 f = Vec3.directionFromRotation(0, body().getYRot()), c = body().position(); cam(c.add(f.scale(4)).add(0, 2.2, 0), c.add(0, .3, 0)); });
        wait(5, "lies", () -> { shot("s_lies_front"); mc.setCameraEntity(mc.player); mc.options.hideGui = false; nether(1.6, 0, 2.6, "150 25"); });
        wait(10, "hint", () -> { mc.player.getInventory().selected = 4; mc.gameMode.interact(mc.player, body(), InteractionHand.MAIN_HAND); });
        wait(10, "hint", () -> { shot("s_hint"); LOG.info("lying {} pointing at {}", body().isLying(), mc.hitResult.getType()); mc.player.getInventory().selected = 0; });
        wait(10, "absorb", () -> { LOG.info("holding {}", mc.player.getMainHandItem()); mc.gameMode.interact(mc.player, body(), InteractionHand.MAIN_HAND); mc.options.hideGui = true; Vec3 c = body().position(); cam(c.add(4.5, 2.2, 4), c.add(0, 1.5, 0)); });
        until(() -> body().isAbsorbed(), 40, "absorb", () -> LOG.info("left in hand {}", mc.player.getMainHandItem()));
        for (int t : new int[]{12, 18, 15, 15, 10, 9, 4, 8}) wait(t, "absorb", () -> shot("s_absorb_" + (int) body().getAbsorbTime(0)));
        until(() -> body() == null, 60, "dropped", () -> {});
        wait(8, "dropped", () -> { shot("s_dropped"); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof ItemEntity i) LOG.info("dropped {}", i.getItem()); mc.setCameraEntity(mc.player); nether(0, 0, .4, "180 0"); });
        wait(40, "upgraded", () -> { LOG.info("picked up {}", mc.player.getMainHandItem()); nether(8, 0, 6, "90 -12"); cmd("execute in minecraft:the_nether run summon husk " + (spawn.getX() - 6) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + 6.5) + " {NoAI:1b}"); arenaCam(1, 2.5, -1, 0, 2, 6); });
        wait(10, "throw", () -> { sp().getMainHandItem(); on(() -> { ItemStack staff = sp().getMainHandItem(); LOG.info("throwing {}", staff); sp().startUsingItem(InteractionHand.MAIN_HAND); staff.releaseUsing(sp().serverLevel(), sp(), 71980); sp().stopUsingItem(); }); });
        for (int t : new int[]{3, 2, 2, 2, 4}) wait(t, "throw", () -> shot("s_throw_" + mc.level.getGameTime() % 1000));
        wait(40, "back", () -> { LOG.info("back in hand {}", mc.player.getMainHandItem()); LOG.info("ALL DONE"); });
        wait(10, "end", () -> {});
    }
    SlayedBodyEntity body() { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof SlayedBodyEntity b) return b; return null; }
    KalkabotEntity kal() { return antha() instanceof KalkabotEntity k ? k : null; }
    BossBodyEntity anyBody() { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof BossBodyEntity b) return b; return null; }
    Vec3 way = Vec3.ZERO; double wayLength;
    /** Finds the nearest nest and checks that its way leads to the streets of the city. */
    void findNest() {
        ServerLevel w = world();
        var entry = w.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.tsckey.dodo.Antha.id("kalkabot_nest"))).orElseThrow();
        long t = System.nanoTime();
        var found = w.getChunkSource().getGenerator().findNearestMapStructure(w, HolderSet.direct(entry), BlockPos.ZERO, 100, false);
        LOG.info("locate nest: {} in {} ms", found == null ? null : found.getFirst(), (System.nanoTime() - t) / 1_000_000);
        ChunkPos cp = new ChunkPos(found.getFirst());
        var pieces = w.getChunk(cp.x, cp.z).getStartForStructure(entry.value()).getPieces();
        BoundingBox box = pieces.get(0).getBoundingBox();
        BlockPos middle = box.getCenter().atY(box.minY() + net.tsckey.dodo.world.KalkabotNestStructure.FLOOR - 1);
        CompoundTagReader tunnel = new CompoundTagReader(pieces.get(1).createTag(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(w)));
        BlockPos city = tunnel.city();
        way = Vec3.atLowerCornerOf(city.subtract(middle.above())).normalize(); wayLength = Math.sqrt(city.distSqr(middle.above()));
        LOG.info("nest {} middle {} is {} way out {} long {}", box, middle, w.getBlockState(middle).getBlock(), way, wayLength);
        for (int d = 18; d < wayLength + 12; d += 2) {
            BlockPos at = middle.above().offset((int) Math.round(way.x * d), 0, (int) Math.round(way.z * d)); StringBuilder s = new StringBuilder();
            for (int y = -3; y <= 5; y++) s.append(y).append('=').append(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(w.getBlockState(at.above(y)).getBlock()).getPath()).append(' ');
            LOG.info("way at {}: {}", d, s);
        }
        var streets = new java.util.TreeMap<Integer, Integer>();
        for (int dx = -24; dx <= 24; dx++) for (int dz = -24; dz <= 24; dz++) { BlockPos at = city.offset(dx, 0, dz); if (box.isInside(at)) continue;
            for (int y = -4; y <= 8; y++) if (w.getBlockState(at.above(y - 1)).isSolid() && w.getBlockState(at.above(y)).isAir() && w.getBlockState(at.above(y + 1)).isAir() && w.getBlockState(at.above(y + 2)).isAir()) { streets.merge(y, 1, Integer::sum); break; } }
        LOG.info("ground of the city over the floor of the way: {}", streets);
        spawn = middle; ark = box;
    }
    /** Walks from the nests of other cities without drops that one could not climb again, and tells how far one gets and how high the ground is there. */
    boolean surveyed;
    void survey() {
        ServerLevel w = world();
        var entry = w.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.tsckey.dodo.Antha.id("kalkabot_nest"))).orElseThrow();
        for (BlockPos from : new BlockPos[]{BlockPos.ZERO, new BlockPos(6000, 0, 6000), new BlockPos(-9000, 0, 0), new BlockPos(4000, 0, 0), new BlockPos(-4000, 0, 0), new BlockPos(0, 0, -4000), new BlockPos(0, 0, 5000), new BlockPos(-5000, 0, 5000)}) {
            var found = w.getChunkSource().getGenerator().findNearestMapStructure(w, HolderSet.direct(entry), from, 100, false);
            if (found == null) { LOG.info("survey {}: no nest", from); continue; }
            ChunkPos cp = new ChunkPos(found.getFirst());
            BoundingBox box = w.getChunk(cp.x, cp.z).getStartForStructure(entry.value()).getPieces().get(0).getBoundingBox();
            BlockPos start = box.getCenter().atY(box.minY() + net.tsckey.dodo.world.KalkabotNestStructure.FLOOR).offset(2, 0, 0);
            var seen = new java.util.HashSet<BlockPos>(); var todo = new java.util.ArrayDeque<BlockPos>(); var heights = new java.util.TreeMap<Integer, Integer>(); int outside = 0;
            todo.add(start); seen.add(start);
            while (!todo.isEmpty() && outside < 4000) {
                BlockPos at = todo.poll();
                if (!box.isInside(at)) { outside++; heights.merge(at.getY() - start.getY(), 1, Integer::sum); }
                for (Direction d : Direction.Plane.HORIZONTAL) for (int y = 1; y >= -1; y--) {
                    BlockPos to = at.relative(d).above(y);
                    if (Math.abs(to.getX() - start.getX()) > 70 || Math.abs(to.getZ() - start.getZ()) > 70) continue;
                    if (!w.getBlockState(to.below()).getCollisionShape(w, to.below()).isEmpty() && w.getBlockState(to).getCollisionShape(w, to).isEmpty() && w.getBlockState(to.above()).getCollisionShape(w, to.above()).isEmpty()) { if (seen.add(to)) todo.add(to); break; }
                }
            }
            LOG.info("survey nest at {}: {} places reached outside, heights {}", start, outside, heights);
        }
        surveyed = true;
    }
    record CompoundTagReader(net.minecraft.nbt.CompoundTag tag) { BlockPos city() { return BlockPos.of(tag.getLong("City")); } }
    void nest(double x, double y, double z, String rest) { tp(spawn.getX() + .5 + x, spawn.getY() + 1 + y, spawn.getZ() + .5 + z, rest); }
    /** Looks at him from a direction measured from where he faces, or from below if he hangs somewhere. */
    void kalCam(double turn, double dist, double up) {
        KalkabotEntity k = kal(); if (k == null) return; Vec3 m = k.getCenter();
        if (k.getSurface() == Direction.UP) { cam(m.add(Vec3.directionFromRotation(0, (float) (k.yBodyRot + turn)).scale(dist)).add(0, up, 0), m); return; }
        Vec3 n = Vec3.atLowerCornerOf(k.getSurface().getNormal()); Vec3 in = Vec3.atBottomCenterOf(spawn).add(0, 3, 0).subtract(m).normalize();
        cam(m.add(n.scale(dist * .8)).add(in.scale(dist * .5)).add(n.cross(new Vec3(0, 1, 0)).scale(2)), m);
    }
    void heal() { mc.options.hideGui = true; on(() -> { sp().removeEffect(net.minecraft.world.effect.MobEffects.POISON); sp().setHealth(sp().getMaxHealth()); }); }
    void catchKal(AnthaAction wanted, double turn, double dist, double up, int... ages) {
        until(() -> kal() != null && kal().getAction() == wanted, 900, wanted.name(), () -> { heal(); kalCam(turn, dist, up); });
        int before = 0;
        for (int age : ages) { wait(Math.max(1, age - before), wanted.name(), () -> { if (kal() != null) { LOG.info("{} at {}: doing {} on {}, player {} blocks away", wanted, age, kal().getAction(), kal().getSurface(), kal().distanceTo(mc.player)); } shot("k_" + wanted.name().toLowerCase(Locale.ROOT) + "_" + age); kalCam(turn, dist, up); }); before = age; }
        wait(1, wanted.name(), () -> mc.setCameraEntity(mc.player));
    }
    void perched(Direction.Axis axis, String name) {
        until(() -> kal() != null && kal().getSurface() != Direction.UP && (kal().getSurface().getAxis().isVertical() == axis.isVertical()) && kal().getAction() == AnthaAction.SPIT, 1500, name, () -> { heal(); kalCam(0, 8, 0); });
        for (int age : new int[]{5, 3, 3}) wait(age, name, () -> { LOG.info("{}: {} on {}", name, kal().getAction(), kal().getSurface()); shot("k_" + name + "_" + mc.level.getGameTime() % 1000); });
        wait(1, name, () -> mc.setCameraEntity(mc.player));
    }
    void throwStaff() { on(() -> { ItemStack staff = sp().getMainHandItem(); LOG.info("throwing {}", staff); sp().startUsingItem(InteractionHand.MAIN_HAND); staff.releaseUsing(sp().serverLevel(), sp(), 71980); sp().stopUsingItem(); }); }
    void nests() { wait(60, "joined", () -> on(this::survey)); until(() -> surveyed, 6000, "survey", () -> LOG.info("ALL DONE")); wait(5, "end", () -> {}); }
    void kalkabot() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(60, "joined", () -> { mc.options.fov().set(70); mc.options.gamma().set(0.5); cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false"); cmd("gamerule keepInventory true"); on(this::findNest); });
        until(() -> spawn != null, 6000, "nest", () -> nest(0, 6, 8, "180 20"));
        wait(400, "loaded", () -> { mc.options.hideGui = true; arenaCam(way.x * -17, 5, way.z * -17, way.x * 10, 2, way.z * 10); });
        wait(5, "nest", () -> { shot("k_nest"); arenaCam(way.z * 13, 9, way.x * -13, 0, 1, 0); });
        wait(5, "nest", () -> { shot("k_nest_above"); arenaCam(0, 1.8, 3, way.z * 16, 10, way.x * -16); });
        wait(5, "nest", () -> { shot("k_nest_ceiling"); arenaCam(4.5, 2.2, 4, 0, 1.4, 0); });
        wait(5, "shell", () -> { shot("k_shell"); arenaCam(way.x * 10, 1.8, way.z * 10, way.x * 25, 1.6, way.z * 25); });
        wait(5, "way out", () -> { shot("k_way_out"); arenaCam(way.x * (wayLength + 5), 2.2, way.z * (wayLength + 5), way.x * 20, 1.2, way.z * 20); });
        wait(5, "way in", () -> { shot("k_way_in"); cmd("effect give @a night_vision infinite 0 true"); arenaCam(way.x * (wayLength + 14), 8, way.z * (wayLength + 14), way.x * 20, 1.2, way.z * 20); });
        wait(20, "way in", () -> { shot("k_way_in_bright"); cmd("effect clear @a night_vision"); mc.setCameraEntity(mc.player); mc.options.hideGui = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 2 true"); cmd("effect give @a regeneration infinite 3 true");
            cmd("give @a antha:slayed_staff"); nest(0, 0, 6, "180 0"); });
        wait(40, "hand", () -> { mc.player.getInventory().selected = 5; mc.gameMode.interact(mc.player, kal(), InteractionHand.MAIN_HAND); });
        wait(5, "hint", () -> { shot("k_hint"); mc.player.getInventory().selected = 0; });
        wait(10, "crack", () -> throwStaff());
        until(() -> kal().getAction() == AnthaAction.HATCH, 60, "hatching", () -> {});
        wait(12, "title", () -> shot("k_title")); wait(10, "title", () -> shot("k_title_later"));
        wait(2, "hatch", () -> { mc.options.hideGui = true; arenaCam(4.5, 2.6, 5, 0, 1.4, 0); cmd("execute as @a run attribute @s minecraft:generic.max_health base set 1000"); });
        for (int t : new int[]{4, 5, 4, 4, 5, 6}) wait(t, "hatch", () -> shot("k_hatch_" + mc.level.getGameTime() % 1000));
        wait(1, "phase 1", () -> { mc.setCameraEntity(mc.player); LOG.info("staff back in hand {}", mc.player.getMainHandItem()); nest(0, 0, 10, "180 0"); });
        catchKal(AnthaAction.WIND_UP, 60, 7, 1, 10);
        catchKal(AnthaAction.LEAP, 70, 8, 1, 3, 6);
        catchKal(AnthaAction.HOLD, 60, 6, 1, 6, 20, 40);
        until(() -> kal().getAction() == AnthaAction.IDLE, 100, "own view", () -> { look = true; nest(way.x * 12, 0, way.z * 12, "0 0"); });
        wait(130, "own view", () -> { hits.clear(); Vec3 k = kal().position().subtract(Vec3.atBottomCenterOf(spawn)).multiply(1, 0, 1).normalize(); nest(k.x * -8, 0, k.z * -8, "0 0"); });
        until(() -> kal().getAction() == AnthaAction.HOLD, 300, "own view", () -> {});
        for (int t : new int[]{5, 15, 20, 15}) wait(t, "own view", () -> { shot("k_pinned_" + kal().getAction() + mc.level.getGameTime() % 1000); LOG.info("{} from {} blocks", kal().getAction(), kal().distanceTo(mc.player)); });
        wait(20, "own view", () -> look = false);
        wait(1, "walks", () -> LOG.info("hits after a pounce {} poison {}", hits, mc.player.getEffect(net.minecraft.world.effect.MobEffects.POISON)));
        until(() -> kal().getAction() == AnthaAction.IDLE, 100, "walks", () -> nest(way.x * -14, 0, way.z * -14, "0 0"));
        wait(14, "walks", () -> kalCam(40, 7, 1));
        wait(4, "walks", () -> shot("k_walk"));
        catchKal(AnthaAction.PUNCH, 60, 6, 0.5, 4, 8);
        wait(10, "spawn", () -> { LOG.info("spawn {}", count(KalkabotSpawnEntity.class)); mc.options.hideGui = false; look = true; });
        wait(10, "seen", () -> { shot("k_seen"); look = false; for (Entity e : mc.level.entitiesForRendering()) if (e instanceof KalkabotSpawnEntity g) { Vec3 c = g.position().add(0, .3, 0); cam(c.add(Vec3.directionFromRotation(0, g.yBodyRot + 35).scale(2.2)).add(0, .7, 0), c); break; } });
        wait(3, "spawn", () -> { shot("k_spawn"); mc.setCameraEntity(mc.player); LOG.info("hits {}", hits); on(() -> serverAntha().setHealth(serverAntha().getMaxHealth() / 2)); });
        catchKal(AnthaAction.ROAR, 25, 7, 0.5, 16);
        wait(5, "phase 2", () -> nest(way.x * -8, 0, way.z * -8, "0 0"));
        perched(Direction.Axis.X, "wall");
        perched(Direction.Axis.Y, "ceiling");
        until(() -> count(ToxinEntity.class) > 0, 600, "toxin", () -> { mc.options.hideGui = false; look = true; });
        wait(3, "toxin", () -> { shot("k_toxin"); });
        wait(6, "toxin", () -> { shot("k_toxin_later"); });
        until(() -> kal().getAction() == AnthaAction.LEAP, 200, "jump", () -> {});
        wait(5, "jump", () -> { shot("k_jump_seen"); });
        until(() -> kal().getSurface() == Direction.UP && kal().getAction() == AnthaAction.IDLE, 900, "floor", () -> { look = false; heal(); kalCam(45, 7, 1); });
        wait(4, "floor", () -> { shot("k_floor"); mc.setCameraEntity(mc.player); LOG.info("hits {} poison {}", hits, mc.player.getEffect(net.minecraft.world.effect.MobEffects.POISON)); });
        until(() -> kal().getSurface().getAxis().isHorizontal() && kal().getAction() == AnthaAction.SPIT, 900, "beaten", () -> { cmd("clear @a"); cmd("give @a antha:slayed_staff"); cmd("effect clear @a poison"); Vec3 m = kal().getCenter(), n = Vec3.atLowerCornerOf(kal().getSurface().getNormal()); cmd("kill @e[type=antha:kalkabot]"); cam(m.add(n.scale(8)).add(n.cross(new Vec3(0, 1, 0)).scale(4)).add(0, -1, 0), m.add(0, -2, 0)); mc.options.hideGui = true; });
        until(() -> anyBody() != null, 40, "falls", () -> { Vec3 c = anyBody().position(); LOG.info("body starts {} over the floor", c.y - spawn.getY() - 1); cam(Vec3.atBottomCenterOf(spawn).add(0, 5, 0), c.add(0, -2, 0)); });
        for (int t : new int[]{3, 4, 4, 4, 5, 6, 12}) wait(t, "falls", () -> shot("k_fall_" + anyBody().tickCount));
        until(() -> anyBody().isLying(), 200, "lies", () -> { Vec3 c = anyBody().position(), f = Vec3.atBottomCenterOf(spawn.above()).subtract(c).multiply(1, 0, 1).normalize(); cam(c.add(f.scale(4.5)).add(0, 2.2, 0), c.add(0, .5, 0)); });
        wait(5, "lies", () -> { shot("k_lies"); LOG.info("body at {} over the floor", anyBody().getY() - spawn.getY() - 1); Vec3 c = anyBody().position(), f = Vec3.atBottomCenterOf(spawn.above()).subtract(c).multiply(1, 0, 1).normalize().scale(2.4); tp(c.x + f.x, spawn.getY() + 1, c.z + f.z, "0 0"); });
        wait(15, "absorb", () -> { LOG.info("holding {}", mc.player.getMainHandItem()); mc.gameMode.interact(mc.player, anyBody(), InteractionHand.MAIN_HAND); Vec3 c = anyBody().position(), f = Vec3.atBottomCenterOf(spawn.above()).subtract(c).multiply(1, 0, 1).normalize(); cam(c.add(f.scale(5)).add(f.yRot(1.5F).scale(2)).add(0, 2.2, 0), c.add(0, 1.4, 0)); });
        until(() -> anyBody().isAbsorbed(), 40, "absorb", () -> LOG.info("left in hand {}", mc.player.getMainHandItem()));
        for (int t : new int[]{20, 25, 18, 12, 6, 6}) wait(t, "absorb", () -> shot("k_absorb_" + (int) anyBody().getAbsorbTime(0)));
        Vec3[] lay = new Vec3[1];
        wait(1, "absorb", () -> lay[0] = anyBody().position());
        until(() -> anyBody() == null, 60, "dropped", () -> {});
        wait(8, "dropped", () -> { shot("k_dropped"); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof ItemEntity i) LOG.info("dropped {}", i.getItem()); mc.setCameraEntity(mc.player); tp(lay[0].x, lay[0].y + .2, lay[0].z, "180 0"); });
        wait(40, "upgraded", () -> { LOG.info("picked up {}", mc.player.getMainHandItem()); nest(6, 0, 4, "90 -2"); for (int z : new int[]{4, 6}) cmd("summon pillager " + (spawn.getX() - 4) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + z + .5) + " {NoAI:1b}"); arenaCam(1, 2.5, -3, 0, 1, 4.5); });
        wait(10, "throw", () -> throwStaff());
        for (int t : new int[]{2, 1, 1, 1, 1, 2, 4}) wait(t, "throw", () -> shot("k_throw_" + mc.level.getGameTime() % 1000));
        wait(40, "back", () -> { LOG.info("back in hand {}", mc.player.getMainHandItem()); on(() -> { for (Entity e : world().getAllEntities()) if (e instanceof net.minecraft.world.entity.monster.Pillager p) LOG.info("pillager {} {}", p.getHealth(), p.getActiveEffects()); }); });
        wait(10, "survey", () -> on(this::survey)); until(() -> surveyed, 4000, "survey", () -> LOG.info("ALL DONE"));
        wait(10, "end", () -> {});
    }
    MirajEntity mir() { return antha() instanceof MirajEntity m ? m : null; }
    void end(double x, double y, double z, String rest) { cmd("execute in minecraft:the_end run tp @a " + (spawn.getX() + .5 + x) + " " + (spawn.getY() + 1 + y) + " " + (spawn.getZ() + .5 + z) + " " + rest); }
    /** Finds the nearest Dragon Island and checks that the burrow is there. */
    void findIsland() {
        ServerLevel w = server().getLevel(net.minecraft.world.level.Level.END);
        var entry = w.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.tsckey.dodo.Antha.id("dragon_island"))).orElseThrow();
        long t = System.nanoTime();
        var found = w.getChunkSource().getGenerator().findNearestMapStructure(w, HolderSet.direct(entry), new BlockPos(1500, 80, 0), 100, false);
        LOG.info("locate island: {} in {} ms", found == null ? null : found.getFirst(), (System.nanoTime() - t) / 1_000_000);
        ChunkPos cp = new ChunkPos(found.getFirst());
        BoundingBox box = w.getChunk(cp.x, cp.z).getStartForStructure(entry.value()).getBoundingBox();
        BlockPos middle = box.getCenter().atY(box.minY() + net.tsckey.dodo.world.DragonIslandStructure.FLOOR - 1);
        LOG.info("island {} middle {} is {} in {}", box, middle, w.getBlockState(middle).getBlock(), w.getBiome(middle).unwrapKey().orElseThrow().location());
        double gap = 99; BlockPos nearest = null;
        for (int x = -45; x <= 45; x++) for (int z = -45; z <= 45; z++) { double d = Math.hypot(x, z); if (d <= 24.5 || d >= gap) continue;
            for (int y = middle.getY() - 14; y < 110; y++) if (!w.getBlockState(new BlockPos(middle.getX() + x, y, middle.getZ() + z)).isAir()) { gap = d; nearest = new BlockPos(x, y - middle.getY(), z); break; } }
        LOG.info("next island {} blocks from the middle, at {}", gap, nearest);
        spawn = middle; ark = box;
    }
    void mirajCam(double turn, double dist, double up) { MirajEntity m = mir(); if (m == null) return; Vec3 c = m.position().add(0, 1.6, 0); cam(c.add(Vec3.directionFromRotation(0, (float) (m.yBodyRot + turn)).scale(dist)).add(0, up, 0), c); }
    void catchMiraj(AnthaAction wanted, double turn, double dist, double up, int... ages) {
        until(() -> mir() != null && mir().getAction() == wanted, 900, wanted.name(), () -> { heal(); mirajCam(turn, dist, up); });
        int before = 0;
        for (int age : ages) { wait(Math.max(1, age - before), wanted.name(), () -> { if (mir() != null) LOG.info("{} at {}: doing {}, player {} blocks away", wanted, age, mir().getAction(), mir().distanceTo(mc.player)); shot("m_" + wanted.name().toLowerCase(Locale.ROOT) + "_" + age); mirajCam(turn, dist, up); }); before = age; }
        wait(1, wanted.name(), () -> mc.setCameraEntity(mc.player));
    }
    // Al-jathoom and Iram

    static final BlockPos BED = new BlockPos(8, 201, 8);
    JathoomEntity jathoom() { if (mc.level != null) for (Entity e : mc.level.entitiesForRendering()) if (e instanceof JathoomEntity j) return j; return null; }
    void moment(JathoomEntity.Scene scene, int ticks) {
        String name = scene + "_" + ticks;
        until(() -> jathoom() != null && jathoom().getScene() == scene && jathoom().getSceneTicks() >= ticks, 400, name, () -> { shot("i_" + name.toLowerCase(Locale.ROOT)); LOG.info("{} at {}, server player at {}", name, jathoom().getSceneTicks(), sp().position()); });
    }
    void turn(float yaw, float pitch) { mc.player.setYRot(yaw); mc.player.setXRot(pitch); mc.player.yRotO = yaw; mc.player.xRotO = pitch; }
    /** Al-jathoom leaves those who carry nothing, the escape key works, and a world can be left in the middle of it. */
    void iramMore() {
        look = false;
        wait(40, "joined", () -> {
            mc.options.fov().set(70); mc.options.gamma().set(0.5); mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            for (String c : new String[]{"gamerule doMobSpawning false", "gamerule doDaylightCycle false", "time set midnight", "weather clear", "tp @a 11 201 8 90 20", "fill 2 200 3 14 206 17 spruce_planks hollow",
                    "setblock 8 201 8 red_bed[facing=north,part=head]", "setblock 8 201 9 red_bed[facing=north,part=foot]", "gamemode survival @a", "clear @a"}) cmd(c);
        });
        wait(40, "nothing", () -> on(() -> { net.tsckey.dodo.effect.ModEffects.giveDread(sp()); LOG.info("sleeps: {} {}", sp().startSleepInBed(BED), sp().isSleeping()); }));
        moment(JathoomEntity.Scene.STAND, 20); moment(JathoomEntity.Scene.LEAVE, 10);
        until(() -> !net.tsckey.dodo.iram.client.JathoomScene.isActive(), 100, "left alone", () -> {});
        wait(10, "left alone", () -> { shot("i_left_alone"); LOG.info("left alone in {}, sleeping {}, effects {}, health {}, screen {}", mc.level.dimension().location(), mc.player.isSleeping(), mc.player.getActiveEffects(), mc.player.getHealth(), mc.screen); on(() -> { if (sp().isSleeping()) sp().stopSleeping(); }); });
        wait(20, "again", () -> on(() -> { sp().getInventory().add(new ItemStack(ModItems.Miraj_Staff)); net.tsckey.dodo.effect.ModEffects.giveDread(sp()); LOG.info("sleeps: {} {}", sp().startSleepInBed(BED), sp().isSleeping()); }));
        moment(JathoomEntity.Scene.STAND, 10);
        wait(1, "escape", () -> { LOG.info("before escape: {}", mc.screen); mc.screen.keyPressed(256, 0, 0); });
        wait(10, "paused", () -> { shot("i_paused"); LOG.info("paused {}: {} at {}", mc.isPaused(), mc.screen, jathoom().getSceneTicks()); mc.setScreen(null); });
        wait(5, "resumed", () -> LOG.info("resumed: {} paused {}", mc.screen, mc.isPaused()));
        moment(JathoomEntity.Scene.HAND, 10);
        wait(1, "quit", () -> { LOG.info("quits"); mc.level.disconnect(); /*? if >=1.21 {*/mc.disconnect(new TitleScreen());/*?} else {*//*mc.clearLevel(new TitleScreen());*//*?}*/
            /*? if >=1.21 {*/mc.createWorldOpenFlows().openWorld(worldName, () -> LOG.error("did not open"));/*?} else {*//*mc.createWorldOpenFlows().loadLevel(new TitleScreen(), worldName);*//*?}*/ });
        wait(40, "reopened", () -> { shot("i_reopened"); LOG.info("reopened without a question: in {} at {}, effects {}, health {}, staffs {}, screen {}, scene {}", mc.level.dimension().location(), mc.player.position(), mc.player.getActiveEffects(), mc.player.getHealth(),
                mc.player.getInventory().countItem(ModItems.Miraj_Staff), mc.screen, net.tsckey.dodo.iram.client.JathoomScene.isActive()); });
        wait(5, "end", () -> LOG.info("ALL DONE")); wait(5, "end", () -> {});
    }
    void iram() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(40, "joined", () -> {
            mc.options.fov().set(70); mc.options.gamma().set(0.5); mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            for (String c : new String[]{"gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule doDaylightCycle false", "time set midnight", "weather clear", "tp @a 11 201 8 90 20",
                    "fill 2 200 3 14 206 17 spruce_planks hollow", "fill 5 203 3 7 204 3 glass", "setblock 8 201 8 red_bed[facing=north,part=head]", "setblock 8 201 9 red_bed[facing=north,part=foot]",
                    "setblock 9 201 8 barrel", "setblock 9 202 8 lantern", "gamemode survival @a"}) cmd(c);
        });
        wait(40, "room", () -> on(() -> { sp().getInventory().add(new ItemStack(ModItems.Miraj_Staff)); net.tsckey.dodo.effect.ModEffects.giveDread(sp()); }));
        wait(20, "dread", () -> { shot("i_room"); on(() -> { sp().startSleepInBed(BED); LOG.info("sleeps: {}", sp().isSleeping()); }); });
        moment(JathoomEntity.Scene.EYES, 12); moment(JathoomEntity.Scene.EYES, 34);
        moment(JathoomEntity.Scene.STAND, 6); moment(JathoomEntity.Scene.STAND, 30);
        moment(JathoomEntity.Scene.HAND, 6); moment(JathoomEntity.Scene.HAND, 30);
        moment(JathoomEntity.Scene.SINK, 6); moment(JathoomEntity.Scene.SINK, 14); moment(JathoomEntity.Scene.SINK, 19); moment(JathoomEntity.Scene.SINK, 24);
        for (int t : new int[]{12, 20, 30, 38, 48, 60, 66, 76}) moment(JathoomEntity.Scene.FALL, t);
        until(() -> jathoom() == null && mc.level.dimension() == net.tsckey.dodo.iram.Iram.LEVEL, 100, "landed", () -> shot("i_landed"));
        for (int t : new int[]{18, 14, 30, 38}) wait(t, "name", () -> shot("i_name_" + System.currentTimeMillis() % 1000000));
        wait(8, "around", () -> turn(120, 5)); wait(4, "around", () -> { shot("i_left"); turn(-120, 5); }); wait(4, "around", () -> { shot("i_right"); turn(0, 25); });
        wait(4, "around", () -> { shot("i_edge"); LOG.info("effects {}, health {}", mc.player.getActiveEffects(), mc.player.getHealth()); });
        until(() -> antha() != null, 100, "boss", () -> turn(180, 0));
        wait(20, "boss", () -> { shot("i_boss"); mc.options.hideGui = true; on(() -> { sp().setGameMode(GameType.SPECTATOR); sp().teleportTo(world(), 22, 135, 46, 155, 38); }); });
        wait(30, "above", () -> { shot("i_above"); on(() -> { sp().teleportTo(world(), 1.5, 100, 18.5, 180, 0); sp().setGameMode(GameType.SURVIVAL); }); });
        wait(10, "die", () -> { mc.options.hideGui = false; on(() -> sp().hurt(sp().damageSources().magic(), 1000)); });
        until(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 200, "home", () -> {});
        wait(8, "home", () -> shot("i_home_waking"));
        wait(60, "home", () -> { shot("i_home"); LOG.info("home at {}, health {}, effects {}, screen {}", mc.player.position(), mc.player.getHealth(), mc.player.getActiveEffects(), mc.screen); mc.options.hideGui = true; });
        // The second time it can be skipped
        wait(5, "again", () -> { mc.options.hideGui = false; LOG.info("world settings are {}", server().getWorldData().worldGenSettingsLifecycle()); on(() -> { net.tsckey.dodo.effect.ModEffects.giveDread(sp()); LOG.info("sleeps: {} {}", sp().startSleepInBed(BED), sp().isSleeping()); }); });
        moment(JathoomEntity.Scene.STAND, 8);
        wait(1, "skip", () -> { mc.screen.keyPressed(340, 0, 0); skipped = mc.level.getGameTime(); });
        until(() -> mc.level.dimension() == net.tsckey.dodo.iram.Iram.LEVEL && !net.tsckey.dodo.iram.client.JathoomScene.isActive(), 300, "skipped", () -> { shot("i_skipped"); LOG.info("skipped in {} ticks, health {}", mc.level.getGameTime() - skipped, mc.player.getHealth()); });
        wait(45, "skipped", () -> { shot("i_skipped_name"); on(() -> { LOG.info("sneaks {}, sprints {}", sp().isShiftKeyDown(), sp().isSprinting()); sp().hurt(sp().damageSources().magic(), 1000); }); });
        until(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 200, "home", () -> {});
        wait(60, "home", () -> mc.options.hideGui = true);
        // As others see it
        wait(5, "outside", () -> { cmd("tp @a 4 202 15 -145 20"); on(() -> {
            var other = new ServerPlayer(server(), world(), new com.mojang.authlib.GameProfile(UUID.randomUUID(), "other")/*? if >=1.21 {*/, net.minecraft.server.level.ClientInformation.createDefault()/*?}*/);
            other.setPos(8.5, 201.7, 8.5); shown = JathoomEntity.appear(world(), new Vec3(7.3, 201, 9.6), other, JathoomEntity.Scene.STAND, false); }); });
        wait(30, "outside", () -> { shot("i_outside_stand"); on(() -> shown.setScene(JathoomEntity.Scene.SINK)); });
        wait(14, "outside", () -> shot("i_outside_sink"));
        wait(10, "done", () -> LOG.info("ALL DONE")); wait(5, "end", () -> {});
    }
    JathoomEntity shown; long skipped;

    net.tsckey.dodo.entity.custom.NasnasEntity nas() { return antha() instanceof net.tsckey.dodo.entity.custom.NasnasEntity n ? n : null; }
    void nasCam(double turn, double dist, double up) { var m = nas(); if (m == null) return; Vec3 c = m.position().add(0, m.getBbHeight() < 1 ? 0.5 : m.getBbHeight() * 0.5, 0); cam(c.add(Vec3.directionFromRotation(0, (float) (m.yBodyRot + turn)).scale(dist)).add(0, up, 0), c); }
    void inIram(double x, double y, double z, float yaw, float pitch) { on(() -> sp().teleportTo(world(), .5 + x, 100 + y, .5 + z, yaw, pitch)); }
    void catchNas(AnthaAction wanted, double turn, double dist, double up, int... ages) {
        until(() -> nas() != null && nas().getAction() == wanted, 900, wanted.name(), () -> { heal(); nasCam(turn, dist, up); });
        int before = 0;
        for (int age : ages) { wait(Math.max(1, age - before), wanted.name(), () -> { if (nas() != null) LOG.info("{} at {}: doing {}, player {} blocks away, at {}", wanted, age, nas().getAction(), nas().distanceTo(mc.player), nas().position()); shot("n_" + wanted.name().toLowerCase(Locale.ROOT) + "_" + age); nasCam(turn, dist, up); }); before = age; }
        wait(1, wanted.name(), () -> mc.setCameraEntity(mc.player));
    }
    void nasnas() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        boolean last = SCENARIO.equals("nasnas_last");
        wait(40, "joined", () -> {
            mc.options.fov().set(70); mc.options.gamma().set(0.5); mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            for (String c : new String[]{"gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule doDaylightCycle false", "gamerule keepInventory true", "time set midnight", "weather clear", "tp @a 11 201 8 90 20",
                    "fill 2 200 3 14 206 17 spruce_planks hollow", "setblock 8 201 8 red_bed[facing=north,part=head]", "setblock 8 201 9 red_bed[facing=north,part=foot]", "gamemode survival @a"}) cmd(c);
        });
        wait(30, "room", () -> on(() -> { sp().getInventory().add(new ItemStack(ModItems.Miraj_Staff)); net.tsckey.dodo.effect.ModEffects.giveDread(sp()); try { var seen = net.tsckey.dodo.iram.Dream.class.getDeclaredField("seen"); seen.setAccessible(true); seen.set(net.tsckey.dodo.iram.Dream.of(sp()), true); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } sp().getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); sp().setHealth(1000); sp().startSleepInBed(BED); }));
        moment(JathoomEntity.Scene.STAND, 8);
        wait(1, "skip", () -> mc.screen.keyPressed(340, 0, 0));
        until(() -> mc.level.dimension() == net.tsckey.dodo.iram.Iram.LEVEL && !net.tsckey.dodo.iram.client.JathoomScene.isActive(), 300, "landed", () -> inIram(0, 0, 0, 180, 0));
        until(() -> nas() != null && nas().getAction() == AnthaAction.RISE, 300, "rises", () -> turn(180, 0));
        if (!last) {
            wait(8, "rises", () -> shot("n_rise_8")); wait(8, "rises", () -> { shot("n_rise_16"); nasCam(25, 6, 0.5); });
            wait(1, "rises", () -> { shot("n_rise_17"); mc.setCameraEntity(mc.player); }); wait(14, "title", () -> { shot("n_title"); nasCam(20, 5.5, 0.2); });
            wait(6, "laughs", () -> shot("n_laugh"));
            until(() -> nas().getAction() != AnthaAction.RISE, 60, "idle", () -> { mc.options.hideGui = true; nasCam(0, 5, 0); });
            wait(1, "idle", () -> { shot("n_front"); nasCam(-90, 5, 0); });
            wait(1, "idle", () -> { shot("n_cut"); nasCam(150, 5, 0.5); });
            wait(1, "idle", () -> { shot("n_back"); mc.setCameraEntity(mc.player); });
            catchNas(AnthaAction.HOP, 70, 6, 0.5, 1, 4, 7);
            catchNas(AnthaAction.SLASH, 35, 6, 0.5, 9, 13, 15);
            until(() -> nas() != null && nas().getFight() != null && count(net.tsckey.dodo.entity.custom.NasnasShadowEntity.class) > 0, 200, "shadow", () -> { heal(); Vec3 q = mc.player.position(); cam(q.add(7, 3, 1), q.add(0, 1.2, 0)); });
            for (int t : new int[]{3, 6, 4, 4, 2}) wait(t, "shadow", () -> { shot("n_answer_" + System.currentTimeMillis() % 1000000); LOG.info("hits {}", hits); });
            wait(1, "far", () -> { mc.setCameraEntity(mc.player); inIram(4, 0, 16, 180, 0); });
            catchNas(AnthaAction.REACH, 75, 9, 1, 12, 21, 24);
            catchNas(AnthaAction.DRAG, 75, 9, 1, 3, 8);
            wait(2, "phase 2", () -> { mc.setCameraEntity(mc.player); LOG.info("hits {}", hits); inIram(0, 0, 4, 180, 0); on(() -> serverAntha().setHealth(serverAntha().getMaxHealth() * 0.6F)); });
            catchNas(AnthaAction.ROAR, 20, 6, 0.5, 14);
            catchNas(AnthaAction.TRADE, 20, 6, 0.5, 12);
            until(() -> nas().getAction() == AnthaAction.IDLE, 60, "two of him", () -> { Vec3 q = nas().position(); Vec3 p = mc.player.position(); Vec3 d = p.subtract(q).multiply(1, 0, 1).normalize().yRot(1.57F); cam(p.add(d.scale(9)).add(0, 3, 0), p.add(0, 1, 0)); });
            wait(3, "two of him", () -> { shot("n_two"); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof net.tsckey.dodo.entity.custom.NasnasShadowEntity s) { Vec3 c = s.position().add(0, 1.5, 0); cam(c.add(Vec3.directionFromRotation(0, s.yBodyRot).scale(5)), c); } });
            wait(1, "two of him", () -> { shot("n_two_wrong"); nasCam(0, 5, 0); });
            wait(1, "two of him", () -> { shot("n_two_right"); mc.setCameraEntity(mc.player); look = true; mc.options.hideGui = false; });
            wait(40, "two of him", () -> { shot("n_two_seen"); look = false; });
            catchNas(AnthaAction.SINK, 30, 6, 1, 5, 11);
            catchNas(AnthaAction.SUNK, 30, 6, 3, 20);
            catchNas(AnthaAction.PIN, 60, 5, 1, 2, 5, 10, 15, 20, 28, 35);
            wait(1, "pinned", () -> { look = true; mc.options.hideGui = false; }); wait(3, "pinned", () -> { shot("n_pinned"); LOG.info("hits {}", hits); LOG.info("ALL DONE"); });
            wait(5, "end", () -> {}); return;
        }
        until(() -> nas().getAction() != AnthaAction.RISE, 100, "phase 3", () -> { inIram(0, 0, -3, 180, 0); on(() -> { sp().setGameMode(GameType.SPECTATOR); serverAntha().setHealth(serverAntha().getMaxHealth() * 0.3F); }); sideways(); });
        catchNas(AnthaAction.FUSE, 25, 6.5, 0.5, 20, 34, 44);
        wait(1, "edge", () -> { cam(new Vec3(26, 122, 34), new Vec3(0, 97, 0)); });
        for (int t : new int[]{2, 10, 8, 8, 25}) wait(t, "edge", () -> shot("n_edge_" + mc.level.getGameTime() % 10000));
        wait(1, "sweep", () -> { mc.setCameraEntity(mc.player); on(() -> { sp().setGameMode(GameType.SURVIVAL); sp().teleportTo(world(), .5, 100, 5.5, 180, 0); }); });
        catchNas(AnthaAction.SWEEP, 25, 8, 1, 12, 19, 22, 30, 35);
        wait(1, "sweep", () -> { nasCam(0, 6, 0.3); }); wait(1, "sweep", () -> { shot("n_fused_front"); nasCam(180, 6, 0.3); }); wait(1, "sweep", () -> { shot("n_fused_back"); mc.setCameraEntity(mc.player); LOG.info("hits {}", hits); look = true; mc.options.hideGui = false; });
        wait(50, "seen", () -> { shot("n_fused_seen"); look = false; mc.options.hideGui = true; on(() -> { Vec3 q = serverAntha().position().add(Vec3.directionFromRotation(0, serverAntha().yBodyRot).scale(1.8)); sp().teleportTo(world(), q.x, 100, q.z, 0, 0); }); });
        until(() -> nas().getAction() != AnthaAction.SLASH, 60, "next slash", () -> {});
        catchNas(AnthaAction.SLASH, 35, 7, 0.5, 4, 9, 13, 15, 20);
        wait(1, "pillar", () -> { mc.setCameraEntity(mc.player); inIram(8, 4, -8, 90, 30); });
        catchNas(AnthaAction.REACH, 75, 10, 2, 12, 21, 24);
        catchNas(AnthaAction.DRAG, 75, 10, 2, 2, 5, 9);
        until(() -> nas().getAction() != AnthaAction.DRAG, 100, "off the pillar", () -> LOG.info("pulled down to {}", mc.player.position()));
        until(() -> nas().getAction() != AnthaAction.DRAG, 100, "let go", () -> { LOG.info("hits {}", hits); inIram(0, 0, 18, 180, 0); });
        until(() -> mc.player.getY() < 90, 100, "falls", () -> shot("n_falls"));
        until(() -> mc.player.getY() > 104, 100, "back", () -> { shot("n_drops_back"); LOG.info("back at {}", mc.player.position()); });
        wait(40, "dies", () -> { LOG.info("landed at {}, hits {}", mc.player.position(), hits); on(() -> serverAntha().hurt(sp().damageSources().genericKill(), 5000)); nasCam(30, 7, 1); });
        wait(10, "dies", () -> shot("n_dies"));
        until(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 500, "home", () -> LOG.info("home, health {}, effects {}", mc.player.getHealth(), mc.player.getActiveEffects()));
        wait(20, "home", () -> LOG.info("ALL DONE")); wait(5, "end", () -> {});
    }
    void sideways() { mc.options.hideGui = true; }
    int endTicks() { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof net.tsckey.dodo.entity.custom.CollapseEntity c) return c.tickCount; return -1; }
    void collapse(String name, int... ticks) {
        for (int t : ticks) until(() -> endTicks() >= t, 200, "collapse " + t, () -> { LOG.info("collapse at {}, {} fps, looks to {} {}", endTicks(), mc.getFps(), mc.gameRenderer.getMainCamera()/*? if >=26.1 {*//*.yRot()*//*?} else {*/.getYRot()/*?}*/, mc.gameRenderer.getMainCamera()/*? if >=26.1 {*//*.xRot()*//*?} else {*/.getXRot()/*?}*/); shot(name + "_" + t); });
    }
    void ending() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        boolean heart = SCENARIO.equals("ending_heart");
        wait(40, "joined", () -> {
            mc.options.fov().set(70); mc.options.gamma().set(0.5); mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            for (String c : new String[]{"gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule doDaylightCycle false", "gamerule keepInventory true", "time set midnight", "weather clear", "tp @a 11 201 8 90 20",
                    "fill 2 200 3 14 206 17 spruce_planks hollow", "setblock 8 201 8 red_bed[facing=north,part=head]", "setblock 8 201 9 red_bed[facing=north,part=foot]", "gamemode survival @a"}) cmd(c);
        });
        wait(30, "room", () -> on(() -> { sp().getInventory().add(new ItemStack(ModItems.Miraj_Staff)); net.tsckey.dodo.effect.ModEffects.giveDread(sp()); try { var seen = net.tsckey.dodo.iram.Dream.class.getDeclaredField("seen"); seen.setAccessible(true); seen.set(net.tsckey.dodo.iram.Dream.of(sp()), true); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); } sp().getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000); sp().setHealth(1000); sp().startSleepInBed(BED); }));
        moment(JathoomEntity.Scene.STAND, 8);
        wait(1, "skip", () -> mc.screen.keyPressed(340, 0, 0));
        until(() -> mc.level.dimension() == net.tsckey.dodo.iram.Iram.LEVEL && !net.tsckey.dodo.iram.client.JathoomScene.isActive(), 300, "landed", () -> inIram(0, 0, 0, 180, 0));
        until(() -> nas() != null && nas().getAction() == AnthaAction.RISE, 300, "rises", () -> {});
        until(() -> nas().getAction() != AnthaAction.RISE, 100, "up", () -> { if (!heart) on(() -> serverAntha().setHealth(serverAntha().getMaxHealth() * 0.3F)); });
        if (!heart) until(() -> nas().isFused() && nas().getAction() != AnthaAction.FUSE, 200, "fused", () -> {});
        wait(heart ? 5 : 90, "dies", () -> { mc.options.hideGui = true; on(() -> { sp().setGameMode(GameType.SURVIVAL); if (heart) sp().getInventory().clearContent(); Vec3 q = serverAntha().position(); double z = q.z - (q.z > 0 ? 6 : -6); sp().teleportTo(world(), q.x, 100, z, q.z > 0 ? 0 : 180, 0); serverAntha().hurt(sp().damageSources().genericKill(), 5000); }); });
        for (int t : new int[]{4, 14, 18, 22, 28, 34, 40, 46, 60, 70}) until(() -> nas() == null || nas().deathTime >= t, 100, "dies", () -> { LOG.info("dying for {}", nas() == null ? -1 : nas().deathTime); shot("e_dies_" + t); if (nas() != null && t < 60) nasCam(t < 20 ? 0 : 20, 7, 0.6); else { mc.setCameraEntity(mc.player); mc.options.hideGui = false; } });
        String prefix = heart ? "h" : "e";
        until(() -> count(net.minecraft.world.entity.item.ItemEntity.class) > 0, 60, "heart", () -> { for (Entity e : mc.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.item.ItemEntity i) { mc.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, i.position().add(0, 0.3, 0)); LOG.info("heart at {}", i.position()); } });
        wait(15, "heart", () -> shot(prefix + "_heart_floats"));
        until(() -> mc.player.getInventory().countItem(ModItems.Heart_Of_Iram) > 0, 100, "heart", () -> shot(prefix + "_heart_flies"));
        // It has to wait.
        wait(60, "heart", () -> { LOG.info("collapse before using the heart: {}", endTicks()); shot(prefix + "_heart_held"); for (int slot = 0; slot < 9; slot++) if (mc.player.getInventory().getItem(slot).is(ModItems.Heart_Of_Iram)) mc.player.getInventory()/*? if >=26.1 {*//*.setSelectedSlot(slot);*//*?} else {*/.selected = slot;/*?}*/ mc.player.setXRot(-20); mc.player.setYRot(mc.player.getYRot() + 100); });
        wait(10, "heart", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
        if (heart) {
            collapse("h_collapse", 12, 26, 40, 60, 80, 100, 115, 123, 128, 134, 145);
            until(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 200, "home", () -> LOG.info("home with {}", mc.player.getInventory().items.subList(0, 3)));
            wait(40, "home", () -> { shot("h_home"); LOG.info("ALL DONE"); });
            wait(5, "end", () -> {}); return;
        }
        collapse("e_collapse", 3, 14, 26, 40, 55, 70, 85, 100, 112, 122, 128, 140, 155);
        until(() -> mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD, 200, "home", () -> LOG.info("home, health {}, no gravity {}", mc.player.getHealth(), mc.player.isNoGravity()));
        wait(12, "home", () -> shot("e_wakes"));
        wait(30, "home", () -> { shot("e_home"); LOG.info("has {}", mc.player.getInventory().items.subList(0, 3)); LOG.info("ALL DONE"); }); wait(5, "end", () -> {});
    }

    void miraj() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        boolean island = SCENARIO.equals("miraj");
        wait(40, "joined", () -> { mc.options.fov().set(70); mc.options.gamma().set(0.5); if (!island) cmd("gamerule doMobSpawning false"); cmd("gamerule sendCommandFeedback false"); cmd("gamerule keepInventory true"); on(this::findIsland); });
        until(() -> spawn != null, 3000, "island", () -> end(0, 8, 15, "180 20"));
        until(() -> mc.level.dimension() == net.minecraft.world.level.Level.END && mir() != null, 1200, "loaded", () -> mc.options.hideGui = true);
        if (island) {
            wait(200, "island", () -> arenaCam(-34, 14, 34, 0, -3, 0));
            wait(5, "island", () -> { shot("m_island"); arenaCam(3, 32, 26, 0, 0, 0); });
            wait(5, "island", () -> { shot("m_island_above"); arenaCam(-3, 1.8, 15, 1, 3, -11); });
            wait(5, "island", () -> { shot("m_island_ground"); arenaCam(1.1, .75, 1.5, 0, .3, 0); });
            wait(5, "hare", () -> { shot("m_hare"); arenaCam(-1.6, .7, -.2, 0, .3, 0); });
            wait(5, "hare", () -> { shot("m_hare_side"); LOG.info("endermen {}", count(net.minecraft.world.entity.monster.EnderMan.class)); for (int x : new int[]{-4, 4}) cmd("execute in minecraft:the_end run summon enderman " + (spawn.getX() + x) + " " + (spawn.getY() + 1) + " " + (spawn.getZ() + 5)); arenaCam(0, 2, -5, 0, 1, 3); });
            wait(12, "endermen", () -> shot("m_endermen"));
            wait(110, "endermen", () -> { shot("m_endermen_later"); LOG.info("endermen left {}", count(net.minecraft.world.entity.monster.EnderMan.class)); });
        }
        wait(20, "player", () -> { mc.setCameraEntity(mc.player); mc.options.hideGui = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 2 true"); cmd("effect give @a regeneration infinite 3 true"); cmd("give @a stick"); cmd("give @a golden_carrot 3"); end(0, 0, 2.5, "180 35"); });
        wait(30, "hungry", () -> { mc.player.getInventory().selected = 0; mc.gameMode.interact(mc.player, mir(), InteractionHand.MAIN_HAND); });
        wait(5, "hungry", () -> { shot("m_hungry"); mc.player.getInventory().selected = 1; });
        if (SCENARIO.equals("miraj_remains")) { mirajRemains(); return; }
        wait(5, "carrot", () -> { mc.gameMode.interact(mc.player, mir(), InteractionHand.MAIN_HAND); });
        until(() -> mir().getAction() == AnthaAction.EAT, 40, "eats", () -> LOG.info("carrots left {}", mc.player.getMainHandItem()));
        wait(1, "eats", () -> end(0, 0, 9, "180 -5"));
        if (island) {
            wait(10, "eats", () -> { shot("m_eats"); });
            until(() -> mir().getAction() == AnthaAction.CHANGE, 60, "grows", () -> {});
            wait(6, "title", () -> { shot("m_title_early"); mc.getToasts().clear(); });
            wait(16, "title", () -> { shot("m_title"); mc.options.hideGui = true; arenaCam(4, 2, 5, 0, 1.4, 0); mc.getToasts().clear(); });
            for (int t : new int[]{4, 10, 10, 10}) wait(t, "grows", () -> shot("m_grow_" + mc.level.getGameTime() % 1000));
        }
        until(() -> mir().getAction() == AnthaAction.IDLE, 120, "beast", () -> { heal(); mirajCam(40, 6.5, 0); });
        wait(6, "beast", () -> { shot("m_beast"); mirajCam(0, 5, 0); });
        if (island) {
            wait(3, "beast", () -> { shot("m_beast_front"); mc.setCameraEntity(mc.player); mc.options.hideGui = false; look = true; });
            wait(4, "seen", () -> { shot("m_seen"); LOG.info("ALL DONE"); }); wait(5, "end", () -> {}); return;
        }
        wait(1, "phase 1", () -> { mc.setCameraEntity(mc.player); cmd("execute as @a run attribute @s minecraft:generic.max_health base set 1000"); end(0, 0, 10, "180 0"); });
        catchMiraj(AnthaAction.WIND_UP, 60, 8, 0.5, 8, 16);
        catchMiraj(AnthaAction.CHARGE, 60, 8, 0.5, 3);
        wait(1, "dash", () -> end(8, 0, 6, "180 0"));
        catchMiraj(AnthaAction.CROUCH, 50, 8, 0.5, 5);
        catchMiraj(AnthaAction.HOP, 90, 9, 1, 3);
        wait(1, "kick", () -> { Vec3 m = mir().position().subtract(Vec3.atBottomCenterOf(spawn.above())); end(m.x + 2.2, 0, m.z, "90 0"); });
        catchMiraj(AnthaAction.TURN, 100, 7, 0.5, 9);
        catchMiraj(AnthaAction.KICK, 100, 7, 0.5, 4, 6);
        until(() -> mir().getAction() == AnthaAction.IDLE, 100, "rib", () -> on(() -> { MirajEntity m = (MirajEntity) serverAntha(); m.moveTo(spawn.getX() + .5, spawn.getY() + 1, spawn.getZ() + 1.5, 180, 0); end(0, 0, -7.5, "0 0"); }));
        until(() -> mir().getAction() == AnthaAction.CHARGE, 300, "rib", () -> end(5, 0, 8, "0 0"));
        until(() -> mir().getAction() == AnthaAction.STUCK || mir().getAction() == AnthaAction.IDLE, 60, "stuck?", () -> { LOG.info("after the ribs: {} at {}", mir().getAction(), mir().position().subtract(Vec3.atBottomCenterOf(spawn.above()))); mirajCam(100, 6, 1); });
        wait(8, "stuck", () -> shot("m_after_rib"));
        wait(1, "phase 2", () -> { mc.setCameraEntity(mc.player); LOG.info("hits {}", hits); on(() -> serverAntha().setHealth(serverAntha().getMaxHealth() / 2)); });
        catchMiraj(AnthaAction.ROAR, 25, 8, 0.5, 14);
        wait(1, "burrow", () -> end(-8, 0, 8, "0 0"));
        catchMiraj(AnthaAction.DIG, 60, 7, 1.5, 6, 12);
        catchMiraj(AnthaAction.BURROW, 60, 5, 2, 12);
        wait(1, "burrow", () -> { mc.options.hideGui = false; look = true; });
        wait(1, "burst", () -> { Vec3[] was = new Vec3[1]; Thread t = new Thread(() -> { AnthaAction before = null; for (int i = 0; i < 4000; i++) { AnthaEntity m = serverAntha(); if (m == null) break; if (before == AnthaAction.BURROW && m.getAction() == AnthaAction.BURST) { LOG.info("burst: under the ground at {}, now at {}", was[0], m.position()); break; } before = m.getAction(); if (before == AnthaAction.BURROW) was[0] = m.position(); try { Thread.sleep(5); } catch (InterruptedException e) { break; } } }); t.start(); });
        until(() -> mir().getAction() == AnthaAction.BURST, 160, "burst", () -> { look = false; mirajCam(50, 8, 1); });
        for (int t : new int[]{2, 3, 5}) wait(t, "burst", () -> shot("m_burst_" + mc.level.getGameTime() % 1000));
        wait(1, "phase 3", () -> { mc.setCameraEntity(mc.player); LOG.info("hits {}", hits); on(() -> serverAntha().setHealth(serverAntha().getMaxHealth() / 4)); end(3, 0, 9, "180 0"); });
        until(() -> mir().getAction() == AnthaAction.SCREAM, 900, "scream", () -> { mc.setCameraEntity(mc.player); heal(); LOG.info("looking {} before", mc.player.getYRot()); mirajCam(30, 8, 0.5); });
        wait(9, "scream", () -> shot("m_scream"));
        wait(8, "scream", () -> { LOG.info("looking {} after, {} from the middle", mc.player.getYRot(), mc.player.position().subtract(Vec3.atBottomCenterOf(spawn.above())).horizontalDistance()); mc.setCameraEntity(mc.player); });
        until(() -> mir().getAction() == AnthaAction.LEAP, 60, "leap", () -> mirajCam(70, 10, 0));
        wait(5, "leap", () -> shot("m_leap"));
        until(() -> mir().getAction() == AnthaAction.PERCH, 60, "perch", () -> mirajCam(40, 7, 0));
        wait(5, "perch", () -> { shot("m_perch"); });
        until(() -> mir().getAction() == AnthaAction.DIVE, 200, "dive", () -> { Vec3 q = mc.player.position(); cam(q.add(6, 3, 6), q.add(0, 2, 0)); });
        wait(2, "dive", () -> shot("m_dive"));
        until(() -> mir().getAction() == AnthaAction.DAZED, 60, "dazed", () -> mirajCam(35, 7, 0.5));
        wait(6, "dazed", () -> { shot("m_dazed"); mc.setCameraEntity(mc.player); });
        until(() -> mir().getAction() == AnthaAction.PERCH, 900, "mark", () -> { mc.options.hideGui = false; });
        until(() -> mir().getAction() == AnthaAction.DIVE, 200, "mark", () -> { shot("m_mark"); LOG.info("hits {} at {}", hits, mir().position().subtract(Vec3.atBottomCenterOf(spawn.above()))); });
        wait(20, "end", () -> LOG.info("ALL DONE")); wait(5, "end", () -> {});
    }
    /** He dies on top of a rib, and a staff is reforged with his parts. */
    void mirajRemains() {
        wait(5, "fed", () -> on(() -> { MirajEntity m = (MirajEntity) serverAntha(); m.getFight().wake(sp().serverLevel()); m.getFight().finishEntering(); m.setAction(AnthaAction.IDLE); m.setNoAi(true); m.moveTo(spawn.getX() + 5.5, spawn.getY() + 8, spawn.getZ() + .5 - 6, 0, 0); }));
        wait(10, "dies", () -> { cmd("clear @a"); cmd("give @a antha:kalkabot_staff"); cmd("give @a antha:antha_staff"); on(() -> serverAntha().hurt(world().damageSources().genericKill(), 100000)); });
        until(() -> anyBody() != null, 60, "dies", () -> { MirajBodyEntity b = (MirajBodyEntity) anyBody(); Vec3 at = b.position().add(b.getOrigin()); LOG.info("died at {} parts at {}", at.subtract(Vec3.atBottomCenterOf(spawn.above())), b.position().subtract(Vec3.atBottomCenterOf(spawn.above()))); mc.options.hideGui = true; cam(at.add(4, 2, 9), at.add(0, 0, 0)); });
        for (int t : new int[]{8, 12, 12, 9, 5, 6}) wait(t, "dies", () -> shot("m_die_" + anyBody().tickCount));
        until(() -> anyBody().isLying(), 100, "remains", () -> { Vec3 c = anyBody().position(); cam(c.add(-1, 4.5, 7), c.add(0, .3, 0)); });
        wait(6, "remains", () -> { shot("m_remains"); Vec3 c = anyBody().position(); cam(c.add(1, 1.8, 3.2), c.add(0, .9, 0)); });
        wait(5, "remains", () -> { shot("m_horn"); Vec3 c = anyBody().position().subtract(Vec3.atBottomCenterOf(spawn.above())); mc.setCameraEntity(mc.player); mc.options.hideGui = false; mc.player.getInventory().selected = 1; end(c.x, 0, c.z + 3.6, "180 15"); });
        wait(30, "wrong staff", () -> { mc.gameMode.interact(mc.player, anyBody(), InteractionHand.MAIN_HAND); });
        wait(5, "wrong staff", () -> { shot("m_wrong_staff"); mc.player.getInventory().selected = 0; });
        wait(35, "hint", () -> { shot("m_reforge_hint"); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); LOG.info("using {} ", mc.player.isUsingItem()); });
        until(() -> anyBody().isAbsorbed(), 40, "reforge", () -> { LOG.info("left in hand {} using {}", mc.player.getMainHandItem(), mc.player.isUsingItem()); mc.options.hideGui = true; Vec3 c = anyBody().position(); cam(c.add(1.2, 3.8, 4.2), c.add(0, 3, 0)); });
        for (int t : new int[]{15, 12, 9, 6, 10, 6, 8, 5, 7, 6, 8, 5, 4, 3, 6}) wait(t, "reforge", () -> { if (anyBody() != null) shot("m_reforge_" + String.format(Locale.ROOT, "%03d", (int) anyBody().getAbsorbTime(0))); });
        until(() -> anyBody() == null, 60, "dropped", () -> {});
        wait(8, "dropped", () -> { shot("m_dropped"); for (Entity e : mc.level.entitiesForRendering()) if (e instanceof ItemEntity i) LOG.info("dropped {} at {}", i.getItem(), i.position()); LOG.info("ALL DONE"); });
        wait(5, "end", () -> {});
    }
    void entrance() {
        look = false; for (AnthaAction x : AnthaAction.values()) shots.put(x, 99);
        wait(60, "joined", () -> { LOG.info("language {}", mc.getLanguageManager().getSelected()); cmd("gamerule doWeatherCycle false"); cmd("weather clear"); cmd("time set 6000"); cmd("gamerule doDaylightCycle false"); cmd("gamerule sendCommandFeedback false"); on(this::findArk); });
        until(() -> ark != null && spawn != null, 3000, "ark", () -> { cmd("gamemode survival @a"); cmd("effect give @a resistance infinite 5 true"); tp(spawn.getX() + 5.5, spawn.getY(), spawn.getZ() + .5, "90 10"); });
        if (SCENARIO.equals("eye")) { eyeCheck(); return; }
        wait(200, "on deck", () -> { mc.options.hideGui = true; BlockState st = mc.level.getBlockState(spawn); LOG.info("block {} below {} bow at {}", st, mc.level.getBlockState(spawn.below()).getBlock(), ark.getCenter());
            cam(Vec3.atCenterOf(spawn).add(6, 4, 7), Vec3.atCenterOf(spawn)); });
        wait(4, "wide", () -> shot("block_on_deck"));
        for (int i = 0; i < 4; i++) { int n = i;
            wait(2, "side", () -> { Direction d = mc.level.getBlockState(spawn).getValue(net.tsckey.dodo.block.AnthaSpawnBlock.FACING); for (int k = 0; k < n; k++) d = d.getClockWise(); LOG.info("side {} faces {}", n + 1, d);
                Vec3 c = Vec3.atCenterOf(spawn); cam(c.add(Vec3.atLowerCornerOf(d.getNormal()).scale(1.75)).add(0, .25, 0), c.add(0, .15, 0)); });
            wait(4, "side", () -> shot("side_" + (n + 1))); }
        wait(2, "corner", () -> { Direction d = mc.level.getBlockState(spawn).getValue(net.tsckey.dodo.block.AnthaSpawnBlock.FACING); Vec3 c = Vec3.atCenterOf(spawn);
            cam(c.add(Vec3.atLowerCornerOf(d.getNormal()).scale(1.7)).add(Vec3.atLowerCornerOf(d.getClockWise().getNormal()).scale(1.7)).add(0, 1.1, 0), c.add(0, .2, 0)); });
        wait(4, "corner", () -> { shot("corner"); cmd("time set 18000"); });
        wait(40, "night", () -> shot("corner_night"));
        wait(2, "day", () -> { cmd(SCENARIO.equals("entrance_night") ? "time set 18000" : "time set 6000"); mc.setCameraEntity(mc.player); mc.options.hideGui = false;
            cmd("give @a antha:eye_of_antha 3"); cmd("give @a antha:antha_upgrade_smithing_template 2"); cmd("give @a netherite_upgrade_smithing_template"); cmd("give @a antha:antha_spawn_block");
            cmd("setblock " + (spawn.getX() + 5) + " " + spawn.getY() + " " + (spawn.getZ() + 2) + " smithing_table"); });
        wait(20, "table", () -> use(spawn.offset(5, 0, 2)));
        wait(15, "template", () -> { mc.options.guiScale().set(4); mc.resizeDisplay(); on(() -> { sp().containerMenu.getSlot(0).setByPlayer(new ItemStack(ModItems.Antha_Upgrade)); sp().containerMenu.getSlot(1).setByPlayer(new ItemStack(Items.TRIDENT)); sp().containerMenu.getSlot(2).setByPlayer(new ItemStack(ModItems.Antha_Head)); }); });
        wait(15, "smithing", () -> { shot("smithing"); on(() -> { for (int i = 0; i < 3; i++) sp().containerMenu.getSlot(i).setByPlayer(ItemStack.EMPTY); }); mc.player.closeContainer(); mc.options.guiScale().set(0); mc.resizeDisplay(); });
        wait(5, "clear", () -> { cmd("setblock " + (spawn.getX() + 5) + " " + spawn.getY() + " " + (spawn.getZ() + 2) + " air"); tp(spawn.getX() + 3.5, spawn.getY(), spawn.getZ() + .5, "90 5"); mc.player.getInventory().selected = 0; });
        wait(20, "summon", () -> use(spawn));
        wait(4, "lightning", () -> { shot("e_lightning"); tp(spawn.getX() + 5.5, spawn.getY(), spawn.getZ() + .5, "90 -5"); });
        until(() -> antha() != null, 60, "antha", () -> {});
        for (int t : new int[]{2, 4, 4, 4, 5, 5, 6, 8, 10, 30, 30, 10, 10}) { wait(t, "rise", () -> { AnthaEntity a = antha(); String n = "e_" + a.tickCount; LOG.info("{} {} height above block {}", a.tickCount, a.getAction(), a.getY() - spawn.getY() - 1); shot(n); }); }
        until(() -> serverAntha() != null && !serverAntha().getFight().isEntering(), 300, "landed", () -> LOG.info("landed at {} on {}", serverAntha().position().subtract(Vec3.atBottomCenterOf(spawn)), serverAntha().getBlockStateOn().getBlock()));
        wait(5, "landed", () -> { shot("e_landed"); cmd("kill @e[type=antha:antha]"); LOG.info("ALL DONE"); });
        wait(30, "end", () -> {});
    }
    net.tsckey.dodo.entity.custom.EyeOfAnthaEntity eye() { for (var e : mc.level.entitiesForRendering()) if (e instanceof net.tsckey.dodo.entity.custom.EyeOfAnthaEntity x) return x; return null; }
    void eyeCheck() {
        Vec3[] from = {new Vec3(-300, 0, 200), new Vec3(3, 0, 2), new Vec3(8, 0, 0)}; String[] name = {"far", "below", "deck"};
        wait(20, "gear", () -> { cmd("clear @a"); cmd("give @a antha:eye_of_antha 16"); cmd("effect clear @a"); });
        for (int i = 0; i < 3; i++) { int n = i; Vec3[] p = new Vec3[1];
            wait(5, "go", () -> { Vec3 at = Vec3.atBottomCenterOf(spawn).add(from[n]); if (n == 2) tp(at.x, at.y, at.z, "90 0"); else { cmd("spreadplayers " + at.x + " " + at.z + " 0 1 under " + (spawn.getY() - 20) + " false @a"); } });
            wait(160, "look", () -> { Vec3 d = Vec3.atCenterOf(spawn).subtract(mc.player.position()); mc.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z))); mc.player.setXRot(n == 1 ? -75 : n == 0 ? -20 : -8); mc.options.hideGui = true; mc.player.getInventory().selected = 0; });
            wait(5, "throw", () -> { LOG.info("eye {} found {} spawn block {}", name[n], "", spawn); on(() -> LOG.info("findArk near and far: {}", net.tsckey.dodo.item.custom.EyeOfAnthaItem.findArk(sp().serverLevel(), sp().blockPosition()))); p[0] = mc.player.position(); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
            for (int t : new int[]{8, 12, 20, 30}) wait(t, "fly", () -> { var e = eye(); shot("eye_" + name[n] + "_" + (e == null ? "gone" + t : e.tickCount)); if (e != null) { Vec3 m = e.position().subtract(p[0]), d = Vec3.atCenterOf(spawn).subtract(p[0]); LOG.info("eye {} age {} moved {} ark is at {}", name[n], e.tickCount, m, d); } });
            wait(25, "over", () -> { int c = mc.player.getInventory().countItem(ModItems.Antha_Eye); LOG.info("eye {} over, still flying {} left in hand {}", name[n], eye() != null, c); });
        }
        wait(10, "end", () -> LOG.info("ALL DONE"));
        wait(20, "end", () -> {});
    }
    int fires() { int n = 0; for (BlockPos p : BlockPos.betweenClosed(spawn.offset(-30, -8, -35), spawn.offset(30, 15, 35))) if (mc.level.getBlockState(p).is(Blocks.FIRE)) n++; return n; }
}
