package net.tsckey.dodo.entity.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.network.TitleCard;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** The rules of the Slain's fight. He waits in chains before it, and goes back to them if nobody is left. */
public class SlayedFight extends AnthaFight {
    private static final double DISCOVERY_DISTANCE = 20.0;
    private static final double LEASH = 24.0;

    private final SlayedEntity slayed;
    private final Set<UUID> discoverers = new HashSet<>();
    private boolean chained = true;

    SlayedFight(SlayedEntity slayed) {
        super(slayed, "bossbar.antha.slayed");
        this.slayed = slayed;
    }

    @Override
    void tick(ServerLevel world) {
        if (getHome() == null) {
            // Spawned with a command: his arena is wherever he is.
            claim(world, slayed.blockPosition().below());
        }
        if (chained) {
            tickChained(world);
        } else if (world.getDifficulty() == Difficulty.PEACEFUL) {
            reset(world);
        } else {
            super.tick(world);
        }
    }

    private void tickChained(ServerLevel world) {
        if (slayed.getAction() != AnthaAction.CHAINED) {
            slayed.setAction(AnthaAction.CHAINED);
        }
        if (slayed.tickCount % 20 != 0) {
            return;
        }
        for (ServerPlayer player : world.getPlayers(player -> !player.isSpectator() && player.closerThan(slayed, DISCOVERY_DISTANCE))) {
            if (discoverers.add(player.getUUID())) {
                player.sendSystemMessage(Component.translatable("entity.antha.slayed.discovered").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
        }
    }

    public boolean isChained() {
        return chained;
    }

    /** Starts the fight. He breaks his chains first (see SlayedWakeGoal). */
    public void wake(ServerLevel world) {
        chained = false;
        startEntrance(world);
    }

    /** He can't be hurt in his chains, nor while he breaks them. */
    @Override
    public boolean isEntering() {
        return chained || super.isEntering();
    }

    public boolean isWaking() {
        return !chained && super.isEntering();
    }

    @Override
    public boolean canCharge() {
        return true;
    }

    @Override
    protected void tickPowers(ServerLevel world) {
        tickGoats(world);
    }

    @Override
    protected void showRoar(ServerLevel world) {
        Vec3 pos = slayed.position();
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            world.sendParticles(getPhase() == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME,
                    pos.x + Math.cos(angle), pos.y + 0.3, pos.z + Math.sin(angle), 0, Math.cos(angle), 0.05, Math.sin(angle), 0.4);
        }
    }

    @Override
    protected EntityType<? extends AnthaGoatEntity> getGoatType() {
        return ModEntities.DEVIL_GOAT;
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return switch (getPhase()) {
            case 1 -> BossEvent.BossBarColor.RED;
            case 2 -> BossEvent.BossBarColor.PURPLE;
            default -> BossEvent.BossBarColor.BLUE;
        };
    }

    @Override
    protected TitleCard getTitleCard() {
        return TitleCard.SLAIN;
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
        chained = true;
        slayed.setTarget(null);
        slayed.setFlying(false);
        slayed.setDeltaMovement(Vec3.ZERO);
        slayed.setHealth(slayed.getMaxHealth());
        slayed.clearFire();
        slayed.removeAllEffects();
        puff(world);
        Vec3 place = getDeck();
        slayed.teleportTo(place.x, place.y, place.z);
        slayed.turnTowards(place.add(0, 0, 1));
        slayed.setAction(AnthaAction.CHAINED);
        slayed.playSound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
    }

    @Override
    CompoundTag toNbt() {
        CompoundTag nbt = super.toNbt();
        nbt.putBoolean("Chained", chained);
        ListTag list = new ListTag();
        discoverers.forEach(player -> list.add(NbtUtils.createUUID(player)));
        nbt.put("Discoverers", list);
        return nbt;
    }

    @Override
    void readNbt(CompoundTag nbt) {
        super.readNbt(nbt);
        chained = nbt.getBoolean("Chained");
        discoverers.clear();
        nbt.getList("Discoverers", Tag.TAG_INT_ARRAY).forEach(player -> discoverers.add(NbtUtils.loadUUID(player)));
    }
}
