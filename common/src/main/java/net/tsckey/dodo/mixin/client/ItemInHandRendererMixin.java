package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.item.client.StaffTwirl;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Shadow
    @Final
    private ItemRenderer itemRenderer;

    /** Keeps the normal hold in first person while launching, so the twirl starts and ends in it. */
    @ModifyExpressionValue(method = "renderArmWithItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isAutoSpinAttack()Z"))
    private boolean antha$keepNormalHold(boolean usingRiptide, @Local(argsOnly = true) AbstractClientPlayer player) {
        return usingRiptide && StaffTwirl.getLaunchHand(player) == null;
    }

    /** Nobody sees their own hands while al-jathoom has them. */
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void antha$hideHands(float tickDelta, PoseStack matrices, MultiBufferSource.BufferSource vertexConsumers, LocalPlayer player, int light, CallbackInfo info) {
        if (JathoomScene.isActive()) {
            info.cancel();
        }
    }

    /** Both first and third person draw held items through here. */
    @WrapMethod(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V")
    private void antha$twirlStaff(LivingEntity entity, ItemStack stack, ItemDisplayContext mode, boolean leftHanded,
                                  PoseStack matrices, MultiBufferSource vertexConsumers, int light, Operation<Void> original) {
        if (JathoomScene.isActive() && entity == Minecraft.getInstance().player) {
            // Their body lies in front of the camera, and what it holds would be in the way.
            return;
        }
        InteractionHand hand = (entity.getMainArm() == HumanoidArm.LEFT) == leftHanded ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        float angle = stack.getItem() instanceof AnthaStaff
                ? StaffTwirl.getAngle(entity, hand, StaffTwirl.getTickDelta()) : 0.0F;
        if (angle == 0.0F) {
            original.call(entity, stack, mode, leftHanded, matrices, vertexConsumers, light);
            return;
        }

        // Turn around the grip: the middle of the model, which its display translation moves off the hand's origin.
        Vector3f grip = itemRenderer.getModel(stack, entity.level(), entity, 0).getTransforms().getTransform(mode).translation;
        float gripX = leftHanded ? -grip.x() : grip.x();
        matrices.pushPose();
        matrices.translate(gripX, grip.y(), grip.z());
        // Wheels forward beside the player. In first person, forward is the other way around the x axis.
        matrices.mulPose(Axis.XP.rotationDegrees(mode.firstPerson() ? -angle : angle));
        matrices.translate(-gripX, -grip.y(), -grip.z());
        original.call(entity, stack, mode, leftHanded, matrices, vertexConsumers, light);
        matrices.popPose();
    }
}
