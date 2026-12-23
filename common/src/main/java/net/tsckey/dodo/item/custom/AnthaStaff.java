package net.tsckey.dodo.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if <26.1 {
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
//?}
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.MirajBodyEntity;
//? if >=1.21 {
import net.tsckey.dodo.item.ModComponents;
//?}
import net.tsckey.dodo.item.ModItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AnthaStaff extends /*? if >=26.1 {*//*Item*//*?} else {*/SwordItem/*?}*/ {
    public static final int MIN_CHARGE_TICKS = 10;
    public static final float THROW_SPEED = 2.5F;
    public static final int LAUNCH_TICKS = 20;

    private static final int USE_TICKS = 72000;
    //? if <1.21 {
    /*private static final String MODE_KEY = "StaffMode";
    *///?}

    private final AnthaStaffStats stats;

    public AnthaStaff(/*? if >=26.1 {*//*AnthaToolMaterial*//*?} else {*/Tier/*?}*/ material, AnthaStaffStats stats, Properties settings) {
        //? if >=26.1 {
        /*super(settings);
        *///?} elif >=1.21 {
        super(material, settings);
        //?} else {
        /*super(material, 0, -3.0F, settings);
        *///?}
        this.stats = stats;
    }

    public static AnthaStaffStats getStats(ItemStack stack) {
        return stack.getItem() instanceof AnthaStaff staff ? staff.stats : AnthaStaffStats.BASIC;
    }

    /** The same staff in another tier: its enchantments, damage, name and mode stay. */
    public static ItemStack upgrade(ItemStack staff, Item result) {
        //? if >=1.21 {
        return staff.transmuteCopy(result);
        //?} else {
        /*ItemStack upgraded = new ItemStack(result, staff.getCount());
        upgraded.setTag(staff.getTag() == null ? null : staff.getTag().copy());
        return upgraded;
        *///?}
    }

    /** Also called when a launch hits someone. */
    @Override
    public /*? if >=26.1 {*//*void*//*?} else {*/boolean/*?}*/ hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stats.afflict(target, attacker);
        /*? if >=26.1 {*//**//*?} else {*/return /*?}*/super.hurtEnemy(stack, target, attacker);
    }

    public static StaffMode getMode(ItemStack stack) {
        //? if >=1.21 {
        return stack.getOrDefault(ModComponents.STAFF_MODE, StaffMode.THROW);
        //?} else {
        /*return stack.getTag() == null ? StaffMode.THROW : StaffMode.CODEC.byName(stack.getTag().getString(MODE_KEY), StaffMode.THROW);
        *///?}
    }

    public static void setMode(ItemStack stack, StaffMode mode) {
        //? if >=1.21 {
        stack.set(ModComponents.STAFF_MODE, mode);
        //?} else {
        /*stack.getOrCreateTag().putString(MODE_KEY, mode.getSerializedName());
        *///?}
    }

    static void switchMode(ItemStack stack, Player user) {
        StaffMode mode = getMode(stack).next();
        setMode(stack, mode);
        user.displayClientMessage(mode.getDisplayText(), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user.isShiftKeyDown() && !StaffKeys.of(user).switchKey()) {
            if (!world.isClientSide()) {
                switchMode(stack, user);
            }
            return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
        }
        if (stack.is(ModItems.Kalkabot_Staff)) {
            MirajBodyEntity remains = MirajBodyEntity.findInReach(world, user);
            if (remains != null && remains.absorb(user, hand)) {
                return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide());
            }
        }
        if (isAboutToBreak(stack)) {
            return InteractionResultHolder.fail(stack);
        }
        user.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public /*? if >=26.1 {*//*boolean*//*?} else {*/void/*?}*/ releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)
                || USE_TICKS - remainingUseTicks < MIN_CHARGE_TICKS
                || isAboutToBreak(stack)) {
            return/*? if >=26.1 {*//* false*//*?}*/;
        }

        if (!world.isClientSide()) {
            InteractionHand hand = player.getUsedItemHand();
            //? if >=1.21 {
            stack.hurtAndBreak(1, player, /*? if >=26.1 {*//*hand.asEquipmentSlot()*//*?} else {*/LivingEntity.getSlotForHand(hand)/*?}*/);
            //?} else {
            /*stack.hurtAndBreak(1, player, holder -> holder.broadcastBreakEvent(hand));
            *///?}
        }
        if (getMode(stack) == StaffMode.LAUNCH) {
            launchPlayer(stack, world, player);
        } else {
            StaffDive.end(player);
            if (!world.isClientSide()) {
                throwStaff(stack, world, player);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        //? if >=26.1 {
        /*return true;
        *///?}
    }

    private void throwStaff(ItemStack stack, Level world, Player player) {
        AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(world, player, stack);
        staff.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, THROW_SPEED, 1.0F);
        if (player.getAbilities().instabuild) {
            staff.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        world.addFreshEntity(staff);
        world.playSound(null, staff, SoundEvents.TRIDENT_THROW/*? if >=1.21 {*/.value()/*?}*/, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!player.getAbilities().instabuild) {
            player.getInventory().removeItem(stack);
        }
    }

    /**
     * Runs on both sides, because players control their own movement on the client. Unlike with a trident, it doesn't matter
     * how the player was moving or whether they stood on the ground: every launch carries them equally far.
     */
    private void launchPlayer(ItemStack stack, Level world, Player player) {
        player.setDeltaMovement(player.getLookAngle().scale(stats.launchStrength()));
        //? if >=1.21 {
        player.startAutoSpinAttack(LAUNCH_TICKS, stats.launchDamage(), stack);
        //?} else {
        /*player.startAutoSpinAttack(LAUNCH_TICKS);
        ((StaffLauncher) player).antha$setLaunch(stack, stats.launchDamage());
        *///?}
        player.move(MoverType.SELF, new Vec3(0.0, 1.2, 0.0));
        player.getCooldowns().addCooldown(/*? if >=26.1 {*//*stack*//*?} else {*/this/*?}*/, stats.launchCooldownTicks());
        StaffDive.launched(player, stats);
        world.playSound(null, player, SoundEvents.TRIDENT_RIPTIDE_2/*? if >=1.21 {*/.value()/*?}*/, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    /** Like the trident, a staff on its last point of durability can't be thrown or launched. */
    private static boolean isAboutToBreak(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    // Losing durability shouldn't make the staff dip out of view, which would hide the start of the twirl.
    // Each loader has its own hook for that, which is why neither of these can be marked as an override here.

    /** Fabric's hook. */
    public boolean /*? if >=1.21 {*/allowComponentsUpdateAnimation/*?} else {*//*allowNbtUpdateAnimation*//*?}*/(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return oldStack.getDamageValue() == newStack.getDamageValue();
    }

    /** NeoForge's and Forge's hook. Follows what Fabric does, so that the staff moves the same on both. */
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !ItemStack.matches(oldStack, newStack)
                && (!ItemStack.isSameItem(oldStack, newStack) || oldStack.getDamageValue() == newStack.getDamageValue());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack/*? if >=1.21 {*/, LivingEntity user/*?}*/) {
        return USE_TICKS;
    }

    @Override
    public void appendHoverText(ItemStack stack, /*? if >=1.21 {*/TooltipContext context/*?} else {*//*Level world*//*?}*/, List<Component> tooltip, TooltipFlag type) {
        if (stats.burnSeconds() > 0 || stats.poisonSeconds() > 0 || stats.castsShadow()) {
            tooltip.add(Component.translatable(getDescriptionId() + ".ability").withStyle(ChatFormatting.GOLD));
        }
        StaffKeys keys = StaffKeys.getOwn();
        if (stats.dives()) {
            tooltip.add(getHint("dive_hint", keys.diveKey() ? "key.antha.dive" : null).withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(getMode(stack).getDisplayText().copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(getHint("switch_hint", keys.switchKey() ? "key.antha.switch_mode" : null).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** @param key the key the player has chosen for it, if any */
    private static MutableComponent getHint(String name, @Nullable String key) {
        String text = "item.antha.antha_staff." + name;
        return key == null ? Component.translatable(text) : Component.translatable(text + ".key", Component.keybind(key));
    }
}
