package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ai.NasnasEnterGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import net.tsckey.dodo.entity.custom.NasnasShadowEntity;

import java.util.List;
import java.util.function.BooleanSupplier;

/** The Nasnas' attacks, on a floor in the overworld. Every test has its own batch. What happens to Iram itself is in IramGameTest. */
public class NasnasGameTest {
    private static final BlockPos FLOOR = new BlockPos(4, 40, 4);
    private static final int SIZE = 22;
    private static final int TIMEOUT = 900;
    /** Nothing hurts players who have just joined. */
    private static final int JOINED = 65;
    private static final int READY = NasnasEnterGoal.ENTER_TICKS + 10;

    // Setup

    private static void floor(GameTestHelper context, Block block) {
        ServerLevel world = context.getLevel();
        ChunkPos middle = new ChunkPos(context.absolutePos(FLOOR));
        ChunkPos.rangeClosed(middle, 3).forEach(chunk -> world.setChunkForced(chunk.x, chunk.z, true));
        ChunkPos.rangeClosed(middle, 5).forEach(chunk -> world.getChunk(chunk.x, chunk.z));
        for (int x = -SIZE; x <= SIZE; x++) {
            for (int z = -SIZE; z <= SIZE; z++) {
                context.setBlock(FLOOR.offset(x, 0, z), block);
            }
        }
    }

    private static Vec3 at(GameTestHelper context, double x, double z) {
        return context.absoluteVec(Vec3.atBottomCenterOf(FLOOR.above())).add(x, 0, z);
    }

    private static NasnasEntity nasnas(GameTestHelper context, double x, double z) {
        floor(context, Blocks.STONE);
        return NasnasEntity.summon(context.getLevel(), BlockPos.containing(at(context, x, z)), context.absolutePos(FLOOR));
    }

    private static ServerPlayer tank(GameTestHelper context, double x, double z) {
        ServerPlayer player = AnthaFightGameTest.tank(context, 0, 0);
        put(player, at(context, x, z));
        return player;
    }

    private static void put(ServerPlayer player, Vec3 place) {
        player.teleportTo(place.x, place.y, place.z);
    }

    /** He stands still and faces +z. */
    private static NasnasEntity still(GameTestHelper context) {
        NasnasEntity nasnas = nasnas(context, 0, 0);
        nasnas.getFight().finishEntering();
        nasnas.setAction(AnthaAction.IDLE);
        nasnas.setNoAi(true);
        nasnas.turnTowards(nasnas.position().add(0, 0, 5));
        return nasnas;
    }

    private static void finish(GameTestHelper context) {
        Vec3 middle = at(context, 0, 0);
        List.copyOf(context.getLevel().getEntitiesOfClass(Entity.class, new AABB(middle, middle).inflate(60), entity -> !(entity instanceof ServerPlayer))).forEach(Entity::discard);
        var players = context.getLevel().getServer().getPlayerList();
        List.copyOf(players.getPlayers()).forEach(players::remove);
        floor(context, Blocks.AIR);
        context.succeed();
    }

    private static void check(GameTestHelper context, String what, double expected, double actual) {
        context.assertTrue(Math.abs(expected - actual) < 0.01, what + " should be " + expected + ", but is " + actual);
    }

    /** Runs something every tick until it returns true, which ends the test. */
    private static void watch(GameTestHelper context, BooleanSupplier done) {
        boolean[] over = {false};
        context.onEachTick(() -> {
            if (!over[0] && done.getAsBoolean()) {
                over[0] = true;
                finish(context);
            }
        });
    }

