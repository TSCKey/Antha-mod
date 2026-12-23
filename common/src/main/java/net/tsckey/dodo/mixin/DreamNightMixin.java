package net.tsckey.dodo.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.tsckey.dodo.iram.Dream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class DreamNightMixin {
    // The night isn't skipped while al-jathoom is around.
    @Inject(method = "isSleepingLongEnough", at = @At("HEAD"), cancellable = true)
    private void antha$holdNight(CallbackInfoReturnable<Boolean> info) {
        if ((Object) this instanceof ServerPlayer player && Dream.holdsNight(player)) {
            info.setReturnValue(false);
        }
    }
}
