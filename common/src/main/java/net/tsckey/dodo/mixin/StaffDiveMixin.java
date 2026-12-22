package net.tsckey.dodo.mixin;

import net.minecraft.world.entity.player.Player;
import net.tsckey.dodo.item.custom.StaffDive;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The staff can leave the player in the middle of a dive, so it can't be the one to notice. */
@Mixin(Player.class)
public abstract class StaffDiveMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void antha$dive(CallbackInfo info) {
        StaffDive.tick((Player) (Object) this);
    }
}
