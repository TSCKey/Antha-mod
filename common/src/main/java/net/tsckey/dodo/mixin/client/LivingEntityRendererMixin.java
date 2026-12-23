package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.iram.client.JathoomScene;
import net.tsckey.dodo.item.client.StaffTwirl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void antha$hideBody(LivingEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo info) {
        if (JathoomScene.hidesBody(entity)) {
            info.cancel();
        }
    }

    /** Stops the body's riptide spin for the staff, so the twirl can be seen. Tridents keep theirs. */
    @ModifyConstant(method = "setupRotations", constant = @Constant(floatValue = -75.0F))
    private float antha$keepBodySteady(float degreesPerTick, @Local(argsOnly = true) LivingEntity entity) {
        return StaffTwirl.getLaunchHand(entity) != null ? 0.0F : degreesPerTick;
    }
}
