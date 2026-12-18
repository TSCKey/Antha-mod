package net.tsckey.dodo.entity.ai;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaAction;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import net.tsckey.dodo.entity.custom.ToxinEntity;
import org.jetbrains.annotations.Nullable;

/** Phase 2: jumps from wall to ceiling to floor. He spits from above, and can be hit up close while he rests on the floor. */
public class KalkabotClingGoal extends AnthaGoal {
    public static final int FLOOR_TICKS = 50;
    private static final int PERCH_TICKS = 34;
    private static final int SPIT_START = 8;
    private static final int SPIT_TICK = 16;
    private static final int BITE_START = 12;
    private static final int BITE_TICK = 18;
    private static final double BITE_REACH = 1.9;
    private static final int RECOVER_TICKS = 8;
    private static final int MIN_PERCHES = 2;
    private static final int MAX_PERCHES = 3;

    private static final double SPEED = 1.2;
    private static final int MIN_AIR_TICKS = 7;
    private static final int MAX_AIR_TICKS = 18;
    private static final double MIN_JUMP = 6.0;
    private static final double SIGHT = 30.0;
    private static final int ATTEMPTS = 30;
    /** He looks for walls and the ceiling from above the middle of the floor. */
    private static final double LOOKOUT = 4.0;
    private static final double FLOOR_RADIUS = 9.0;

    private final KalkabotEntity kalkabot;
    private Perch from = new Perch(Vec3.ZERO, Direction.UP);
    private Perch to = from;
    private int airTicks;
    /** Ticks since he landed, or -1 in the air. */
    private int rested;
    private int perchesLeft;

    public KalkabotClingGoal(KalkabotEntity kalkabot) {
        super(kalkabot);
        this.kalkabot = kalkabot;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = kalkabot.getTarget();
        return kalkabot.getFight().getPhase() >= 2 && !kalkabot.getFight().isEntering() && target != null && target.isAlive();
    }

    @Override
    public void start() {
        super.start();
        kalkabot.setFlying(true);
        perchesLeft = countPerches();
        jump();
    }

    private int countPerches() {
        return kalkabot.getRandom().nextIntBetweenInclusive(MIN_PERCHES, MAX_PERCHES);
    }

    private void jump() {
        Perch next = perchesLeft > 0 ? findPerch() : null;
        if (next == null) {
            next = findFloor();
            perchesLeft = countPerches();
        } else {
            perchesLeft--;
        }
        from = new Perch(kalkabot.position(), kalkabot.getSurface());
        to = next;
        airTicks = Mth.clamp((int) Math.ceil(from.pos.distanceTo(to.pos) / SPEED), MIN_AIR_TICKS, MAX_AIR_TICKS);
        ticks = 0;
        rested = -1;
        kalkabot.setAction(AnthaAction.LEAP);
        kalkabot.setSurface(to.surface);
        kalkabot.playSound(SoundEvents.RAVAGER_ATTACK, 1.5F, 1.1F);
    }

    /** A spot on a wall or the ceiling that isn't right beside him. */
    @Nullable
    private Perch findPerch() {
        RandomSource random = kalkabot.getRandom();
        Vec3 deck = kalkabot.getFight().getDeck();
        Vec3 lookout = deck.add(0, LOOKOUT, 0);
        for (int i = 0; i < ATTEMPTS; i++) {
            Vec3 direction = Vec3.directionFromRotation(-random.nextInt(85), random.nextFloat() * 360.0F);
            BlockHitResult hit = look(lookout, lookout.add(direction.scale(SIGHT)));
            Direction surface = hit.getDirection();
            if (hit.getType() != HitResult.Type.BLOCK || surface == Direction.UP) {
                continue;
            }
            double depth = (surface.getAxis().isVertical() ? KalkabotEntity.HEIGHT : KalkabotEntity.WIDTH) / 2;
            Vec3 pos = hit.getLocation().add(Vec3.atLowerCornerOf(surface.getNormal()).scale(depth)).add(0, -KalkabotEntity.HEIGHT / 2, 0);
            if (pos.y > deck.y + 1 && pos.distanceTo(kalkabot.position()) > MIN_JUMP) {
                return new Perch(pos, surface);
            }
        }
        return null;
    }

