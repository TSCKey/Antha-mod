package net.tsckey.dodo.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.item.ModComponents;

import java.util.List;

public class AnthaStaff extends SwordItem {
    public static final int MIN_CHARGE_TICKS = 10;
    public static final float THROW_SPEED = 2.5F;
    public static final int LAUNCH_TICKS = 20;
    public static final int LAUNCH_COOLDOWN_TICKS = 20;

    private final AnthaStaffStats stats;

    public AnthaStaff(ToolMaterial material, AnthaStaffStats stats, Settings settings) {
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
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            if (!world.isClient) {
                StaffMode mode = getMode(stack).next();
                stack.set(ModComponents.STAFF_MODE, mode);
                user.sendMessage(mode.getDisplayText(), true);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
        if (isAboutToBreak(stack)) {
            return TypedActionResult.fail(stack);
        }
        user.setCurrentHand(hand);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)
                || getMaxUseTime(stack, user) - remainingUseTicks < MIN_CHARGE_TICKS
                || isAboutToBreak(stack)) {
            return;
        }

        if (!world.isClient) {
            stack.damage(1, player, LivingEntity.getSlotForHand(player.getActiveHand()));
        }
        if (getMode(stack) == StaffMode.RIPTIDE) {
            launchPlayer(stack, world, player);
        } else if (!world.isClient) {
            throwStaff(stack, world, player);
        }
        player.incrementStat(Stats.USED.getOrCreateStat(this));
    }

    private void throwStaff(ItemStack stack, World world, PlayerEntity player) {
        AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(world, player, stack);
        staff.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, THROW_SPEED, 1.0F);
        if (player.isInCreativeMode()) {
            staff.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;
        }
        world.spawnEntity(staff);
        world.playSoundFromEntity(null, staff, SoundEvents.ITEM_TRIDENT_THROW.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        if (!player.isInCreativeMode()) {
            player.getInventory().removeOne(stack);
        }
    }

    /** Runs on both sides, because players control their own movement on the client. */
    private void launchPlayer(ItemStack stack, World world, PlayerEntity player) {
        Vec3d push = player.getRotationVector().multiply(stats.launchStrength());
        player.addVelocity(push.x, push.y, push.z);
        player.useRiptide(LAUNCH_TICKS, stats.launchDamage(), stack);
        if (player.isOnGround()) {
            player.move(MovementType.SELF, new Vec3d(0.0, 1.2, 0.0));
        }
        player.getItemCooldownManager().set(this, LAUNCH_COOLDOWN_TICKS);
        world.playSoundFromEntity(null, player, SoundEvents.ITEM_TRIDENT_RIPTIDE_2.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
    }

    /** Like the trident, a staff on its last point of durability can't be thrown or launched. */
    private static boolean isAboutToBreak(ItemStack stack) {
        return stack.isDamageable() && stack.getDamage() >= stack.getMaxDamage() - 1;
    }

    /** Losing durability shouldn't make the staff dip out of view, which would hide the start of the twirl. */
    @Override
    public boolean allowComponentsUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
        return oldStack.getDamage() == newStack.getDamage();
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.SPEAR;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(getMode(stack).getDisplayText().copy().formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("item.antha.antha_staff.switch_hint").formatted(Formatting.DARK_GRAY));
    }
}
