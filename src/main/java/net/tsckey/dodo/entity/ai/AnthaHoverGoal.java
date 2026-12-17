package net.tsckey.dodo.entity.ai;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.AnthaEntity;
import net.tsckey.dodo.entity.custom.AnthaFight;

/** Antha's entrance: he rises out of his spawn block, circles the ark, then lands on the deck. */
public class AnthaHoverGoal extends AnthaGoal {
    public static final int RISE_TICKS = 40;
    public static final int HOVER_TICKS = 200;
    /** How deep his feet start below the top of the spawn block: just enough to hide his horns. */
    public static final double RISE_FROM = 2.95;
    public static final double RISE_TO = 2.0;
    private static final int MAX_LANDING_TICKS = 60;
    /** Wider than the ship, so he circles around it. */
    private static final double RADIUS = 12.0;
    private static final double HEIGHT = 7.0;
    private static final double TICKS_PER_LAP = 130.0;

    public AnthaHoverGoal(AnthaEntity antha) {
        super(antha);
    }

    @Override
    public boolean canStart() {
        return antha.getFight().isHovering();
    }

    @Override
    public boolean canStop() {
        return false;
    }

    @Override
    public void start() {
        super.start();
        antha.setFlying(true);
    }

    @Override
    public void tick() {
        super.tick();
        AnthaFight fight = antha.getFight();
        Vec3d block = fight.getSpawnBlockTop();
        int time = fight.nextHoverTick();
        if (time <= RISE_TICKS) {
            rise(block, time);
            return;
        }
        time -= RISE_TICKS;
        Vec3d deck = fight.getDeck();
        if (time <= HOVER_TICKS) {
            antha.setAction(AnthaAction.HOVER);
            double angle = Math.PI * 2 * time / TICKS_PER_LAP;
            flyTo(block.add(Math.cos(angle) * RADIUS, HEIGHT + Math.sin(time / 12.0) * 0.8, Math.sin(angle) * RADIUS), 0.12, 0.9);
            antha.turnTowards(block);
            return;
        }
        antha.setAction(AnthaAction.LAND);
        flyTo(deck, 0.2, 0.8);
        if (antha.getPos().isInRange(deck, 0.4) || time > HOVER_TICKS + MAX_LANDING_TICKS) {
            land(deck);
        }
    }

    private void rise(Vec3d block, int time) {
        if (time == 1) {
            antha.getFight().showTitle(world());
        }
        antha.setAction(AnthaAction.RISE);
        antha.getFight().faceClosestPlayer(world());
        double progress = (double) time / RISE_TICKS;
        double height = MathHelper.lerp(progress * progress * (3 - 2 * progress), -RISE_FROM, RISE_TO);
        antha.setVelocity(block.add(0, height, 0).subtract(antha.getPos()));
    }

    private void flyTo(Vec3d point, double pull, double maxSpeed) {
        Vec3d velocity = point.subtract(antha.getPos()).multiply(pull);
        antha.setVelocity(velocity.length() > maxSpeed ? velocity.normalize().multiply(maxSpeed) : velocity);
    }

    private void land(Vec3d deck) {
        antha.setVelocity(Vec3d.ZERO);
        antha.setPosition(deck);
        antha.getFight().finishHovering();
        antha.playSound(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 2.0F, 0.5F);
        world().spawnParticles(ParticleTypes.POOF, deck.x, deck.y + 0.1, deck.z, 40, 1.2, 0.1, 1.2, 0.05);
    }

    @Override
    public void stop() {
        super.stop();
        antha.setFlying(false);
    }
}
