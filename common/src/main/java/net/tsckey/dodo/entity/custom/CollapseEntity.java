package net.tsckey.dodo.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;

/**
 * The ending: a staff hangs in the air, and Iram spirals into it, or into its own heart if nobody has a staff. Only a picture,
 * which clients draw (see CollapseScene). The real staff was upgraded in its owner's inventory before this started, so nothing
 * can be lost on the way.
 */
public class CollapseEntity extends Entity {
    /** The staff leaves the hand. */
    public static final int RISE_TICKS = 24;
    /** The first piece of the world comes loose, and the last. */
    public static final int FIRST_PIECE = 22;
    public static final int LAST_PIECE = 88;
    /** How long a piece is on its way. */
    public static final int FLIGHT_TICKS = 34;
    public static final int CHANGE_TICK = 126;
    public static final int FADE_TICK = 153;
    public static final int END = 169;
    /** From the floor to the middle of the staff. */
    public static final double STAFF_HEIGHT = 2.0;
    /** From its owner's feet. */
    private static final double DISTANCE = 3.2;
    private static final double HAND_HEIGHT = 1.1;

    /** The staff or the heart, as it looks right now. */
    private static final EntityDataAccessor<ItemStack> CENTER = SynchedEntityData.defineId(CollapseEntity.class, EntityDataSerializers.ITEM_STACK);

    public CollapseEntity(EntityType<? extends CollapseEntity> type, Level world) {
        super(type, world);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Upgrades the staff in this slot, and shows how. */
    public static CollapseEntity start(ServerPlayer owner, int slot) {
        ItemStack staff = owner.getInventory().getItem(slot);
        CollapseEntity collapse = start(owner, staff.copy());
        owner.getInventory().setItem(slot, AnthaStaff.upgrade(staff, ModItems.Nasnas_Staff));
        return collapse;
    }

    /** In front of this player. */
    public static CollapseEntity start(ServerPlayer owner, ItemStack center) {
        ServerLevel world = owner.serverLevel();
        CollapseEntity collapse = new CollapseEntity(ModEntities.COLLAPSE, world);
        collapse.entityData.set(CENTER, center);
        Vec3 place = findPlace(world, owner);
        collapse.moveTo(place.x, place.y, place.z, owner.getYRot(), 0.0F);
        world.addFreshEntity(collapse);
        collapse.playSound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.5F);
        return collapse;
    }

    /** Which slot of someone's inventory holds a staff that Iram can go into, or -1. */
    public static int findStaff(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.Miraj_Staff)) {
                return slot;
            }
        }
        return -1;
    }

    /** In front of its owner, or wherever there is room beside them. */
    private static Vec3 findPlace(ServerLevel world, ServerPlayer owner) {
        for (int turn : new int[]{0, 30, -30, 60, -60, 90, -90, 135, -135, 180}) {
            Vec3 place = owner.position().add(Vec3.directionFromRotation(0, owner.getYRot() + turn).scale(DISTANCE));
            AABB room = new AABB(place, place).inflate(0.4, 0, 0.4).expandTowards(0, STAFF_HEIGHT + 1.4, 0).move(0, 0.05, 0);
            if (world.noCollision(room)) {
                return place;
            }
        }
        return owner.position().add(Vec3.directionFromRotation(0, owner.getYRot()).scale(DISTANCE * 0.5));
    }

    //? if >=1.21 {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CENTER, ItemStack.EMPTY);
    }
    //?} else {
    /*@Override
    protected void defineSynchedData() {
        entityData.define(CENTER, ItemStack.EMPTY);
    }
    *///?}

    /** Nothing once the heart is gone. */
    public ItemStack getCenter() {
        return entityData.get(CENTER);
    }

    /** The middle of the staff, from this entity's own position. */
    public Vec3 getStaffOffset(float tickDelta) {
        float risen = (tickCount + tickDelta) / RISE_TICKS;
        float progress = Mth.clamp(risen, 0.0F, 1.0F);
        progress = progress * progress * (3.0F - 2.0F * progress);
        Vec3 hand = Vec3.directionFromRotation(0, getYRot()).scale(-DISTANCE).add(0, HAND_HEIGHT, 0);
        return hand.lerp(new Vec3(0, STAFF_HEIGHT, 0), progress);
    }

    public boolean isOver() {
        return tickCount >= END;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world)) {
            return;
        }
        if (tickCount == CHANGE_TICK) {
            // Iram is gone, and its heart with it.
            entityData.set(CENTER, getCenter().is(ModItems.Miraj_Staff) ? AnthaStaff.upgrade(getCenter(), ModItems.Nasnas_Staff) : ItemStack.EMPTY);
            Vec3 middle = position().add(0, STAFF_HEIGHT, 0);
            world.sendParticles(ParticleTypes.FLASH, middle.x, middle.y, middle.z, 1, 0, 0, 0, 0);
            playSound(SoundEvents.TOTEM_USE, 1.0F, 0.5F);
            playSound(SoundEvents.GENERIC_EXPLODE/*? if >=1.21 {*/.value()/*?}*/, 1.5F, 0.5F);
        } else if (tickCount >= FIRST_PIECE && tickCount < CHANGE_TICK - 6) {
            float progress = (tickCount - FIRST_PIECE) / (float) (CHANGE_TICK - FIRST_PIECE);
            if (tickCount % 5 == 0) {
                // Higher and higher while the world gets smaller.
                playSound(SoundEvents.DEEPSLATE_BREAK, 2.0F, 0.5F + 0.4F * progress);
                playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.2F, 0.5F + 0.7F * progress);
            }
            if (tickCount % 22 == 0) {
                playSound(SoundEvents.WARDEN_DIG, 1.5F, 0.5F + 0.3F * progress);
            }
        }
    }

    //? if >=26.1 {
    /*@Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        return false;
    }
    *///?} else {
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }
    //?}

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }
}
