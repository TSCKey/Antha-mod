package net.tsckey.dodo.test;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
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
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.KalkabotBodyEntity;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import net.tsckey.dodo.entity.custom.KalkabotSpawnEntity;
import net.tsckey.dodo.entity.custom.ToxinEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;
import net.tsckey.dodo.world.KalkabotNestStructure;
import net.tsckey.dodo.world.ProtectedStructure;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static net.tsckey.dodo.test.AnthaFightGameTest.*;

/** Kalkabot and his nest. Like Antha's, every fight has its own batch. */
public class KalkabotGameTest {
    private static final int CAVE = 10;
    private static BlockPos lastNest;

    // Setup

    private static void clear(GameTestHelper context) {
        // A test that failed leaves its nest behind, and he would join the next test from there.
        if (lastNest != null) {
            context.getLevel().setBlockAndUpdate(lastNest, Blocks.AIR.defaultBlockState());
        }
        for (EntityType<?> type : List.of(ModEntities.KALKABOT, ModEntities.KALKABOT_SPAWN, ModEntities.KALKABOT_BODY, ModEntities.TOXIN, ModEntities.Antha_Staff)) {
            List.copyOf(context.getLevel().getEntities(type, Entity::isAlive)).forEach(Entity::discard);
        }
        List.copyOf(staffs(context)).forEach(Entity::discard);
    }

    /** The deck of Antha's tests, with the nest block in the middle. */
    private static void nestArena(GameTestHelper context) {
        clear(context);
        arena(context);
        context.setBlock(HOME, ModBlocks.Kalkabot_Nest);
        lastNest = context.absolutePos(HOME);
    }

    private static void end(GameTestHelper context) {
        clear(context);
        finish(context);
    }

