package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.BossSealBlockEntity;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.MirajBodyEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;
import net.tsckey.dodo.entity.custom.MirajFight;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;
import net.tsckey.dodo.world.DragonIslandPiece;
import net.tsckey.dodo.world.DragonIslandStructure;
import net.tsckey.dodo.world.StructureProtection;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static net.tsckey.dodo.test.AnthaFightGameTest.*;

/** Al-Mi'raj and Dragon Island. Like Antha's, every fight has its own batch. */
public class MirajGameTest {
    private static BlockPos lastBurrow;

    // Setup

    private static void clear(GameTestHelper context) {
        // A test that failed leaves its burrow behind, and he would join the next test from there.
        if (lastBurrow != null) {
            context.getLevel().setBlockAndUpdate(lastBurrow, Blocks.AIR.defaultBlockState());
        }
        for (EntityType<?> type : List.of(ModEntities.MIRAJ, ModEntities.MIRAJ_BODY, ModEntities.Antha_Staff, EntityType.ENDERMAN)) {
            List.copyOf(context.getLevel().getEntities(type, Entity::isAlive)).forEach(Entity::discard);
        }
        List.copyOf(staffs(context)).forEach(Entity::discard);
    }

    /** The deck of Antha's tests with a burrow in the middle, and wider if he needs room to run. */
    private static void burrowArena(GameTestHelper context, int radius) {
        clear(context);
        arena(context);
        floor(context, radius, true);
        context.setBlock(HOME, ModBlocks.Miraj_Burrow);
        lastBurrow = context.absolutePos(HOME);
        // Told that he is gone for long, so that the burrow itself doesn't add another one.
        burrow(context).release(context.getLevel(), BossSealBlockEntity.RETURN_TICKS);
    }