    /** Near the middle of the floor, where he fits. */
    private Perch findFloor() {
        RandomSource random = kalkabot.getRandom();
        Vec3 deck = kalkabot.getFight().getDeck();
        for (int i = 0; i < ATTEMPTS; i++) {
            Vec3 above = deck.add(Vec3.directionFromRotation(0, random.nextFloat() * 360.0F).scale(random.nextDouble() * FLOOR_RADIUS)).add(0, LOOKOUT, 0);
            BlockHitResult hit = look(above, above.add(0, -LOOKOUT - 2, 0));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP
                    && world().noCollision(kalkabot, kalkabot.getType().getDimensions().makeBoundingBox(hit.getLocation()))) {
                return new Perch(hit.getLocation(), Direction.UP);
            }
        }
        return new Perch(deck, Direction.UP);
    }

    private BlockHitResult look(Vec3 start, Vec3 end) {
        return world().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, kalkabot));
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = kalkabot.getTarget();
        kalkabot.setPrey(target);
        if (target == null) {
            return;
        }
        kalkabot.turnTowards(target.position());
        if (rested < 0) {
            fly();
            return;
        }
        boolean onFloor = to.surface == Direction.UP;
        kalkabot.setDeltaMovement(to.pos.subtract(kalkabot.position()));
        rested++;
        if (onFloor) {
            bite(target);
        } else {
            spit(target);
        }
        if (rested >= (onFloor ? FLOOR_TICKS : PERCH_TICKS)) {
            jump();
        }
    }

    private void fly() {
        double progress = Math.min(1.0, ticks / (double) airTicks);
        Vec3 next = from.pos.lerp(to.pos, progress).add(0, Math.sin(progress * Math.PI), 0);
        kalkabot.setDeltaMovement(next.subtract(kalkabot.position()));
        if (progress >= 1.0) {
            rested = 0;
            kalkabot.setAction(AnthaAction.IDLE);
            kalkabot.playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.8F);
        }
    }

    private void spit(LivingEntity target) {
        if (rested == SPIT_START) {
            kalkabot.setAction(AnthaAction.SPIT);
            kalkabot.playSound(SoundEvents.SPIDER_AMBIENT, 3.0F, 0.5F);
        } else if (rested == SPIT_TICK) {
            Vec3 aim = target.getBoundingBox().getCenter();
            Vec3 mouth = kalkabot.getCenter().add(aim.subtract(kalkabot.getCenter()).normalize().scale(1.8));
            ToxinEntity.spit(kalkabot, mouth, aim);
            kalkabot.playSound(SoundEvents.LLAMA_SPIT, 3.0F, 0.5F);
        } else if (rested == SPIT_TICK + RECOVER_TICKS) {
            kalkabot.setAction(AnthaAction.IDLE);
        }
    }

    /** Once, if someone stands beside him. */
    private void bite(LivingEntity target) {
        boolean near = kalkabot.getBoundingBox().inflate(BITE_REACH, 0.5, BITE_REACH).intersects(target.getBoundingBox());
        if (rested == BITE_START && near) {
            kalkabot.setAction(AnthaAction.PUNCH);
        } else if (rested == BITE_TICK && near && kalkabot.getAction() == AnthaAction.PUNCH) {
            kalkabot.strike(target, AnthaAction.PUNCH);
        } else if (rested == BITE_TICK + RECOVER_TICKS) {
            kalkabot.setAction(AnthaAction.IDLE);
        }
    }

    @Override
    public void stop() {
        super.stop();
        kalkabot.setFlying(false);
        kalkabot.setPrey(null);
        kalkabot.setDeltaMovement(Vec3.ZERO);
        if (!world().noCollision(kalkabot)) {
            kalkabot.getFight().returnToDeck(world());
        }
    }

    private record Perch(Vec3 pos, Direction surface) {
    }
}
