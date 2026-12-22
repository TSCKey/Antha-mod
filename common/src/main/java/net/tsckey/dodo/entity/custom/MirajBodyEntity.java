package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Al-Mi'raj bursts, and his parts lie around his horn. A Kalkabot Staff can be reforged with them. */
public class MirajBodyEntity extends BossBodyEntity {
    /** He rears up and screams without a sound, then the parts fly. */
    public static final int BURST_TICK = 40;
    public static final int LAND_TICK = 58;
    private static final int FALL_TICKS = 62;

    /** The staff has come apart into its pieces. */
    public static final int APART_TICK = 32;
    private static final int CHANGE_TICK = 104;
    private static final int DROP_TICK = 120;
    /** How long a part flies to the staff. */
    public static final int JOIN_TICKS = 14;
    /** Higher than the horn. */
    private static final double STAFF_HEIGHT = 4.0;

    public static final double REACH = 5.0;
    private static final int SEARCH_RADIUS = 14;
    /** Not where the next hare will sit. */
    private static final double MIN_CENTER_DISTANCE = 2.5;

    /** From here to where he died. */
    private static final EntityDataAccessor<Vector3f> ORIGIN = SynchedEntityData.defineId(MirajBodyEntity.class, EntityDataSerializers.VECTOR3);

    /** Where a part lies, before the whole is turned by the entity's own angle, and when it leaves for the staff. */
    public enum Part {
        HIDE(-2.6, 1.8, APART_TICK),
        EYE(0.9, -2.1, 50),
        RIBS(2.9, 1.4, 64),
        RIGHT_EAR(-1.5, -2.4, 70),
        LEFT_EAR(3.6, -1.4, 72),
        RIGHT_LEG(-3.8, -1.6, 74),
        LEFT_LEG(0.4, 3.9, 76),
        HORN(0, 0, 88);

        private final double x;
        private final double z;
        public final int joinTick;

        Part(double x, double z, int joinTick) {
            this.x = x;
            this.z = z;
            this.joinTick = joinTick;
        }

        public Vec3 getOffset(float yaw) {
            return new Vec3(x, 0, z).yRot(-yaw * Mth.DEG_TO_RAD);
        }
    }

