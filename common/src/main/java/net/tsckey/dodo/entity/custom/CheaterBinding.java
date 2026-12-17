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

/**
 * Holds a creative player on the ground. Nothing here is saved with the player, so leaving the game while bound
 * can't leave them stuck.
 */
class CheaterBinding {
    private static final AttributeModifier STOP = new AttributeModifier(Antha.id("cheater_binding"),
            -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<Holder<Attribute>> STOPPED =
            List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH);

    private final ServerPlayer player;
    private final Vec3 pos;

    CheaterBinding(ServerPlayer player, Vec3 pos) {
        this.player = player;
        this.pos = pos;
        player.stopFallFlying();
        for (Holder<Attribute> attribute : STOPPED) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null && !instance.hasModifier(STOP.id())) {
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
        for (Holder<Attribute> attribute : STOPPED) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(STOP.id());
            }
        }
    }
}
