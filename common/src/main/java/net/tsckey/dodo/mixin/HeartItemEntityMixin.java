package net.tsckey.dodo.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.item.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Heart of Iram never disappears, and nothing can destroy it. */
@Mixin(ItemEntity.class)
public abstract class HeartItemEntityMixin extends Entity {
    private HeartItemEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public abstract void setUnlimitedLifetime();

    @Inject(method = "tick", at = @At("HEAD"))
    private void antha$keepHeart(CallbackInfo info) {
        if (getItem().is(ModItems.Heart_Of_Iram)) {
            setUnlimitedLifetime();
            setInvulnerable(true);
        }
    }
}
