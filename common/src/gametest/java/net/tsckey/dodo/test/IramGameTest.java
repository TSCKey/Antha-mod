package net.tsckey.dodo.test;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21 {
import net.minecraft.server.network.CommonListenerCookie;
//?}
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.CollapseEntity;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.iram.BedScene;
import net.tsckey.dodo.iram.Dream;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.iram.Nightmare;
import net.tsckey.dodo.iram.Nightmares;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;
import net.tsckey.dodo.world.StructureProtection;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/** Being dragged to Iram, and getting home from there whatever happens. Every test has its own batch. */
public class IramGameTest {
    private static final BlockPos BED = new BlockPos(4, 2, 4);
    private static final int ARRIVED = Dream.SLEEP_TICKS + BedScene.END + Nightmare.FALL_TICKS + 15;
    private static final int BOSS = ARRIVED + Nightmare.BOSS_DELAY + 10;
    private static final int CLEAN = 60;
    /** From his death until everyone has the heart, and until they are home if one of them uses it then. */
    private static final int HEART_DELAY = NasnasEntity.TAKEN_TICK + Nightmare.HEART_SHOWN + 10;
    private static final int ENDING = HEART_DELAY + CollapseEntity.END + 10;
    private static final int TIMEOUT = 1000;
    private static final int LONG_TIMEOUT = 1500;

    // Setup

    private static void bed(GameTestHelper context, BlockPos head) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                context.setBlock(head.offset(x, -1, z), Blocks.STONE);
            }
        }
        var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        context.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD));
        context.setBlock(head.south(), bed.setValue(BedBlock.PART, BedPart.FOOT));
    }

    private static GameTestHelper ticking;

    /** Nobody listens at the other end of these connections, so the server doesn't tick their players by itself. */
    private static void tickPlayers(GameTestHelper context) {
        if (ticking != context) {
            ticking = context;
            context.onEachTick(() -> waitForArenas(context));
            context.onEachTick(() -> List.copyOf(server(context).getPlayerList().getPlayers()).forEach(player -> {
                player.connection.tick();
                if (player.isChangingDimension()) {
                    player.hasChangedDimension();
                }
                if (Iram.is(player.level())) {
                    // What their game says once it has loaded Iram.
                    player.setSprinting(true);
                }
            }));
        }
    }

    /**
     * Tests run much faster than the game, but chunks take as long to load as always. While an arena still loads, this makes ticks
     * about as long as they are for players. Otherwise what happens in it would depend on how fast the computer is.
     */
    private static void waitForArenas(GameTestHelper context) {
        if (Nightmares.of(server(context)).isClean() || (!isLoading(context, 0) && !isLoading(context, 1))) {
            return;
        }
        try {
            Thread.sleep(40);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Whether a part of an arena is there, but not everything. */
    private static boolean isLoading(GameTestHelper context, int slot) {
        ServerLevel iram = iram(context);
        BlockPos middle = Iram.getMiddle(slot);
        return iram.hasChunk(middle.getX() >> 4, middle.getZ() >> 4)
                && ChunkPos.rangeClosed(new ChunkPos(middle.offset(-34, 0, -34)), new ChunkPos(middle.offset(34, 0, 34)))
                .anyMatch(chunk -> !iram.areEntitiesLoaded(chunk.toLong()) || !iram.isPositionEntityTicking(chunk.getMiddleBlockPosition(Iram.FLOOR_Y)));
    }

    private static ServerPlayer join(GameTestHelper context, UUID id) {
        tickPlayers(context);
        ServerLevel world = context.getLevel();
        GameProfile profile = new GameProfile(id, "sleeper");
        //? if >=1.21 {
        CommonListenerCookie data = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(world.getServer(), world, profile, data.clientInformation());
        //?} else {
        /*ServerPlayer player = new ServerPlayer(world.getServer(), world, profile);
        *///?}
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        //? if >=26.1 {
        /*player = Modern.readSaved(player);
        *///?}
        world.getServer().getPlayerList().placeNewPlayer(connection, player/*? if >=1.21 {*/, data/*?}*/);
        //? if >=26.1 {
        /*player.connection.markClientLoaded();
        *///?}
        return player;
    }

    /** Someone with Dread in a bed. */
    private static ServerPlayer sleeper(GameTestHelper context, BlockPos head, Item... carried) {
        server(context).setDifficulty(Difficulty.HARD, true);
        bed(context, head);
        ServerPlayer player = join(context, UUID.randomUUID());
        player.setGameMode(GameType.SURVIVAL);
        Vec3 beside = context.absoluteVec(Vec3.atBottomCenterOf(head.east()));
        player.teleportTo(beside.x, beside.y, beside.z);
        for (Item item : carried) {
            player.getInventory().add(new ItemStack(item));
        }
        ModEffects.giveDread(player);
        sleep(context, player, head);
        return player;
    }

    /** Tests run at any time of the day, which a player wouldn't be allowed to sleep at. */
    private static void sleep(GameTestHelper context, ServerPlayer player, BlockPos head) {
        /*? if >=26.1 {*//*Modern.setDayTime(context.getLevel(), 18000);*//*?} else {*/context.getLevel().setDayTime(18000);/*?}*/
        // Or it would still count as day until the next tick, which wakes everyone.
        context.getLevel().updateSkyBrightness();
        player.startSleeping(context.absolutePos(head));
    }

    private static MinecraftServer server(GameTestHelper context) {
        return context.getLevel().getServer();
    }

    private static ServerLevel iram(GameTestHelper context) {
        return server(context).getLevel(Iram.LEVEL);
    }

    private static Nightmare nightmare(GameTestHelper context, ServerPlayer player) {
        Nightmare nightmare = Nightmares.of(server(context)).find(player);
        context.assertTrue(nightmare != null, "not in a nightmare");
        return nightmare;
    }

    private static void checkArrived(GameTestHelper context, ServerPlayer player) {
        context.assertTrue(Iram.is(player.level()), "in " + player.level().dimension().location());
        context.assertTrue(player.position().closerThan(Iram.getLanding(nightmare(context, player).getSlot()), 1.5), "landed at " + player.position());
    }

    private static void checkHome(GameTestHelper context, ServerPlayer player, BlockPos head) {
        context.assertTrue(player.level() == context.getLevel(), "in " + player.level().dimension().location());
        Vec3 bed = context.absoluteVec(Vec3.atBottomCenterOf(head));
        context.assertTrue(player.position().closerThan(bed, 4), player.position() + " is not beside the bed at " + bed);
        context.assertTrue(context.getLevel().noCollision(player), "woke up inside a block");
    }

    private static void checkClean(GameTestHelper context) {
        context.assertTrue(Nightmares.of(server(context)).isClean(), "an arena was not cleared: " + Nightmares.of(server(context)).describe());
        ServerLevel iram = iram(context);
        for (int slot = 0; slot < 2; slot++) {
            context.assertTrue(iram.getBlockState(Iram.getMiddle(slot).below()).isAir(), "blocks are left");
            context.assertTrue(iram.getEntitiesOfClass(Entity.class, new AABB(Iram.getMiddle(slot)).inflate(60)).isEmpty(), "entities are left");
        }
    }

    /**
     * Waits for the arena to be cleared, but at least this long. An arena has to be loaded for that, and tests run faster than
     * the game can load. It still has to beat the emergency limit.
     */
    private static void whenClean(GameTestHelper context, int delay, Runnable then) {
        context.startSequence().thenIdle(delay).thenWaitUntil(() -> checkClean(context)).thenExecute(() -> {
            context.assertTrue(context.getTick() < delay + 390, "clearing took until " + context.getTick());
            then.run();
        });
    }

    private static void finish(GameTestHelper context) {
        var players = server(context).getPlayerList();
        List.copyOf(players.getPlayers()).forEach(players::remove);
        context.succeed();
    }

    private static int count(ServerPlayer player, Item item) {
        return player.getInventory().countItem(item);
    }

    private static List<ItemEntity> itemsAt(GameTestHelper context, BlockPos head, Item item) {
        return context.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(context.absolutePos(head)).inflate(5), entity -> entity.getItem().is(item));
    }

    // The last phase

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_edge", timeoutTicks = LONG_TIMEOUT)
    public void edgeBreaksOffInTheLastPhase(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
        player.setHealth(1024);
        int phase3 = BOSS + net.tsckey.dodo.entity.ai.NasnasEnterGoal.ENTER_TICKS + 5;
        context.runAfterDelay(phase3, () -> nightmare(context, player).getBoss().setHealth(100));
        BlockPos[] middle = new BlockPos[1];
        context.runAfterDelay(phase3 + 40, () -> {
            middle[0] = Iram.getMiddle(nightmare(context, player).getSlot());
            context.assertTrue(!iram(context).getBlockState(middle[0].offset(0, -1, 18)).isAir(), "it broke without a warning");
        });
        context.runAfterDelay(phase3 + 140, () -> {
            ServerLevel iram = iram(context);
            NasnasEntity boss = nightmare(context, player).getBoss();
            context.assertTrue(boss.isFused() && boss.getFight().isInside(boss.position()), "fused " + boss.isFused() + " at " + boss.position());
            for (BlockPos gone : new BlockPos[]{new BlockPos(0, -1, 18), new BlockPos(-17, -1, 0), new BlockPos(16, 1, 2), new BlockPos(-7, 5, -19), new BlockPos(0, -5, 17)}) {
                context.assertTrue(iram.getBlockState(middle[0].offset(gone)).isAir(), gone + " is still there");
            }
            for (BlockPos stays : new BlockPos[]{new BlockPos(0, -1, 0), new BlockPos(0, -1, 14), new BlockPos(9, 2, 9), new BlockPos(9, 1, -8), new BlockPos(-9, 6, 9), new BlockPos(-10, 6, -9)}) {
                context.assertTrue(!iram.getBlockState(middle[0].offset(stays)).isAir(), stays + " is gone");
            }
        });
        context.runAfterDelay(phase3 + 150, () -> nightmare(context, player).getBoss().kill(/*? if >=26.1 {*//*iram(context)*//*?}*/));
        context.runAfterDelay(phase3 + 150 + HEART_DELAY, () -> useHeart(context, player));
        whenClean(context, phase3 + 150 + ENDING + CLEAN, () -> {
            checkHome(context, player, BED);
            finish(context);
        });
    }

    // Coming for the sleeper

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_way_in", timeoutTicks = LONG_TIMEOUT)
    public void dreadLeadsToIram(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(Dream.SLEEP_TICKS - 10, () -> context.assertTrue(Nightmares.of(server(context)).count() == 0, "he came too early"));
        context.runAfterDelay(Dream.SLEEP_TICKS + 60, () -> {
            context.assertTrue(player.isSleeping(), "not asleep anymore");
            player.stopSleepInBed(false, true);
            context.assertTrue(player.isSleeping(), "could get up");
            context.assertTrue(!player.hurt(context.getLevel().damageSources().magic(), 5) && player.getHealth() == 20, "could be hurt");
            context.assertTrue(!player.isSleepingLongEnough(), "the night would be skipped");
        });
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            context.assertTrue(!ModEffects.hasDread(player), "still has Dread");
            context.assertTrue(AdvancementGameTest.has(player, "enter_iram"), "no advancement for arriving");
            context.assertTrue(player.getHealth() == 20, "the fall hurt");
            ServerLevel iram = iram(context);
            context.assertTrue(iram.getBlockState(player.blockPosition().below()).is(ModBlocks.Burning_Crack), "not on the crack");
            context.assertTrue(StructureProtection.stops(player, iram, player.blockPosition().below()), "Iram can be changed");
            context.assertTrue(nightmare(context, player).getBoss() == null, "he is already there");
        });
        context.runAfterDelay(BOSS, () -> {
            NasnasEntity boss = nightmare(context, player).getBoss();
            context.assertTrue(boss != null && boss.isAlive() && boss.getHealth() == 850, "no Nasnas: " + boss);
            boss.setHealth(0);
        });
        context.runAfterDelay(HEART, () -> useHeart(context, player));
        context.runAfterDelay(BOSS + ENDING, () -> {
            checkHome(context, player, BED);
            context.assertTrue(player.getHealth() == 20 && !player.hasEffect(MobEffects.WEAKNESS), "punished for winning");
        });
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_no_staff", timeoutTicks = TIMEOUT)
    public void withoutTheStaffHeOnlyStares(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Kalkabot_Staff);
        context.runAfterDelay(Dream.SLEEP_TICKS + 30, () -> context.assertTrue(
                !context.getLevel().getEntitiesOfClass(Entity.class, new AABB(player.blockPosition()).inflate(8), entity -> entity.getType() == ModEntities.JATHOOM).isEmpty(), "he didn't come"));
        context.runAfterDelay(Dream.SLEEP_TICKS + BedScene.STARE_END + 10, () -> {
            context.assertTrue(player.level() == context.getLevel() && Nightmares.of(server(context)).count() == 0, "was dragged away");
            context.assertTrue(ModEffects.hasDread(player), "lost Dread");
            context.assertTrue(player.isSleepingLongEnough() || !player.isSleeping(), "the night never ends");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_peaceful", timeoutTicks = TIMEOUT)
    public void heDoesNotComeInPeaceful(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        server(context).setDifficulty(Difficulty.PEACEFUL, true);
        context.runAfterDelay(Dream.SLEEP_TICKS + 20, () -> {
            context.assertTrue(Nightmares.of(server(context)).count() == 0, "he came");
            context.assertTrue(ModEffects.hasDread(player), "lost Dread");
            server(context).setDifficulty(Difficulty.HARD, true);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_skip", timeoutTicks = TIMEOUT)
    public void sceneCanBeSkippedTheSecondTime(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(Dream.SLEEP_TICKS + 20, () -> player.setShiftKeyDown(true));
        context.runAfterDelay(Dream.SLEEP_TICKS + 30, () -> {
            context.assertTrue(player.level() == context.getLevel(), "skipped the first time");
            player.setShiftKeyDown(false);
        });
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 20, () -> {
            checkHome(context, player, BED);
            ModEffects.giveDread(player);
            sleep(context, player, BED);
        });
        context.runAfterDelay(ARRIVED + 20 + Dream.SLEEP_TICKS + 20, () -> player.setShiftKeyDown(true));
        context.runAfterDelay(ARRIVED + 20 + Dream.SLEEP_TICKS + 30, () -> {
            checkArrived(context, player);
            finish(context);
        });
    }

    // Losing

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_death", timeoutTicks = TIMEOUT)
    public void dyingIsOnlyANightmare(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff, Items.DIAMOND);
        player.giveExperienceLevels(12);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 400));
            player.hurt(iram(context).damageSources().magic(), 1000);
            context.assertTrue(player.isAlive(), "died");
            context.assertTrue(!player.hurt(iram(context).damageSources().magic(), 1000), "can be hurt while waking up");
        });
        context.runAfterDelay(ARRIVED + 5, () -> {
            checkHome(context, player, BED);
            context.assertTrue(player.getHealth() == 6, "woke with " + player.getHealth());
            context.assertTrue(player.hasEffect(MobEffects.WEAKNESS) && !player.hasEffect(MobEffects.POISON), "wrong effects " + player.getActiveEffects());
            context.assertTrue(!ModEffects.hasDread(player), "still has Dread");
            context.assertTrue(count(player, ModItems.Miraj_Staff) == 1 && count(player, Items.DIAMOND) == 1 && player.experienceLevel == 12, "lost something");
            context.assertTrue(player.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DEATHS)) == 0, "counted as a death");
            context.assertTrue(!player.isSpectator(), "a spectator, as after dying in hardcore");
        });
        whenClean(context, ARRIVED + CLEAN, () -> {
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_totem", timeoutTicks = TIMEOUT)
    public void totemWorksInIram(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 5, () -> {
            context.assertTrue(Iram.is(player.level()) && player.getOffhandItem().isEmpty(), "the totem didn't help");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_fall", timeoutTicks = TIMEOUT)
    public void fallingOffCostsHealthAndDropsBackIn(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.teleportTo(player.getX() + 30, Iram.FLOOR_Y - 40, 0);
            iram(context).addFreshEntity(new ItemEntity(iram(context), player.getX(), Iram.FLOOR_Y - 50, 0, new ItemStack(Items.EMERALD), 0, 0, 0));
        });
        context.runAfterDelay(ARRIVED + 15, () -> {
            context.assertTrue(player.getHealth() >= 12 && player.getHealth() < 14, "has " + player.getHealth());
            BlockPos middle = Iram.getMiddle(nightmare(context, player).getSlot());
            context.assertTrue(player.getY() >= Iram.FLOOR_Y && player.position().closerThan(Vec3.atCenterOf(middle), 20), "is at " + player.position());
            context.assertTrue(iram(context).getEntitiesOfClass(ItemEntity.class, new AABB(middle).inflate(12)).size() == 1, "the item is gone");
            finish(context);
        });
    }

    // Getting home

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_no_bed", timeoutTicks = TIMEOUT)
    public void wakesBesideAMissingBed(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            context.setBlock(BED, Blocks.AIR);
            context.setBlock(BED.south(), Blocks.LAVA);
            context.setBlock(BED.south(), Blocks.AIR);
            player.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 5, () -> {
            checkHome(context, player, BED);
            context.assertTrue(!context.getLevel().getBlockState(player.blockPosition().below()).isAir(), "woke in the air");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_nothing_left", timeoutTicks = TIMEOUT)
    public void wakesAtSpawnIfNothingIsLeft(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED.above(20), ModItems.Miraj_Staff);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            for (BlockPos pos : BlockPos.betweenClosed(BED.offset(-2, 19, -2), BED.offset(2, 20, 2))) {
                context.setBlock(pos.immutable(), Blocks.AIR);
            }
            player.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 5, () -> {
            Vec3 spawn = Vec3.atCenterOf(server(context).overworld().getSharedSpawnPos());
            context.assertTrue(player.level() == server(context).overworld(), "in " + player.level().dimension().location());
            context.assertTrue(player.position().subtract(spawn).horizontalDistance() < 8, "woke at " + player.position() + ", spawn is " + spawn);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave", timeoutTicks = TIMEOUT)
    public void leavingTheGameCountsAsLosing(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer[] back = new ServerPlayer[1];
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.drop(new ItemStack(Items.EMERALD, 3), false);
            player.disconnect();
            server(context).getPlayerList().remove(player);
        });
        whenClean(context, ARRIVED + CLEAN, () -> {
            context.assertTrue(itemsAt(context, BED, Items.EMERALD).size() == 1, "the emeralds didn't come home");
            itemsAt(context, BED, Items.EMERALD).forEach(Entity::discard);
            back[0] = join(context, player.getUUID());
            context.assertTrue(Iram.is(back[0].level()), "the test is wrong: saved in " + back[0].level().dimension().location());
            context.runAfterDelay(5, () -> {
                checkHome(context, back[0], BED);
                context.assertTrue(back[0].getHealth() == 6 && back[0].hasEffect(MobEffects.WEAKNESS), "didn't lose");
                context.assertTrue(count(back[0], ModItems.Miraj_Staff) == 1, "lost the staff");
                finish(context);
            });
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_bed", timeoutTicks = TIMEOUT)
    public void leavingDuringTheSceneCostsNothing(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer[] back = new ServerPlayer[1];
        context.runAfterDelay(Dream.SLEEP_TICKS + 50, () -> {
            nightmare(context, player);
            player.disconnect();
            server(context).getPlayerList().remove(player);
        });
        // Nobody loaded the arena yet, and tests run faster than the game can load. It still has to beat the emergency limit.
        context.startSequence().thenIdle(Dream.SLEEP_TICKS + 55).thenWaitUntil(() -> checkClean(context)).thenExecute(() -> {
            context.assertTrue(context.getTick() < Dream.SLEEP_TICKS + 450, "clearing took until " + context.getTick());
            context.assertTrue(!context.getBlockState(BED).getValue(BedBlock.OCCUPIED), "the bed stays occupied");
            context.assertTrue(context.getLevel().getEntitiesOfClass(Entity.class, new AABB(context.absolutePos(BED)).inflate(8), entity -> entity.getType() == ModEntities.JATHOOM).isEmpty(), "he is still there");
            back[0] = join(context, player.getUUID());
        }).thenIdle(5).thenExecute(() -> {
            checkHome(context, back[0], BED);
            context.assertTrue(back[0].getHealth() == 20 && ModEffects.hasDread(back[0]), "it cost something");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_stranger", timeoutTicks = TIMEOUT)
    public void nobodyStaysInIramWithoutANightmare(GameTestHelper context) {
        ServerPlayer player = join(context, UUID.randomUUID());
        player.setGameMode(GameType.SURVIVAL);
        player.teleportTo(iram(context), 0, Iram.FLOOR_Y, 0, /*? if >=26.1 {*//*java.util.Set.of(), *//*?}*/0, 0/*? if >=26.1 {*//*, true*//*?}*/);
        context.runAfterDelay(5, () -> {
            context.assertTrue(player.level().dimension() == Level.OVERWORLD, "still in Iram");
            context.assertTrue(player.getHealth() == 20, "was punished");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_dread_death", timeoutTicks = TIMEOUT)
    public void dreadSurvivesDeath(GameTestHelper context) {
        ServerPlayer player = join(context, UUID.randomUUID());
        player.setGameMode(GameType.SURVIVAL);
        ModEffects.giveDread(player);
        player.hasChangedDimension();
        player.hurt(context.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
        context.assertTrue(player.isDeadOrDying(), "is alive");
        ServerPlayer reborn = server(context).getPlayerList().respawn(player, false/*? if >=1.21 {*/, Entity.RemovalReason.KILLED/*?}*/);
        context.runAfterDelay(5, () -> {
            context.assertTrue(ModEffects.hasDread(reborn), "Dread is gone");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_peaceful_fight", timeoutTicks = TIMEOUT)
    public void peacefulCallsTheFightOff(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(BOSS, () -> {
            context.assertTrue(nightmare(context, player).getBoss() != null, "no Nasnas");
            server(context).setDifficulty(Difficulty.PEACEFUL, true);
        });
        context.runAfterDelay(BOSS + 10, () -> {
            server(context).setDifficulty(Difficulty.HARD, true);
            checkHome(context, player, BED);
            context.assertTrue(player.getHealth() == 20 && !player.hasEffect(MobEffects.WEAKNESS), "was punished");
            context.assertTrue(ModEffects.hasDread(player), "can't try again");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_thrown", timeoutTicks = TIMEOUT)
    public void thrownStaffComesHome(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, player);
            player.getInventory().clearContent();
            AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(iram(context), player, new ItemStack(ModItems.Miraj_Staff));
            staff.pickup = AbstractArrow.Pickup.ALLOWED;
            staff.setPos(player.position().add(0, 8, 0));
            iram(context).addFreshEntity(staff);
            player.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 5, () -> {
            checkHome(context, player, BED);
            context.assertTrue(count(player, ModItems.Miraj_Staff) == 1, "has " + count(player, ModItems.Miraj_Staff) + " staffs");
        });
        whenClean(context, ARRIVED + CLEAN, () -> {
            context.assertTrue(itemsAt(context, BED, ModItems.Miraj_Staff).isEmpty(), "there are two now");
            finish(context);
        });
    }

    // The ending

    /** Beaten by this player, or by nobody. */
    private static void beat(GameTestHelper context, ServerPlayer dreamer, @Nullable ServerPlayer killer) {
        NasnasEntity boss = nightmare(context, dreamer).getBoss();
        context.assertTrue(boss != null && boss.isAlive(), "no Nasnas");
        if (killer != null) {
            boss.setLastHurtByPlayer(killer/*? if >=26.1 {*//*, 100*//*?}*/);
        }
        boss.setHealth(0);
    }

    private static ItemStack named(Item item) {
        ItemStack staff = new ItemStack(item);
        staff.setDamageValue(17);
        AnthaStaff.setMode(staff, StaffMode.LAUNCH);
        //? if >=1.21 {
        staff.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("Mine"));
        //?} else {
        /*staff.setHoverName(Component.literal("Mine"));
        staff.enchant(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING, 3);
        *///?}
        return staff;
    }

    //? if >=1.21 {
    private static ItemStack enchanted(GameTestHelper context, ItemStack staff) {
        staff.enchant(context.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING), 3);
        return staff;
    }
    //?} else {
    /*private static ItemStack enchanted(GameTestHelper context, ItemStack staff) {
        return staff;
    }
    *///?}

    private static void checkUpgraded(GameTestHelper context, ServerPlayer player) {
        ItemStack staff = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.Nasnas_Staff)).findFirst().orElse(player.getOffhandItem());
        context.assertTrue(count(player, ModItems.Nasnas_Staff) == 1 && count(player, ModItems.Miraj_Staff) == 0, "not upgraded: " + staff);
        context.assertTrue(staff.getDamageValue() == 17 && staff.getHoverName().getString().equals("Mine") && AnthaStaff.getMode(staff) == StaffMode.LAUNCH
                && staff.isEnchanted(), "something got lost: " + staff + " " + staff.getHoverName().getString() + " " + staff.getDamageValue());
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_last_hit", timeoutTicks = LONG_TIMEOUT)
    public void lastHitDecidesWhoseStaffIsUpgraded(GameTestHelper context) {
        BlockPos other = BED.east(6);
        ServerPlayer near = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer far = sleeper(context, other);
        far.getInventory().setItem(20, enchanted(context, named(ModItems.Miraj_Staff)));
        context.runAfterDelay(BOSS, () -> {
            Vec3 boss = nightmare(context, near).getBoss().position();
            near.teleportTo(boss.x, boss.y, boss.z + 2);
            far.teleportTo(boss.x, boss.y, boss.z + 9);
            beat(context, near, far);
        });
        context.runAfterDelay(BOSS + 20, () -> {
            for (ServerPlayer player : List.of(near, far)) {
                context.assertTrue(!player.hurt(iram(context).damageSources().magic(), 1000), "can still be hurt");
            }
        });
        // It doesn't matter who uses the heart.
        context.runAfterDelay(HEART, () -> useHeart(context, near));
        context.runAfterDelay(HEART + 10, () -> {
            context.assertTrue(count(far, ModItems.Heart_Of_Iram) == 0, "the other heart is still there");
            context.assertTrue(Iram.is(near.level()) && Iram.is(far.level()), "woke up too early");
            var collapses = iram(context).getEntitiesOfClass(CollapseEntity.class, new AABB(far.blockPosition()).inflate(30));
            context.assertTrue(collapses.size() == 1 && collapses.get(0).getCenter().is(ModItems.Miraj_Staff), "collapses: " + collapses);
        });
        context.runAfterDelay(BOSS + ENDING, () -> {
            checkHome(context, near, BED);
            checkHome(context, far, other);
            checkUpgraded(context, far);
            context.assertTrue(count(near, ModItems.Miraj_Staff) == 1 && count(near, ModItems.Nasnas_Staff) == 0, "one win upgraded two staffs");
            context.assertTrue(near.getHealth() == 20 && far.getHealth() == 20, "somebody was hurt");
        });
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_nearest", timeoutTicks = LONG_TIMEOUT)
    public void nearestStaffIsUpgradedIfTheKillerHasNone(GameTestHelper context) {
        ServerPlayer killer = sleeper(context, BED);
        ServerPlayer holder = sleeper(context, BED.east(6));
        holder.setItemInHand(InteractionHand.OFF_HAND, enchanted(context, named(ModItems.Miraj_Staff)));
        context.runAfterDelay(BOSS, () -> beat(context, killer, killer));
        context.runAfterDelay(HEART, () -> useHeart(context, killer));
        context.runAfterDelay(BOSS + ENDING, () -> {
            checkHome(context, killer, BED);
            checkUpgraded(context, holder);
            context.assertTrue(count(killer, ModItems.Heart_Of_Iram) == 0, "a heart as well");
            finish(context);
        });
    }

    private static final int HEART = BOSS + HEART_DELAY;

    private static List<ItemEntity> hearts(GameTestHelper context, ServerPlayer player) {
        return iram(context).getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(40), item -> item.getItem().is(ModItems.Heart_Of_Iram));
    }

    private static List<CollapseEntity> collapses(GameTestHelper context, ServerPlayer player) {
        return iram(context).getEntitiesOfClass(CollapseEntity.class, player.getBoundingBox().inflate(40));
    }

    private static void useHeart(GameTestHelper context, ServerPlayer player) {
        context.assertTrue(Iram.is(player.level()) && collapses(context, player).isEmpty(), "Iram didn't wait for the heart to be used");
        context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 1, "has " + count(player, ModItems.Heart_Of_Iram) + " hearts");
        InteractionHand hand = player.getOffhandItem().is(ModItems.Heart_Of_Iram) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        for (int slot = 0; slot < 36 && hand == InteractionHand.MAIN_HAND; slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.Heart_Of_Iram)) {
                ItemStack held = player.getMainHandItem();
                player.setItemInHand(hand, player.getInventory().getItem(slot));
                if (slot != player.getInventory()/*? if >=26.1 {*//*.getSelectedSlot()*//*?} else {*/.selected/*?}*/) {
                    player.getInventory().setItem(slot, held);
                }
                break;
            }
        }
        player.getItemInHand(hand).use(player.level(), player, hand);
        context.assertTrue(collapses(context, player).size() == 1, "nothing happened");
        context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 0, "still has the heart");
    }

    private static void checkNoHeart(GameTestHelper context, ServerPlayer player) {
        context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 0 && itemsAt(context, BED, ModItems.Heart_Of_Iram).isEmpty(), "the heart left Iram");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_heart", timeoutTicks = LONG_TIMEOUT)
    public void heartIsTheWayOutWithoutAStaff(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(BOSS, () -> {
            player.getInventory().clearContent();
            Vec3 boss = nightmare(context, player).getBoss().position();
            player.teleportTo(boss.x, boss.y, boss.z + 8);
            beat(context, player, player);
        });
        context.runAfterDelay(BOSS + NasnasEntity.TAKEN_TICK + 20, () -> {
            context.assertTrue(hearts(context, player).size() == 1 && count(player, ModItems.Heart_Of_Iram) == 0, "he should leave it where he fell");
            context.assertTrue(!hearts(context, player).get(0).hurt(iram(context).damageSources().lava(), 100), "it burns");
        });
        context.runAfterDelay(HEART, () -> {
            context.assertTrue(hearts(context, player).isEmpty(), "still lies there");
            useHeart(context, player);
            context.assertTrue(collapses(context, player).get(0).getCenter().is(ModItems.Heart_Of_Iram), "no heart to go into");
            context.assertTrue(!player.hurt(iram(context).damageSources().magic(), 1000), "can be hurt");
        });
        context.runAfterDelay(BOSS + ENDING, () -> {
            checkHome(context, player, BED);
            context.assertTrue(player.getHealth() == 20 && !player.hasEffect(MobEffects.WEAKNESS), "punished for winning");
        });
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            checkNoHeart(context, player);
            finish(context);
        });
    }

    /** What makes room for it comes back. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_heart_full", timeoutTicks = LONG_TIMEOUT)
    public void heartFitsIntoAFullInventory(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer other = sleeper(context, BED.east(6));
        context.runAfterDelay(BOSS, () -> {
            for (ServerPlayer full : List.of(player, other)) {
                for (int slot = 0; slot < 36; slot++) {
                    full.getInventory().setItem(slot, new ItemStack(slot < 35 ? Items.STONE : Items.DIAMOND, 64));
                }
            }
            player.getInventory().setItem(35, enchanted(context, named(ModItems.Miraj_Staff)));
            player.getInventory().setItem(34, new ItemStack(Items.DIAMOND, 64));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            beat(context, player, player);
        });
        context.runAfterDelay(HEART, () -> {
            context.assertTrue(other.getOffhandItem().is(ModItems.Heart_Of_Iram) && count(other, Items.DIAMOND) == 64, "should be in the other hand");
            context.assertTrue(count(player, Items.DIAMOND) == 0 && count(player, ModItems.Miraj_Staff) == 1, "the diamonds should make room, not the staff");
            useHeart(context, player);
        });
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            checkHome(context, player, BED);
            checkUpgraded(context, player);
            for (ServerPlayer full : List.of(player, other)) {
                context.assertTrue(count(full, Items.DIAMOND) == 64 && itemsAt(context, BED, Items.DIAMOND).isEmpty(), "has " + count(full, Items.DIAMOND) + " diamonds");
                checkNoHeart(context, full);
            }
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_heart_staff", timeoutTicks = LONG_TIMEOUT)
    public void staffFoundLateIsStillUpgraded(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(BOSS, () -> {
            player.getInventory().clearContent();
            beat(context, player, player);
        });
        context.runAfterDelay(HEART, () -> {
            player.getInventory().setItem(20, enchanted(context, named(ModItems.Miraj_Staff)));
            useHeart(context, player);
        });
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            checkHome(context, player, BED);
            checkUpgraded(context, player);
            checkNoHeart(context, player);
            finish(context);
        });
    }

    /** Nothing happens until it is used, and there is no way to lose it. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_heart_kept", timeoutTicks = 3500)
    public void heartWaitsAndCannotBeLost(GameTestHelper context) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        context.runAfterDelay(BOSS, () -> beat(context, player, player));
        context.runAfterDelay(HEART, () -> {
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.Heart_Of_Iram));
            player.drop(player.getInventory().removeItemNoUpdate(slot), false);
            context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 0, "didn't drop it");
        });
        context.runAfterDelay(HEART + 5, () -> {
            context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 1 && hearts(context, player).isEmpty(), "it should come back");
            player.getInventory().clearContent();
            player.getInventory().setItem(3, enchanted(context, named(ModItems.Miraj_Staff)));
        });
        int late = HEART + 20 * 95;
        context.runAfterDelay(late, () -> useHeart(context, player));
        whenClean(context, late + CollapseEntity.END + CLEAN, () -> {
            checkHome(context, player, BED);
            checkUpgraded(context, player);
            checkNoHeart(context, player);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_winner_left", timeoutTicks = LONG_TIMEOUT)
    public void othersCanLeaveIfTheWinnerIsGone(GameTestHelper context) {
        ServerPlayer winner = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer other = sleeper(context, BED.east(6), ModItems.Miraj_Staff);
        context.runAfterDelay(BOSS, () -> beat(context, winner, winner));
        context.runAfterDelay(BOSS + 20, () -> {
            winner.disconnect();
            server(context).getPlayerList().remove(winner);
        });
        context.runAfterDelay(HEART, () -> useHeart(context, other));
        whenClean(context, BOSS + ENDING + CLEAN, () -> {
            checkHome(context, other, BED.east(6));
            context.assertTrue(count(other, ModItems.Miraj_Staff) == 1 && count(other, ModItems.Nasnas_Staff) == 0, "one win upgraded two staffs");
            checkNoHeart(context, other);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_heart_outside", timeoutTicks = TIMEOUT)
    public void heartStaysButOnlyWorksInIram(GameTestHelper context) {
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(8, 1, 8))) {
            context.setBlock(pos.immutable(), Blocks.STONE);
        }
        ServerPlayer player = join(context, UUID.randomUUID());
        player.setGameMode(GameType.SURVIVAL);
        Vec3 place = context.absoluteVec(new Vec3(6.5, 2, 6.5));
        player.teleportTo(place.x, place.y, place.z);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Heart_Of_Iram));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.Miraj_Staff));
        player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(player.getOffhandItem().is(ModItems.Miraj_Staff), "works outside of Iram");
        Vec3 far = context.absoluteVec(new Vec3(1, 2, 1));
        ItemEntity lying = new ItemEntity(context.getLevel(), far.x, far.y, far.z, new ItemStack(ModItems.Heart_Of_Iram), 0, 0, 0);
        net.minecraft.nbt.CompoundTag old = lying.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        old.putShort("Age", (short) 5995);
        lying.load(old);
        context.getLevel().addFreshEntity(lying);
        context.runAfterDelay(20, () -> {
            context.assertTrue(count(player, ModItems.Heart_Of_Iram) == 1, "disappeared from the inventory");
            context.assertTrue(lying.isAlive() && !lying.hurt(context.getLevel().damageSources().cactus(), 100), "disappeared from the ground");
            lying.discard();
            finish(context);
        });
    }

    /** Leaves the game this long after he was beaten, and comes back. */
    private static void leaveDuringTheEnding(GameTestHelper context, int delay, boolean staff) {
        ServerPlayer player = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer[] back = new ServerPlayer[1];
        context.runAfterDelay(BOSS, () -> {
            player.getInventory().clearContent();
            if (staff) {
                player.getInventory().setItem(3, enchanted(context, named(ModItems.Miraj_Staff)));
            }
            beat(context, player, player);
        });
        if (delay > HEART_DELAY) {
            context.runAfterDelay(HEART, () -> useHeart(context, player));
        }
        context.runAfterDelay(BOSS + delay, () -> {
            context.assertTrue(Iram.is(player.level()), "already home");
            player.disconnect();
            server(context).getPlayerList().remove(player);
        });
        whenClean(context, BOSS + delay + CLEAN, () -> {
            back[0] = join(context, player.getUUID());
            context.runAfterDelay(5, () -> {
                checkHome(context, back[0], BED);
                context.assertTrue(back[0].getHealth() == 20 && !back[0].hasEffect(MobEffects.WEAKNESS), "lost after winning");
                if (staff) {
                    checkUpgraded(context, back[0]);
                }
                checkNoHeart(context, back[0]);
                finish(context);
            });
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_dying", timeoutTicks = LONG_TIMEOUT)
    public void leavingWhileHeDiesCountsAsWinning(GameTestHelper context) {
        leaveDuringTheEnding(context, 20, true);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_collapse", timeoutTicks = LONG_TIMEOUT)
    public void leavingWhileIramCollapsesCountsAsWinning(GameTestHelper context) {
        leaveDuringTheEnding(context, HEART_DELAY + 60, true);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_no_staff", timeoutTicks = LONG_TIMEOUT)
    public void leavingWithoutAStaffCountsAsWinning(GameTestHelper context) {
        leaveDuringTheEnding(context, 20, false);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_heart", timeoutTicks = LONG_TIMEOUT)
    public void leavingBeforeUsingTheHeartCountsAsWinning(GameTestHelper context) {
        leaveDuringTheEnding(context, HEART_DELAY, false);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_leave_heart_staff", timeoutTicks = LONG_TIMEOUT)
    public void leavingWithTheHeartStillUpgradesTheStaff(GameTestHelper context) {
        leaveDuringTheEnding(context, HEART_DELAY, true);
    }

    // More than one

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_together", timeoutTicks = TIMEOUT)
    public void sleepersNearbyAreDraggedInTogether(GameTestHelper context) {
        BlockPos other = BED.east(6);
        ServerPlayer first = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer second = sleeper(context, other);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, first);
            checkArrived(context, second);
            context.assertTrue(nightmare(context, first) == nightmare(context, second), "two nightmares");
            // Far enough from the other one, who would pick it up.
            BlockPos gate = Iram.getGate(nightmare(context, first).getSlot());
            iram(context).addFreshEntity(new ItemEntity(iram(context), gate.getX() + 0.5, gate.getY() + 0.5, gate.getZ() + 0.5, new ItemStack(Items.EMERALD), 0, 0, 0));
            first.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + 20, () -> {
            checkHome(context, first, BED);
            context.assertTrue(Iram.is(second.level()), "the other one has to go on");
        });
        context.runAfterDelay(BOSS + 20, () -> {
            NasnasEntity boss = nightmare(context, second).getBoss();
            context.assertTrue(boss != null && boss.isAlive(), "no Nasnas");
            second.hurt(iram(context).damageSources().magic(), 1000);
        });
        whenClean(context, BOSS + 20 + CLEAN, () -> {
            checkHome(context, second, other);
            context.assertTrue(itemsAt(context, other, Items.EMERALD).size() + count(second, Items.EMERALD) == 1, "the emerald didn't come to the last bed");
            finish(context);
        });
    }

    /** How many hits he can take, which the game's limit for health mustn't change. */
    private static void checkToughness(GameTestHelper context, NasnasEntity boss, int extraPlayers) {
        boss.setHealth(boss.getMaxHealth());
        boss.invulnerableTime = 0;
        boss.hurt(iram(context).damageSources().genericKill(), 100);
        double hits = boss.getMaxHealth() / (boss.getMaxHealth() - boss.getHealth());
        double expected = (NasnasEntity.BASE_HEALTH + 100 * extraPlayers) / 100;
        context.assertTrue(Math.abs(hits - expected) < 0.01, "can take " + hits + " hits instead of " + expected);
        boss.setHealth(boss.getMaxHealth());
    }

    /** One is beaten, one lands the last hit, and one only helps. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_three", timeoutTicks = LONG_TIMEOUT)
    public void threePlayersFightTogether(GameTestHelper context) {
        BlockPos[] beds = {BED, BED.east(6), BED.south(7)};
        ServerPlayer[] players = new ServerPlayer[3];
        for (int i = 0; i < 3; i++) {
            players[i] = sleeper(context, beds[i], ModItems.Miraj_Staff);
        }
        context.runAfterDelay(BOSS, () -> {
            Nightmare nightmare = nightmare(context, players[0]);
            NasnasEntity boss = nightmare.getBoss();
            for (ServerPlayer player : players) {
                context.assertTrue(nightmare(context, player) == nightmare, "not in the same nightmare");
                context.assertTrue(boss.getFight().fighters(iram(context)).contains(player), "not a part of the fight");
            }
            checkToughness(context, boss, 2);
            players[0].hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(BOSS + 20, () -> {
            checkHome(context, players[0], beds[0]);
            context.assertTrue(players[0].hasEffect(MobEffects.WEAKNESS), "not beaten");
            // It is night, and monsters would find them while the others go on.
            players[0].setInvulnerable(true);
            context.assertTrue(Iram.is(players[1].level()) && Iram.is(players[2].level()), "the others have to go on");
            checkToughness(context, nightmare(context, players[1]).getBoss(), 2);
            beat(context, players[1], players[2]);
        });
        context.runAfterDelay(BOSS + 20 + HEART_DELAY, () -> useHeart(context, players[1]));
        whenClean(context, BOSS + 20 + ENDING + CLEAN, () -> {
            for (int i = 0; i < 3; i++) {
                checkHome(context, players[i], beds[i]);
                context.assertTrue(count(players[i], ModItems.Nasnas_Staff) == (i == 2 ? 1 : 0) && count(players[i], ModItems.Miraj_Staff) == (i == 2 ? 0 : 1), "wrong staff for player " + i);
            }
            context.assertTrue(!players[1].hasEffect(MobEffects.WEAKNESS) && !players[2].hasEffect(MobEffects.WEAKNESS), "punished for winning");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "iram_two_fights", timeoutTicks = TIMEOUT)
    public void twoFightsAtOnceDoNotMeet(GameTestHelper context) {
        BlockPos far = BED.east(40);
        ServerPlayer first = sleeper(context, BED, ModItems.Miraj_Staff);
        ServerPlayer second = sleeper(context, far, ModItems.Miraj_Staff);
        context.runAfterDelay(ARRIVED, () -> {
            checkArrived(context, first);
            checkArrived(context, second);
            context.assertTrue(Math.abs(first.getX() - second.getX()) == Iram.SPACING, "too close: " + first.position() + " and " + second.position());
            first.hurt(iram(context).damageSources().magic(), 1000);
        });
        context.runAfterDelay(ARRIVED + CLEAN, () -> {
            checkHome(context, first, BED);
            context.assertTrue(Iram.is(second.level()), "the other fight ended too");
            context.assertTrue(!iram(context).getBlockState(Iram.getMiddle(nightmare(context, second).getSlot()).below()).isAir(), "the other arena is gone");
            second.hurt(iram(context).damageSources().magic(), 1000);
        });
        whenClean(context, ARRIVED + CLEAN * 2, () -> {
            checkHome(context, second, far);
            finish(context);
        });
    }
}