    private static void floor(GameTestHelper context, int radius, boolean there) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) > 7) {
                    context.setBlock(HOME.offset(x, 0, z), there ? Blocks.OAK_PLANKS : Blocks.AIR);
                }
            }
        }
    }

    private static BossSealBlockEntity burrow(GameTestHelper context) {
        return (BossSealBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(HOME));
    }

    private static void end(GameTestHelper context, int radius) {
        clear(context);
        floor(context, radius, false);
        finish(context);
    }

    private static List<? extends MirajEntity> mirajs(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.MIRAJ, Entity::isAlive);
    }

    private static List<? extends MirajBodyEntity> bodies(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.MIRAJ_BODY, Entity::isAlive);
    }

    private static List<ItemEntity> staffs(GameTestHelper context) {
        return context.getLevel().getEntities(EntityType.ITEM, new AABB(context.absolutePos(HOME)).inflate(20),
                item -> item.isAlive() && ModItems.STAFFS.contains(item.getItem().getItem()));
    }

    private static MirajEntity hare(GameTestHelper context) {
        context.assertTrue(MirajEntity.nestle(context.getLevel(), context.absolutePos(HOME)), "should appear");
        return mirajs(context).get(0);
    }

    private static void wake(GameTestHelper context, MirajEntity miraj) {
        miraj.getFight().wake(context.getLevel());
        miraj.getFight().finishEntering();
        miraj.setAction(AnthaAction.IDLE);
        miraj.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
    }

    private static MirajEntity awake(GameTestHelper context) {
        MirajEntity miraj = hare(context);
        wake(context, miraj);
        return miraj;
    }

    /** Awake, but he only stands there. */
    private static MirajEntity calm(GameTestHelper context) {
        MirajEntity miraj = awake(context);
        context.onEachTick(() -> miraj.rest(100));
        return miraj;
    }

    private static Vec3 place(GameTestHelper context, double x, double y, double z) {
        return context.absoluteVec(Vec3.atBottomCenterOf(HOME).add(x, 1 + y, z));
    }

    /** Four blocks high, like the ribs of the dragon. */
    private static void rib(GameTestHelper context, BlockPos foot, Direction.Axis axis, boolean there) {
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
        for (int y = 1; y <= 5; y++) {
            context.setBlock(foot.above(y), there ? bone : Blocks.AIR.defaultBlockState());
        }
    }

    // The hare

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_hare", timeoutTicks = 300)
    public void onlyAGoldenCarrotWakesTheHare(GameTestHelper context) {
        burrowArena(context, 7);
        burrow(context).release(context.getLevel(), 0);
        ServerPlayer player = tank(context, 3, 3);
        tank(context, 5, -5);
        context.runAtTickTime(25, () -> {
            context.assertTrue(mirajs(context).size() == 1, "the burrow should hold one, not " + mirajs(context).size());
            MirajEntity miraj = mirajs(context).get(0);
            context.assertTrue(miraj.getFight().isAsleep() && miraj.isHare() && miraj.getBbHeight() < 1, "should be a hare, " + miraj.getBbHeight() + " blocks tall");
            miraj.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 650, miraj.getHealth(), 0, "health of the hare");
            for (Item other : new Item[]{Items.AIR, Items.CARROT, Items.DIAMOND_SWORD, ModItems.Kalkabot_Staff}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(other));
                miraj.interact(player, InteractionHand.MAIN_HAND);
                context.assertTrue(miraj.getFight().isAsleep() && player.getMainHandItem().is(other), other + " should not wake it");
            }
            MinecraftServer server = context.getLevel().getServer();
            Difficulty before = context.getLevel().getDifficulty();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_CARROT, 2));
            server.setDifficulty(Difficulty.PEACEFUL, true);
            miraj.interact(player, InteractionHand.MAIN_HAND);
            server.setDifficulty(before, true);
            context.assertTrue(miraj.getFight().isAsleep() && player.getMainHandItem().getCount() == 2, "Peaceful should refuse the carrot");
            miraj.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(!miraj.getFight().isAsleep() && player.getMainHandItem().getCount() == 1, "one carrot should wake it");
        });
        context.runAtTickTime(75, () -> {
            MirajEntity miraj = mirajs(context).get(0);
            context.assertTrue(miraj.getAction() == AnthaAction.CHANGE && miraj.getBbHeight() > 3, "should be growing, not " + miraj.getAction());
            miraj.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 750, miraj.getHealth(), 0, "health while he grows");
        });
        context.runAtTickTime(135, () -> {
            MirajEntity miraj = mirajs(context).get(0);
            context.assertFalse(miraj.getFight().isEntering(), "should be fighting");
            near(context, 750, miraj.getMaxHealth(), 0, "health for two players");
            miraj.invulnerableTime = 0;
            miraj.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 700, miraj.getHealth(), 0, "can be hurt now");
            end(context, 7);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_endermen", timeoutTicks = 300)
    public void endermenFleeTheHare(GameTestHelper context) {
        burrowArena(context, 7);
        hare(context);
        for (int side : new int[]{-5, 5}) {
            EnderMan enderman = EntityType.ENDERMAN.create(context.getLevel()/*? if >=26.1 {*//*, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED*//*?}*/);
            Vec3 spot = place(context, side, 0, 3);
            enderman.moveTo(spot.x, spot.y, spot.z, 0, 0);
            enderman.setNoAi(true);
            context.getLevel().addFreshEntity(enderman);
        }
        context.runAtTickTime(200, () -> {
            context.assertTrue(context.getLevel().getEntities(EntityType.ENDERMAN, Entity::isAlive).isEmpty(), "no enderman should stay");
            end(context, 7);
        });
    }

    // Damage

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_hits", timeoutTicks = 100)
    public void hitsHurtAsPlanned(GameTestHelper context) {
        burrowArena(context, 7);
        ServerPlayer player = tank(context, 6, 6);
        MirajEntity miraj = calm(context);
        // New players can't be hurt for three seconds.
        context.runAtTickTime(70, () -> {
            checkHits(context, miraj, player, 18, 20, 26, 24, 30);
            // Full diamond. What is worn only counts from the next tick, and these players don't tick.
            player.getAttribute(Attributes.ARMOR).setBaseValue(20);
            player.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);
            checkHits(context, miraj, player, 6.8, 8, 12, 10.6, 14.9);
            end(context, 7);
        });
    }

    private static void checkHits(GameTestHelper context, MirajEntity miraj, ServerPlayer player, double... expected) {
        AnthaAction[] attacks = {AnthaAction.HOP, AnthaAction.KICK, AnthaAction.CHARGE, AnthaAction.BURST, AnthaAction.DIVE};
        for (int i = 0; i < attacks.length; i++) {
            player.invulnerableTime = 0;
            float before = player.getHealth();
            context.assertTrue(miraj.strike(player, attacks[i]), attacks[i] + " should land");
            near(context, expected[i], before - player.getHealth(), 0.15, attacks[i] + " damage");
        }
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_defence", timeoutTicks = 200)
    public void onlyCloseHitsHurtHim(GameTestHelper context) {
        burrowArena(context, 7);
        ServerPlayer player = tank(context, 3, 3);
        MirajEntity miraj = calm(context);
        context.runAtTickTime(80, () -> {
            checkRanged(context, miraj, player);
            for (ResourceKey<DamageType> attack : List.of(ModDamageTypes.MIRAJ_ATTACK, ModDamageTypes.MIRAJ_CHARGE, ModDamageTypes.MIRAJ_BURROW, ModDamageTypes.MIRAJ_DIVE)) {
                checkShield(context, miraj, player, attack);
            }
            for (AnthaAction action : new AnthaAction[]{AnthaAction.STUCK, AnthaAction.BURROW, AnthaAction.DAZED}) {
                miraj.setAction(action);
                miraj.invulnerableTime = 0;
                float before = miraj.getHealth();
                miraj.hurt(context.getLevel().damageSources().playerAttack(player), 20);
                near(context, action == AnthaAction.STUCK ? 30 : action == AnthaAction.BURROW ? 0 : 20, before - miraj.getHealth(), 0.01, "damage during " + action);
            }
            end(context, 7);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_phases", timeoutTicks = 300)
    public void phasesStartAtEveryThird(GameTestHelper context) {
        burrowArena(context, 7);
        tank(context, 6, 6);
        MirajEntity miraj = awake(context);
        check(context, miraj, 20, 440, 1, BossEvent.BossBarColor.YELLOW);
        check(context, miraj, 90, 430, 2, BossEvent.BossBarColor.RED);
        check(context, miraj, 160, 210, 3, BossEvent.BossBarColor.PURPLE);
        context.runAtTickTime(230, () -> end(context, 7));
    }

    private static void check(GameTestHelper context, MirajEntity miraj, int tick, float health, int phase, BossEvent.BossBarColor color) {
        context.runAtTickTime(tick, () -> miraj.setHealth(health));
        context.runAtTickTime(tick + 5, () -> context.assertTrue(miraj.getFight().getPhase() == phase && miraj.getFight().getBossBar().getColor() == color,
                "at " + health + " health: phase " + miraj.getFight().getPhase() + " and a " + miraj.getFight().getBossBar().getColor() + " bar"));
    }

    // Attacks

    /** Watches a fight and remembers what he did. */
    private static Set<AnthaAction> watch(GameTestHelper context, MirajEntity miraj) {
        Set<AnthaAction> seen = EnumSet.noneOf(AnthaAction.class);
        context.onEachTick(() -> seen.add(miraj.getAction()));
        return seen;
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_first", timeoutTicks = 700)
    public void firstPhaseDashesKicksAndCharges(GameTestHelper context) {
        burrowArena(context, 14);
        ServerPlayer player = tank(context, 9, 0);
        MirajEntity miraj = awake(context);
        Set<AnthaAction> seen = watch(context, miraj);
        float[] health = {player.getHealth(), 0};
        context.onEachTick(() -> {
            health[1] = Math.max(health[1], health[0] - player.getHealth());
            health[0] = player.getHealth();
            context.assertTrue(miraj.getFight().isOnIsland(miraj.position()) && miraj.getY() > place(context, 0, 0, 0).y - 1, "should stay on the island, not at " + miraj.position());
        });
        // Far away, then right next to him.
        for (int tick = 100; tick < 600; tick += 100) {
            double x = tick % 200 == 0 ? 5 : -5;
            context.runAtTickTime(tick, () -> {
                Vec3 spot = place(context, x, 0, 4);
                player.teleportTo(spot.x, spot.y, spot.z);
            });
        }
        context.runAtTickTime(600, () -> {
            context.assertTrue(seen.containsAll(List.of(AnthaAction.CROUCH, AnthaAction.HOP, AnthaAction.TURN, AnthaAction.KICK, AnthaAction.WIND_UP, AnthaAction.CHARGE)), "should have used everything, not only " + seen);
            context.assertFalse(seen.contains(AnthaAction.STUCK) || seen.contains(AnthaAction.BURROW) || seen.contains(AnthaAction.SCREAM), "nothing else yet: " + seen);
            context.assertTrue(health[1] >= 18 && health[1] <= 26, "the hardest hit was " + health[1]);
            end(context, 14);
        });
    }

    /** Charges at a player who then steps aside, so that he runs into what is behind them. */
    private static void chargeInto(GameTestHelper context, Direction.Axis axis, boolean sticks) {
        burrowArena(context, 14);
        rib(context, HOME.offset(9, 0, 0), axis, true);
        ServerPlayer player = tank(context, 7, 0);
        MirajEntity miraj = awake(context);
        int[] stuck = {0};
        boolean[] ran = {false};
        context.onEachTick(() -> {
            if (miraj.getAction() == AnthaAction.CHARGE && !ran[0]) {
                ran[0] = true;
                Vec3 aside = place(context, 7, 0, 6);
                player.teleportTo(aside.x, aside.y, aside.z);
            }
            if (miraj.getAction() == AnthaAction.STUCK) {
                stuck[0]++;
            }
        });
        context.runAtTickTime(115, () -> {
            context.assertTrue(ran[0], "should have charged");
            context.assertTrue(sticks ? stuck[0] >= 58 && stuck[0] <= 62 : stuck[0] == 0, "stuck for " + stuck[0] + " ticks");
            rib(context, HOME.offset(9, 0, 0), axis, false);
            end(context, 14);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_rib", timeoutTicks = 200)
    public void hornSticksInARib(GameTestHelper context) {
        chargeInto(context, Direction.Axis.Y, true);
    }

    /** The spine and the skull lie along the island. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_skull", timeoutTicks = 200)
    public void hornSticksInNothingElse(GameTestHelper context) {
        chargeInto(context, Direction.Axis.X, false);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_burrow", timeoutTicks = 400)
    public void burrowsInTheSecondPhase(GameTestHelper context) {
        burrowArena(context, 14);
        ServerPlayer player = tank(context, 8, 5);
        MirajEntity miraj = awake(context);
        miraj.setHealth(400);
        int[] ticks = {0};
        Vec3[] under = {Vec3.ZERO};
        float[] health = {0, 0};
        AnthaAction[] last = {AnthaAction.IDLE};
        context.onEachTick(() -> {
            AnthaAction action = miraj.getAction();
            if (action == AnthaAction.BURROW && ++ticks[0] == 1) {
                Vec3 spot = place(context, -8, 0, 5);
                player.teleportTo(spot.x, spot.y, spot.z);
                player.invulnerableTime = 0;
                health[0] = player.getHealth();
            }
            if (action == AnthaAction.BURROW) {
                under[0] = miraj.position();
            } else if (action == AnthaAction.BURST && last[0] == AnthaAction.BURROW && health[1] == 0) {
                near(context, 0, miraj.position().distanceTo(under[0]), 0.3, "comes out where the ground breaks");
                health[1] = health[0] - player.getHealth();
                context.assertTrue(miraj.getBbHeight() > 3 && !miraj.isNoGravity(), "should be back above the ground");
            }
            last[0] = action;
        });
        context.runAtTickTime(230, () -> {
            context.assertTrue(ticks[0] >= 55 && ticks[0] <= 116, "at most 5 seconds and the stop, not " + ticks[0] + " ticks");
            near(context, MirajEntity.BURROW_DAMAGE, health[1], 0.1, "damage from below");
            end(context, 14);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_dive", timeoutTicks = 500)
    public void screamsAndDivesInTheThirdPhase(GameTestHelper context) {
        burrowArena(context, 14);
        BlockPos[] ribs = {HOME.offset(-9, 0, -9), HOME.offset(9, 0, -9), HOME.offset(-9, 0, 9)};
        for (BlockPos foot : ribs) {
            rib(context, foot, Direction.Axis.Y, true);
        }
        ServerPlayer player = tank(context, 5, 5);
        player.setYRot(135);
        MirajEntity miraj = awake(context);
        miraj.setHealth(200);
        // Only the dive.
        float[] turned = {0};
        float[] health = {0, 0};
        int[] perched = {0, 0, 0};
        AnthaAction[] last = {AnthaAction.IDLE};
        context.onEachTick(() -> {
            AnthaAction action = miraj.getAction();
            if (action == AnthaAction.SCREAM && turned[0] == 0 && player.getYRot() != 135) {
                turned[0] = player.getYRot();
            }
            if (action == AnthaAction.PERCH) {
                perched[0] = last[0] == AnthaAction.PERCH ? perched[0] + 1 : 1;
                perched[1] = Math.max(perched[1], perched[0]);
                perched[2] += last[0] == AnthaAction.PERCH ? 0 : 1;
                context.assertTrue(miraj.getY() > place(context, 0, 4, 0).y, "should be on top of a rib");
            }
            if (action == AnthaAction.DIVE && last[0] == AnthaAction.PERCH) {
                player.invulnerableTime = 0;
                health[0] = player.getHealth();
            }
            if (action == AnthaAction.DAZED && last[0] == AnthaAction.DIVE && health[1] == 0) {
                health[1] = health[0] - player.getHealth();
            }
            last[0] = action;
        });
        context.runAtTickTime(230, () -> {
            Vec3 away = player.position().subtract(place(context, 0, 0, 0));
            context.assertTrue(turned[0] != 0, "the scream should turn the player around");
            context.assertTrue(Vec3.directionFromRotation(0, turned[0]).dot(away.normalize()) > 0.8, "away from him, not " + turned[0]);
            context.assertTrue(perched[2] >= 2 && perched[1] <= 30, perched[2] + " leaps, at most " + perched[1] + " ticks on a rib");
            near(context, MirajEntity.DIVE_DAMAGE, health[1], 0.1, "damage from above");
            for (BlockPos foot : ribs) {
                rib(context, foot, Direction.Axis.Y, false);
            }
            end(context, 14);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_throws", timeoutTicks = 100)
    public void nothingThrowsPlayersOverTheRim(GameTestHelper context) {
        burrowArena(context, 7);
        ServerPlayer player = join(context, GameType.SURVIVAL, 0, 0, 0);
        MirajEntity miraj = calm(context);
        MirajFight fight = miraj.getFight();
        context.runAtTickTime(2, () -> {
            for (double strength : new double[]{0.5, 0.8, 0.9, 1.0, 1.3}) {
                for (int angle = 0; angle < 360; angle += 15) {
                    for (double distance : new double[]{1, 6, 12, 17, 19.5}) {
                        // He stands closer to the middle, so that he would throw them outwards.
                        Vec3 out = Vec3.directionFromRotation(0, angle);
                        Vec3 start = fight.getDeck().add(out.scale(distance));
                        player.setPos(start);
                        Vec3 from = start.subtract(out.scale(2));
                        miraj.setPos(from.x, from.y, from.z);
                        miraj.throwBack(player, strength);
                        // As their own game would move them: in the air for that long at most, with its drag.
                        Vec3 speed = player.getDeltaMovement();
                        context.assertTrue(distance > 13 || speed.dot(out) > 0.4, "should fly away from him, not through him: " + speed);
                        Vec3 at = start;
                        double farthest = 0;
                        do {
                            at = at.add(speed);
                            speed = new Vec3(speed.x * 0.91, (speed.y - 0.08) * 0.98, speed.z * 0.91);
                            farthest = Math.max(farthest, at.subtract(fight.getDeck()).horizontalDistance());
                        } while (at.y > start.y);
                        context.assertTrue(farthest <= Math.max(distance, 19.8), "from " + distance + " to " + farthest + " blocks at " + strength);
                    }
                }
            }
            end(context, 7);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_cheater", timeoutTicks = 300)
    public void creativePlayersAreExecuted(GameTestHelper context) {
        burrowArena(context, 7);
        ServerPlayer cheater = join(context, GameType.CREATIVE, 4, 0, 4);
        tank(context, 4, -4);
        MirajEntity miraj = awake(context);
        context.runAtTickTime(200, () -> {
            context.assertFalse(cheater.isAlive(), "the cheater should be dead");
            context.assertTrue(miraj.isAlive() && !miraj.getFight().isAsleep(), "the fight goes on");
            end(context, 7);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_creative_allowed", timeoutTicks = 400)
    public void gameRuleLetsCreativePlayersFight(GameTestHelper context) {
        burrowArena(context, 14);
        punishCreative(context, false);
        ServerPlayer player = join(context, GameType.CREATIVE, 6, 0, 6);
        MirajEntity miraj = awake(context);
        Set<AnthaAction> seen = watch(context, miraj);
        // Longer than it takes him to give up when nobody is there.
        context.runAtTickTime(260, () -> {
            context.assertTrue(player.isAlive() && !miraj.getFight().isBound(player), "should not be executed");
            context.assertTrue(!miraj.getFight().isAsleep() && miraj.getTarget() == player, "should fight them like anyone else");
            context.assertTrue(seen.contains(AnthaAction.HOP) || seen.contains(AnthaAction.CHARGE), "should attack, not only " + seen);
            miraj.setAction(AnthaAction.IDLE);
            miraj.invulnerableTime = 0;
            miraj.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 600, miraj.getHealth(), 0, "health after a creative player's hit");
            end(context, 14);
        });
    }

    // Ending

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_reset", timeoutTicks = 500)
    public void shrinksBackToAHare(GameTestHelper context) {
        burrowArena(context, 14);
        ServerPlayer player = tank(context, 6, 6);
        MirajEntity miraj = awake(context);
        miraj.setHealth(150);
        // In the middle of an attack that ignores blocks.
        context.runAtTickTime(100, () -> player.setGameMode(GameType.SPECTATOR));
        context.runAtTickTime(330, () -> {
            context.assertTrue(miraj.isAlive() && miraj.getFight().isAsleep() && miraj.getAction() == AnthaAction.HARE && miraj.getBbHeight() < 1, "a hare again, not " + miraj.getAction());
            near(context, 650, miraj.getHealth(), 0, "healed");
            context.assertTrue(miraj.getFight().getPhase() == 1 && !miraj.isNoGravity(), "everything starts over");
            near(context, 0, miraj.position().distanceTo(place(context, 0, 0, 0)), 0.01, "on its burrow");
            context.assertTrue(mirajs(context).size() == 1, "only one of him");
            end(context, 14);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_beaten", timeoutTicks = 400)
    public void kalkabotStaffIsReforged(GameTestHelper context) {
        burrowArena(context, 14);
        ServerPlayer player = tank(context, 6, 6);
        ServerPlayer other = tank(context, -6, 6);
        // He dies on top of a rib.
        BlockPos foot = HOME.offset(12, 0, 0);
        rib(context, foot, Direction.Axis.Y, true);
        MirajEntity miraj = calm(context);
        ItemStack staff = new ItemStack(ModItems.Kalkabot_Staff);
        staff.setDamageValue(12);
        AnthaStaff.setMode(staff, StaffMode.LAUNCH);
        AnthaItemsGameTest.name(staff, "Bob");
        context.runAtTickTime(5, () -> {
            miraj.setPos(Vec3.atBottomCenterOf(context.absolutePos(foot.above(6))));
            miraj.hurt(context.getLevel().damageSources().genericKill(), 10000);
        });
        context.runAtTickTime(85, () -> {
            context.assertTrue(mirajs(context).isEmpty() && bodies(context).size() == 1 && staffs(context).isEmpty(), "only his remains are left");
            near(context, context.getLevel().getGameTime() - 80 + 24000, burrow(context).getReturnTime(), 3, "returns after 20 minutes");
            MirajBodyEntity body = bodies(context).get(0);
            context.assertTrue(body.isLying(), "should lie there");
            checkParts(context, body);

            // Too far away it is thrown as always, and other staffs are always thrown.
            stand(player, body, 5.5);
            checkNotReforged(context, player, body, ModItems.Kalkabot_Staff);
            stand(player, body, 3);
            for (Item wrong : new Item[]{ModItems.Antha_Staff, ModItems.Slayed_Staff, ModItems.Miraj_Staff}) {
                checkNotReforged(context, player, body, wrong);
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            body.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(player.getMainHandItem().is(Items.STICK) && !body.isAbsorbed(), "a stick should do nothing");

            // Two players at once: only one staff goes in.
            stand(other, body, 3);
            player.setItemInHand(InteractionHand.MAIN_HAND, staff.copy());
            other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Kalkabot_Staff));
            use(player);
            use(other);
            context.assertTrue(player.getMainHandItem().isEmpty() && !player.isUsingItem() && body.isAbsorbed(), "the staff should be reforged and not thrown");
            context.assertTrue(other.getMainHandItem().is(ModItems.Kalkabot_Staff), "the other player should keep theirs");
        });
        context.runAtTickTime(180, () -> context.assertTrue(bodies(context).size() == 1 && staffs(context).isEmpty(), "takes six seconds"));
        context.runAtTickTime(215, () -> {
            context.assertTrue(bodies(context).isEmpty() && staffs(context).size() == 1, "one staff instead of the remains, not " + staffs(context).size());
            ItemStack reforged = staffs(context).get(0).getItem();
            context.assertTrue(reforged.is(ModItems.Miraj_Staff) && reforged.getDamageValue() == 12 && AnthaStaff.getMode(reforged) == StaffMode.LAUNCH
                    && reforged.getHoverName().getString().equals("Bob"), "an Al-Mi'raj Staff that kept everything, not " + reforged);
            rib(context, foot, Direction.Axis.Y, false);
            end(context, 14);
        });
    }

    private static void stand(ServerPlayer player, Entity by, double distance) {
        player.setPos(by.getX() + distance, by.getY(), by.getZ());
    }

    private static void use(ServerPlayer player) {
        player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    private static void checkNotReforged(GameTestHelper context, ServerPlayer player, MirajBodyEntity body, Item staff) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(staff));
        use(player);
        context.assertTrue(player.isUsingItem() && player.getMainHandItem().is(staff) && !body.isAbsorbed(), staff + " should be charged for a throw");
        player.stopUsingItem();
    }

    private static void checkParts(GameTestHelper context, MirajBodyEntity body) {
        Vec3 middle = place(context, 0, 0, 0);
        for (MirajBodyEntity.Part part : MirajBodyEntity.Part.values()) {
            Vec3 at = body.getPartPosition(part);
            BlockPos pos = BlockPos.containing(at);
            ServerLevel world = context.getLevel();
            near(context, middle.y, at.y, 0.01, "height of the " + part);
            context.assertTrue(at.subtract(middle).horizontalDistance() <= MirajFight.SAFE_RADIUS, part + " should be inside the rim, not at " + at.subtract(middle));
            context.assertTrue(world.isEmptyBlock(pos) && world.isEmptyBlock(pos.above()) && world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP), part + " should lie where players can walk");
            double distance = at.distanceTo(body.position());
            context.assertTrue(part == MirajBodyEntity.Part.HORN ? distance < 0.01 : distance >= 2 && distance <= 5, part + " lies " + distance + " blocks from the horn");
        }
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_saving", timeoutTicks = 300)
    public void fightAndStaffAreSaved(GameTestHelper context) {
        burrowArena(context, 7);
        ServerLevel world = context.getLevel();
        MirajEntity miraj = hare(context);
        MirajEntity copy = new MirajEntity(ModEntities.MIRAJ, world);
        copy.load(miraj.saveWithoutId(new CompoundTag()));
        context.assertTrue(copy.getFight().isAsleep() && copy.isHare(), "the hare should be saved");
        wake(context, miraj);
        copy = new MirajEntity(ModEntities.MIRAJ, world);
        copy.load(miraj.saveWithoutId(new CompoundTag()));
        context.assertTrue(!copy.getFight().isAsleep() && !copy.getFight().isEntering() && !copy.isHare(), "the fight should be saved");
        context.assertTrue(copy.getFight().getHome().equals(context.absolutePos(HOME)), "the burrow should be saved");

        ServerPlayer player = tank(context, 6, 6);
        miraj.hurt(world.damageSources().genericKill(), 10000);
        context.runAtTickTime(70, () -> {
            MirajBodyEntity body = reload(world, bodies(context).get(0));
            context.assertTrue(body.isLying(), "the remains should be saved");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Kalkabot_Staff));
            context.assertTrue(body.absorb(player, InteractionHand.MAIN_HAND), "should take the staff");
        });
        // Leaves the world when it is half finished.
        context.runAtTickTime(120, () -> context.assertTrue(reload(world, bodies(context).get(0)).getStaff().is(ModItems.Kalkabot_Staff), "the staff should be saved"));
        context.runAtTickTime(150, () -> {
            context.assertTrue(bodies(context).isEmpty() && staffs(context).size() == 1 && staffs(context).get(0).getItem().is(ModItems.Miraj_Staff), "should be finished soon after coming back");
            end(context, 7);
        });
    }

    private static MirajBodyEntity reload(ServerLevel world, MirajBodyEntity body) {
        CompoundTag nbt = body.saveWithoutId(new CompoundTag());
        body.discard();
        MirajBodyEntity copy = new MirajBodyEntity(ModEntities.MIRAJ_BODY, world);
        nbt.remove("UUID");
        copy.load(nbt);
        world.addFreshEntity(copy);
        return copy;
    }

    // Dragon Island

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void islandFileFitsTheCode(GameTestHelper context) {
        StructureTemplate template = context.getLevel().getStructureManager().get(Antha.id("dragon_island")).orElseThrow();
        context.assertTrue(template.getSize().getX() == 47 && template.getSize().getZ() == 47, "size " + template.getSize());
        StructurePlaceSettings all = new StructurePlaceSettings();
        var burrows = template.filterBlocks(BlockPos.ZERO, all, ModBlocks.Miraj_Burrow);
        context.assertTrue(burrows.size() == 1 && burrows.get(0).pos().equals(new BlockPos(23, DragonIslandStructure.FLOOR - 1, 23)), "one burrow in the middle of the floor");
        // High above the tests next to this one, because the plants stand far apart.
        BlockPos sky = new BlockPos(-23, 100 - DragonIslandStructure.FLOOR, -23);
        var plants = template.filterBlocks(BlockPos.ZERO, all, Blocks.CHORUS_PLANT);
        plants.forEach(plant -> context.getLevel().setBlock(context.absolutePos(plant.pos().offset(sky)), plant.state(), 2 | 16));
        List<BlockPos> broken = plants.stream().filter(plant -> plant.pos().getY() > DragonIslandStructure.FLOOR
                && !plant.state().canSurvive(context.getLevel(), context.absolutePos(plant.pos().offset(sky)))).map(plant -> plant.pos()).toList();
        plants.forEach(plant -> context.getLevel().setBlock(context.absolutePos(plant.pos().offset(sky)), Blocks.AIR.defaultBlockState(), 2 | 16));
        context.assertTrue(!plants.isEmpty() && broken.isEmpty(), "these plants would break: " + broken);
        int ribs = 0;
        for (var bone : template.filterBlocks(BlockPos.ZERO, all, Blocks.BONE_BLOCK)) {
            BlockPos at = bone.pos().offset(-23, -DragonIslandStructure.FLOOR, -23);
            ribs += at.getY() == 2 && bone.state().getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? 1 : 0;
            context.assertTrue(Math.hypot(at.getX(), at.getZ()) > 4, "no bones where the hare sits");
        }
        context.assertTrue(ribs == 10, "five pairs of ribs, not " + ribs);
        // The rim is at least three blocks high, except for the ways over it, and everything inside of it is flat.
        for (var stone : template.filterBlocks(BlockPos.ZERO, all, Blocks.END_STONE)) {
            BlockPos at = stone.pos().offset(-23, -DragonIslandStructure.FLOOR, -23);
            context.assertTrue(at.getY() < 0 || Math.hypot(at.getX(), at.getZ()) > MirajFight.SAFE_RADIUS, "rocks in the way: " + at);
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void islandIsProtected(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        Structure island = world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Antha.id("dragon_island"));
        BlockPos corner = context.absolutePos(new BlockPos(0, 40, 0));
        ChunkPos chunk = new ChunkPos(corner);
        DragonIslandPiece piece = new DragonIslandPiece(world.getStructureManager(), Antha.id("dragon_island"), corner);
        StructureStart start = new StructureStart(island, chunk, 0, new PiecesContainer(List.of(piece)));
        BlockPos middle = corner.offset(23, DragonIslandStructure.FLOOR, 23);
        DragonIslandStructure structure = (DragonIslandStructure) island;
        context.assertTrue(structure.covers(start, middle) && structure.covers(start, middle.offset(23, -1, 0)), "the island should be protected");
        context.assertFalse(structure.covers(start, corner) || structure.covers(start, middle.offset(24, 0, 0)), "the void around it should not");
        context.assertFalse(StructureProtection.isProtected(world, context.absolutePos(new BlockPos(1, 2, 1))), "nothing here is");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "miraj_center", timeoutTicks = 200)
    public void remainsNeverLieOnTheBurrow(GameTestHelper context) {
        burrowArena(context, 14);
        MirajEntity miraj = calm(context);
        miraj.hurt(context.getLevel().damageSources().genericKill(), 10000);
        context.runAtTickTime(70, () -> {
            MirajBodyEntity body = bodies(context).get(0);
            checkParts(context, body);
            context.assertTrue(body.position().distanceTo(place(context, 0, 0, 0)) >= 2.4, "the next hare needs its place");
            end(context, 14);
        });
    }
}
