package net.tsckey.dodo.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.item.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Heart of Iram waits for ever in Iram, and exists nowhere else. */
@Mixin(ItemEntity.class)
public abstract class HeartItemEntityMixin extends Entity {
    private HeartItemEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract void setUnlimitedLifetime();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void antha$keepHeart(CallbackInfo info) {
        if (!getItem().is(ModItems.Heart_Of_Iram)) {
            return;
        }
        if (Iram.is(level())) {
            setUnlimitedLifetime();
        } else if (!level().isClientSide()) {
            discard();
            info.cancel();
        }
    }
}
