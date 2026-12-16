package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import net.tsckey.dodo.item.client.StaffTwirl;
import net.tsckey.dodo.item.custom.AnthaStaff;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Shadow
    @Final
    private ItemRenderer itemRenderer;

    /** Keeps the normal hold in first person while launching, so the twirl starts and ends in it. */
    @ModifyExpressionValue(method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;isUsingRiptide()Z"))
    private boolean antha$keepNormalHold(boolean usingRiptide, @Local(argsOnly = true) AbstractClientPlayerEntity player) {
        return usingRiptide && StaffTwirl.getLaunchHand(player) == null;
    }

    /** Both first and third person draw held items through here. */
    @WrapMethod(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V")
    private void antha$twirlStaff(LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
                                  MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, Operation<Void> original) {
        Hand hand = (entity.getMainArm() == Arm.LEFT) == leftHanded ? Hand.MAIN_HAND : Hand.OFF_HAND;
        float angle = stack.getItem() instanceof AnthaStaff
                ? StaffTwirl.getAngle(entity, hand, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false)) : 0.0F;
        if (angle == 0.0F) {
            original.call(entity, stack, mode, leftHanded, matrices, vertexConsumers, light);
            return;
        }

        // Turn around the grip: the middle of the model, which its display translation moves off the hand's origin.
        Vector3f grip = itemRenderer.getModel(stack, entity.getWorld(), entity, 0).getTransformation().getTransformation(mode).translation;
        float gripX = leftHanded ? -grip.x() : grip.x();
        matrices.push();
        matrices.translate(gripX, grip.y(), grip.z());
        // Wheels forward beside the player. In first person, forward is the other way around the x axis.
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mode.isFirstPerson() ? -angle : angle));
        matrices.translate(-gripX, -grip.y(), -grip.z());
        original.call(entity, stack, mode, leftHanded, matrices, vertexConsumers, light);
        matrices.pop();
    }
}
