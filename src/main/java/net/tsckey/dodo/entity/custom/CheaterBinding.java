package net.tsckey.dodo.entity.custom;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.tsckey.dodo.Antha;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Holds a creative player on the ground. Nothing here is saved with the player, so leaving the game while bound
 * can't leave them stuck.
 */
class CheaterBinding {
    private static final EntityAttributeModifier STOP = new EntityAttributeModifier(Identifier.of(Antha.MOD_ID, "cheater_binding"),
            -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final List<RegistryEntry<EntityAttribute>> STOPPED =
            List.of(EntityAttributes.GENERIC_MOVEMENT_SPEED, EntityAttributes.GENERIC_JUMP_STRENGTH);

    private final ServerPlayerEntity player;
    private final Vec3d pos;

    CheaterBinding(ServerPlayerEntity player, Vec3d pos) {
        this.player = player;
        this.pos = pos;
        player.stopFallFlying();
        for (RegistryEntry<EntityAttribute> attribute : STOPPED) {
            EntityAttributeInstance instance = player.getAttributeInstance(attribute);
            if (instance != null && !instance.hasModifier(STOP.id())) {
                instance.addTemporaryModifier(STOP);
            }
        }
        hold();
    }

    boolean isFor(@Nullable ServerPlayerEntity other) {
        return player == other;
    }

    /** Returns false once the player is no longer a cheater to hold: dead, gone, or not in creative. */
    boolean tick(ServerWorld world) {
        if (!player.isAlive() || player.isDisconnected() || player.getServerWorld() != world || !player.isCreative()) {
            return false;
        }
        hold();
        world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.1, pos.z, 4, 0.4, 0.05, 0.4, 0.01);
        return true;
    }

    private void hold() {
        if (player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.sendAbilitiesUpdate();
        }
        if (player.hasVehicle()) {
            player.stopRiding();
        }
        if (player.getPos().squaredDistanceTo(pos) > 0.25) {
            player.requestTeleport(pos.x, pos.y, pos.z);
            player.setVelocity(Vec3d.ZERO);
            player.velocityModified = true;
        }
    }

    void release() {
        for (RegistryEntry<EntityAttribute> attribute : STOPPED) {
            EntityAttributeInstance instance = player.getAttributeInstance(attribute);
            if (instance != null) {
                instance.removeModifier(STOP.id());
            }
        }
    }
}
