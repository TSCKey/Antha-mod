package net.tsckey.dodo.entity.custom;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import org.jetbrains.annotations.Nullable;

import java.util.List;
//? if <1.21 {
/*import java.util.UUID;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
*///?}

/**
 * Holds a creative player on the ground. Nothing here is saved with the player, so leaving the game while bound
 * can't leave them stuck.
 */
class CheaterBinding {
    //? if >=1.21 {
    private static final AttributeModifier STOP = new AttributeModifier(Antha.id("cheater_binding"),
            -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<Holder<Attribute>> STOPPED =
            List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH);
    //?} else {
    /*private static final AttributeModifier STOP = new AttributeModifier(UUID.fromString("5b0f4d3e-6a53-4c0e-9d5c-1d0f2b7a9e11"),
            "Antha cheater binding", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final List<Attribute> STOPPED = List.of(Attributes.MOVEMENT_SPEED);
    // Players have no jump strength here, but this much Jump Boost wraps around and keeps them down instead.
    private static final int NO_JUMP = 128;
    private static final int NO_JUMP_TICKS = 5;
    *///?}

    private final ServerPlayer player;
    private final Vec3 pos;

    CheaterBinding(ServerPlayer player, Vec3 pos) {
        this.player = player;
        this.pos = pos;
        player.stopFallFlying();
        for (var attribute : STOPPED) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null && !instance.hasModifier(STOP/*? if >=1.21 {*/.id()/*?}*/)) {
                instance.addTransientModifier(STOP);
            }
        }
        hold();
    }

    boolean isFor(@Nullable ServerPlayer other) {
        return player == other;
    }

    /** Returns false once the player is no longer a cheater to hold: dead, gone, or not in creative. */
    boolean tick(ServerLevel world) {
        if (!player.isAlive() || player.hasDisconnected() || player.serverLevel() != world || !player.isCreative()) {
            return false;
        }
        hold();
        world.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.1, pos.z, 4, 0.4, 0.05, 0.4, 0.01);
        return true;
    }

    private void hold() {
        //? if <1.21 {
        /*player.addEffect(new MobEffectInstance(MobEffects.JUMP, NO_JUMP_TICKS, NO_JUMP, false, false, false));
        *///?}
        if (player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        if (player.isPassenger()) {
            player.stopRiding();
        }
        if (player.position().distanceToSqr(pos) > 0.25) {
            player.teleportTo(pos.x, pos.y, pos.z);
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
        }
    }

    void release() {
        for (var attribute : STOPPED) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(STOP/*? if >=1.21 {*/.id()/*?} else {*//*.getId()*//*?}*/);
            }
        }
    }
}
