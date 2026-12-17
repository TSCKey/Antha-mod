package net.tsckey.dodo.test;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageScaling;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ConnectedClientData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.block.ModBlocks;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaGoatEntity;
import net.tsckey.dodo.item.ModItems;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Every test has its own batch, so that the arenas don't overlap. */
public class AnthaFightGameTest implements FabricGameTest {
    private static final BlockPos HOME = new BlockPos(4, 12, 4);

    // Setup

    /** A wooden deck in the air with the spawn block in the middle, and nobody on it. */
    private static void arena(TestContext context) {
        clear(context);
        // The test server ticks faster than chunks load, and Antha would freeze when entering an unloaded one.
        ChunkPos middle = new ChunkPos(context.getAbsolutePos(HOME));
        ChunkPos.stream(middle, 2).forEach(chunk -> context.getWorld().setChunkForced(chunk.x, chunk.z, true));
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                context.setBlockState(HOME.add(x, 0, z), Blocks.OAK_PLANKS);
            }
        }
        context.setBlockState(HOME, ModBlocks.Antha_Spawn_Block);
    }

    private static void clear(TestContext context) {
        List<Entity> leftovers = new ArrayList<>();
        leftovers.addAll(anthas(context));
        leftovers.addAll(goats(context));
        leftovers.forEach(Entity::discard);
        PlayerManager players = context.getWorld().getServer().getPlayerManager();
        List.copyOf(players.getPlayerList()).forEach(players::remove);
    }

    private static void finish(TestContext context) {
        clear(context);
        context.complete();
    }

    private static ServerPlayerEntity join(TestContext context, GameMode mode, double x, double y, double z) {
        ServerWorld world = context.getWorld();
        ConnectedClientData data = ConnectedClientData.createDefault(new GameProfile(UUID.randomUUID(), "fighter"), false);
        ServerPlayerEntity player = new ServerPlayerEntity(world.getServer(), world, data.gameProfile(), data.syncedOptions());
        ClientConnection connection = new ClientConnection(NetworkSide.SERVERBOUND);
        new EmbeddedChannel(connection);
        world.getServer().getPlayerManager().onPlayerConnect(connection, player, data);
        player.changeGameMode(mode);
        Vec3d pos = context.getAbsolute(Vec3d.ofBottomCenter(HOME).add(x, 1 + y, z));
        player.requestTeleport(pos.x, pos.y, pos.z);
        return player;
    }

    /** Enough health to stand there for the whole test. */
    private static ServerPlayerEntity tank(TestContext context, double x, double z) {
        ServerPlayerEntity player = join(context, GameMode.SURVIVAL, x, 0, z);
        player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1024);
        player.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1);
        player.setHealth(1024);
        return player;
    }

    private static List<? extends AnthaEntity> anthas(TestContext context) {
        return context.getWorld().getEntitiesByType(ModEntities.ANTHA, Entity::isAlive);
    }

    private static List<? extends AnthaGoatEntity> goats(TestContext context) {
        return context.getWorld().getEntitiesByType(ModEntities.ANTHA_GOAT, Entity::isAlive);
    }

    private static AnthaEntity summon(TestContext context) {
        return AnthaEntity.summon(context.getWorld(), context.getAbsolutePos(HOME));
    }

    private static AnthaEntity summonLanded(TestContext context) {
        AnthaEntity antha = summon(context);
        antha.getFight().finishHovering();
        antha.setFlying(false);
        antha.setPosition(antha.getFight().getDeck());
        return antha;
    }

    private static void near(TestContext context, double expected, double actual, double tolerance, String what) {
        context.assertTrue(Math.abs(expected - actual) <= tolerance, what + ": expected " + expected + ", got " + actual);
    }

    /** Polls a player's health and remembers the biggest single loss. */
    private static float[] biggestHit(TestContext context, ServerPlayerEntity player) {
        float[] state = {player.getHealth(), 0};
        context.forEachRemainingTick(() -> {
            state[1] = Math.max(state[1], state[0] - player.getHealth());
            state[0] = player.getHealth();
        });
        return state;
    }

    // Summoning

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_summon", tickLimit = 100)
    public void eyeSummonsAntha(TestContext context) {
        arena(context);
        ServerPlayerEntity player = join(context, GameMode.SURVIVAL, 2, 0, 0);
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.Antha_Eye, 5));
        context.useBlock(HOME, player);
        context.assertTrue(player.getMainHandStack().getCount() == 4, "one eye should be used");
        context.useBlock(HOME, player);
        context.assertTrue(player.getMainHandStack().getCount() == 4, "a second eye during the lightning should be kept");
        context.runAtTick(15, () -> {
            context.assertTrue(anthas(context).size() == 1, "Antha should have appeared");
            near(context, 200, anthas(context).getFirst().getMaxHealth(), 0, "health for one player");
            context.useBlock(HOME, player);
            context.assertTrue(player.getMainHandStack().getCount() == 4, "eye should be refused while he is active");
            anthas(context).getFirst().discard();
            context.useBlock(HOME, player);
            context.assertTrue(player.getMainHandStack().getCount() == 3, "he can be summoned again");
        });
        context.runAtTick(30, () -> {
            context.assertTrue(anthas(context).size() == 1, "second summoning");
            context.assertFalse(context.getBlockState(HOME).get(AnthaSpawnBlock.SUMMONING), "block should be ready again");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_health", tickLimit = 100)
    public void extraPlayersAddHealth(TestContext context) {
        arena(context);
        join(context, GameMode.SURVIVAL, 2, 0, 0);
        join(context, GameMode.SURVIVAL, 3, 0, 0);
        join(context, GameMode.SURVIVAL, 4, 0, 0);
        join(context, GameMode.CREATIVE, 5, 0, 0);
        near(context, 400, summon(context).getHealth(), 0, "health for three fighters");
        finish(context);
    }

    // Phase 1

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_hover", tickLimit = 360)
    public void hoversThenLands(TestContext context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summon(context);
        double deck = antha.getFight().getDeck().y;
        context.runAtTick(120, () -> {
            context.assertTrue(antha.getAction() == AnthaAction.HOVER && antha.getY() > deck + 4, "should be in the air");
            context.assertFalse(antha.damage(context.getWorld().getDamageSources().generic(), 50), "can't be hurt while hovering");
        });
        context.runAtTick(315, () -> {
            context.assertFalse(antha.getFight().isHovering(), "should have landed, is at " + antha.getPos().subtract(antha.getFight().getDeck()) + " doing " + antha.getAction() + " age " + antha.age);
            context.assertTrue(!antha.noClip && !antha.hasNoGravity(), "should walk normally");
            near(context, deck, antha.getY(), 0.6, "height after landing");
            context.assertTrue(antha.damage(context.getWorld().getDamageSources().generic(), 5), "can be hurt after landing");
            finish(context);
        });
    }

    /** As on the ark: the block stands on the deck instead of replacing a plank. */
    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_rise", tickLimit = 360)
    public void risesOutOfRaisedBlock(TestContext context) {
        arena(context);
        context.setBlockState(HOME, Blocks.OAK_PLANKS);
        BlockPos block = HOME.up();
        context.setBlockState(block, ModBlocks.Antha_Spawn_Block.getDefaultState().with(AnthaSpawnBlock.FACING, Direction.EAST));
        ServerPlayerEntity player = tank(context, 5, 5);
        AnthaEntity antha = AnthaEntity.summon(context.getWorld(), context.getAbsolutePos(block));
        Vec3d top = context.getAbsolute(Vec3d.ofBottomCenter(block.up()));
        context.assertTrue(antha.getY() + 2.9 < top.y, "should start hidden");
        context.assertTrue(antha.getFight().getBossBar().getName().equals(Text.translatable("bossbar.antha.antha")), "boss bar name");
        double[] highest = {antha.getY()};
        context.forEachRemainingTick(() -> {
            if (antha.getAction() == AnthaAction.RISE) {
                highest[0] = Math.max(highest[0], antha.getY());
                context.assertTrue(antha.getPos().subtract(top).horizontalLength() < 0.1, "should rise straight up");
                context.assertFalse(antha.damage(context.getWorld().getDamageSources().generic(), 50), "can't be hurt while rising");
            }
        });
        context.runAtTick(60, () -> {
            near(context, top.y + 2, highest[0], 0.15, "top of the rise");
            context.assertTrue(antha.getAction() == AnthaAction.HOVER, "should hover after rising");
        });
        context.runAtTick(320, () -> {
            context.assertFalse(antha.getFight().isHovering(), "should have landed");
            near(context, top.y - 1, antha.getY(), 0.1, "should stand on the deck, not on the block");
            context.assertTrue(antha.getFight().getDeck().equals(context.getAbsolute(Vec3d.ofBottomCenter(block.east(2)))), "should land in front of the block");
            context.assertTrue(player.isAlive(), "player");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_damage", tickLimit = 200)
    public void damageThroughDiamond(TestContext context) {
        arena(context);
        ServerPlayerEntity player = join(context, GameMode.SURVIVAL, 5, 0, 5);
        player.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        player.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        player.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        player.equipStack(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        AnthaEntity antha = summon(context);
        // Players can't be hurt during the first 3 seconds after joining.
        context.runAtTick(80, () -> {
            // Normally driven by the player's connection. It applies the armor.
            player.playerTick();
            double[][] expected = {{AnthaEntity.PUNCH_DAMAGE, 5.8}, {AnthaEntity.KICK_DAMAGE, 6.8}, {AnthaEntity.CHARGE_DAMAGE, 9.9}};
            for (double[] hit : expected) {
                near(context, hit[1], lost(context, antha, player, ModDamageTypes.ANTHA_ATTACK, (float) hit[0]), 0.1, "attack of " + hit[0]);
            }
            near(context, 4.8, lost(context, antha, player, ModDamageTypes.ANTHA_LIGHTNING, AnthaEntity.LIGHTNING_DAMAGE), 0.1, "lightning");
            for (var type : List.of(ModDamageTypes.ANTHA_ATTACK, ModDamageTypes.ANTHA_LIGHTNING)) {
                context.assertTrue(context.getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).get(type).scaling() == DamageScaling.NEVER,
                        "damage should ignore difficulty");
            }
            finish(context);
        });
    }

    private static float lost(TestContext context, AnthaEntity antha, ServerPlayerEntity player, RegistryKey<DamageType> type, float amount) {
        player.setHealth(20);
        player.timeUntilRegen = 0;
        context.assertTrue(antha.hit(player, type, amount), "the hit should land");
        return 20 - player.getHealth();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_melee", tickLimit = 400)
    public void walksUpAndHits(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 6, 6);
        summonLanded(context);
        float[] hit = biggestHit(context, player);
        context.runAtTick(250, () -> {
            context.assertTrue(hit[1] == AnthaEntity.PUNCH_DAMAGE || hit[1] == AnthaEntity.KICK_DAMAGE, "punch or kick, got " + hit[1]);
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_leash", tickLimit = 100)
    public void returnsToDeck(TestContext context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        Vec3d deck = antha.getFight().getDeck();
        context.runAtTick(10, () -> antha.setPosition(deck.add(0, -8, 12)));
        context.runAtTick(14, () -> {
            context.assertTrue(antha.getY() > deck.y - 1 && antha.getPos().isInRange(deck, 4), "should be back on the deck, is at " + antha.getPos().subtract(deck));
            finish(context);
        });
    }

    // Phases 2 and 3

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_phases", tickLimit = 300)
    public void phaseThresholds(TestContext context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(134);
        context.runAtTick(5, () -> {
            check(context, antha, 1, BossBar.Color.WHITE, 134 / 200F);
            antha.setHealth(133);
        });
        context.runAtTick(12, () -> {
            check(context, antha, 2, BossBar.Color.YELLOW, 133 / 200F);
            context.assertTrue(antha.getAction() == AnthaAction.ROAR, "should roar");
            antha.setHealth(67);
        });
        context.runAtTick(60, () -> {
            check(context, antha, 2, BossBar.Color.YELLOW, 67 / 200F);
            antha.setHealth(66);
        });
        context.runAtTick(70, () -> {
            check(context, antha, 3, BossBar.Color.RED, 66 / 200F);
            context.assertTrue(antha.getAction() == AnthaAction.ROAR, "should roar again");
            antha.setHealth(200);
        });
        context.runAtTick(75, () -> {
            check(context, antha, 3, BossBar.Color.RED, 1);
            finish(context);
        });
    }

    private static void check(TestContext context, AnthaEntity antha, int phase, BossBar.Color color, float percent) {
        context.assertTrue(antha.getFight().getPhase() == phase, "expected phase " + phase + ", got " + antha.getFight().getPhase());
        BossBar bar = antha.getFight().getBossBar();
        context.assertTrue(bar.getColor() == color, "boss bar color " + bar.getColor());
        near(context, percent, bar.getPercent(), 0.001, "boss bar");
        context.assertTrue(antha.getFight().getBossBar().getPlayers().size() == 1, "the player should see the boss bar");
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_skip", tickLimit = 200)
    public void hugeHitSkipsToPhaseThree(TestContext context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(30);
        int[] roars = {0};
        boolean[] roaring = {false};
        context.forEachRemainingTick(() -> {
            boolean now = antha.getAction() == AnthaAction.ROAR;
            roars[0] += now && !roaring[0] ? 1 : 0;
            roaring[0] = now;
        });
        context.runAtTick(120, () -> {
            context.assertTrue(antha.getFight().getPhase() == 3, "phase " + antha.getFight().getPhase());
            context.assertTrue(roars[0] == 1, roars[0] + " roars");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_lightning", tickLimit = 500)
    public void lightningLeavesNoFire(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 6, 6);
        AnthaEntity antha = summonLanded(context);
        antha.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(120);
        // A goat hitting first would lower the next hit, as in vanilla.
        context.forEachRemainingTick(() -> goats(context).forEach(Entity::discard));
        float[] hit = biggestHit(context, player);
        int[] bolts = {0};
        context.forEachRemainingTick(() -> {
            bolts[0] += context.getWorld().getEntitiesByType(TypeFilter.instanceOf(LightningEntity.class), bolt -> bolt.age <= 1).size();
            for (BlockPos pos : BlockPos.iterate(HOME.add(-7, 0, -7), HOME.add(7, 3, 7))) {
                context.assertFalse(context.getBlockState(pos).isOf(Blocks.FIRE), "fire at " + pos);
                context.assertTrue(pos.getY() > HOME.getY() || !context.getBlockState(pos).isAir(), "deck damaged at " + pos);
            }
        });
        context.runAtTick(400, () -> {
            context.assertTrue(bolts[0] > 0, "there should have been lightning");
            near(context, AnthaEntity.LIGHTNING_DAMAGE, hit[1], 0, "lightning damage to an unarmored player");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_charge", tickLimit = 300)
    public void chargesInPhaseThree(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(50);
        // A goat hitting first would lower the next hit, as in vanilla.
        context.forEachRemainingTick(() -> goats(context).forEach(Entity::discard));
        float[] hit = biggestHit(context, player);
        context.runAtTick(200, () -> {
            near(context, AnthaEntity.CHARGE_DAMAGE, hit[1], 0, "charge damage to an unarmored player");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_close_charge", tickLimit = 400)
    public void standingCloseDoesNotStopCharges(TestContext context) {
        arena(context);
        tank(context, 1.5, 0);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(50);
        boolean[] charged = {false};
        context.forEachRemainingTick(() -> charged[0] |= antha.getAction() == AnthaAction.CHARGE);
        context.runAtTick(350, () -> {
            context.assertTrue(charged[0], "he should charge even if the player stays next to him");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_goats", tickLimit = 900)
    public void goatsAreCappedAndVanish(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0);
        antha.setHealth(120);
        int[] most = {0};
        context.forEachRemainingTick(() -> most[0] = Math.max(most[0], goats(context).size()));
        context.runAtTick(700, () -> {
            context.assertTrue(most[0] == 4, "expected at most 4 goats, saw " + most[0]);
            context.assertTrue(goats(context).stream().anyMatch(goat -> goat.getTarget() == player), "goats should target the player");
            antha.damage(context.getWorld().getDamageSources().generic(), 1000);
        });
        context.runAtTick(705, () -> {
            context.assertTrue(goats(context).isEmpty(), "goats should leave with Antha");
            finish(context);
        });
    }

    // Cheaters

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_cheater", tickLimit = 200)
    public void creativePlayerIsExecuted(TestContext context) {
        arena(context);
        ServerPlayerEntity cheater = join(context, GameMode.CREATIVE, 4, 8, 4);
        cheater.getAbilities().flying = true;
        cheater.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        ServerPlayerEntity fighter = tank(context, 4, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTick(20, () -> {
            context.assertTrue(antha.getFight().isBound(cheater) && !cheater.getAbilities().flying, "should be bound");
            near(context, antha.getFight().getDeck().y, cheater.getY(), 0.01, "should be on the deck");
            near(context, 0, cheater.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED), 0, "walking speed");
            near(context, 0, cheater.getAttributeValue(EntityAttributes.GENERIC_JUMP_STRENGTH), 0, "jump strength");
            Vec3d away = antha.getFight().getDeck().add(-5, 3, 0);
            cheater.requestTeleport(away.x, away.y, away.z);
            cheater.getAbilities().flying = true;
        });
        context.runAtTick(23, () -> near(context, antha.getFight().getDeck().y, cheater.getY(), 0.01, "should be pulled back"));
        context.runAtTick(100, () -> {
            context.assertFalse(cheater.isAlive(), "the cheater should be dead");
            near(context, 1024, fighter.getHealth(), 40, "the other player only gets normal hits");
            context.assertFalse(antha.noClip || antha.getFight().isBound(cheater), "Antha should be back to normal");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_freed", tickLimit = 100)
    public void switchingModeFreesPlayer(TestContext context) {
        arena(context);
        ServerPlayerEntity cheater = join(context, GameMode.CREATIVE, 5, 0, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTick(20, () -> {
            context.assertTrue(antha.getFight().isBound(cheater), "should be bound");
            cheater.changeGameMode(GameMode.SURVIVAL);
        });
        context.runAtTick(24, () -> {
            context.assertTrue(cheater.isAlive() && !antha.getFight().isBound(cheater), "should be free");
            context.assertTrue(cheater.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) > 0.05, "should be able to walk");
            context.assertTrue(antha.getAction() != AnthaAction.CHARGE, "should stop charging");
            cheater.changeGameMode(GameMode.CREATIVE);
        });
        context.runAtTick(35, () -> {
            context.assertTrue(antha.getFight().isBound(cheater), "bound again");
            antha.discard();
            context.assertTrue(cheater.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) > 0.05, "the binding ends with the fight");
            finish(context);
        });
    }

    // Ending

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_drop", tickLimit = 100)
    public void dropsOneHead(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        context.runAtTick(5, () -> antha.damage(context.getWorld().getDamageSources().playerAttack(player), 1000));
        context.runAtTick(40, () -> {
            context.assertTrue(anthas(context).isEmpty(), "should be dead");
            int heads = context.getWorld().getEntitiesByType(EntityType.ITEM, new Box(context.getAbsolutePos(HOME)).expand(20),
                    item -> item.getStack().isOf(ModItems.Antha_Head)).stream().mapToInt(item -> item.getStack().getCount()).sum();
            int held = player.getInventory().count(ModItems.Antha_Head);
            context.assertTrue(heads + held == 1, "expected one head, got " + (heads + held));
            context.assertFalse(AnthaEntity.isActiveAt(context.getWorld(), context.getAbsolutePos(HOME)), "should be summonable again");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_reset", tickLimit = 500)
    public void resetsWhenPlayersLeave(TestContext context) {
        arena(context);
        ServerPlayerEntity player = tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(120);
        context.runAtTick(60, () -> {
            context.assertFalse(goats(context).isEmpty(), "goats should be here");
            player.changeGameMode(GameMode.SPECTATOR);
        });
        context.runAtTick(240, () -> context.assertTrue(antha.isAlive(), "he waits 10 seconds"));
        context.runAtTick(270, () -> {
            context.assertTrue(antha.isRemoved() && goats(context).isEmpty(), "everyone should be gone");
            near(context, antha.getMaxHealth(), antha.getHealth(), 0, "health after the reset");
            finish(context);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "antha_save", tickLimit = 100)
    public void fightSurvivesSave(TestContext context) {
        arena(context);
        tank(context, 5, 5);
        AnthaEntity antha = summonLanded(context);
        antha.setHealth(50);
        context.runAtTick(10, () -> {
            NbtCompound nbt = new NbtCompound();
            antha.saveNbt(nbt);
            AnthaEntity loaded = (AnthaEntity) EntityType.loadEntityWithPassengers(nbt, context.getWorld(), entity -> entity);
            near(context, antha.getHealth(), loaded.getHealth(), 0, "health");
            context.assertTrue(loaded.getFight().getPhase() == 3, "phase");
            context.assertTrue(context.getAbsolutePos(HOME).equals(loaded.getFight().getHome()), "home");
            context.assertFalse(loaded.getFight().isHovering(), "should not hover again");
            finish(context);
        });
    }
}
