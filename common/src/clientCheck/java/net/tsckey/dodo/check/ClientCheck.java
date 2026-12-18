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
import net.minecraft.world.level.GameRules;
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
 * Scenarios: fight, entrance, entrance_night, eye, looks, ark, staff, staffs, slayed. Pictures land in build/client-check/screenshots.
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
    AnthaAction last; int actionAge; boolean look = true; boolean watchBolts; int bolts;

    void wait(int n, String name, Runnable r) { int[] c = {0}; steps.add(new Step(() -> ++c[0] >= n, n + 5, name, r)); }
    void until(BooleanSupplier b, int timeout, String name, Runnable r) { steps.add(new Step(b, timeout, name, r)); }
    MinecraftServer server() { return mc.getSingleplayerServer(); }
    ServerLevel world() { return server().getLevel(mc.level == null ? net.minecraft.world.level.Level.OVERWORLD : mc.level.dimension()); }
    ServerPlayer sp() { return server().getPlayerList().getPlayers().get(0); }
    void cmd(String c) { server().execute(() -> server().getCommands().performPrefixedCommand(server().createCommandSourceStack(), c)); }
    void on(Runnable r) { server().execute(() -> { try { r.run(); } catch (Throwable t) { LOG.error("server step", t); } }); }
    void shot(String n) { Screenshot.grab(mc.gameDirectory, n + ".png", mc.getMainRenderTarget(), t -> {}); LOG.info("shot {}", n); }
    AnthaEntity antha() { if (mc.level == null) return null; for (Entity e : mc.level.entitiesForRendering()) if (e instanceof AnthaEntity a) return a; return null; }
    AnthaEntity serverAntha() { for (Entity e : world().getAllEntities()) if (e instanceof AnthaEntity a && a.isAlive()) return a; return null; }
    long count(Class<?> c) { long n = 0; for (Entity e : mc.level.entitiesForRendering()) if (c.isInstance(e)) n++; return n; }

    public void message(Component m, boolean overlay) { LOG.info("message{}: {}", overlay ? " (overlay)" : "", m.getString()); }
    public void endTick(Minecraft c) { mc = c; try { tick(); } catch (Throwable t) { LOG.error("driver", t); mc.stop(); } }

    float lastHealth; final Map<Float, Integer> hits = new TreeMap<>();
    int camTicks;
    boolean shotDone(AnthaEntity a) { if (++camTicks > 3) { camTicks = 0; return true; } return false; }

    void tick() {
        if (!started) {
            if (mc.screen instanceof AccessibilityOnboardingScreen) { mc.options.onboardAccessibility = false; mc.setScreen(new TitleScreen()); }
            if (mc.screen instanceof TitleScreen && mc.getOverlay() == null && ++tick > 20) {
                started = true; ignoreInput(); mc.options.pauseOnLostFocus = false; mc.options.renderDistance().set(12);
                switch (SCENARIO) { case "fight" -> plan(); case "entrance", "entrance_night", "eye" -> entrance(); case "looks" -> looks(); case "ark" -> arkLooks(); case "staff" -> staff(); case "staffs" -> staffs(); case "slayed" -> slayed(); default -> throw new IllegalArgumentException("No such check: " + SCENARIO); }
                String name = "check" + System.currentTimeMillis();
                mc.createWorldOpenFlows().createFreshLevel(name, new LevelSettings(name, GameType.SPECTATOR, false, Difficulty.HARD, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                        new WorldOptions(20261216L, true, false), WorldPresets::createNormalWorldDimensions/*? if >=1.21 {*/, mc.screen/*?}*/);
            }
            return;
        }
        if (mc.player == null || mc.level == null) return;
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
            if (waited > s.timeout) LOG.error("TIMEOUT {}", s.name); else LOG.info("step {}", s.name);
            waited = 0; steps.poll(); s.run.run();
        }
    }

    void ignoreInput() {
        long w = mc.getWindow().getWindow();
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
    /** Every staff variant: held, from the side, up close, thrown and in the inventory. */
    void staffs() {
        look = false;
        var first = net.minecraft.client.CameraType.FIRST_PERSON; var front = net.minecraft.client.CameraType.THIRD_PERSON_FRONT;
        List<String> names = List.of("slayed_staff", "kalkabot_staff", "nasnas_staff", "miraj_staff");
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
