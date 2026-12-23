package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.tsckey.dodo.item.client.HeldStaffState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Third person. */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {
    @WrapOperation(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void antha$twirlStaff(ItemStackRenderState item, PoseStack matrices, SubmitNodeCollector collector, int light, int overlay, int outline,
                                  Operation<Void> original, @Local(argsOnly = true) ArmedEntityRenderState state, @Local(argsOnly = true) HumanoidArm arm) {
        HeldStaffState holder = (HeldStaffState) state;
        if (holder.antha$isEmptyHanded()) {
            return;
        }
        HeldStaffState.draw(item, holder.antha$getTwirl(arm), arm == HumanoidArm.LEFT, false, matrices,
                () -> original.call(item, matrices, collector, light, overlay, outline));
    }
}
