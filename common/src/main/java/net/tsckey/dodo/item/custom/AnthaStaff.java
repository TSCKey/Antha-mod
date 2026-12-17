package net.tsckey.dodo.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.item.ModComponents;

import java.util.List;

public class AnthaStaff extends SwordItem {
    public static final int MIN_CHARGE_TICKS = 10;
    public static final float THROW_SPEED = 2.5F;
    public static final int LAUNCH_TICKS = 20;
    public static final int LAUNCH_COOLDOWN_TICKS = 20;

    private final AnthaStaffStats stats;

    public AnthaStaff(Tier material, AnthaStaffStats stats, Properties settings) {
        super(material, settings);
        this.stats = stats;
    }

    public AnthaStaffStats getStats() {
        return stats;
    }

    public static StaffMode getMode(ItemStack stack) {
        return stack.getOrDefault(ModComponents.STAFF_MODE, StaffMode.THROW);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user.isShiftKeyDown()) {
            if (!world.isClientSide) {
                StaffMode mode = getMode(stack).next();
                stack.set(ModComponents.STAFF_MODE, mode);
                user.displayClientMessage(mode.getDisplayText(), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
        }
        if (isAboutToBreak(stack)) {
            return InteractionResultHolder.fail(stack);
        }
        user.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)
                || getUseDuration(stack, user) - remainingUseTicks < MIN_CHARGE_TICKS
                || isAboutToBreak(stack)) {
            return;
        }

        if (!world.isClientSide) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        }
        if (getMode(stack) == StaffMode.RIPTIDE) {
            launchPlayer(stack, world, player);
        } else if (!world.isClientSide) {
            throwStaff(stack, world, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    private void throwStaff(ItemStack stack, Level world, Player player) {
        AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(world, player, stack);
        staff.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, THROW_SPEED, 1.0F);
        if (player.hasInfiniteMaterials()) {
            staff.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        world.addFreshEntity(staff);
        world.playSound(null, staff, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!player.hasInfiniteMaterials()) {
            player.getInventory().removeItem(stack);
        }
    }

    /** Runs on both sides, because players control their own movement on the client. */
    private void launchPlayer(ItemStack stack, Level world, Player player) {
        Vec3 push = player.getLookAngle().scale(stats.launchStrength());
        player.push(push.x, push.y, push.z);
        player.startAutoSpinAttack(LAUNCH_TICKS, stats.launchDamage(), stack);
        if (player.onGround()) {
            player.move(MoverType.SELF, new Vec3(0.0, 1.2, 0.0));
        }
        player.getCooldowns().addCooldown(this, LAUNCH_COOLDOWN_TICKS);
        world.playSound(null, player, SoundEvents.TRIDENT_RIPTIDE_2.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Like the trident, a staff on its last point of durability can't be thrown or launched. */
    private static boolean isAboutToBreak(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    // Losing durability shouldn't make the staff dip out of view, which would hide the start of the twirl.
    // Each loader has its own hook for that, which is why neither of these can be marked as an override here.

    /** Fabric's hook. */
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return oldStack.getDamageValue() == newStack.getDamageValue();
    }

    /** NeoForge's hook. Follows what Fabric does, so that the staff moves the same on both. */
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !ItemStack.matches(oldStack, newStack)
                && (!ItemStack.isSameItem(oldStack, newStack) || oldStack.getDamageValue() == newStack.getDamageValue());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(getMode(stack).getDisplayText().copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.antha.antha_staff.switch_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
