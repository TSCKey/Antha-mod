package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.item.client.HeldStaffState;
import net.tsckey.dodo.item.client.StaffTwirl;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** First person. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    /** Keeps the normal hold while launching, so the twirl starts and ends in it. */
    @ModifyExpressionValue(method = "renderArmWithItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isAutoSpinAttack()Z"))
    private boolean antha$keepNormalHold(boolean usingRiptide, @Local(argsOnly = true) AbstractClientPlayer player) {
        return usingRiptide && StaffTwirl.getLaunchHand(player) == null;
    }

    /** Nobody sees their own hands while al-jathoom has them. */
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void antha$hideHands(float tickDelta, PoseStack matrices, SubmitNodeCollector collector, LocalPlayer player, int light, CallbackInfo info) {
        if (JathoomScene.isActive()) {
            info.cancel();
        }
    }

    @WrapOperation(method = "renderItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void antha$twirlStaff(ItemStackRenderState item, PoseStack matrices, SubmitNodeCollector collector, int light, int overlay, int outline,
                                  Operation<Void> original, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) ItemStack stack,
                                  @Local(argsOnly = true) ItemDisplayContext mode) {
        InteractionHand hand = (entity.getMainArm() == HumanoidArm.LEFT) == mode.leftHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        float angle = stack.getItem() instanceof AnthaStaff ? StaffTwirl.getAngle(entity, hand, StaffTwirl.getTickDelta()) : 0.0F;
        HeldStaffState.draw(item, angle, mode.leftHand(), mode.firstPerson(), matrices, () -> original.call(item, matrices, collector, light, overlay, outline));
    }
}
