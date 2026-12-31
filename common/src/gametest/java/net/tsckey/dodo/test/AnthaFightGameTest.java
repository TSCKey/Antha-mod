package net.tsckey.dodo.test;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21 {
import net.minecraft.server.network.CommonListenerCookie;
//?}
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
//? if <26.1 {
import net.minecraft.world.entity.projectile.ThrownPotion;
//?}
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.ModGameRules;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaGoatEntity;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.item.ModItems;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Every test has its own batch, so that the arenas don't overlap. */
public class AnthaFightGameTest {
    static final BlockPos HOME = new BlockPos(4, 12, 4);

    // Setup

    /** A wooden deck in the air with the spawn block in the middle, and nobody on it. */
    static void arena(GameTestHelper context) {
        clear(context);
        // The test server ticks faster than chunks load, and Antha would freeze when entering an unloaded one.
        ChunkPos middle = new ChunkPos(context.absolutePos(HOME));
        ChunkPos.rangeClosed(middle, 2).forEach(chunk -> context.getLevel().setChunkForced(chunk.x, chunk.z, true));
        // Chunks only tick once the ones around them are there too, so wait for all of them now.
        ChunkPos.rangeClosed(middle, 4).forEach(chunk -> context.getLevel().getChunk(chunk.x, chunk.z));
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                context.setBlock(HOME.offset(x, 0, z), Blocks.OAK_PLANKS);
            }
        }
        context.setBlock(HOME, ModBlocks.Antha_Spawn_Block);
    }

    static void punishCreative(GameTestHelper context, boolean punish) {
        MinecraftServer server = context.getLevel().getServer();
        /*? if >=26.1 {*//*server.getGameRules().set(ModGameRules.PUNISH_CREATIVE, punish, server);*//*?} else {*/server.getGameRules().getRule(ModGameRules.PUNISH_CREATIVE).set(punish, server);/*?}*/
    }

    /** Tests start with 100, so that hits do what they say even to players and bosses with a lot of health. */
    static void gearAdvantage(GameTestHelper context, int percent) {
        MinecraftServer server = context.getLevel().getServer();
        /*? if >=26.1 {*//*server.getGameRules().set(ModGameRules.GEAR_ADVANTAGE, percent, server);*//*?} else {*/server.getGameRules().getRule(ModGameRules.GEAR_ADVANTAGE).set(percent, server);/*?}*/
    }

    private static void clear(GameTestHelper context) {
        punishCreative(context, true);
        List<Entity> leftovers = new ArrayList<>();
        leftovers.addAll(anthas(context));
        leftovers.addAll(goats(context));
        leftovers.addAll(heads(context));
        leftovers.forEach(Entity::discard);
        PlayerList players = context.getLevel().getServer().getPlayerList();
        List.copyOf(players.getPlayers()).forEach(players::remove);
    }

    static void finish(GameTestHelper context) {
        clear(context);
        context.succeed();
    }

    static ServerPlayer join(GameTestHelper context, GameType mode, double x, double y, double z) {
        ServerLevel world = context.getLevel();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "fighter");
        //? if >=1.21 {
        CommonListenerCookie data = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(world.getServer(), world, profile, data.clientInformation());
        //?} else {
        /*ServerPlayer player = new ServerPlayer(world.getServer(), world, profile);
        *///?}
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        world.getServer().getPlayerList().placeNewPlayer(connection, player/*? if >=1.21 {*/, data/*?}*/);
        player.setGameMode(mode);
        Vec3 pos = context.absoluteVec(Vec3.atBottomCenterOf(HOME).add(x, 1 + y, z));
        player.teleportTo(pos.x, pos.y, pos.z);
        return player;
    }

    /** Enough health to stand there for the whole test. */
    static ServerPlayer tank(GameTestHelper context, double x, double z) {
        ServerPlayer player = join(context, GameType.SURVIVAL, x, 0, z);
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024);
        player.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        player.setHealth(1024);
        return player;
    }

    /** Arrows, tridents, potions and staffs do nothing to a boss. A sword does. */
    static void checkRanged(GameTestHelper context, AnthaEntity boss, ServerPlayer player) {
        ServerLevel world = context.getLevel();
        DamageSources sources = world.damageSources();
        List<DamageSource> ranged = List.of(
                sources.arrow(new Arrow(EntityType.ARROW, world), player),
                sources.trident(new ThrownTrident(EntityType.TRIDENT, world), player),
                sources.fireworks(new FireworkRocketEntity(EntityType.FIREWORK_ROCKET, world), player),
                sources.indirectMagic(/*? if >=26.1 {*//*new net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion(EntityType.SPLASH_POTION*//*?} else {*/new ThrownPotion(EntityType.POTION/*?}*/, world), player),
                ModDamageTypes.ofStaff(world, ModDamageTypes.STAFF_EXPLOSION, new AnthaStaffProjectileEntity(ModEntities.Antha_Staff, world), player));
        float health = boss.getHealth();
        for (DamageSource source : ranged) {
            boss.invulnerableTime = 0;
            context.assertFalse(boss.hurt(source, 20), source.getMsgId() + " should do nothing");
            near(context, health, boss.getHealth(), 0, "health after " + source.getMsgId());
        }
        context.assertTrue(boss.hurt(sources.playerAttack(player), 20), "a player's own hit should count");
    }

    /** Blocks an attack with a shield, which should then be on cooldown. */
    static void checkShield(GameTestHelper context, AnthaEntity boss, ServerPlayer player, ResourceKey<DamageType> attack) {
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        player.getCooldowns().removeCooldown(/*? if >=26.1 {*//*player.getCooldowns().getCooldownGroup(new ItemStack(Items.SHIELD))*//*?} else {*/Items.SHIELD/*?}*/);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, boss.position().add(0, 1.5, 0));
        player.invulnerableTime = 0;
        player.startUsingItem(InteractionHand.OFF_HAND);
        for (int i = 0; i < 6; i++) {
            player.doTick();
        }
        context.assertTrue(player.isBlocking(), "should be blocking");
        float health = player.getHealth();
        context.assertFalse(boss.hit(player, attack, 10), attack.location() + " should be blocked");
        near(context, health, player.getHealth(), 0, "health behind the shield");
        context.assertTrue(player.getCooldowns().isOnCooldown(Items.SHIELD) && !player.isBlocking(), attack.location() + " should disable the shield");
    }

    private static List<? extends AnthaEntity> anthas(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.ANTHA, Entity::isAlive);
    }

    private static List<? extends AnthaGoatEntity> goats(GameTestHelper context) {
        return context.getLevel().getEntities(ModEntities.ANTHA_GOAT, Entity::isAlive);
    }

    /** Dropped ones near the arena. Another test's arena can be close enough to count too. */
    private static List<ItemEntity> heads(GameTestHelper context) {
        return context.getLevel().getEntities(EntityType.ITEM, new AABB(context.absolutePos(HOME)).inflate(20),
                item -> item.getItem().is(ModItems.Antha_Head));
    }

    private static AnthaEntity summon(GameTestHelper context) {
        return AnthaEntity.summon(context.getLevel(), context.absolutePos(HOME));
    }

    private static AnthaEntity summonLanded(GameTestHelper context) {
        AnthaEntity antha = summon(context);
        antha.getFight().finishEntering();
        antha.setFlying(false);
        antha.setPos(antha.getFight().getDeck());
        return antha;
    }

    static void near(GameTestHelper context, double expected, double actual, double tolerance, String what) {
        context.assertTrue(Math.abs(expected - actual) <= tolerance, what + ": expected " + expected + ", got " + actual);
    }

    /** Polls a player's health and remembers the biggest single loss. */
    private static float[] biggestHit(GameTestHelper context, ServerPlayer player) {
        float[] state = {player.getHealth(), 0};
        context.onEachTick(() -> {
            state[1] = Math.max(state[1], state[0] - player.getHealth());
            state[0] = player.getHealth();
        });
        return state;
    }

    // Summoning

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_summon", timeoutTicks = 100)
    public void eyeSummonsAntha(GameTestHelper context) {
        arena(context);
        ServerPlayer player = join(context, GameType.SURVIVAL, 2, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Antha_Eye, 5));
        context.useBlock(HOME, player);
        context.assertTrue(player.getMainHandItem().getCount() == 4, "one eye should be used");
        context.useBlock(HOME, player);
        context.assertTrue(player.getMainHandItem().getCount() == 4, "a second eye during the lightning should be kept");
        context.runAtTickTime(15, () -> {
            context.assertTrue(anthas(context).size() == 1, "Antha should have appeared");
            near(context, 200, anthas(context).get(0).getMaxHealth(), 0, "health for one player");
            context.useBlock(HOME, player);
            context.assertTrue(player.getMainHandItem().getCount() == 4, "eye should be refused while he is active");
            anthas(context).get(0).discard();
            context.useBlock(HOME, player);
            context.assertTrue(player.getMainHandItem().getCount() == 3, "he can be summoned again");
        });
        context.runAtTickTime(30, () -> {
            context.assertTrue(anthas(context).size() == 1, "second summoning");
            context.assertFalse(context.getBlockState(HOME).getValue(AnthaSpawnBlock.SUMMONING), "block should be ready again");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_health", timeoutTicks = 100)
    public void extraPlayersAddHealth(GameTestHelper context) {
        arena(context);
        join(context, GameType.SURVIVAL, 2, 0, 0);
        join(context, GameType.SURVIVAL, 3, 0, 0);
        join(context, GameType.SURVIVAL, 4, 0, 0);
        join(context, GameType.CREATIVE, 5, 0, 0);
        near(context, 400, summon(context).getHealth(), 0, "health for three fighters");
        finish(context);
    }

    // Phase 1

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_hover", timeoutTicks = 1200)
    public void hoversThenLands(GameTestHelper context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summon(context);
        double deck = antha.getFight().getDeck().y;
        // Goes by his own age: on a slow machine he starts ticking later than the test does.
        boolean[] checked = new boolean[2];
        context.onEachTick(() -> {
            if (antha.tickCount >= 120 && !checked[0]) {
                checked[0] = true;
                context.assertTrue(antha.getAction() == AnthaAction.HOVER && antha.getY() > deck + 4, "should be in the air");
                context.assertFalse(antha.hurt(context.getLevel().damageSources().generic(), 50), "can't be hurt while hovering");
            } else if (antha.tickCount >= 315 && !checked[1]) {
                checked[1] = true;
                context.assertFalse(antha.getFight().isEntering(), "should have landed, is at " + antha.position().subtract(antha.getFight().getDeck()) + " doing " + antha.getAction());
                context.assertTrue(!antha.noPhysics && !antha.isNoGravity(), "should walk normally");
                near(context, deck, antha.getY(), 0.6, "height after landing");
                context.assertTrue(antha.hurt(context.getLevel().damageSources().generic(), 5), "can be hurt after landing");
                finish(context);
            }
        });
    }

    /** As on the ark: the block stands on the deck instead of replacing a plank. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_rise", timeoutTicks = 360)
    public void risesOutOfRaisedBlock(GameTestHelper context) {
        arena(context);
        context.setBlock(HOME, Blocks.OAK_PLANKS);
        BlockPos block = HOME.above();
        context.setBlock(block, ModBlocks.Antha_Spawn_Block.defaultBlockState().setValue(AnthaSpawnBlock.FACING, Direction.EAST));
        ServerPlayer player = tank(context, 5, 5);
        AnthaEntity antha = AnthaEntity.summon(context.getLevel(), context.absolutePos(block));
        Vec3 top = context.absoluteVec(Vec3.atBottomCenterOf(block.above()));
        context.assertTrue(antha.getY() + 2.9 < top.y, "should start hidden");
        context.assertTrue(antha.getFight().getBossBar().getName().equals(Component.translatable("bossbar.antha.antha")), "boss bar name");
        double[] highest = {antha.getY()};
        context.onEachTick(() -> {
            if (antha.getAction() == AnthaAction.RISE) {
                highest[0] = Math.max(highest[0], antha.getY());
                context.assertTrue(antha.position().subtract(top).horizontalDistance() < 0.1, "should rise straight up");
                context.assertFalse(antha.hurt(context.getLevel().damageSources().generic(), 50), "can't be hurt while rising");
            }
        });
        context.runAtTickTime(60, () -> {
            near(context, top.y + 2, highest[0], 0.15, "top of the rise");
            context.assertTrue(antha.getAction() == AnthaAction.HOVER, "should hover after rising");
        });
        context.runAtTickTime(320, () -> {
            context.assertFalse(antha.getFight().isEntering(), "should have landed");
            near(context, top.y - 1, antha.getY(), 0.1, "should stand on the deck, not on the block");
            context.assertTrue(antha.getFight().getDeck().equals(context.absoluteVec(Vec3.atBottomCenterOf(block.east(2)))), "should land in front of the block");
            context.assertTrue(player.isAlive(), "player");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_defence", timeoutTicks = 200)
    public void ignoresRangedAndDisablesShields(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 6, 6);
        AnthaEntity antha = summonLanded(context);
        antha.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        context.runAtTickTime(80, () -> {
            checkRanged(context, antha, player);
            checkShield(context, antha, player, ModDamageTypes.ANTHA_ATTACK);
            checkShield(context, antha, player, ModDamageTypes.ANTHA_LIGHTNING);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_damage", timeoutTicks = 200)
    public void damageThroughDiamond(GameTestHelper context) {
        arena(context);
        ServerPlayer player = join(context, GameType.SURVIVAL, 5, 0, 5);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        AnthaEntity antha = summon(context);
        // Players can't be hurt during the first 3 seconds after joining.
        context.runAtTickTime(80, () -> {
            // Normally driven by the player's connection. It applies the armor.
            player.doTick();
            double[][] expected = {{AnthaEntity.PUNCH_DAMAGE, 5.8}, {AnthaEntity.KICK_DAMAGE, 6.8}, {AnthaEntity.CHARGE_DAMAGE, 9.9}};
            for (double[] hit : expected) {
                near(context, hit[1], lost(context, antha, player, ModDamageTypes.ANTHA_ATTACK, (float) hit[0]), 0.1, "attack of " + hit[0]);
            }
            near(context, 4.8, lost(context, antha, player, ModDamageTypes.ANTHA_LIGHTNING, AnthaEntity.LIGHTNING_DAMAGE), 0.1, "lightning");
            for (var type : List.of(ModDamageTypes.ANTHA_ATTACK, ModDamageTypes.ANTHA_LIGHTNING)) {
                context.assertTrue(context.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).get(type).scaling() == DamageScaling.NEVER,
                        "damage should ignore difficulty");
            }
            finish(context);
        });
    }

    private static float lost(GameTestHelper context, AnthaEntity antha, ServerPlayer player, ResourceKey<DamageType> type, float amount) {
        player.setHealth(20);
        player.invulnerableTime = 0;
        context.assertTrue(antha.hit(player, type, amount), "the hit should land");
        return 20 - player.getHealth();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_melee", timeoutTicks = 400)
    public void walksUpAndHits(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 6, 6);
        summonLanded(context);
        float[] hit = biggestHit(context, player);
        context.runAtTickTime(250, () -> {
            context.assertTrue(hit[1] == AnthaEntity.PUNCH_DAMAGE || hit[1] == AnthaEntity.KICK_DAMAGE, "punch or kick, got " + hit[1]);
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_leash", timeoutTicks = 100)
    public void returnsToDeck(GameTestHelper context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        Vec3 deck = antha.getFight().getDeck();
        context.runAtTickTime(10, () -> antha.setPos(deck.add(0, -8, 12)));
        context.runAtTickTime(14, () -> {
            context.assertTrue(antha.getY() > deck.y - 1 && antha.position().closerThan(deck, 4), "should be back on the deck, is at " + antha.position().subtract(deck));
            finish(context);
        });
    }

    // Phases 2 and 3

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_phases", timeoutTicks = 300)
    public void phaseThresholds(GameTestHelper context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(134);
        context.runAtTickTime(5, () -> {
            check(context, antha, 1, BossEvent.BossBarColor.WHITE, 134 / 200F);
            antha.setHealth(133);
        });
        context.runAtTickTime(12, () -> {
            check(context, antha, 2, BossEvent.BossBarColor.YELLOW, 133 / 200F);
            context.assertTrue(antha.getAction() == AnthaAction.ROAR, "should roar");
            antha.setHealth(67);
        });
        context.runAtTickTime(60, () -> {
            check(context, antha, 2, BossEvent.BossBarColor.YELLOW, 67 / 200F);
            antha.setHealth(66);
        });
        context.runAtTickTime(70, () -> {
            check(context, antha, 3, BossEvent.BossBarColor.RED, 66 / 200F);
            context.assertTrue(antha.getAction() == AnthaAction.ROAR, "should roar again");
            antha.setHealth(200);
        });
        context.runAtTickTime(75, () -> {
            check(context, antha, 3, BossEvent.BossBarColor.RED, 1);
            finish(context);
        });
    }

    private static void check(GameTestHelper context, AnthaEntity antha, int phase, BossEvent.BossBarColor color, float percent) {
        context.assertTrue(antha.getFight().getPhase() == phase, "expected phase " + phase + ", got " + antha.getFight().getPhase());
        BossEvent bar = antha.getFight().getBossBar();
        context.assertTrue(bar.getColor() == color, "boss bar color " + bar.getColor());
        near(context, percent, bar.getProgress(), 0.001, "boss bar");
        context.assertTrue(antha.getFight().getBossBar().getPlayers().size() == 1, "the player should see the boss bar");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_skip", timeoutTicks = 200)
    public void hugeHitSkipsToPhaseThree(GameTestHelper context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(30);
        int[] roars = {0};
        boolean[] roaring = {false};
        context.onEachTick(() -> {
            boolean now = antha.getAction() == AnthaAction.ROAR;
            roars[0] += now && !roaring[0] ? 1 : 0;
            roaring[0] = now;
        });
        context.runAtTickTime(120, () -> {
            context.assertTrue(antha.getFight().getPhase() == 3, "phase " + antha.getFight().getPhase());
            context.assertTrue(roars[0] == 1, roars[0] + " roars");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_lightning", timeoutTicks = 500)
    public void lightningLeavesNoFire(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 6, 6);
        AnthaEntity antha = summonLanded(context);
        antha.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(120);
        // A goat hitting first would lower the next hit, as in vanilla.
        context.onEachTick(() -> goats(context).forEach(Entity::discard));
        float[] hit = biggestHit(context, player);
        int[] bolts = {0};
        context.onEachTick(() -> {
            bolts[0] += context.getLevel().getEntities(EntityTypeTest.forClass(LightningBolt.class), bolt -> bolt.tickCount <= 1).size();
            for (BlockPos pos : BlockPos.betweenClosed(HOME.offset(-7, 0, -7), HOME.offset(7, 3, 7))) {
                context.assertFalse(context.getBlockState(pos).is(Blocks.FIRE), "fire at " + pos);
                context.assertTrue(pos.getY() > HOME.getY() || !context.getBlockState(pos).isAir(), "deck damaged at " + pos);
            }
        });
        context.runAtTickTime(400, () -> {
            context.assertTrue(bolts[0] > 0, "there should have been lightning");
            near(context, AnthaEntity.LIGHTNING_DAMAGE, hit[1], 0, "lightning damage to an unarmored player");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_charge", timeoutTicks = 300)
    public void chargesInPhaseThree(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(50);
        // A goat hitting first would lower the next hit, as in vanilla.
        context.onEachTick(() -> goats(context).forEach(Entity::discard));
        float[] hit = biggestHit(context, player);
        context.runAtTickTime(200, () -> {
            near(context, AnthaEntity.CHARGE_DAMAGE, hit[1], 0, "charge damage to an unarmored player");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_close_charge", timeoutTicks = 400)
    public void standingCloseDoesNotStopCharges(GameTestHelper context) {
        arena(context);
        tank(context, 1.5, 0);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(50);
        boolean[] charged = {false};
        context.onEachTick(() -> charged[0] |= antha.getAction() == AnthaAction.CHARGE);
        context.runAtTickTime(350, () -> {
            context.assertTrue(charged[0], "he should charge even if the player stays next to him");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_goats", timeoutTicks = 900)
    public void goatsAreCappedAndVanish(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(120);
        int[] most = {0};
        context.onEachTick(() -> most[0] = Math.max(most[0], goats(context).size()));
        context.runAtTickTime(700, () -> {
            context.assertTrue(most[0] == 4, "expected at most 4 goats, saw " + most[0]);
            context.assertTrue(goats(context).stream().anyMatch(goat -> goat.getTarget() == player), "goats should target the player");
            antha.hurt(context.getLevel().damageSources().generic(), 1000);
        });
        context.runAtTickTime(705, () -> {
            context.assertTrue(goats(context).isEmpty(), "goats should leave with Antha");
            finish(context);
        });
    }

    // Cheaters

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_cheater", timeoutTicks = 200)
    public void creativePlayerIsExecuted(GameTestHelper context) {
        arena(context);
        ServerPlayer cheater = join(context, GameType.CREATIVE, 4, 8, 4);
        cheater.getAbilities().flying = true;
        cheater.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        ServerPlayer fighter = tank(context, 4, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTickTime(20, () -> {
            context.assertTrue(antha.getFight().isBound(cheater) && !cheater.getAbilities().flying, "should be bound");
            near(context, antha.getFight().getDeck().y, cheater.getY(), 0.01, "should be on the deck");
            near(context, 0, cheater.getAttributeValue(Attributes.MOVEMENT_SPEED), 0, "walking speed");
            //? if >=1.21 {
            near(context, 0, cheater.getAttributeValue(Attributes.JUMP_STRENGTH), 0, "jump strength");
            //?} else {
            /*context.assertTrue(cheater.getJumpBoostPower() + 0.42F > 1, "wraps around to a huge downward jump on the client");
            *///?}
            Vec3 away = antha.getFight().getDeck().add(-5, 3, 0);
            cheater.teleportTo(away.x, away.y, away.z);
            cheater.getAbilities().flying = true;
        });
        context.runAtTickTime(23, () -> near(context, antha.getFight().getDeck().y, cheater.getY(), 0.01, "should be pulled back"));
        context.runAtTickTime(100, () -> {
            context.assertFalse(cheater.isAlive(), "the cheater should be dead");
            near(context, 1024, fighter.getHealth(), 40, "the other player only gets normal hits");
            context.assertFalse(antha.noPhysics || antha.getFight().isBound(cheater), "Antha should be back to normal");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_freed", timeoutTicks = 100)
    public void switchingModeFreesPlayer(GameTestHelper context) {
        arena(context);
        ServerPlayer cheater = join(context, GameType.CREATIVE, 5, 0, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTickTime(20, () -> {
            context.assertTrue(antha.getFight().isBound(cheater), "should be bound");
            cheater.setGameMode(GameType.SURVIVAL);
        });
        context.runAtTickTime(24, () -> {
            context.assertTrue(cheater.isAlive() && !antha.getFight().isBound(cheater), "should be free");
            context.assertTrue(cheater.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.05, "should be able to walk");
            context.assertTrue(antha.getAction() != AnthaAction.CHARGE, "should stop charging");
            cheater.setGameMode(GameType.CREATIVE);
        });
        context.runAtTickTime(35, () -> {
            context.assertTrue(antha.getFight().isBound(cheater), "bound again");
            antha.discard();
            context.assertTrue(cheater.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.05, "the binding ends with the fight");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_creative_allowed", timeoutTicks = 100)
    public void gameRuleLetsCreativePlayersFight(GameTestHelper context) {
        arena(context);
        punishCreative(context, false);
        ServerPlayer player = join(context, GameType.CREATIVE, 5, 0, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTickTime(30, () -> {
            context.assertTrue(player.isAlive() && !antha.getFight().isBound(player), "should be left alone");
            context.assertTrue(antha.getTarget() == player, "should be fought like anyone else");
            punishCreative(context, true);
        });
        context.runAtTickTime(45, () -> {
            context.assertTrue(antha.getFight().isBound(player), "should be bound once the rule is back on");
            punishCreative(context, false);
        });
        context.runAtTickTime(50, () -> {
            context.assertTrue(player.isAlive() && !antha.getFight().isBound(player), "turning it off should stop the execution");
            finish(context);
        });
    }

    // Ending

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_drop", timeoutTicks = 100)
    public void dropsOneHead(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTickTime(5, () -> antha.hurt(context.getLevel().damageSources().playerAttack(player), 1000));
        context.runAtTickTime(40, () -> {
            context.assertTrue(anthas(context).isEmpty(), "should be dead");
            int heads = heads(context).stream().mapToInt(item -> item.getItem().getCount()).sum();
            int held = player.getInventory().countItem(ModItems.Antha_Head);
            context.assertTrue(heads + held == 1, "expected one head, got " + (heads + held));
            context.assertFalse(AnthaEntity.isActiveAt(context.getLevel(), context.absolutePos(HOME)), "should be summonable again");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_reset", timeoutTicks = 500)
    public void resetsWhenPlayersLeave(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(120);
        context.runAtTickTime(60, () -> {
            context.assertFalse(goats(context).isEmpty(), "goats should be here");
            player.setGameMode(GameType.SPECTATOR);
        });
        context.runAtTickTime(240, () -> context.assertTrue(antha.isAlive(), "he waits 10 seconds"));
        context.runAtTickTime(270, () -> {
            context.assertTrue(antha.isRemoved() && goats(context).isEmpty(), "everyone should be gone");
            near(context, antha.getMaxHealth(), antha.getHealth(), 0, "health after the reset");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "antha_save", timeoutTicks = 100)
    public void fightSurvivesSave(GameTestHelper context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(50);
        context.runAtTickTime(10, () -> {
            //? if >=26.1 {
            /*CompoundTag nbt = Modern.saveWithId(antha);
            *///?} else {
            CompoundTag nbt = new CompoundTag();
            antha.save(nbt);
            //?}
            AnthaEntity loaded = (AnthaEntity) EntityType.loadEntityRecursive(nbt, context.getLevel(), /*? if >=26.1 {*//*net.minecraft.world.entity.EntitySpawnReason.LOAD, *//*?}*/entity -> entity);
            near(context, antha.getHealth(), loaded.getHealth(), 0, "health");
            context.assertTrue(loaded.getFight().getPhase() == 3, "phase");
            context.assertTrue(context.absolutePos(HOME).equals(loaded.getFight().getHome()), "home");
            context.assertFalse(loaded.getFight().isEntering(), "should not hover again");
            finish(context);
        });
    }
}
