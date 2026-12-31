package net.tsckey.dodo.test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.ModGameRules;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;

import static net.tsckey.dodo.test.AnthaFightGameTest.*;

/** How bosses match overpowered players. The game rule is 100 at the start of every test, which turns that off. */
public class BossScalingGameTest {
    /** He only stands there. */
    private static AnthaEntity still(GameTestHelper context) {
        AnthaEntity antha = AnthaEntity.summon(context.getLevel(), context.absolutePos(HOME));
        antha.getFight().finishEntering();
        antha.setNoAi(true);
        return antha;
    }

    /** What a hit takes from a boss with full health. */
    private static float hit(GameTestHelper context, AnthaEntity boss, LivingEntity attacker, float amount) {
        boss.setHealth(boss.getMaxHealth());
        boss.invulnerableTime = 0;
        boss.hurt(attacker instanceof ServerPlayer player ? context.getLevel().damageSources().playerAttack(player)
                : context.getLevel().damageSources().mobAttack(attacker), amount);
        return boss.getMaxHealth() - boss.getHealth();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "scaling_default")
    public void overpoweredGearDoesNotHelpByDefault(GameTestHelper context) {
        int value = /*? if >=26.1 {*//*ModGameRules.GEAR_ADVANTAGE.defaultValue()*//*?} else {*/new net.minecraft.world.level.GameRules().getInt(ModGameRules.GEAR_ADVANTAGE)/*?}*/;
        context.assertTrue(value == 0, "the game rule should be 0, not " + value);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "scaling_boss", timeoutTicks = 300)
    public void nobodyEndsHimInOneHit(GameTestHelper context) {
        arena(context);
        ServerPlayer strong = tank(context, 3, 0);
        ServerPlayer friend = tank(context, -3, 0);
        AnthaEntity antha = still(context);
        ServerLevel world = context.getLevel();
        LivingEntity goat = EntityType.GOAT.create(world);
        gearAdvantage(context, 0);
        near(context, 45, hit(context, antha, strong, 5000), 0.01, "a huge hit");
        near(context, 0, hit(context, antha, strong, 5000), 0.01, "another one at once");
        near(context, 40, hit(context, antha, friend, 40), 0.01, "a strong vanilla hit of someone else");
        near(context, 45, hit(context, antha, goat, 5000), 0.01, "something that isn't a player");
        long start = context.getLevel().getGameTime();
        context.runAfterDelay(20, () -> {
            float back = (context.getLevel().getGameTime() - start) * 1.5F;
            near(context, back, hit(context, antha, strong, 5000), 0.01, "after a second");
        });
        context.runAfterDelay(60, () -> {
            gearAdvantage(context, 50);
            near(context, 90, hit(context, antha, strong, 180), 0.01, "4 times the limit, halfway");
        });
        context.runAfterDelay(100, () -> {
            gearAdvantage(context, 100);
            near(context, 180, hit(context, antha, strong, 180), 0.01, "without a limit");
            gearAdvantage(context, 0);
            antha.hurt(context.getLevel().damageSources().genericKill(), Float.MAX_VALUE);
            context.assertTrue(antha.isDeadOrDying(), "a command should still work");
            finish(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "scaling_weakness")
    public void weakMomentsStillCount(GameTestHelper context) {
        arena(context);
        ServerPlayer strong = tank(context, 3, 0);
        ServerLevel world = context.getLevel();
        MirajEntity miraj = ModEntities.MIRAJ.create(world);
        Vec3 place = context.absoluteVec(Vec3.atBottomCenterOf(HOME.above()));
        miraj.setPos(place.x, place.y, place.z);
        world.addFreshEntity(miraj);
        miraj.setNoAi(true);
        miraj.getFight().wake(world);
        miraj.getFight().finishEntering();
        miraj.setAction(AnthaAction.STUCK);
        gearAdvantage(context, 0);
        near(context, 67.5, hit(context, miraj, strong, 5000), 0.01, "a huge hit while the horn is stuck");
        miraj.discard();
        finish(context);
    }

    private static ServerPlayer armored(GameTestHelper context, double x, double health, float absorption) {
        ServerPlayer player = join(context, GameType.SURVIVAL, x, 0, 3);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        //? if >=1.21 {
        player.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(absorption);
        //?}
        return player;
    }

    /** What a charge takes, counting absorption. */
    private static float charge(AnthaEntity antha, ServerPlayer player, float absorption) {
        player.setHealth(player.getMaxHealth());
        player.setAbsorptionAmount(absorption);
        player.invulnerableTime = 0;
        antha.hit(player, ModDamageTypes.ANTHA_ATTACK, AnthaEntity.CHARGE_DAMAGE);
        return player.getMaxHealth() + absorption - player.getHealth() - player.getAbsorptionAmount();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "scaling_players", timeoutTicks = 200)
    public void hitsTakeTheSameShareOfAnyHealth(GameTestHelper context) {
        arena(context);
        ServerPlayer normal = armored(context, 3, 20, 0);
        ServerPlayer tough = armored(context, 0, 80, 0);
        ServerPlayer golden = armored(context, -3, 80, 30);
        ServerPlayer weak = armored(context, 5, 10, 0);
        AnthaEntity antha = still(context);
        // Players can't be hurt during the first 3 seconds after joining.
        context.runAtTickTime(80, () -> {
            for (ServerPlayer player : new ServerPlayer[]{normal, tough, golden, weak}) {
                // Applies the armor.
                player.doTick();
            }
            gearAdvantage(context, 100);
            float usual = charge(antha, normal, 0);
            near(context, 9.9, usual, 0.1, "a charge, as always");
            near(context, usual, charge(antha, tough, 0), 0.01, "80 health at 100");
            gearAdvantage(context, 50);
            near(context, usual * 2, charge(antha, tough, 0), 0.01, "80 health at 50");
            gearAdvantage(context, 0);
            near(context, usual, charge(antha, normal, 0), 0.01, "20 health at 0");
            near(context, usual, charge(antha, weak, 0), 0.01, "10 health at 0");
            near(context, usual * 4, charge(antha, tough, 0), 0.01, "80 health at 0");
            near(context, usual * 4, charge(antha, golden, 30), 0.01, "with absorption");
            near(context, 0, golden.getAbsorptionAmount(), 0.01, "absorption goes first");
            finish(context);
        });
    }
}
