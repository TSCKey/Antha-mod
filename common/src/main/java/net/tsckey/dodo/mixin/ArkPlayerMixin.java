package net.tsckey.dodo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class ArkPlayerMixin {
    // Breaking blocks.
    @Inject(method = "blockActionRestricted", at = @At("HEAD"), cancellable = true)
    private void antha$keepArk(Level world, BlockPos pos, GameType mode, CallbackInfoReturnable<Boolean> info) {
        if (StructureProtection.stops((Player) (Object) this, world, pos)) {
            info.setReturnValue(true);
        }
    }

    // Emptying buckets, which place their liquid without being used on a block.
    @Inject(method = "mayUseItemAt", at = @At("HEAD"), cancellable = true)
    private void antha$keepArkDry(BlockPos pos, Direction side, ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        Player player = (Player) (Object) this;
        if (StructureProtection.stops(player, player.level(), pos)) {
            info.setReturnValue(false);
        }
    }
}
