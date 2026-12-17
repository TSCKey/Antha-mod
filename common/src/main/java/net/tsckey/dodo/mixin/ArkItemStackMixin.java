package net.tsckey.dodo.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.world.StructureProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ArkItemStackMixin {
    // Placing blocks, lighting fires and everything else items do to a block. Using the block itself still works.
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void antha$keepArk(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
        Player player = context.getPlayer();
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player != null && (StructureProtection.stops(player, world, pos) || StructureProtection.stops(player, world, pos.relative(context.getClickedFace())))) {
            // The player's game already took the block out of their hand.
            player.containerMenu.sendAllDataToRemote();
            info.setReturnValue(InteractionResult.FAIL);
        }
    }
}