    public MirajBodyEntity(EntityType<? extends MirajBodyEntity> type, Level world) {
        super(type, world);
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ORIGIN, new Vector3f());
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ORIGIN, new Vector3f());
    }
    *///?}

    // Where the parts land

    static void scatter(ServerLevel world, MirajEntity miraj) {
        MirajBodyEntity body = new MirajBodyEntity(ModEntities.MIRAJ_BODY, world);
        Vec3 died = miraj.position();
        Vec3 deck = miraj.getFight().getDeck();
        float yaw = miraj.yBodyRot;
        Vec3 place = null;
        for (Vec3 spot : findSpots(miraj.getFight(), died)) {
            for (int turn = 0; turn < 8 && place == null; turn++) {
                if (fits(world, miraj.getFight(), spot, yaw + turn * 45)) {
                    place = spot;
                    yaw += turn * 45;
                }
            }
            if (place != null) {
                break;
            }
        }
        if (place == null) {
            place = deck;
        }
        body.moveTo(place.x, place.y, place.z, Mth.wrapDegrees(yaw), 0.0F);
        body.entityData.set(ORIGIN, died.subtract(place).toVector3f());
        world.addFreshEntity(body);
    }

    /** All over the island, the ones closest to where he died first. */
    private static List<Vec3> findSpots(MirajFight fight, Vec3 died) {
        Vec3 deck = fight.getDeck();
        List<Vec3> spots = new ArrayList<>();
        for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
            for (int z = -SEARCH_RADIUS; z <= SEARCH_RADIUS; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance >= MIN_CENTER_DISTANCE && distance <= SEARCH_RADIUS) {
                    spots.add(deck.add(x, 0, z));
                }
            }
        }
        spots.sort(Comparator.comparingDouble(spot -> spot.subtract(died).horizontalDistanceSqr()));
        return spots;
    }

    private static boolean fits(ServerLevel world, MirajFight fight, Vec3 spot, float yaw) {
        // The staff turns above the horn.
        BlockPos horn = BlockPos.containing(spot);
        for (BlockPos pos : BlockPos.betweenClosed(horn.offset(-2, 0, -2), horn.offset(2, 5, 2))) {
            if (!world.isEmptyBlock(pos)) {
                return false;
            }
        }
        for (Part part : Part.values()) {
            Vec3 place = spot.add(part.getOffset(yaw));
            BlockPos pos = BlockPos.containing(place);
            if (!fight.keepInside(place).equals(place) || !world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP)
                    || !world.isEmptyBlock(pos) || !world.isEmptyBlock(pos.above())) {
                return false;
            }
        }
        return true;
    }

    public Vec3 getOrigin() {
        return new Vec3(entityData.get(ORIGIN));
    }

    public Vec3 getPartPosition(Part part) {
        return position().add(part.getOffset(getYRot()));
    }

    // Reforging

    /** The remains that someone with a staff in this hand could use from where they stand. */
    @Nullable
    public static MirajBodyEntity findInReach(Level world, Player player) {
        return world.getEntitiesOfClass(MirajBodyEntity.class, player.getBoundingBox().inflate(REACH), body -> body.isLying() && !body.isAbsorbed() && body.closerThan(player, REACH))
                .stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel world) {
            if (tickCount < BURST_TICK && !isLying()) {
                showCracks(world);
            } else if (tickCount == BURST_TICK && !isLying()) {
                burst(world);
            }
            if (isLying() && !isAbsorbed() && tickCount % 20 == 0) {
                Component hint = Component.translatable("entity.antha.miraj_body.reforge");
                world.getPlayers(player -> player.closerThan(this, REACH) && player.isHolding(getAbsorber()) && !player.isSpectator())
                        .forEach(player -> player.displayClientMessage(hint, true));
            }
        } else if (tickCount == 1) {
            // Someone who arrives in the middle of it only sees the end.
            skipToChange();
        }
    }

    private void showCracks(ServerLevel world) {
        Vec3 middle = position().add(getOrigin()).add(0, 1.8, 0);
        if (tickCount % 8 == 0) {
            world.playSound(null, middle.x, middle.y, middle.z, SoundEvents.TURTLE_EGG_CRACK, getSoundSource(), 3.0F, 0.5F + tickCount * 0.02F);
        }
        world.sendParticles(ParticleTypes.WAX_ON, middle.x, middle.y, middle.z, tickCount / 6, 0.8, 1.0, 0.8, 0);
    }

    private void burst(ServerLevel world) {
        Vec3 middle = position().add(getOrigin()).add(0, 1.8, 0);
        world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, middle.x, middle.y, middle.z, 1, 0, 0, 0, 0);
        world.sendParticles(ParticleTypes.WAX_ON, middle.x, middle.y, middle.z, 120, 1.2, 1.2, 1.2, 0);
        world.playSound(null, middle.x, middle.y, middle.z, SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, getSoundSource(), 2.0F, 0.9F);
        world.playSound(null, middle.x, middle.y, middle.z, SoundEvents.TOTEM_USE, getSoundSource(), 1.0F, 0.5F);
    }

    @Override
    protected void showImpact(ServerLevel world) {
        playSound(SoundEvents.TRIDENT_HIT_GROUND, 3.0F, 0.5F);
        playSound(SoundEvents.BONE_BLOCK_FALL, 3.0F, 0.6F);
        world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.END_STONE.defaultBlockState()), getX(), getY() + 0.1, getZ(), 40, 0.3, 0.1, 0.3, 0.1);
    }

    @Override
    protected void showAbsorbing(ServerLevel world, int ticks) {
        double height = getY() + getStaffHeight();
        if (ticks == RISE_TICKS) {
            playSound(SoundEvents.SPIDER_DEATH, 1.0F, 1.4F);
            world.sendParticles(ParticleTypes.CLOUD, getX(), height, getZ(), 20, 0.3, 0.5, 0.3, 0.05);
        }
        for (Part part : Part.values()) {
            if (ticks == part.joinTick) {
                Vec3 place = getPartPosition(part);
                world.playSound(null, place.x, place.y, place.z, part == Part.HORN ? SoundEvents.STONE_BREAK : SoundEvents.TRIDENT_RETURN, getSoundSource(), 2.0F, 0.6F);
            } else if (ticks == part.joinTick + JOIN_TICKS) {
                SoundEvent sound = switch (part) {
                    case HIDE -> SoundEvents.WOOL_PLACE;
                    case EYE -> SoundEvents.AMETHYST_BLOCK_CHIME;
                    case RIBS -> SoundEvents.BONE_BLOCK_PLACE;
                    default -> SoundEvents.CHAIN_PLACE;
                };
                playSound(sound, 3.0F, 0.7F);
                world.sendParticles(ParticleTypes.WAX_ON, getX(), height, getZ(), 8, 0.5, 0.8, 0.5, 0);
            }
        }
    }

    /** The horn is on its tip. */
    @Override
    protected void showChange(ServerLevel world, double height) {
        playSound(SoundEvents.ANVIL_LAND, 1.0F, 0.6F);
        playSound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 1.0F, 1.4F);
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            world.sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(angle), getY() + 0.2, getZ() + Math.sin(angle), 0, Math.cos(angle), 0.02, Math.sin(angle), 0.5);
        }
    }

    /** Legs and ears turn to golden dust. */
    @Override
    protected void showAbsorbing() {
        float time = getAbsorbTime(0.0F);
        for (Part part : Part.values()) {
            float joined = (time - part.joinTick) / JOIN_TICKS;
            if (joined < 0 || joined > 1) {
                continue;
            }
            Vec3 place = getPartPosition(part).lerp(position().add(0, getStaffHeight(), 0), joined * joined);
            boolean dust = part.ordinal() >= Part.RIGHT_EAR.ordinal() && part != Part.HORN;
            for (int i = 0; i < (dust ? 3 : 1); i++) {
                level().addParticle(ParticleTypes.WAX_ON, place.x + (random.nextDouble() - 0.5) * 0.6, place.y + 0.3 + (random.nextDouble() - 0.5) * 0.6,
                        place.z + (random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
            }
        }
    }

    /** Golden sparks, so that the horn can be found. */
    @Override
    protected void showWaiting() {
        if (isLying() && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.WAX_ON, getX() + (random.nextDouble() - 0.5) * 0.7, getY() + random.nextDouble() * 2.4, getZ() + (random.nextDouble() - 0.5) * 0.7, 0, 1, 0);
        }
    }

    @Override
    protected Item getAbsorber() {
        return ModItems.Kalkabot_Staff;
    }

    @Override
    protected Item getReward() {
        return ModItems.Miraj_Staff;
    }

    @Override
    protected Component getHint() {
        return Component.translatable("entity.antha.miraj_body.hint");
    }

    @Override
    protected ParticleOptions getEssence() {
        return ParticleTypes.WAX_ON;
    }

    @Override
    protected int getImpactTick() {
        return LAND_TICK;
    }

    @Override
    protected int getFallTicks() {
        return FALL_TICKS;
    }

    @Override
    protected int getChangeTick() {
        return CHANGE_TICK;
    }

    @Override
    protected int getDropTick() {
        return DROP_TICK;
    }

    @Override
    public double getStaffHeight() {
        return STAFF_HEIGHT;
    }

    @Override
    protected double getHalfLength() {
        return 0.5;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        skipToChange();
    }
}
