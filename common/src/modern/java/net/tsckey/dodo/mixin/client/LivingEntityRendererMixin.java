package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.item.client.HeldStaffState;
import net.tsckey.dodo.item.client.StaffTwirl;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void antha$lookAtStaff(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo info) {
        HeldStaffState staff = (HeldStaffState) state;
        staff.antha$setHidden(JathoomScene.hidesBody(entity));
        staff.antha$setEmptyHanded(JathoomScene.isActive() && entity == Minecraft.getInstance().player);
        staff.antha$setSteady(StaffTwirl.getLaunchHand(entity) != null);
        staff.antha$setTwirl(antha$getTwirl(entity, HumanoidArm.RIGHT), antha$getTwirl(entity, HumanoidArm.LEFT));
    }

    @Unique
    private static float antha$getTwirl(LivingEntity entity, HumanoidArm arm) {
        InteractionHand hand = entity.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return entity.getItemInHand(hand).getItem() instanceof AnthaStaff ? StaffTwirl.getAngle(entity, hand, StaffTwirl.getTickDelta()) : 0.0F;
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void antha$hideBody(LivingEntityRenderState state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo info) {
        if (((HeldStaffState) state).antha$isHidden()) {
            info.cancel();
        }
    }

    /** Stops the body's riptide spin for the staff, so the twirl can be seen. Tridents keep theirs. */
    @ModifyConstant(method = "setupRotations", constant = @Constant(floatValue = -75.0F))
    private float antha$keepBodySteady(float degreesPerTick, @Local(argsOnly = true) LivingEntityRenderState state) {
        return ((HeldStaffState) state).antha$isSteady() ? 0.0F : degreesPerTick;
    }
}