    /** Walls and a ceiling for phase 2. */
    private static void cave(GameTestHelper context, boolean there) {
        for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(-CAVE, 0, -CAVE), HOME.offset(CAVE, CAVE + 1, CAVE))) {
            BlockPos at = pos.subtract(HOME);
            boolean wall = Math.abs(at.getX()) == CAVE || Math.abs(at.getZ()) == CAVE || at.getY() == CAVE + 1;
            if (wall || at.getY() == 0 && (Math.abs(at.getX()) > 7 || Math.abs(at.getZ()) > 7)) {
                context.setBlock(pos, there ? Blocks.OBSIDIAN : Blocks.AIR);
            }
        }
    }

    private static List<? extends KalkabotEntity> kalkabots(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.KALKABOT, Entity::isAlive);
    }

    private static List<? extends KalkabotSpawnEntity> spawn(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.KALKABOT_SPAWN, Entity::isAlive);
    }

    private static List<? extends KalkabotBodyEntity> bodies(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.KALKABOT_BODY, Entity::isAlive);
    }

    private static List<ItemEntity> staffs(GameTestHelper context) {
        return context.getLevel().getEntities(EntityType.ITEM, new AABB(context.absolutePos(HOME)).inflate(20),
                item -> item.isAlive() && ModItems.STAFFS.contains(item.getItem().getItem()));
    }

    private static KalkabotEntity enclosed(GameTestHelper context) {
        // Told that he is gone for long, so that the nest itself doesn't add another one.
        BossSealBlockEntity nest = (BossSealBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(HOME));
        nest.release(context.getLevel(), BossSealBlockEntity.RETURN_TICKS);
        context.assertTrue(KalkabotEntity.enclose(context.getLevel(), context.absolutePos(HOME)), "should appear");
        return kalkabots(context).get(0);
    }

    /** Awake, out of his shell and not walking. */
    private static KalkabotEntity awake(GameTestHelper context) {
        KalkabotEntity kalkabot = enclosed(context);
        wake(context, kalkabot);
        return kalkabot;
    }

    private static void wake(GameTestHelper context, KalkabotEntity kalkabot) {
        kalkabot.getFight().wake(context.getLevel());
        kalkabot.getFight().finishEntering();
        kalkabot.setAction(AnthaAction.IDLE);
        kalkabot.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
    }

    /** They would only get in the way: a hit right before another one lowers it, as in vanilla. */
    private static void withoutSpawn(GameTestHelper context) {
        context.onEachTick(() -> spawn(context).forEach(Entity::discard));
    }

    private static void throwAt(GameTestHelper context, ServerPlayer thrower, Entity target, Item staff) {
        AnthaStaffProjectileEntity thrown = new AnthaStaffProjectileEntity(context.getLevel(), thrower, new ItemStack(staff));
        Vec3 aim = target.getBoundingBox().getCenter();
        thrown.setPos(aim.add(4, 0, 0));
        thrown.setDeltaMovement(new Vec3(-1.5, 0, 0));
        context.getLevel().addFreshEntity(thrown);
    }

    // The shell

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_shell", timeoutTicks = 300)
    public void onlyAThrownSlayedStaffCracksTheShell(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 3);
        tank(context, 6, -6);
        context.runAtTickTime(25, () -> {
            context.assertTrue(kalkabots(context).size() == 1, "the nest should hold one, not " + kalkabots(context).size());
            KalkabotEntity kalkabot = kalkabots(context).get(0);
            context.assertTrue(kalkabot.getFight().isAsleep() && kalkabot.getAction() == AnthaAction.SHELLED, "in his shell");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Slayed_Staff));
            kalkabot.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            kalkabot.hurt(context.getLevel().damageSources().arrow(new Arrow(EntityType.ARROW, context.getLevel()), player), 50);
            throwAt(context, player, kalkabot, ModItems.Antha_Staff);
        });
        context.runAtTickTime(35, () -> throwAt(context, player, kalkabots(context).get(0), ModItems.Kalkabot_Staff));
        context.runAtTickTime(50, () -> {
            KalkabotEntity kalkabot = kalkabots(context).get(0);
            context.assertTrue(kalkabot.getFight().isAsleep(), "nothing else should crack it");
            near(context, kalkabot.getMaxHealth(), kalkabot.getHealth(), 0, "health in his shell");
            throwAt(context, player, kalkabot, ModItems.Slayed_Staff);
        });
        context.runAtTickTime(70, () -> {
            KalkabotEntity kalkabot = kalkabots(context).get(0);
            context.assertTrue(!kalkabot.getFight().isAsleep() && kalkabot.getAction() == AnthaAction.HATCH, "should be hatching");
            kalkabot.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, kalkabot.getMaxHealth(), kalkabot.getHealth(), 0, "health while he hatches");
        });
        context.runAtTickTime(125, () -> {
            KalkabotEntity kalkabot = kalkabots(context).get(0);
            context.assertFalse(kalkabot.getFight().isEntering(), "should be fighting");
            near(context, 600, kalkabot.getMaxHealth(), 0, "health for two players");
            kalkabot.hurt(context.getLevel().damageSources().playerAttack(player), 50);
            near(context, 550, kalkabot.getHealth(), 0, "can be hurt now");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_peaceful", timeoutTicks = 200)
    public void peacefulKeepsHimInside(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 0);
        KalkabotEntity kalkabot = awake(context);
        MinecraftServer server = context.getLevel().getServer();
        Difficulty before = context.getLevel().getDifficulty();
        server.setDifficulty(Difficulty.PEACEFUL, true);
        context.runAtTickTime(5, () -> {
            try {
                context.assertTrue(kalkabot.isAlive() && kalkabot.getFight().isAsleep(), "peaceful should put him in a shell");
                AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(context.getLevel(), player, new ItemStack(ModItems.Slayed_Staff));
                kalkabot.hurt(ModDamageTypes.ofStaff(context.getLevel(), ModDamageTypes.STAFF_EXPLOSION, staff, player), 8);
                context.assertTrue(kalkabot.getFight().isAsleep(), "the shell should hold");
            } finally {
                server.setDifficulty(before, true);
            }
            end(context);
        });
    }

    // Attacks

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_hits", timeoutTicks = 100)
    public void hitsHurtAsPlanned(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 6);
        KalkabotEntity kalkabot = enclosed(context);
        // New players can't be hurt for three seconds.
        context.runAtTickTime(70, () -> {
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_BITE, KalkabotEntity.BITE_DAMAGE, 16);
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_POUNCE, KalkabotEntity.POUNCE_DAMAGE, 6);
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_TOXIN, KalkabotEntity.TOXIN_DAMAGE, 29);
            // Full diamond. What is worn only counts from the next tick, and these players don't tick.
            player.getAttribute(Attributes.ARMOR).setBaseValue(20);
            player.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(8);
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_BITE, KalkabotEntity.BITE_DAMAGE, 5.8);
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_POUNCE, KalkabotEntity.POUNCE_DAMAGE, 1.6);
            checkHit(context, kalkabot, player, ModDamageTypes.KALKABOT_TOXIN, KalkabotEntity.TOXIN_DAMAGE, 14.2);
            end(context);
        });
    }

    private static void checkHit(GameTestHelper context, KalkabotEntity kalkabot, ServerPlayer player, ResourceKey<DamageType> type, float amount, double expected) {
        player.invulnerableTime = 0;
        float before = player.getHealth();
        context.assertTrue(kalkabot.hit(player, type, amount), type.location() + " should land");
        near(context, expected, before - player.getHealth(), 0.1, type.location() + " damage");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_spawn", timeoutTicks = 1000)
    public void spawnPoison(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 4, 0);
        KalkabotEntity kalkabot = awake(context);
        int[] most = {0};
        context.onEachTick(() -> most[0] = Math.max(most[0], spawn(context).size()));
        context.runAtTickTime(850, () -> {
            context.assertTrue(most[0] == 6, "6 at most, not " + most[0]);
            KalkabotSpawnEntity one = spawn(context).get(0);
            player.removeAllEffects();
            player.invulnerableTime = 0;
            context.assertTrue(one.doHurtTarget(player), "its bite should land");
            checkPoison(context, player, 140);
            kalkabot.discard();
            context.assertTrue(spawn(context).isEmpty(), "they should go with him");
            end(context);
        });
    }

    private static void checkPoison(GameTestHelper context, ServerPlayer player, int ticks) {
        MobEffectInstance poison = player.getEffect(MobEffects.POISON);
        context.assertTrue(poison != null && poison.getAmplifier() == 1 && Math.abs(poison.getDuration() - ticks) <= 2, "Poison II for " + ticks + " ticks, not " + poison);
    }

    /** Moves a player the way their own game would after being told a speed. */
    private static void obeyMotion(GameTestHelper context, ServerPlayer player) {
        player.setDeltaMovement(Vec3.ZERO);
        context.onEachTick(() -> {
            Vec3 motion = player.getDeltaMovement();
            if (motion.lengthSqr() > 0) {
                player.setPos(player.position().add(motion));
                player.setDeltaMovement(Vec3.ZERO);
            }
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_pounce", timeoutTicks = 300)
    public void pouncePinsForThreeSeconds(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 6);
        KalkabotEntity kalkabot = enclosed(context);
        // New players can't be hurt for three seconds.
        context.runAtTickTime(62, () -> wake(context, kalkabot));
        withoutSpawn(context);
        obeyMotion(context, player);
        int[] held = {0, 0};
        AnthaAction[] last = {AnthaAction.IDLE};
        float[] health = {0, 0};
        context.onEachTick(() -> {
            AnthaAction action = kalkabot.getAction();
            if (action == AnthaAction.HOLD) {
                if (last[0] != AnthaAction.HOLD) {
                    held[1]++;
                    health[0] = player.getHealth();
                }
                if (held[1] == 1 && ++held[0] > 10) {
                    context.assertTrue(kalkabot.distanceTo(player) < 3, "should be pinned, not " + kalkabot.distanceTo(player) + " blocks away");
                }
            } else if (last[0] == AnthaAction.HOLD && held[1] == 1) {
                health[1] = player.getHealth();
                checkPoison(context, player, 100);
            }
            last[0] = action;
        });
        context.runAtTickTime(250, () -> {
            context.assertTrue(held[0] >= 58 && held[0] <= 62, "held for 3 seconds, not " + held[0] + " ticks");
            near(context, 6 * KalkabotEntity.POUNCE_DAMAGE, health[0] - health[1], 0.01, "damage while pinned");
            context.assertTrue(kalkabot.getPrey() == null || kalkabot.getAction() != AnthaAction.IDLE, "should have let go");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_dodge", timeoutTicks = 200)
    public void pounceCanBeDodged(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 6);
        KalkabotEntity kalkabot = awake(context);
        withoutSpawn(context);
        boolean[] seen = {false, false};
        context.onEachTick(() -> {
            if (kalkabot.getAction() == AnthaAction.LEAP && !seen[0]) {
                seen[0] = true;
                Vec3 aside = context.absoluteVec(Vec3.atBottomCenterOf(HOME).add(6, 1, -6));
                player.teleportTo(aside.x, aside.y, aside.z);
            }
            seen[1] |= kalkabot.getAction() == AnthaAction.HOLD;
        });
        context.runAtTickTime(100, () -> {
            context.assertTrue(seen[0] && !seen[1], "should have leapt and missed: " + seen[0] + " " + seen[1]);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_shield", timeoutTicks = 200)
    public void shieldStopsThePounce(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 6, 6);
        KalkabotEntity kalkabot = awake(context);
        withoutSpawn(context);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        boolean[] seen = {false, false};
        float health = player.getHealth();
        context.onEachTick(() -> {
            if (kalkabot.getAction() == AnthaAction.WIND_UP && !seen[0]) {
                seen[0] = true;
                player.lookAt(EntityAnchorArgument.Anchor.EYES, kalkabot.position().add(0, 1.5, 0));
                player.startUsingItem(InteractionHand.OFF_HAND);
                for (int i = 0; i < 6; i++) {
                    player.doTick();
                }
                context.assertTrue(player.isBlocking(), "should be blocking");
            }
            seen[1] |= kalkabot.getAction() == AnthaAction.HOLD;
        });
        context.runAtTickTime(100, () -> {
            context.assertTrue(seen[0] && !seen[1], "should have been stopped: " + seen[0] + " " + seen[1]);
            near(context, health, player.getHealth(), 0, "health behind the shield");
            context.assertTrue(player.getCooldowns().isOnCooldown(Items.SHIELD), "the shield should be disabled");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_cling", timeoutTicks = 6000)
    public void secondPhaseIsEverywhere(GameTestHelper context) {
        nestArena(context);
        cave(context, true);
        ServerPlayer player = tank(context, 4, 4);
        KalkabotEntity kalkabot = awake(context);
        withoutSpawn(context);
        Map<Direction, Integer> rests = new EnumMap<>(Direction.class);
        boolean[] early = {false};
        boolean[] poisoned = {false};
        int[] toxins = {0};
        float[] health = {player.getHealth(), 0};
        Vec3 middle = context.absoluteVec(Vec3.atBottomCenterOf(HOME).add(0, 1, 0));
        context.onEachTick(() -> {
            boolean first = kalkabot.getFight().getPhase() == 1;
            early[0] |= first && kalkabot.getSurface() != Direction.UP;
            if (!first && kalkabot.getAction() != AnthaAction.LEAP && kalkabot.getDeltaMovement().lengthSqr() < 0.001) {
                rests.merge(kalkabot.getSurface(), 1, Integer::sum);
            }
            Vec3 at = kalkabot.position().subtract(middle);
            context.assertTrue(Math.abs(at.x) < CAVE && Math.abs(at.z) < CAVE && at.y > -0.5 && at.y < CAVE, "left the cave: " + at);
            toxins[0] = Math.max(toxins[0], context.getLevel().getEntities(ModEntities.TOXIN, Entity::isAlive).size());
            health[1] = Math.max(health[1], health[0] - player.getHealth());
            poisoned[0] |= player.hasEffect(MobEffects.POISON);
            // They have to last until he has been everywhere.
            player.setHealth(player.getMaxHealth());
            health[0] = player.getHealth();
        });
        context.runAtTickTime(20, () -> kalkabot.setHealth(260));
        context.runAtTickTime(40, () -> {
            context.assertTrue(kalkabot.getFight().getPhase() == 1, "above half his health");
            kalkabot.setHealth(250);
        });
        context.onEachTick(() -> {
            // Where he goes is up to chance, so now and then it takes him longer to have been everywhere.
            boolean everywhere = rests.containsKey(Direction.UP) && rests.containsKey(Direction.DOWN) && rests.size() >= 4;
            if (context.getTick() < 1300 || !everywhere && context.getTick() < 5900) {
                return;
            }
            context.assertFalse(early[0], "only in phase 2");
            context.assertTrue(kalkabot.getFight().getPhase() == 2, "phase " + kalkabot.getFight().getPhase());
            context.assertTrue(everywhere, "floor, ceiling and walls, not " + rests);
            context.assertTrue(toxins[0] > 0, "should have spat");
            near(context, KalkabotEntity.TOXIN_DAMAGE, health[1], 1.1, "the hardest hit");
            context.assertTrue(poisoned[0], "should be poisoned");
            cave(context, false);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_toxin", timeoutTicks = 200)
    public void toxinSplashes(GameTestHelper context) {
        nestArena(context);
        ServerPlayer close = tank(context, 4, 2);
        ServerPlayer far = tank(context, -6, -6);
        KalkabotEntity kalkabot = enclosed(context);
        // New players can't be hurt for three seconds.
        context.runAtTickTime(70, () -> {
            // Past them, not through them.
            Vec3 ground = context.absoluteVec(Vec3.atBottomCenterOf(HOME).add(4, 1, 4));
            ToxinEntity.spit(kalkabot, kalkabot.position().add(0, 5, 0), ground);
        });
        context.runAtTickTime(80, () -> {
            // These players don't count their effects down.
            checkPoison(context, close, 120);
            context.assertFalse(far.hasEffect(MobEffects.POISON), "too far away");
            near(context, 1024, close.getHealth(), 3, "only poisoned");
            close.removeAllEffects();
            close.invulnerableTime = 0;
            close.setHealth(1024);
            ToxinEntity.spit(kalkabot, kalkabot.position().add(0, 5, 0), close.getBoundingBox().getCenter());
        });
        context.runAtTickTime(90, () -> {
            near(context, 1024 - KalkabotEntity.TOXIN_DAMAGE, close.getHealth(), 1.1, "a direct hit");
            context.assertTrue(close.hasEffect(MobEffects.POISON), "and poison");
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_defence", timeoutTicks = 200)
    public void arrowsHurtButPoisonDoesNot(GameTestHelper context) {
        nestArena(context);
        ServerPlayer player = tank(context, 3, 3);
        KalkabotEntity kalkabot = awake(context);
        // They would also push the player around, so that the shield points somewhere else.
        withoutSpawn(context);
        context.runAtTickTime(80, () -> {
            ServerLevel world = context.getLevel();
            float health = kalkabot.getHealth();
            kalkabot.invulnerableTime = 0;
            context.assertTrue(kalkabot.hurt(world.damageSources().arrow(new Arrow(EntityType.ARROW, world), player), 20), "arrows should count");
            near(context, health - 20, kalkabot.getHealth(), 0, "health after an arrow");
            context.assertFalse(kalkabot.addEffect(new MobEffectInstance(MobEffects.POISON, 100)), "immune to poison");
            checkShield(context, kalkabot, player, ModDamageTypes.KALKABOT_BITE);
            checkShield(context, kalkabot, player, ModDamageTypes.KALKABOT_POUNCE);
            checkShield(context, kalkabot, player, ModDamageTypes.KALKABOT_TOXIN);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_cheater", timeoutTicks = 400)
    public void creativePlayersAreExecuted(GameTestHelper context) {
        nestArena(context);
        cave(context, true);
        ServerPlayer cheater = join(context, GameType.SPECTATOR, 4, 0, 4);
        tank(context, 4, -4);
        KalkabotEntity kalkabot = awake(context);
        kalkabot.setHealth(200);
        // He is somewhere on the walls by then.
        context.runAtTickTime(110, () -> cheater.setGameMode(GameType.CREATIVE));
        context.runAtTickTime(350, () -> {
            context.assertFalse(cheater.isAlive(), "the cheater should be dead");
            context.assertTrue(kalkabot.isAlive() && !kalkabot.getFight().isAsleep(), "the fight goes on");
            cave(context, false);
            end(context);
        });
    }

    // Ending

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_reset", timeoutTicks = 500)
    public void goesBackToAShell(GameTestHelper context) {
        nestArena(context);
        cave(context, true);
        ServerPlayer player = tank(context, 4, 4);
        KalkabotEntity kalkabot = awake(context);
        kalkabot.setHealth(200);
        context.runAtTickTime(120, () -> {
            context.assertTrue(kalkabot.getFight().getPhase() == 2, "phase " + kalkabot.getFight().getPhase());
            player.setGameMode(GameType.SPECTATOR);
        });
        context.runAtTickTime(450, () -> {
            context.assertTrue(kalkabot.isAlive() && kalkabot.getFight().isAsleep() && kalkabot.getAction() == AnthaAction.SHELLED, "in a shell again");
            near(context, 500, kalkabot.getHealth(), 0, "healed");
            context.assertTrue(kalkabot.getFight().getPhase() == 1 && spawn(context).isEmpty() && kalkabot.getSurface() == Direction.UP, "everything starts over");
            near(context, 0, kalkabot.position().distanceTo(Vec3.atBottomCenterOf(context.absolutePos(HOME.above()))), 0.01, "on his nest");
            context.assertTrue(kalkabots(context).size() == 1, "only one of him");
            cave(context, false);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_beaten", timeoutTicks = 400)
    public void slayedStaffAbsorbsHisBody(GameTestHelper context) {
        nestArena(context);
        cave(context, true);
        ServerPlayer player = tank(context, 6, 6);
        KalkabotEntity kalkabot = awake(context);
        BossSealBlockEntity nest = (BossSealBlockEntity) context.getLevel().getBlockEntity(context.absolutePos(HOME));
        ItemStack staff = new ItemStack(ModItems.Slayed_Staff);
        staff.setDamageValue(12);
        AnthaStaff.setMode(staff, StaffMode.LAUNCH);
        AnthaItemsGameTest.name(staff, "Bob");
        kalkabot.setHealth(200);
        long[] died = {0};
        context.onEachTick(() -> {
            // Right when he hangs from a wall or the ceiling.
            if (died[0] == 0 && kalkabot.getSurface() != Direction.UP && kalkabot.getAction() == AnthaAction.SPIT) {
                kalkabot.hurt(context.getLevel().damageSources().playerAttack(player), 10000);
                died[0] = context.getTick();
            }
        });
        context.runAtTickTime(250, () -> {
            context.assertTrue(died[0] > 0 && kalkabots(context).isEmpty() && bodies(context).size() == 1 && staffs(context).isEmpty(), "only his body is left");
            near(context, context.getLevel().getGameTime() - 250 + died[0] + 24000, nest.getReturnTime(), 3, "returns after 20 minutes");
            KalkabotBodyEntity body = bodies(context).get(0);
            context.assertTrue(body.isLying() && body.onGround(), "should have fallen to the floor");
            near(context, context.absolutePos(HOME).getY() + 1, body.getY(), 0.01, "height of his body");
            for (Item other : new Item[]{Items.AIR, ModItems.Antha_Staff, ModItems.Kalkabot_Staff}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(other));
                body.interact(player, InteractionHand.MAIN_HAND);
                context.assertTrue(player.getMainHandItem().is(other) && !body.isAbsorbed(), other + " should not absorb him");
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, staff.copy());
            body.interact(player, InteractionHand.MAIN_HAND);
            context.assertTrue(player.getMainHandItem().isEmpty() && body.isAbsorbed(), "the staff should absorb him");
        });
        context.runAtTickTime(370, () -> {
            context.assertTrue(bodies(context).isEmpty() && staffs(context).size() == 1, "one staff instead of the body, not " + staffs(context).size());
            ItemStack upgraded = staffs(context).get(0).getItem();
            context.assertTrue(upgraded.is(ModItems.Kalkabot_Staff) && upgraded.getDamageValue() == 12 && AnthaStaff.getMode(upgraded) == StaffMode.LAUNCH
                    && upgraded.getHoverName().getString().equals("Bob"), "a Kalkabot Staff that kept everything, not " + upgraded);
            cave(context, false);
            end(context);
        });
    }

    /** Players would have to build their way up to him. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_body_high", timeoutTicks = 300)
    public void bodyNeverStaysUpHigh(GameTestHelper context) {
        nestArena(context);
        BlockPos ledge = HOME.offset(7, 9, 0);
        for (BlockPos pos : BlockPos.betweenClosed(ledge.offset(-1, 0, -1), ledge.offset(1, 0, 1))) {
            context.setBlock(pos, Blocks.OBSIDIAN);
        }
        BlockPos webs = HOME.offset(3, 6, 0);
        for (BlockPos pos : BlockPos.betweenClosed(webs.offset(-2, 0, -2), webs.offset(1, 1, 2))) {
            context.setBlock(pos, Blocks.COBWEB);
        }
        KalkabotEntity kalkabot = awake(context);
        kalkabot.setPos(Vec3.atBottomCenterOf(context.absolutePos(ledge.above())));
        // Bumps on both sides, too narrow for his body.
        for (int z : new int[]{-2, 2}) {
            context.setBlock(ledge.offset(0, 1, z), Blocks.OBSIDIAN);
            context.setBlock(ledge.offset(0, 1, z / 2), Blocks.OBSIDIAN);
        }
        kalkabot.hurt(context.getLevel().damageSources().genericKill(), 10000);
        context.runAtTickTime(2, () -> context.assertTrue(bodies(context).get(0).getY() > context.absolutePos(HOME).getY() + 5, "should start to fall where he died"));
        context.runAtTickTime(180, () -> {
            context.assertTrue(bodies(context).size() == 1, "one body");
            KalkabotBodyEntity body = bodies(context).get(0);
            context.assertTrue(body.isLying(), "should be lying");
            near(context, context.absolutePos(HOME).getY() + 1, body.getY(), 0.01, "height of his body");
            for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(-1, 1, -3), HOME.offset(9, 10, 3))) {
                context.setBlock(pos, Blocks.AIR);
            }
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "kalkabot_saving", timeoutTicks = 100)
    public void fightIsSaved(GameTestHelper context) {
        nestArena(context);
        KalkabotEntity kalkabot = enclosed(context);
        context.assertTrue(copy(context, kalkabot).getFight().isAsleep(), "the shell should be saved");
        kalkabot.getFight().wake(context.getLevel());
        kalkabot.getFight().finishEntering();
        kalkabot.setFlying(true);
        kalkabot.setSurface(Direction.DOWN);
        KalkabotEntity copy = copy(context, kalkabot);
        context.assertTrue(!copy.getFight().isAsleep() && !copy.getFight().isEntering(), "the fight should be saved");
        context.assertTrue(copy.getFight().getHome().equals(context.absolutePos(HOME)), "the nest should be saved");
        context.assertTrue(copy.getSurface() == Direction.UP && !copy.isNoGravity(), "he lets go of the ceiling");
        end(context);
    }

    private static KalkabotEntity copy(GameTestHelper context, KalkabotEntity kalkabot) {
        KalkabotEntity copy = new KalkabotEntity(ModEntities.KALKABOT, context.getLevel());
        copy.load(kalkabot.saveWithoutId(new CompoundTag()));
        return copy;
    }

    // The nest

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void nestFileFitsTheCode(GameTestHelper context) {
        StructureTemplate template = context.getLevel().getStructureManager().get(Antha.id("kalkabot_nest")).orElseThrow();
        context.assertTrue(template.getSize().getX() == 47 && template.getSize().getZ() == 47, "size " + template.getSize());
        StructurePlaceSettings all = new StructurePlaceSettings();
        var nests = template.filterBlocks(BlockPos.ZERO, all, ModBlocks.Kalkabot_Nest);
        context.assertTrue(nests.size() == 1 && nests.get(0).pos().equals(new BlockPos(23, KalkabotNestStructure.FLOOR - 1, 23)), "one nest in the middle of the floor");
        for (var web : template.filterBlocks(BlockPos.ZERO, all, Blocks.COBWEB)) {
            BlockPos at = web.pos().offset(-23, -KalkabotNestStructure.FLOOR, -23);
            context.assertTrue(at.getY() >= 4 || at.getX() * at.getX() + at.getZ() * at.getZ() > 14 * 14, "webs shouldn't hang in the way of a fight: " + at);
        }
        for (var air : template.filterBlocks(BlockPos.ZERO, all, Blocks.AIR)) {
            context.assertTrue(KalkabotNestStructure.isInside(air.pos().getX() - 23, air.pos().getY() - KalkabotNestStructure.FLOOR, air.pos().getZ() - 23), "outside of the nest: " + air.pos());
        }
        context.succeed();
    }

    /** Runs the real overworld generator, without building any chunks. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 400)
    public void everyCityHasANest(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        RegistryAccess registries = world.registryAccess();
        var structures = registries.registryOrThrow(Registries.STRUCTURE);
        var sets = registries.registryOrThrow(Registries.STRUCTURE_SET);
        Structure city = structures.get(BuiltinStructures.ANCIENT_CITY);
        Structure nest = structures.get(Antha.id("kalkabot_nest"));
        long seed = 12345;
        var cityPlace = (RandomSpreadStructurePlacement) sets.get(Antha.vanillaId("ancient_cities")).placement();
        var nestPlace = (RandomSpreadStructurePlacement) sets.get(Antha.id("kalkabot_nests")).placement();
        for (int i = -50; i < 50; i++) {
            context.assertTrue(cityPlace.getPotentialStructureChunk(seed, i * 24, i * 7).equals(nestPlace.getPotentialStructureChunk(seed, i * 24, i * 7)), "same places");
        }

        ChunkGenerator generator = registries.registryOrThrow(Registries.WORLD_PRESET).get(WorldPresets.NORMAL).overworld().orElseThrow().generator();
        RandomState noise = RandomState.create(registries.asGetterLookup(), NoiseGeneratorSettings.OVERWORLD, seed);
        LevelHeightAccessor height = LevelHeightAccessor.create(-64, 384);
        int found = 0;
        for (int i = 0; i < 4000 && found < 12; i++) {
            ChunkPos chunk = cityPlace.getPotentialStructureChunk(seed, i % 64 * 24, i / 64 * 24);
            StructureStart buildings = city.generate(registries, generator, generator.getBiomeSource(), noise,
                    world.getStructureManager(), seed, chunk, 0, height, city.biomes()::contains);
            StructureStart start = nest.generate(registries, generator, generator.getBiomeSource(), noise,
                    world.getStructureManager(), seed, chunk, 0, height, nest.biomes()::contains);
            context.assertTrue(buildings.isValid() == start.isValid(), "a nest and a city only come together, in chunk " + chunk);
            if (!start.isValid()) {
                continue;
            }
            found++;
            BoundingBox whole = start.getBoundingBox();
            int x = chunk.getMinBlockX();
            int z = chunk.getMinBlockZ();
            context.assertTrue(whole.minX() >= x - 128 && whole.maxX() < x + 144 && whole.minZ() >= z - 128 && whole.maxZ() < z + 144, "parts would be missing: " + whole);
            BlockPos middle = start.getPieces().get(0).getBoundingBox().getCenter();
            double nearest = Double.MAX_VALUE;
            for (var building : buildings.getPieces()) {
                BoundingBox box = building.getBoundingBox();
                double dx = Math.max(0, Math.max(box.minX() - middle.getX(), middle.getX() - box.maxX()));
                double dz = Math.max(0, Math.max(box.minZ() - middle.getZ(), middle.getZ() - box.maxZ()));
                nearest = Math.min(nearest, Math.hypot(dx, dz));
            }
            context.assertTrue(nearest >= 29 && nearest < 45, "beside the city, not " + nearest + " from its middle to a building");
        }
        context.assertTrue(found == 12, "only " + found + " cities");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void nestCanBeDugButNotItsBlock(GameTestHelper context) {
        ServerLevel world = context.getLevel();
        Structure nest = world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(Antha.id("kalkabot_nest"));
        context.assertFalse(nest instanceof ProtectedStructure, "players may change the nest");
        // Without it he would never come back.
        BlockPos pos = context.absolutePos(new BlockPos(1, 2, 1));
        world.setBlockAndUpdate(pos, ModBlocks.Kalkabot_Nest.defaultBlockState());
        context.assertTrue(world.getBlockState(pos).getDestroySpeed(world, pos) < 0, "his own block can't be broken");
        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        context.succeed();
    }
}