    // Tests

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_enters", timeoutTicks = TIMEOUT)
    public void entersAndCanBeHurtAfterwards(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 15);
        NasnasEntity nasnas = nasnas(context, 0, -14);
        context.runAfterDelay(NasnasEnterGoal.RISE_TICKS, () -> {
            nasnas.hurt(player.damageSources().playerAttack(player), 50);
            check(context, "health while entering", NasnasEntity.BASE_HEALTH, nasnas.getHealth());
        });
        context.runAfterDelay(READY, () -> {
            context.assertTrue(!nasnas.getFight().isEntering(), "still entering");
            nasnas.hurt(player.damageSources().playerAttack(player), 50);
            check(context, "health", NasnasEntity.BASE_HEALTH - 50, nasnas.getHealth());
            AnthaFightGameTest.checkRanged(context, nasnas, player);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_slash", timeoutTicks = TIMEOUT)
    public void slashMissesTheMissingHalf(GameTestHelper context) {
        NasnasEntity nasnas = still(context);
        ServerPlayer front = tank(context, 0, 2.5);
        ServerPlayer flesh = tank(context, 1.8, 1.5);
        ServerPlayer missing = tank(context, -1.8, 1.5);
        ServerPlayer behind = tank(context, 0, -2);
        ServerPlayer far = tank(context, 0, 5);
        context.runAfterDelay(JOINED, () -> {
            nasnas.slash();
            check(context, "in front", 1024 - NasnasEntity.SLASH_DAMAGE, front.getHealth());
            check(context, "on the side of his arm", 1024 - NasnasEntity.SLASH_DAMAGE, flesh.getHealth());
            check(context, "on the side of his missing half", 1024, missing.getHealth());
            check(context, "behind him", 1024, behind.getHealth());
            check(context, "out of reach", 1024, far.getHealth());
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_answer", timeoutTicks = TIMEOUT)
    public void shadowAnswersFromTheOtherSide(GameTestHelper context) {
        NasnasEntity nasnas = still(context);
        ServerPlayer stays = tank(context, 0, 2.5);
        NasnasShadowEntity[] shadows = new NasnasShadowEntity[1];
        context.runAfterDelay(JOINED, () -> {
            nasnas.getFight().answer(context.getLevel(), stays.position());
            shadows[0] = nasnas.getFight().getShadow();
            context.assertTrue(shadows[0] != null && shadows[0].getZ() > stays.getZ() + 1, "the shadow isn't on the other side");
        });
        context.runAfterDelay(JOINED + NasnasShadowEntity.DELAY - 3, () -> check(context, "too early: health", 1024, stays.getHealth()));
        context.runAfterDelay(JOINED + NasnasShadowEntity.DELAY + 3, () -> {
            check(context, "health", 1024 - NasnasEntity.SLASH_DAMAGE, stays.getHealth());
            context.assertTrue(!shadows[0].hurt(stays.damageSources().playerAttack(stays), 50), "the shadow was hurt");
        });
        context.runAfterDelay(JOINED + NasnasShadowEntity.DELAY * 3, () -> {
            context.assertTrue(shadows[0].isRemoved(), "the shadow is still there");
            // Now they leave in time.
            nasnas.getFight().answer(context.getLevel(), stays.position());
            put(stays, at(context, 6, 2.5));
        });
        context.runAfterDelay(JOINED + NasnasShadowEntity.DELAY * 4 + 5, () -> {
            check(context, "health after stepping away", 1024 - NasnasEntity.SLASH_DAMAGE, stays.getHealth());
            nasnas.getFight().answer(context.getLevel(), stays.position());
            nasnas.kill(/*? if >=26.1 {*//*context.getLevel()*//*?}*/);
            context.assertTrue(nasnas.getFight().getShadow() == null, "the shadow outlives him");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_hunt", timeoutTicks = TIMEOUT)
    public void hopsUpAndSlashes(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 5);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        boolean[] seen = new boolean[2];
        watch(context, () -> {
            seen[0] |= nasnas.getAction() == AnthaAction.HOP;
            seen[1] |= nasnas.getFight().getShadow() != null;
            // His own slash and the shadow's.
            return seen[0] && seen[1] && player.getHealth() <= 1024 - NasnasEntity.SLASH_DAMAGE * 2;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_around", timeoutTicks = TIMEOUT)
    public void findsAWayAroundAPillar(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 8);
        NasnasEntity nasnas = nasnas(context, 0, -8);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 1; y <= 6; y++) {
                    context.setBlock(FLOOR.offset(x, y, z), Blocks.STONE);
                }
            }
        }
        context.onEachTick(() -> {
            if (player.getHealth() < 1024) {
                BlockPos.betweenClosed(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 6, 1)).forEach(pos -> context.setBlock(pos, Blocks.AIR));
            }
        });
        watch(context, () -> player.getHealth() < 1024 && nasnas.closerThan(player, 5));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_arm", timeoutTicks = TIMEOUT)
    public void armDragsPlayersIn(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 15);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        // Players move themselves, so this does it for them. Runs away until the arm has them.
        context.onEachTick(() -> {
            if (nasnas.getAction() == AnthaAction.DRAG) {
                put(player, player.position().add(player.getDeltaMovement().multiply(1, 0, 1)));
            } else if (nasnas.getAction() == AnthaAction.HOP) {
                nasnas.teleportTo(at(context, 0, -4).x, at(context, 0, -4).y, at(context, 0, -4).z);
            }
        });
        boolean[] caught = {false};
        watch(context, () -> {
            if (nasnas.getAction() == AnthaAction.DRAG && !caught[0]) {
                caught[0] = true;
                check(context, "health", 1024 - NasnasEntity.ARM_DAMAGE, player.getHealth());
            }
            if (caught[0] && nasnas.getAction() != AnthaAction.DRAG) {
                context.assertTrue(nasnas.closerThan(player, 4), "dropped at a distance of " + nasnas.distanceTo(player));
                return true;
            }
            return false;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_arm_wall", timeoutTicks = TIMEOUT)
    public void pillarsStopHisArm(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 15);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        boolean[] reached = {false};
        watch(context, () -> {
            if (nasnas.getAction() == AnthaAction.HOP) {
                nasnas.teleportTo(at(context, 0, -4).x, at(context, 0, -4).y, at(context, 0, -4).z);
            }
            context.assertTrue(nasnas.getAction() != AnthaAction.DRAG, "caught behind a wall");
            if (nasnas.getAction() == AnthaAction.REACH && !reached[0]) {
                reached[0] = true;
                for (int x = -1; x <= 1; x++) {
                    for (int y = 1; y <= 5; y++) {
                        context.setBlock(FLOOR.offset(x, y, 8), Blocks.STONE);
                    }
                }
            }
            if (reached[0] && nasnas.getAction() != AnthaAction.REACH) {
                check(context, "health", 1024, player.getHealth());
                for (int x = -1; x <= 1; x++) {
                    for (int y = 1; y <= 5; y++) {
                        context.setBlock(FLOOR.offset(x, y, 8), Blocks.AIR);
                    }
                }
                return true;
            }
            return false;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_trade", timeoutTicks = TIMEOUT)
    public void tradesPlacesWithHisShadow(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 5);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.6F));
        int[] disguised = {0};
        watch(context, () -> {
            NasnasShadowEntity shadow = nasnas.getFight().getShadow();
            if (nasnas.getFight().isDisguised() && nasnas.getAction() != AnthaAction.HIDDEN && disguised[0]++ == 0) {
                context.assertTrue(player.hasEffect(MobEffects.DARKNESS), "it isn't dark");
                float health = nasnas.getHealth();
                context.assertTrue(!shadow.hurt(player.damageSources().playerAttack(player), 50) && nasnas.getHealth() == health, "the wrong one was hurt");
                context.assertTrue(nasnas.hurt(player.damageSources().playerAttack(player), 50), "the right one wasn't hurt");
                context.assertTrue(shadow.distanceTo(nasnas) > 6, "they stand together");
            }
            context.assertTrue(disguised[0] < 300, "the shadow keeps his shape");
            return disguised[0] > 200 && !nasnas.getFight().isDisguised();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_jathoom", timeoutTicks = TIMEOUT)
    public void pinsWhoeverStaysOnTheSpot(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 5);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.6F));
        float[] before = {0};
        int[] pinned = {0};
        watch(context, () -> {
            if (nasnas.getAction() == AnthaAction.SUNK) {
                before[0] = player.getHealth();
                context.assertTrue(!nasnas.hurt(player.damageSources().playerAttack(player), 50), "hurt under the floor");
                context.assertTrue(Math.abs(nasnas.getY() - at(context, 0, 0).y) < 0.05, "the spot isn't on the floor");
            }
            if (nasnas.getAction() == AnthaAction.PIN) {
                pinned[0]++;
                check(context, "health", before[0] - NasnasEntity.JATHOOM_DAMAGE, player.getHealth());
            }
            if (pinned[0] > 0 && nasnas.getAction() != AnthaAction.PIN) {
                context.assertTrue(Math.abs(pinned[0] - 40) <= 2, "pinned for " + pinned[0] + " ticks");
                return true;
            }
            return false;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_jathoom_run", timeoutTicks = TIMEOUT)
    public void cannotCatchASprinter(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 5);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.6F));
        int[] running = {0};
        watch(context, () -> {
            context.assertTrue(nasnas.getAction() != AnthaAction.PIN, "caught someone who sprints");
            if (nasnas.getAction() == AnthaAction.SUNK) {
                if (running[0]++ == 0) {
                    put(player, nasnas.position().add(0, 0, nasnas.getZ() > at(context, 0, 0).z ? -2 : 2));
                }
                // In a circle around the middle.
                Vec3 out = player.position().subtract(at(context, 0, 0)).multiply(1, 0, 1);
                Vec3 next = out.lengthSqr() < 1 ? new Vec3(8, 0, 0) : out.normalize().scale(Math.min(14, out.length() + 0.1)).yRot((float) (0.28 / Math.max(3, out.length())));
                put(player, at(context, next.x, next.z));
            }
            return running[0] > 0 && nasnas.getAction() == AnthaAction.IDLE;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_fused", timeoutTicks = TIMEOUT)
    public void fusesAndSweeps(GameTestHelper context) {
        ServerPlayer close = tank(context, 0, 0);
        ServerPlayer between = tank(context, 0, 0);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.3F));
        float[] before = new float[2];
        boolean[] swept = {false};
        context.onEachTick(() -> {
            if (!nasnas.isRemoved() && nasnas.getAction() != AnthaAction.PIN) {
                put(close, nasnas.position().add(0, 0, 1.6));
                put(between, nasnas.position().add(0, 0, 4.5));
            }
        });
        watch(context, () -> {
            if (nasnas.getAction() == AnthaAction.SWEEP) {
                if (!swept[0]) {
                    swept[0] = true;
                    before[0] = close.getHealth();
                    before[1] = between.getHealth();
                    context.assertTrue(nasnas.isFused() && nasnas.getBbHeight() > 3.9, "not fused, " + nasnas.getBbHeight() + " blocks tall");
                }
            } else if (swept[0]) {
                check(context, "right in front of him", before[0], close.getHealth());
                check(context, "in between", before[1] - NasnasEntity.FUSED_DAMAGE * 2, between.getHealth());
                context.assertTrue(nasnas.getFight().getShadow() == null, "his shadow is still somewhere else");
                return true;
            }
            return false;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_pillar", timeoutTicks = TIMEOUT)
    public void armPullsPlayersOffPillars(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 6);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        pillar(context, Blocks.STONE);
        put(player, at(context, 0, 6).add(0, 4, 0));
        boolean[] caught = {false};
        // Players move themselves, so this does it for them.
        context.onEachTick(() -> {
            if (nasnas.getAction() == AnthaAction.DRAG) {
                player.move(MoverType.SELF, player.getDeltaMovement());
            } else if (caught[0]) {
                player.move(MoverType.SELF, new Vec3(0, -0.4, 0));
            }
        });
        watch(context, () -> {
            if (nasnas.getAction() == AnthaAction.DRAG && !caught[0]) {
                caught[0] = true;
                check(context, "health", 1024 - NasnasEntity.ARM_DAMAGE, player.getHealth());
            }
            if (caught[0] && nasnas.getAction() != AnthaAction.DRAG) {
                context.assertTrue(!nasnas.isOutOfReach(player), "still " + (player.getY() - nasnas.getY()) + " blocks above him");
                pillar(context, Blocks.AIR);
                return true;
            }
            return false;
        });
    }

    private static void pillar(GameTestHelper context, Block block) {
        BlockPos.betweenClosed(FLOOR.offset(-1, 1, 5), FLOOR.offset(1, 4, 7)).forEach(pos -> context.setBlock(pos.immutable(), block));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_fused_close", timeoutTicks = TIMEOUT)
    public void slashesWhoeverStaysCloseOnceFused(GameTestHelper context) {
        ServerPlayer close = tank(context, 0, 0);
        ServerPlayer beside = tank(context, 0, 0);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.3F));
        float[] before = new float[2];
        boolean[] slashed = {false};
        context.onEachTick(() -> {
            if (!nasnas.isRemoved() && nasnas.getAction() != AnthaAction.PIN) {
                Vec3 front = Vec3.directionFromRotation(0, nasnas.yBodyRot);
                put(close, nasnas.position().add(front.scale(1.6)));
                put(beside, nasnas.position().add(new Vec3(-front.z, 0, front.x).scale(2)));
            }
        });
        watch(context, () -> {
            if (nasnas.isFused() && nasnas.getAction() == AnthaAction.SLASH) {
                if (!slashed[0]) {
                    slashed[0] = true;
                    before[0] = close.getHealth();
                    before[1] = beside.getHealth();
                }
            } else if (slashed[0]) {
                check(context, "right in front of him", before[0] - NasnasEntity.SLASH_DAMAGE, close.getHealth());
                check(context, "on the shadow's side", before[1], beside.getHealth());
                context.assertTrue(nasnas.getFight().getShadow() == null, "his shadow is somewhere else");
                return true;
            }
            return false;
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_fused_arm", timeoutTicks = TIMEOUT)
    public void armStillReachesOutOnceFused(GameTestHelper context) {
        ServerPlayer player = tank(context, 0, 0);
        NasnasEntity nasnas = nasnas(context, 0, -4);
        context.runAfterDelay(READY, () -> nasnas.setHealth((float) NasnasEntity.BASE_HEALTH * 0.3F));
        // Always just too far away for everything else.
        context.onEachTick(() -> {
            if (!nasnas.isRemoved()) {
                put(player, nasnas.position().add(0, 0, nasnas.getZ() > at(context, 0, 0).z ? -7 : 7));
            }
        });
        watch(context, () -> nasnas.isFused() && nasnas.getAction() == AnthaAction.REACH);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_sides", timeoutTicks = TIMEOUT)
    public void shadowSideTakesHalfTheDamage(GameTestHelper context) {
        NasnasEntity nasnas = still(context);
        nasnas.fuse();
        ServerPlayer flesh = tank(context, 2, 0.5);
        ServerPlayer shadow = tank(context, -2, 0.5);
        nasnas.hurt(flesh.damageSources().playerAttack(flesh), 40);
        check(context, "after a hit on his own side", NasnasEntity.BASE_HEALTH - 40, nasnas.getHealth());
        nasnas.invulnerableTime = 0;
        nasnas.hurt(shadow.damageSources().playerAttack(shadow), 40);
        check(context, "after a hit on the shadow's side", NasnasEntity.BASE_HEALTH - 60, nasnas.getHealth());
        finish(context);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "nasnas_creative", timeoutTicks = TIMEOUT)
    public void creativePlayersAreExecuted(GameTestHelper context) {
        AnthaFightGameTest.punishCreative(context, true);
        ServerPlayer player = AnthaFightGameTest.join(context, GameType.CREATIVE, 0, 0, 0);
        put(player, at(context, 0, 8));
        nasnas(context, 0, -4);
        watch(context, () -> !player.isAlive());
    }
}
