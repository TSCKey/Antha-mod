package net.tsckey.dodo.entity.ai;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.SlayedEntity;

import java.util.HashSet;
import java.util.Set;

/** Phase 3: a thin line from his eye follows a player, stops, and turns into a beam that blocks can stop. */
public class SlayedBeamGoal extends AnthaGoal {
    private static final int AIM_TICKS = 30;
    private static final int LOCK_TICKS = 10;
    private static final int BEAM_TICKS = 14;
    private static final int COOLDOWN_TICKS = 110;
    private static final double RANGE = 48.0;
    /** How close to its middle the beam burns. */
    private static final double BEAM_RADIUS = 0.35;

    private final SlayedEntity slayed;
    private final Set<ServerPlayer> burned = new HashSet<>();
    private long nextBeam;
    private Vec3 direction = Vec3.ZERO;

    public SlayedBeamGoal(SlayedEntity slayed) {
        super(slayed);
        this.slayed = slayed;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = slayed.getTarget();
        return slayed.getFight().getPhase() == 3 && !slayed.getFight().isEntering() && slayed.getAction() == AnthaAction.IDLE
                && target != null && target.isAlive() && slayed.level().getGameTime() >= nextBeam && slayed.hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        return !slayed.getFight().isEntering() && ticks < AIM_TICKS + LOCK_TICKS + BEAM_TICKS;
    }

    @Override
    public void start() {
        super.start();
        burned.clear();
        direction = Vec3.directionFromRotation(0, slayed.yBodyRot);
        follow();
        slayed.setAction(AnthaAction.AIM);
        slayed.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 1.2F);
    }

    @Override
    public void tick() {
        super.tick();
        if (ticks < AIM_TICKS) {
            follow();
        } else if (ticks == AIM_TICKS) {
            slayed.setAction(AnthaAction.LOCK);
            slayed.playSound(SoundEvents.BEACON_POWER_SELECT, 3.0F, 1.6F);
        } else if (ticks == AIM_TICKS + LOCK_TICKS) {
            slayed.setAction(AnthaAction.BEAM);
            slayed.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.0F, 1.3F);
        }
        Vec3 start = slayed.getBeamStart();
        Vec3 end = world().clip(new ClipContext(start, start.add(direction.scale(RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, slayed)).getLocation();
        slayed.setGaze(end);
        if (ticks >= AIM_TICKS + LOCK_TICKS) {
            burn(start, end);
        }
    }

    private void follow() {
        LivingEntity target = slayed.getTarget();
        if (target == null) {
            return;
        }
        slayed.turnTowards(target.position());
        direction = target.getBoundingBox().getCenter().subtract(slayed.getBeamStart()).normalize();
        slayed.setXRot((float) -Math.toDegrees(Math.asin(direction.y)));
    }

    /** Each beam hurts a player once. */
    private void burn(Vec3 start, Vec3 end) {
        world().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, end.x, end.y, end.z, 8, 0.15, 0.15, 0.15, 0.08);
        for (ServerPlayer player : slayed.getFight().fighters(world())) {
            AABB body = player.getBoundingBox().inflate(BEAM_RADIUS);
            if (!burned.contains(player) && (body.contains(start) || body.clip(start, end).isPresent())) {
                burned.add(player);
                slayed.hit(player, ModDamageTypes.SLAYED_BEAM, SlayedEntity.BEAM_DAMAGE);
            }
        }
    }

    @Override
    public void stop() {
        super.stop();
        nextBeam = slayed.level().getGameTime() + COOLDOWN_TICKS;
        burned.clear();
    }
}
