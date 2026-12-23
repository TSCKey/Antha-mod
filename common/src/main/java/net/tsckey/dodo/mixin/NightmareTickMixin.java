package net.tsckey.dodo.mixin;

import net.minecraft.server.MinecraftServer;
import net.tsckey.dodo.iram.Nightmares;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public abstract class NightmareTickMixin {
    // After all worlds, so that nobody is moved while a world still goes through its players.
    @Inject(method = "tickChildren", at = @At("TAIL"))
    private void antha$tickNightmares(BooleanSupplier hasTime, CallbackInfo info) {
        Nightmares.tick((MinecraftServer) (Object) this);
    }
}
