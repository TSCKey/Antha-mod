package net.tsckey.dodo.mixin;

import net.minecraft.world.entity.player.Player;
import net.tsckey.dodo.item.custom.StaffDive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The staff can leave the player in the middle of a dive, so it can't be the one to notice. */
@Mixin(Player.class)
public abstract class StaffDiveMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void antha$dive(CallbackInfo info) {
        StaffDive.tick((Player) (Object) this);
    }

    // Sneaking keeps players from walking off an edge, and newer games would take a diver above the ground for one.
    @Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
    private void antha$diveOverEdges(CallbackInfoReturnable<Boolean> info) {
        if (StaffDive.isDiving((Player) (Object) this)) {
            info.setReturnValue(false);
        }
    }
}
