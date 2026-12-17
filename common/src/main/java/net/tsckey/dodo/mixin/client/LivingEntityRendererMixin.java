package net.tsckey.dodo.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.item.client.StaffTwirl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    /** Stops the body's riptide spin for the staff, so the twirl can be seen. Tridents keep theirs. */
    @ModifyConstant(method = "setupRotations", constant = @Constant(floatValue = -75.0F))
    private float antha$keepBodySteady(float degreesPerTick, @Local(argsOnly = true) LivingEntity entity) {
        return StaffTwirl.getLaunchHand(entity) != null ? 0.0F : degreesPerTick;
    }
}
