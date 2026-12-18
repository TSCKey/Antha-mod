package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.block.SlayedSealBlockEntity;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.ai.SlayedPullGoal;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.DevilGoatEntity;
import net.tsckey.dodo.entity.custom.SlayedBodyEntity;
import net.tsckey.dodo.entity.custom.SlayedEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;
import net.tsckey.dodo.world.SlayedArenaPiece;
import net.tsckey.dodo.world.SlayedArenaStructure;
import net.tsckey.dodo.world.StructureProtection;

import java.util.List;

import static net.tsckey.dodo.test.AnthaFightGameTest.*;

/** The Slain and his arena. Like Antha's, every fight has its own batch. */
public class SlayedGameTest {
    private static BlockPos lastSeal;

    // Setup

    /** The deck of Antha's tests, with the seal in the middle. */
    private static void sealArena(GameTestHelper context) {
        // A test that failed leaves its seal behind, and he would join the next test from there.
        if (lastSeal != null) {
            context.getLevel().setBlockAndUpdate(lastSeal, Blocks.AIR.defaultBlockState());
        }
        List.copyOf(slayed(context)).forEach(Entity::discard);
        List.copyOf(goats(context)).forEach(Entity::discard);
        List.copyOf(bodies(context)).forEach(Entity::discard);
        List.copyOf(staffs(context)).forEach(Entity::discard);
        arena(context);
        context.setBlock(HOME, ModBlocks.Slayed_Seal);
        lastSeal = context.absolutePos(HOME);
    }

    /** Takes the seal away first, or it would bring him back. */
    private static void end(GameTestHelper context) {
        context.setBlock(HOME, Blocks.OAK_PLANKS);
        List.copyOf(slayed(context)).forEach(Entity::discard);
        List.copyOf(goats(context)).forEach(Entity::discard);
        List.copyOf(bodies(context)).forEach(Entity::discard);
        List.copyOf(staffs(context)).forEach(Entity::discard);
        finish(context);
    }

