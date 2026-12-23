package net.tsckey.dodo.item.custom;

import com.google.common.collect.MapMaker;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;

import java.util.Map;

/**
 * Sneaking in mid-air after a launch, or a key of the player's choice, plunges them where they look, and hurts everyone around
 * where they land.
 * Runs on both sides, because players control their own movement on the client.
 */
public final class StaffDive {
    private static final double SPEED = 2.0;
    /** In degrees below the horizon. Someone who looks further up than this still has to come down. */
    private static final float FLATTEST = 20.0F;
    /** A launch starts on the ground, so landing doesn't count right away. */
    private static final int START_TICKS = 3;
    /** Low enough that a few movement packets arriving at once can't add up to a painful fall. */
    private static final float NO_FALL = -1000.0F;

    /** Compares players by identity: in singleplayer, the client's and the server's version of a player are equal. */
    private static final Map<Player, StaffDive> LAUNCHED = new MapMaker().weakKeys().makeMap();

    private final AnthaStaffStats stats;
    private int ticks;
    /** They have pressed their key for it. */
    private boolean requested;
    private boolean diving;

    private StaffDive(AnthaStaffStats stats) {
        this.stats = stats;
    }

    static void launched(Player player, AnthaStaffStats stats) {
        end(player);
        if (stats.dives()) {
            LAUNCHED.put(player, new StaffDive(stats));
        }
    }

    public static boolean isDiving(Player player) {
        StaffDive dive = LAUNCHED.get(player);
        return dive != null && dive.diving;
    }

    /** Dives as soon as possible. Returns false if there is nothing to wait for. */
    public static boolean request(Player player) {
        StaffDive dive = LAUNCHED.get(player);
        if (dive == null || dive.requested || dive.diving) {
            return false;
        }
        dive.requested = true;
        return true;
    }

    static void end(Player player) {
        StaffDive dive = LAUNCHED.remove(player);
        if (dive != null && dive.diving) {
            player.fallDistance = 0;
        }
    }

    /** Called every tick for every player. */
    public static void tick(Player player) {
        StaffDive dive = LAUNCHED.get(player);
        if (dive == null || ++dive.ticks <= START_TICKS) {
            return;
        }
        if (!dive.canContinue(player)) {
            end(player);
            return;
        }
        if (player.onGround()) {
            end(player);
            if (dive.diving) {
                // Or they would slide on.
                player.setDeltaMovement(player.getDeltaMovement().multiply(0, 1, 0));
                if (player.level() instanceof ServerLevel world) {
                    dive.land(world, player);
                }
            }
            return;
        }
        if (dive.diving || dive.requested || player.isShiftKeyDown() && !StaffKeys.of(player).diveKey()) {
            dive.diving = true;
            player.setDeltaMovement(Vec3.directionFromRotation(Math.max(player.getXRot(), FLATTEST), player.getYRot()).scale(SPEED));
            player.fallDistance = NO_FALL;
        }
    }

    private boolean canContinue(Player player) {
        return player.isAlive() && !player.isInWater() && !player.isInLava() && !player.onClimbable() && !player.isPassenger()
                && !player.isFallFlying() && !player.getAbilities().flying
                && player.getInventory().hasAnyMatching(stack -> AnthaStaff.getStats(stack) == stats);
    }

    private void land(ServerLevel world, Player player) {
        Vec3 center = player.position();
        double radius = stats.splashRadius();
        // The player is the direct attacker, so it counts as melee.
        DamageSource source = ModDamageTypes.of(world, ModDamageTypes.STAFF_DIVE, player);
        for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, radius * 2, radius * 2, radius * 2))) {
            if (entity != player && entity.getBoundingBox().distanceToSqr(center) <= radius * radius) {
                entity.hurt(source, stats.throwDamage());
            }
        }
        BlockState ground = player.getBlockStateOn();
        if (!ground.isAir()) {
            world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), center.x, center.y + 0.2, center.z, 120, radius / 3, 0.1, radius / 3, 0.2);
        }
        world.playSound(null, center.x, center.y, center.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.6F);
    }
}
