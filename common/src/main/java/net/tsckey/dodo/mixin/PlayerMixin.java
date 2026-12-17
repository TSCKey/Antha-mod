package net.tsckey.dodo.mixin;

//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.item.custom.StaffLauncher;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Lets a launch deal its own damage with the staff itself. This game would use whatever is in the main hand.
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements StaffLauncher {
    @Unique
    @Nullable
    private ItemStack antha$staff;
    @Unique
    private float antha$damage;

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level world) {
        super(type, world);
    }

    @Override
    public void antha$setLaunch(ItemStack staff, float damage) {
        antha$staff = staff;
        antha$damage = damage;
    }

    @Nullable
    @Override
    public ItemStack antha$getLaunchedStaff() {
        return isAutoSpinAttack() ? antha$staff : null;
    }

    // Any other spin attack, such as a trident's.
    @Inject(method = "startAutoSpinAttack", at = @At("HEAD"))
    private void antha$forgetLaunch(int ticks, CallbackInfo info) {
        antha$staff = null;
    }

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getAttributeValue(Lnet/minecraft/world/entity/ai/attributes/Attribute;)D"))
    private double antha$launchDamage(double damage) {
        return antha$getLaunchedStaff() != null ? antha$damage : damage;
    }

    @ModifyExpressionValue(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack antha$launchWeapon(ItemStack held) {
        ItemStack staff = antha$getLaunchedStaff();
        return staff != null ? staff : held;
    }

    // The game empties the main hand once its weapon breaks, which isn't where a staff in the other hand is.
    @WrapOperation(method = "attack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setItemInHand(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;)V"))
    private void antha$keepMainHand(Player player, InteractionHand hand, ItemStack stack, Operation<Void> original) {
        if (antha$getLaunchedStaff() == null || getItemInHand(hand).isEmpty()) {
            original.call(player, hand, stack);
        }
    }
}
*///?}
