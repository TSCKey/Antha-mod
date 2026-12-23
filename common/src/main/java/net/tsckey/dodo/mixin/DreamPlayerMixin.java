package net.tsckey.dodo.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.tsckey.dodo.platform.SaveData;
*///?}
import net.tsckey.dodo.iram.Dream;
import net.tsckey.dodo.iram.Nightmares;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class DreamPlayerMixin implements Dream.Dreamer {
    @Unique
    private static final String ANTHA_KEY = "AnthaDream";
    @Unique
    private final Dream antha$dream = new Dream();

    @Override
    public Dream antha$getDream() {
        return antha$dream;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    //? if >=26.1 {
    /*private void antha$saveDream(ValueOutput output, CallbackInfo info) {
        CompoundTag nbt = SaveData.of(output);
    *///?} else {
    private void antha$saveDream(CompoundTag nbt, CallbackInfo info) {
    //?}
        nbt.put(ANTHA_KEY, antha$dream.toNbt());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    //? if >=26.1 {
    /*private void antha$readDream(ValueInput input, CallbackInfo info) {
        CompoundTag nbt = SaveData.of(input);
    *///?} else {
    private void antha$readDream(CompoundTag nbt, CallbackInfo info) {
    //?}
        antha$dream.readNbt(nbt.getCompound(ANTHA_KEY));
    }

    // Dread survives a death.
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void antha$keepDream(ServerPlayer old, boolean alive, CallbackInfo info) {
        antha$dream.copyFrom(old);
    }

    // Dying in Iram was only a nightmare. Totems have already had their chance here.
    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void antha$wakeUp(DamageSource source, CallbackInfo info) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (Nightmares.survives(player)) {
            info.cancel();
        } else {
            antha$dream.rememberDread(player);
        }
    }

    @Inject(method = /*? if >=26.1 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, at = @At("HEAD"), cancellable = true)
    private void antha$protect(/*? if >=26.1 {*//*ServerLevel world, *//*?}*/DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (Nightmares.protects((ServerPlayer) (Object) this)) {
            info.setReturnValue(false);
        }
    }

    // Sleep paralysis.
    @Inject(method = "stopSleepInBed", at = @At("HEAD"), cancellable = true)
    private void antha$stayInBed(boolean immediately, boolean updateList, CallbackInfo info) {
        if (Dream.isHeld((ServerPlayer) (Object) this)) {
            info.cancel();
        }
    }
}
