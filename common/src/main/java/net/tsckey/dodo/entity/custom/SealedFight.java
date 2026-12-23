package net.tsckey.dodo.entity.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** The fight of a boss who sleeps on his seal until he is woken, and goes back to it if nobody is left. */
public abstract class SealedFight extends AnthaFight {
    private static final double DISCOVERY_DISTANCE = 20.0;
    private static final double LEASH = 24.0;

    private final SealedBossEntity boss;
    private final Set<UUID> discoverers = new HashSet<>();
    private boolean asleep = true;

    SealedFight(SealedBossEntity boss, String name) {
        super(boss, name);
        this.boss = boss;
    }

    @Override
    void tick(ServerLevel world) {
        if (getHome() == null) {
            // Spawned with a command: his arena is wherever he is.
            claim(world, boss.blockPosition().below());
        }
        if (asleep) {
            tickAsleep(world);
        } else if (world.getDifficulty() == Difficulty.PEACEFUL) {
            reset(world);
        } else {
            super.tick(world);
        }
    }

    private void tickAsleep(ServerLevel world) {
        if (boss.getAction() != getSleepAction()) {
            boss.setAction(getSleepAction());
        }
        if (boss.tickCount % 20 != 0) {
            return;
        }
        for (ServerPlayer player : world.getPlayers(player -> !player.isSpectator() && player.closerThan(boss, DISCOVERY_DISTANCE))) {
            if (discoverers.add(player.getUUID())) {
                player.sendSystemMessage(getDiscovery().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
        }
    }

    public boolean isAsleep() {
        return asleep;
    }

    /** What he does while he waits. */
    protected abstract AnthaAction getSleepAction();

    protected abstract SoundEvent getSleepSound();

    /** What players read when they find him. */
    protected abstract MutableComponent getDiscovery();

    /** Starts the fight. A goal shows him waking up first. */
    public void wake(ServerLevel world) {
        asleep = false;
        startEntrance(world);
    }

    /** He can't be hurt while he sleeps or wakes up. */
    @Override
    public boolean isEntering() {
        return asleep || super.isEntering();
    }

    public boolean isWaking() {
        return !asleep && super.isEntering();
    }

    @Override
    protected double getLeash() {
        return LEASH;
    }

    @Override
    protected BlockPos findLanding(ServerLevel world, BlockPos seal) {
        return seal.above();
    }

    @Override
    protected void reset(ServerLevel world) {
        end();
        restart();
        asleep = true;
        boss.setTarget(null);
        boss.setFlying(false);
        boss.setDeltaMovement(Vec3.ZERO);
        boss.setHealth(boss.getMaxHealth());
        boss.clearFire();
        boss.removeAllEffects();
        puff(world);
        Vec3 place = getDeck();
        boss.teleportTo(place.x, place.y, place.z);
        boss.turnTowards(place.add(0, 0, 1));
        boss.setAction(getSleepAction());
        boss.playSound(getSleepSound(), 2.0F, 0.6F);
    }

    @Override
    CompoundTag toNbt() {
        CompoundTag nbt = super.toNbt();
        // Named after the Slain, who came first.
        nbt.putBoolean("Chained", asleep);
        ListTag list = new ListTag();
        discoverers.forEach(player -> list.add(new IntArrayTag(UUIDUtil.uuidToIntArray(player))));
        nbt.put("Discoverers", list);
        return nbt;
    }

    @Override
    void readNbt(CompoundTag nbt) {
        super.readNbt(nbt);
        asleep = nbt.getBoolean("Chained");
        discoverers.clear();
        nbt.getList("Discoverers", Tag.TAG_INT_ARRAY).forEach(player -> discoverers.add(UUIDUtil.uuidFromIntArray(((IntArrayTag) player).getAsIntArray())));
    }
}
