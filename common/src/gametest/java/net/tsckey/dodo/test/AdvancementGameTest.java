package net.tsckey.dodo.test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.SealedFight;

import java.util.List;

import static net.tsckey.dodo.test.AnthaFightGameTest.*;

/** Who gets an advancement for a boss. Those for the ark and Iram are in ArkGameTest and IramGameTest. */
public class AdvancementGameTest {
    /** Quests of other people use these names. */
    private static final List<String> NAMES = List.of("find_ark", "beat_antha", "beat_slayed", "beat_kalkabot", "beat_miraj", "enter_iram", "beat_nasnas");

    static boolean has(ServerPlayer player, String name) {
        var advancements = player.level().getServer().getAdvancements();
        var advancement = /*? if >=1.21 {*/advancements.get(Antha.id(name))/*?} else {*//*advancements.getAdvancement(Antha.id(name))*//*?}*/;
        if (advancement == null) {
            throw new IllegalStateException("There is no advancement called " + name);
        }
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /** Called without his seal, so that nothing brings him back. */
    private static <T extends AnthaEntity> T call(GameTestHelper context, EntityType<T> type) {
        ServerLevel world = context.getLevel();
        T boss = type.create(world);
        Vec3 place = context.absoluteVec(Vec3.atBottomCenterOf(HOME.above()));
        boss.setPos(place.x, place.y, place.z);
        world.addFreshEntity(boss);
        return boss;
    }

    private static void end(GameTestHelper context) {
        for (EntityType<?> type : List.of(ModEntities.SLAYED, ModEntities.KALKABOT, ModEntities.MIRAJ, ModEntities.NASNAS,
                ModEntities.SLAYED_BODY, ModEntities.KALKABOT_BODY, ModEntities.MIRAJ_BODY)) {
            List.copyOf(context.getLevel().getEntities(type, entity -> true)).forEach(Entity::discard);
        }
        finish(context);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_loaded")
    public void allOfThemLoad(GameTestHelper context) {
        ServerPlayer player = join(context, GameType.SURVIVAL, 0, 0, 0);
        NAMES.forEach(name -> context.assertFalse(has(player, name), name + " should have to be earned"));
        finish(context);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_fighters")
    public void everyFighterIsCredited(GameTestHelper context) {
        arena(context);
        ServerPlayer killer = tank(context, 2, 0);
        ServerPlayer helper = tank(context, 6, 6);
        ServerPlayer dead = tank(context, -3, 0);
        ServerPlayer watcher = join(context, GameType.SPECTATOR, 3, 0, 0);
        ServerPlayer cheater = join(context, GameType.CREATIVE, 4, 0, 0);
        ServerPlayer outside = join(context, GameType.SURVIVAL, 60, 0, 0);
        AnthaEntity antha = AnthaEntity.summon(context.getLevel(), context.absolutePos(HOME));
        antha.getFight().finishEntering();
        dead.setHealth(0);
        antha.hurt(context.getLevel().damageSources().playerAttack(killer), 5000);
        context.assertTrue(antha.isDeadOrDying(), "should be beaten");
        context.assertTrue(has(killer, "beat_antha"), "whoever lands the last hit");
        context.assertTrue(has(helper, "beat_antha"), "whoever helped");
        context.assertFalse(has(dead, "beat_antha"), "someone who died before the end");
        context.assertFalse(has(watcher, "beat_antha"), "a spectator");
        context.assertFalse(has(cheater, "beat_antha"), "a cheater");
        context.assertFalse(has(outside, "beat_antha"), "someone outside the arena");
        context.assertFalse(has(killer, "beat_slayed"), "another boss");
        finish(context);
    }

    private static void beatsHim(GameTestHelper context, EntityType<? extends AnthaEntity> type, String name) {
        arena(context);
        ServerPlayer killer = tank(context, 2, 0);
        ServerPlayer helper = tank(context, 6, 6);
        AnthaEntity boss = call(context, type);
        context.runAtTickTime(5, () -> {
            if (boss.getFight() instanceof SealedFight fight) {
                fight.wake(context.getLevel());
            }
            boss.getFight().finishEntering();
            boss.die(context.getLevel().damageSources().playerAttack(killer));
            context.assertTrue(has(killer, name) && has(helper, name), "both should have " + name);
            end(context);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_slayed")
    public void slayedCounts(GameTestHelper context) {
        beatsHim(context, ModEntities.SLAYED, "beat_slayed");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_kalkabot")
    public void kalkabotCounts(GameTestHelper context) {
        beatsHim(context, ModEntities.KALKABOT, "beat_kalkabot");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_miraj")
    public void mirajCounts(GameTestHelper context) {
        beatsHim(context, ModEntities.MIRAJ, "beat_miraj");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_nasnas")
    public void nasnasCounts(GameTestHelper context) {
        beatsHim(context, ModEntities.NASNAS, "beat_nasnas");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, batch = "advancements_asleep")
    public void removingHimAsleepDoesNotCount(GameTestHelper context) {
        arena(context);
        ServerPlayer player = tank(context, 2, 0);
        AnthaEntity boss = call(context, ModEntities.SLAYED);
        context.runAtTickTime(5, () -> {
            context.assertTrue(boss.getFight().isEntering() && boss.getFight().isInArena(player), "should be asleep, with the player near him");
            boss.die(context.getLevel().damageSources().genericKill());
            context.assertFalse(has(player, "beat_slayed"), "nobody fought him");
            end(context);
        });
    }
}