    private static List<? extends SlayedEntity> slayed(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.SLAYED, Entity::isAlive);
    }

    private static List<? extends DevilGoatEntity> goats(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.DEVIL_GOAT, Entity::isAlive);
    }

    private static List<? extends SlayedBodyEntity> bodies(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.SLAYED_BODY, Entity::isAlive);
    }

    /** Dropped ones near the arena. */
    private static List<ItemEntity> staffs(GameTestHelper context) {
        return context.getLevel().getEntities(EntityType.ITEM, new AABB(context.absolutePos(HOME)).inflate(20),
                item -> item.isAlive() && ModItems.STAFFS.contains(item.getItem().getItem()));
    }

    private static SlayedEntity chained(GameTestHelper context) {
        // Told that he is gone for long, so that the seal itself doesn't add another one.
        SlayedSealBlockEntity seal = (SlayedSealBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(HOME));
        seal.release(context.getLevel(), SlayedSealBlockEntity.RETURN_TICKS);
        context.assertTrue(SlayedEntity.chainUp(context.getLevel(), context.absolutePos(HOME)), "should appear");
        return slayed(context).get(0);
    }

    /** Awake, out of his chains and standing still. */
    private static SlayedEntity awake(GameTestHelper context) {
        SlayedEntity slayed = chained(context);
        slayed.getFight().wake(context.getLevel());
        slayed.getFight().finishEntering();
        slayed.setAction(AnthaAction.IDLE);
        slayed.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        return slayed;
    }

    /** Goats would only get in the way: a hit right before another one lowers it, as in vanilla. */
    private static void withoutGoats(GameTestHelper context) {
        context.onEachTick(() -> goats(context).forEach(Entity::discard));
    }

    // Waking

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_wake", timeoutTicks = 200)
    public void coreWakesHim(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 2, 0);
        ServerPlayer second = tank(context, 6, 6);
        context.runAtTickTime(25, () -> {
            context.assertTrue(slayed(context).size() == 1, "the seal should hold one, not " + slayed(context).size());
            SlayedEntity slayed = slayed(context).get(0);
            context.assertTrue(slayed.getFight().isChained() && slayed.getAction() == AnthaAction.CHAINED, "in chains");
            slayed.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, slayed.getMaxHealth(), slayed.getHealth(), 0, "health in chains");
            slayed.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(slayed.getFight().isChained(), "an empty hand should not wake him");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Antha_Core, 3));
            slayed.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(player.getMainHandItem().getCount() == 2 && !slayed.getFight().isChained(), "one core should wake him");
            slayed.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(player.getMainHandItem().getCount() == 2, "a second core should be kept");
        });
        context.runAtTickTime(45, () -> {
            SlayedEntity slayed = slayed(context).get(0);
            context.assertTrue(slayed.getAction() == AnthaAction.BREAK_FREE, "should be breaking his chains");
            slayed.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, slayed.getMaxHealth(), slayed.getHealth(), 0, "health while he breaks his chains");
        });
        context.runAtTickTime(100, () -> {
            SlayedEntity slayed = slayed(context).get(0);
            context.assertFalse(slayed.getFight().isEntering(), "should be fighting");
            near(context, 400, slayed.getMaxHealth(), 0, "health for two players");
            slayed.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 350, slayed.getHealth(), 0, "can be hurt now");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_peaceful", timeoutTicks = 200)
    public void peacefulKeepsHimChained(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 2, 0);
        SlayedEntity slayed = awake(context);
        MinecraftServer server = context.getLevel().getServer();
        Difficulty before = context.getLevel().getDifficulty();
        server.setDifficulty(Difficulty.PEACEFUL, true);
        context.runAtTickTime(5, () -> {
            try {
                context.assertTrue(slayed.isAlive() && slayed.getFight().isChained(), "peaceful should chain him up");
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Antha_Core));
                slayed.interact(player, InteractionHand.MAIN_HAND);
                context.assertTrue(slayed.getFight().isChained() && player.getMainHandItem().getCount() == 1, "the core should be refused");
            } finally {
                server.setDifficulty(before, true);
            }
            end(context);
        });
    }

    // Attacks

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_hits", timeoutTicks = 100)
    public void hitsHurtAndBurn(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 6, 6);
        SlayedEntity slayed = chained(context);
        // New players can't be hurt for three seconds.
        context.runAtTickTime(70, () -> {
            checkStrike(context, slayed, player, AnthaAction.PUNCH, 18, 0.01);
            checkStrike(context, slayed, player, AnthaAction.KICK, 20, 0.01);
            checkStrike(context, slayed, player, AnthaAction.CHARGE, 25, 0.01);
            // What is worn only counts from the next tick, and these players don't tick.
            player.getAttribute(Attributes.ARMOR).setBaseValue(20);
            player.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);
            checkStrike(context, slayed, player, AnthaAction.PUNCH, 7, 0.6);
            checkStrike(context, slayed, player, AnthaAction.KICK, 8, 0.6);
            checkStrike(context, slayed, player, AnthaAction.CHARGE, 11, 0.6);
            end(context);
        });
    }

    private static void checkStrike(GameTestHelper context, SlayedEntity slayed, ServerPlayer player, AnthaAction attack, double damage, double tolerance) {
        player.invulnerableTime = 0;
        player.clearFire();
        float before = player.getHealth();
        context.assertTrue(slayed.strike(player, attack), attack + " should land");
        near(context, damage, before - player.getHealth(), tolerance, attack + " damage");
        near(context, 80, player.getRemainingFireTicks(), 0, "burning after " + attack);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_goats", timeoutTicks = 400)
    public void devilGoatsWither(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 4, 4);
        SlayedEntity slayed = awake(context);
        int[] most = {0};
        context.onEachTick(() -> most[0] = Math.max(most[0], goats(context).size()));
        context.runAtTickTime(20, () -> {
            context.assertTrue(goats(context).isEmpty(), "no goats in phase 1");
            slayed.setHealth(190);
        });
        context.runAtTickTime(330, () -> {
            context.assertTrue(most[0] > 0 && most[0] <= 4, "1 to 4 goats, not " + most[0]);
            DevilGoatEntity goat = goats(context).get(0);
            player.removeAllEffects();
            player.invulnerableTime = 0;
            context.assertTrue(goat.doHurtTarget(player), "the goat should hit");
            var wither = player.getEffect(MobEffects.WITHER);
            context.assertTrue(wither != null && wither.getAmplifier() == 1 && wither.getDuration() == 100, "Wither II for 5 seconds, not " + wither);
            end(context);
        });
    }

    /** Moves a player the way their own game would after being told a speed. */
    private static void obeyMotion(GameTestHelper context, ServerPlayer player) {
        context.onEachTick(() -> {
            Vec3 motion = player.getDeltaMovement();
            if (motion.lengthSqr() > 0) {
                player.setPos(player.position().add(motion));
                player.setDeltaMovement(Vec3.ZERO);
            }
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_pull", timeoutTicks = 300)
    public void pullsHoldsAndCrushesDistantPlayers(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 6, 6);
        player.setDeltaMovement(Vec3.ZERO);
        SlayedEntity slayed = awake(context);
        withoutGoats(context);
        obeyMotion(context, player);
        boolean[] pulledEarly = {false};
        int[] squeezes = {0};
        int[] heldTicks = {0};
        float[] health = {player.getHealth()};
        context.onEachTick(() -> {
            AnthaAction action = slayed.getAction();
            pulledEarly[0] |= action == AnthaAction.PULL && slayed.getFight().getPhase() == 1;
            float lost = health[0] - player.getHealth();
            health[0] = player.getHealth();
            if (action == AnthaAction.HOLD) {
                heldTicks[0]++;
                context.assertTrue(heldTicks[0] < 5 || slayed.distanceTo(player) < 4, "should be held, not " + slayed.distanceTo(player) + " blocks away");
            }
            squeezes[0] += heldTicks[0] > 0 && Math.abs(lost - SlayedEntity.SQUEEZE_DAMAGE) < 0.01 ? 1 : 0;
        });
        context.runAtTickTime(20, () -> slayed.setHealth(190));
        context.runAtTickTime(200, () -> {
            context.assertFalse(pulledEarly[0], "not in phase 1");
            context.assertTrue(heldTicks[0] >= 38 && heldTicks[0] <= 42, "held for 2 seconds, not " + heldTicks[0] + " ticks");
            context.assertTrue(squeezes[0] == 4, squeezes[0] + " squeezes");
            context.assertTrue(slayed.getPrey() == null, "should have let go");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_close", timeoutTicks = 250)
    public void doesNotPullClosePlayers(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 4, 0);
        SlayedEntity slayed = awake(context);
        withoutGoats(context);
        slayed.setHealth(190);
        AnthaAction[] last = {AnthaAction.IDLE};
        context.onEachTick(() -> {
            if (slayed.getAction() == AnthaAction.PULL && last[0] != AnthaAction.PULL) {
                context.assertTrue(slayed.distanceTo(player) > SlayedPullGoal.MIN_DISTANCE - 1, "pulled from " + slayed.distanceTo(player));
            }
            last[0] = slayed.getAction();
        });
        context.runAtTickTime(200, () -> end(context));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_wall", timeoutTicks = 250)
    public void wallsStopTheChain(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 6, 6);
        SlayedEntity slayed = awake(context);
        withoutGoats(context);
        slayed.setHealth(190);
        boolean[] seen = {false, false};
        context.onEachTick(() -> {
            if (slayed.getAction() == AnthaAction.PULL && !seen[0]) {
                // Getting behind something before the chain arrives.
                seen[0] = true;
                for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(4, 1, 4), HOME.offset(7, 5, 7))) {
                    if (pos.getX() == HOME.getX() + 4 || pos.getZ() == HOME.getZ() + 4) {
                        context.setBlock(pos, Blocks.OBSIDIAN);
                    }
                }
            }
            seen[1] |= slayed.getAction() == AnthaAction.HOLD;
        });
        context.runAtTickTime(200, () -> {
            context.assertTrue(seen[0], "should have tried");
            context.assertFalse(seen[1], "the wall should have stopped the chain");
            for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(4, 1, 4), HOME.offset(7, 5, 7))) {
                context.setBlock(pos, Blocks.AIR);
            }
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_beam", timeoutTicks = 500)
    public void beamBurnsButBlocksStopIt(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 5, 0);
        SlayedEntity slayed = awake(context);
        withoutGoats(context);
        slayed.setHealth(90);
        float[] health = {player.getHealth()};
        float[] hits = {0, 0};
        int[] beams = {0};
        AnthaAction[] last = {AnthaAction.IDLE};
        context.onEachTick(() -> {
            AnthaAction action = slayed.getAction();
            float lost = health[0] - player.getHealth();
            health[0] = player.getHealth();
            if (action != last[0] && action == AnthaAction.AIM && beams[0] == 0) {
                player.clearFire();
            } else if (action != last[0] && action == AnthaAction.LOCK && beams[0] == 1) {
                // The second time, something is in the way.
                Vec3 middle = slayed.position().add(player.position()).scale(0.5);
                BlockPos wall = BlockPos.containing(middle);
                BlockPos.betweenClosed(wall.offset(-1, 0, -2), wall.offset(0, 5, 2)).forEach(pos ->
                        context.getLevel().setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState()));
            }
            if (action == AnthaAction.BEAM && beams[0] < 2) {
                hits[beams[0]] = Math.max(hits[beams[0]], lost);
            }
            if (last[0] == AnthaAction.BEAM && action != AnthaAction.BEAM) {
                beams[0]++;
            }
            last[0] = action;
        });
        context.runAtTickTime(450, () -> {
            context.assertTrue(beams[0] >= 2, beams[0] + " beams");
            near(context, SlayedEntity.BEAM_DAMAGE, hits[0], 0.01, "beam damage");
            context.assertTrue(hits[1] < 5, "blocks should stop the beam, but it did " + hits[1]);
            for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(-7, 1, -7), HOME.offset(7, 8, 7))) {
                context.setBlock(pos, Blocks.AIR);
            }
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_cheater", timeoutTicks = 300)
    public void creativePlayersAreExecuted(GameTestHelper context) {
        sealArena(context);
        ServerPlayer cheater = join(context, GameType.CREATIVE, 4, 0, 4);
        tank(context, 4, -4);
        SlayedEntity slayed = awake(context);
        context.runAtTickTime(200, () -> {
            context.assertFalse(cheater.isAlive(), "the cheater should be dead");
            context.assertTrue(slayed.isAlive() && !slayed.getFight().isChained(), "the fight goes on");
            end(context);
        });
    }

    // Ending

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_reset", timeoutTicks = 500)
    public void goesBackToHisChains(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 4, 4);
        SlayedEntity slayed = awake(context);
        slayed.setHealth(190);
        context.runAtTickTime(80, () -> {
            context.assertTrue(slayed.getFight().getPhase() == 2, "phase " + slayed.getFight().getPhase());
            player.setGameMode(GameType.SPECTATOR);
        });
        context.runAtTickTime(450, () -> {
            context.assertTrue(slayed.isAlive() && slayed.getFight().isChained() && slayed.getAction() == AnthaAction.CHAINED, "in chains again");
            near(context, 300, slayed.getHealth(), 0, "healed");
            context.assertTrue(slayed.getFight().getPhase() == 1 && goats(context).isEmpty(), "phase and goats start over");
            near(context, 0, slayed.position().distanceTo(Vec3.atBottomCenterOf(context.absolutePos(HOME.above()))), 0.01, "on his seal");
            context.assertTrue(slayed(context).size() == 1, "only one of him");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_beaten", timeoutTicks = 400)
    public void staffAbsorbsHisBody(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 6, 6);
        SlayedEntity slayed = awake(context);
        SlayedSealBlockEntity seal = (SlayedSealBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(HOME));
        long[] died = {0};
        ItemStack staff = new ItemStack(ModItems.Antha_Staff);
        staff.setDamageValue(12);
        AnthaStaff.setMode(staff, StaffMode.RIPTIDE);
        AnthaItemsGameTest.name(staff, "Bob");
        context.runAtTickTime(5, () -> slayed.hurt(context.getLevel().damageSources().playerAttack(player), 10000));
        context.onEachTick(() -> died[0] = died[0] == 0 && slayed.isRemoved() ? context.getLevel().getGameTime() : died[0]);
        context.runAtTickTime(20, () -> {
            context.assertTrue(bodies(context).size() == 1 && !bodies(context).get(0).isLying(), "his body should be falling");
            player.setItemInHand(InteractionHand.MAIN_HAND, staff.copy());
            bodies(context).get(0).interact(player, InteractionHand.MAIN_HAND);
            context.assertFalse(player.getMainHandItem().isEmpty(), "not before he lies still");
        });
        context.runAtTickTime(60, () -> {
            context.assertTrue(slayed(context).isEmpty() && staffs(context).isEmpty(), "should stay dead and drop nothing");
            near(context, died[0] + 24000, seal.getReturnTime(), 2, "returns after 20 minutes");
            SlayedBodyEntity body = bodies(context).get(0);
            context.assertTrue(body.isLying() && body.onGround(), "should lie on the floor");
            for (Item other : new Item[]{Items.AIR, Items.TRIDENT, ModItems.Slayed_Staff}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(other));
                body.interact(player, InteractionHand.MAIN_HAND);
                context.assertTrue(player.getMainHandItem().is(other) && !body.isAbsorbed(), other + " should not absorb him");
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, staff.copy());
            body.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(player.getMainHandItem().isEmpty() && body.isAbsorbed(), "the staff should absorb him");
            player.setItemInHand(InteractionHand.MAIN_HAND, staff.copy());
            body.interact(player, InteractionHand.MAIN_HAND);
            context.assertFalse(player.getMainHandItem().isEmpty(), "a second staff should be kept");
        });
        context.runAtTickTime(100, () -> {
            SlayedBodyEntity copy = new SlayedBodyEntity(ModEntities.SLAYED_BODY, context.getLevel());
            copy.load(bodies(context).get(0).saveWithoutId(new CompoundTag()));
            context.assertTrue(copy.isLying() && ItemStack.matches(staff, copy.getStaff()) && copy.getAbsorbTime(0) > 30, "should survive closing the world");
        });
        context.runAtTickTime(170, () -> {
            context.assertTrue(bodies(context).isEmpty() && staffs(context).size() == 1, "one staff instead of the body, not " + staffs(context).size());
            ItemStack upgraded = staffs(context).get(0).getItem();
            context.assertTrue(upgraded.is(ModItems.Slayed_Staff) && upgraded.getDamageValue() == 12 && AnthaStaff.getMode(upgraded) == StaffMode.RIPTIDE
                    && upgraded.getHoverName().getString().equals("Bob"), "a Slayed Staff that kept everything, not " + upgraded);
            seal.release(context.getLevel(), 0);
        });
        context.runAtTickTime(200, () -> {
            context.assertTrue(slayed(context).size() == 1 && slayed(context).get(0).getFight().isChained(), "back in chains");
            slayed(context).get(0).discard();
        });
        context.runAtTickTime(230, () -> {
            context.assertTrue(slayed(context).size() == 1 && bodies(context).isEmpty(), "he should not get lost either");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_defence", timeoutTicks = 200)
    public void ignoresRangedAndDisablesShields(GameTestHelper context) {
        sealArena(context);
        ServerPlayer player = tank(context, 6, 6);
        SlayedEntity slayed = awake(context);
        context.runAtTickTime(80, () -> {
            checkRanged(context, slayed, player);
            checkShield(context, slayed, player, ModDamageTypes.SLAYED_ATTACK);
            checkShield(context, slayed, player, ModDamageTypes.SLAYED_CHAIN);
            checkShield(context, slayed, player, ModDamageTypes.SLAYED_BEAM);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "slayed_saving", timeoutTicks = 100)
    public void fightIsSaved(GameTestHelper context) {
        sealArena(context);
        SlayedEntity slayed = chained(context);
        context.assertTrue(copy(context, slayed).getFight().isChained(), "chains should be saved");
        slayed.getFight().wake(context.getLevel());
        slayed.getFight().finishEntering();
        SlayedEntity copy = copy(context, slayed);
        context.assertTrue(!copy.getFight().isChained() && !copy.getFight().isEntering(), "the fight should be saved");
        context.assertTrue(copy.getFight().getHome().equals(context.absolutePos(HOME)), "the seal should be saved");
        end(context);
    }

    private static SlayedEntity copy(GameTestHelper context, SlayedEntity slayed) {
        SlayedEntity copy = new SlayedEntity(ModEntities.SLAYED, context.getLevel());
        copy.load(slayed.saveWithoutId(new CompoundTag()));
        return copy;
    }

    // Arena

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arenaFileFitsTheCode(GameTestHelper context) {
        StructureTemplate template = context.getLevel().getStructureManager().get(Antha.id("slayed_arena")).orElseThrow();
        context.assertTrue(template.getSize().getX() == 47 && template.getSize().getZ() == 47, "size " + template.getSize());
        var seals = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), ModBlocks.Slayed_Seal);
        context.assertTrue(seals.size() == 1 && seals.get(0).pos().equals(new BlockPos(23, SlayedArenaStructure.FLOOR - 1, 23)), "one seal in the middle of the floor");
        context.assertFalse(template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.SOUL_FIRE).isEmpty(), "blue fire");
        context.assertFalse(template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.LAVA).isEmpty(), "lava");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arenaGeneratesInTheNether(GameTestHelper context) {
        var registries = context.getLevel().registryAccess();
        Structure arena = registries.registryOrThrow(Registries.STRUCTURE).get(Antha.id("slayed_arena"));
        var set = registries.registryOrThrow(Registries.STRUCTURE_SET).get(Antha.id("slayed_arenas"));
        context.assertTrue(arena instanceof SlayedArenaStructure && set != null, "should be registered");
        context.assertTrue(set.placement() instanceof RandomSpreadStructurePlacement spread && spread.spacing() == 36 && spread.separation() == 12, "rarity");
        context.assertTrue(arena.biomes().size() == 5, "the five biomes of the Nether, not " + arena.biomes().size());
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void arenaCannotBeChanged(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        // High above the other tests, and only said to be there instead of built.
        BlockPos corner = context.absolutePos(new BlockPos(0, 120, 0));
        Structure arena = world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Antha.id("slayed_arena"));
        SlayedArenaPiece piece = new SlayedArenaPiece(world.getStructureManager(), Antha.id("slayed_arena"), corner);
        BlockPos floor = corner.offset(23, SlayedArenaStructure.FLOOR - 1, 23);
        BlockPos edge = corner.offset(1, SlayedArenaStructure.FLOOR - 1, 1);
        ChunkPos chunk = new ChunkPos(floor);
        world.getChunk(chunk.x, chunk.z).setStartForStructure(arena, new StructureStart(arena, chunk, 0, new PiecesContainer(List.of(piece))));
        for (BlockPos pos : new BlockPos[]{floor, edge}) {
            ChunkPos at = new ChunkPos(pos);
            world.getChunk(at.x, at.z).addReferenceForStructure(arena, chunk.toLong());
        }
        context.assertTrue(StructureProtection.isProtected(world, floor) && StructureProtection.isProtected(world, floor.above(3)), "the arena");
        context.assertFalse(StructureProtection.isProtected(world, edge), "the corners around it can be dug through");
        Player player = AnthaGameTests.player(context);
        context.assertTrue(player.blockActionRestricted(world, floor, GameType.SURVIVAL), "no breaking");
        player.getAbilities().instabuild = true;
        context.assertFalse(player.blockActionRestricted(world, floor, GameType.CREATIVE), "creative players may");
        context.succeed();
    }
}
