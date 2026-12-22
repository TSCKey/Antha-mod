package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.world.DragonIslandStructure;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** The rules of Al-Mi'raj's fight. He waits as a hare that nothing in the End dares to look at. */
public class MirajFight extends SealedFight {
    /** From the middle of the island to where the rocks around it begin, with some room for him. */
    public static final double SAFE_RADIUS = 18.0;
    private static final double LEASH = 20.0;
    /** Roughly how far someone flies who is thrown at a speed of 1. */
    private static final double THROW_DISTANCE = 9.0;
    private static final double MIN_THROW = 4.0;

    private static final double ISLAND_RADIUS = 26.0;
    private static final double WATCH_DISTANCE = 16.0;
    private static final int LOOK_INTERVAL = 40;
    private static final int LOOK_TICKS = 12;

    private final MirajEntity miraj;
    @Nullable
    private EnderMan frightened;
    private int lookTicks;

    MirajFight(MirajEntity miraj) {
        super(miraj, "bossbar.antha.miraj");
        this.miraj = miraj;
    }

    @Override
    void tick(ServerLevel world) {
        super.tick(world);
        if (isAsleep()) {
            watch(world);
        } else if (!isEntering() && miraj.tickCount % 20 == 0) {
            banishEndermen(world);
        }
    }

    // The hare

    /** It looks at the nearest player, and now and then at an enderman, who doesn't wait to see more. */
    private void watch(ServerLevel world) {
        if (frightened != null) {
            miraj.getLookControl().setLookAt(frightened, 40.0F, 40.0F);
            if (--lookTicks <= 0) {
                banish(world, frightened);
                frightened = null;
            }
            return;
        }
        if (miraj.tickCount % LOOK_INTERVAL == 0) {
            frightened = endermen(world).stream().filter(miraj::hasLineOfSight)
                    .min(Comparator.comparingDouble(miraj::distanceToSqr)).orElse(null);
            lookTicks = LOOK_TICKS;
        }
        world.getPlayers(player -> !player.isSpectator() && player.closerThan(miraj, WATCH_DISTANCE)).stream()
                .min(Comparator.comparingDouble(miraj::distanceToSqr))
                .ifPresent(player -> miraj.getLookControl().setLookAt(player, 20.0F, 40.0F));
    }

    private List<EnderMan> endermen(ServerLevel world) {
        return world.getEntities(EntityType.ENDERMAN, new AABB(getDeck(), getDeck()).inflate(ISLAND_RADIUS, 12, ISLAND_RADIUS), enderman -> enderman.isAlive()
                && !enderman.hasCustomName() && !enderman.isPersistenceRequired() && enderman.position().subtract(getDeck()).horizontalDistance() < ISLAND_RADIUS);
    }

    public void banishEndermen(ServerLevel world) {
        endermen(world).forEach(enderman -> banish(world, enderman));
    }

    /** They teleport too far away to matter. */
    private void banish(ServerLevel world, EnderMan enderman) {
        world.sendParticles(ParticleTypes.PORTAL, enderman.getX(), enderman.getY(0.5), enderman.getZ(), 60, 0.3, 0.8, 0.3, 0.6);
        enderman.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        enderman.discard();
    }

    @Override
    protected AnthaAction getSleepAction() {
        return AnthaAction.HARE;
    }

    @Override
    protected SoundEvent getSleepSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override
    protected MutableComponent getDiscovery() {
        return Component.translatable("entity.antha.miraj.discovered");
    }

    // The island

    @Override
    protected double getLeash() {
        return LEASH;
    }

    /** The nearest place that isn't among the rocks at the rim. */
    public Vec3 keepInside(Vec3 place) {
        Vec3 offset = place.subtract(getDeck()).multiply(1, 0, 1);
        double distance = offset.length();
        if (distance <= SAFE_RADIUS) {
            return place;
        }
        Vec3 inside = getDeck().add(offset.scale(SAFE_RADIUS / distance));
        return new Vec3(inside.x, getDeck().y, inside.z);
    }

    public boolean isOnIsland(Vec3 place) {
        return place.subtract(getDeck()).horizontalDistance() < DragonIslandStructure.RADIUS;
    }

    /** A push that ends inside the rim: shorter if there is little room left, or towards the middle if there is hardly any. */
    public Vec3 keepOnIsland(Vec3 from, Vec3 direction, double strength) {
        Vec3 offset = from.subtract(getDeck()).multiply(1, 0, 1);
        // How far it is to the edge of the safe circle in this direction.
        double along = offset.dot(direction);
        double room = Math.sqrt(Math.max(0, along * along + SAFE_RADIUS * SAFE_RADIUS - offset.lengthSqr())) - along;
        double shortened = Math.min(strength, room / THROW_DISTANCE);
        boolean enough = offset.length() < SAFE_RADIUS && (shortened == strength || room >= MIN_THROW);
        return enough ? direction.scale(shortened) : offset.normalize().scale(-strength);
    }

    // The fight

    /** Everything he does is an attack of his own. */
    @Override
    protected boolean hasPowers() {
        return false;
    }

    @Override
    protected void showRoar(ServerLevel world) {
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState());
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            world.sendParticles(ParticleTypes.CLOUD, miraj.getX() + x, miraj.getY() + 0.3, miraj.getZ() + z, 0, x, 0.03, z, 0.6);
            world.sendParticles(dust, miraj.getX() + x * 2.5, miraj.getY() + 0.2, miraj.getZ() + z * 2.5, 3, 0.2, 0.1, 0.2, 0.1);
        }
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return switch (getPhase()) {
            case 1 -> BossEvent.BossBarColor.YELLOW;
            case 2 -> BossEvent.BossBarColor.RED;
            default -> BossEvent.BossBarColor.PURPLE;
        };
    }

    @Override
    protected TitleCard getTitleCard() {
        return TitleCard.MIRAJ;
    }
}
