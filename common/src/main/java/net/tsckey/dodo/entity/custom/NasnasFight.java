package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.iram.BreakingEdge;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.network.TitleCard;
import org.jetbrains.annotations.Nullable;

/** The rules of the Nasnas' fight. Who takes part, and what happens to them after it, is up to Nightmare. */
public class NasnasFight extends AnthaFight {
    private static final double LEASH = 21.0;
    private static final double SAFE_RADIUS = 19.0;
    /** Once the edge has broken off. */
    private static final double LAST_LEASH = 15.0;
    private static final double LAST_SAFE_RADIUS = 13.0;
    /** For him, or his shadow in his place. */
    private static final int DISGUISE_TICKS = 240;
    private static final int DARK_TICKS = 170;

    private final NasnasEntity nasnas;
    @Nullable
    private NasnasShadowEntity shadow;
    @Nullable
    private BreakingEdge edge;

    NasnasFight(NasnasEntity nasnas) {
        super(nasnas, "bossbar.antha.nasnas");
        this.nasnas = nasnas;
    }

    @Override
    void tick(ServerLevel world) {
        super.tick(world);
        if (edge != null) {
            edge.tick();
        }
    }

    // The arena

    /** On the floor. */
    public Vec3 getMiddle() {
        return getSpawnBlockTop();
    }

    private double getSafeRadius() {
        return edge == null ? SAFE_RADIUS : LAST_SAFE_RADIUS;
    }

    public boolean isInside(Vec3 place) {
        return place.subtract(getMiddle()).horizontalDistance() <= getSafeRadius();
    }

    /** The nearest place on the floor that isn't close to the edge. */
    public Vec3 keepInside(Vec3 place) {
        Vec3 offset = place.subtract(getMiddle()).multiply(1, 0, 1);
        double distance = offset.length();
        return getMiddle().add(distance <= getSafeRadius() ? offset : offset.scale(getSafeRadius() / distance));
    }

    /** As close to a place as he can stand, looking towards the middle from there. */
    public Vec3 findSpot(Vec3 place) {
        Vec3 spot = keepInside(place);
        Vec3 step = getMiddle().subtract(spot).normalize().scale(0.5);
        for (int i = 0; i < 40 && !fits(spot); i++) {
            spot = spot.add(step);
        }
        return spot;
    }

    public boolean fits(Vec3 spot) {
        double half = nasnas.isFused() ? 0.65 : NasnasEntity.WIDTH / 2.0;
        double height = nasnas.isFused() ? NasnasEntity.HEIGHT * NasnasEntity.FUSED_SCALE : NasnasEntity.HEIGHT;
        return nasnas.level().noCollision(nasnas, new AABB(spot.x - half, spot.y + 0.01, spot.z - half,
                spot.x + half, spot.y + height, spot.z + half));
    }

    @Override
    protected double getLeash() {
        return edge == null ? LEASH : LAST_LEASH;
    }

    /** In the last phase. A Nasnas that was called with a command somewhere else leaves the place alone. */
    public void breakEdge(ServerLevel world) {
        if (edge == null && Iram.is(world) && getHome() != null) {
            edge = new BreakingEdge(world, getHome().above());
        }
    }

    // His shadow

    @Nullable
    public NasnasShadowEntity getShadow() {
        return shadow != null && shadow.isAlive() ? shadow : null;
    }

    public boolean isDisguised() {
        return getShadow() != null && shadow.isDisguised();
    }

    /** It repeats a slash from the other side of the place he aimed at. */
    public void answer(ServerLevel world, Vec3 aim) {
        if (!isDisguised()) {
            Vec3 way = aim.subtract(nasnas.position()).multiply(1, 0, 1);
            way = way.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, nasnas.yBodyRot) : way.normalize();
            Vec3 place = keepInside(aim.add(way.scale(2.5)));
            dismissShadow();
            shadow = NasnasShadowEntity.appear(world, nasnas, place);
        }
        shadow.answer(aim);
    }

    /** It takes his place, and looks like him. */
    public void disguise(ServerLevel world, Vec3 place) {
        dismissShadow();
        shadow = NasnasShadowEntity.appear(world, nasnas, place);
        shadow.disguise(DISGUISE_TICKS);
    }

    public void dismissShadow() {
        if (getShadow() != null) {
            shadow.leave();
        }
        shadow = null;
    }

    public void darken(ServerLevel world) {
        for (ServerPlayer player : fighters(world)) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, DARK_TICKS, 0, false, false), nasnas);
        }
    }

    /** What the end of the fight removes. */
    @Override
    protected EntityType<? extends Mob> getHelperType() {
        return ModEntities.NASNAS_SHADOW;
    }

    // The fight

    /** Everything he does is an attack of his own. */
    @Override
    protected boolean hasPowers() {
        return false;
    }

    public void smoke(ServerLevel world, Vec3 spot, int amount) {
        world.sendParticles(ParticleTypes.LARGE_SMOKE, spot.x, spot.y + 1.4, spot.z, amount, 0.4, 0.9, 0.4, 0.03);
        world.sendParticles(NasnasEntity.VIOLET, spot.x, spot.y + 1.4, spot.z, amount, 0.5, 1.0, 0.5, 0.0);
    }

    @Override
    protected void showRoar(ServerLevel world) {
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, nasnas.getX() + x, nasnas.getY() + 0.3, nasnas.getZ() + z, 0, x, 0.03, z, 0.5);
        }
        smoke(world, nasnas.position(), 40);
        nasnas.playSound(SoundEvents.WARDEN_EMERGE, 2.0F, 1.2F);
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return getPhase() == 3 ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE;
    }

    @Override
    protected TitleCard getTitleCard() {
        return TitleCard.NASNAS;
    }
}
