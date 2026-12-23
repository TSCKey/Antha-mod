package net.tsckey.dodo.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.iram.Iram;
import net.tsckey.dodo.iram.Nightmares;
import net.tsckey.dodo.item.ModItems;

import java.util.List;

/**
 * The way out of Iram if nobody has a staff that could take it along. It only exists there: anywhere else it is gone at once,
 * whether someone carries it or it lies around (see HeartItemEntityMixin).
 */
public class HeartOfIramItem extends Item {
    public HeartOfIramItem(Properties settings) {
        super(settings);
    }

    /** Leaves one floating at this place. */
    public static ItemEntity leave(ServerLevel world, Vec3 place) {
        ItemEntity heart = new ItemEntity(world, place.x, place.y, place.z, new ItemStack(ModItems.Heart_Of_Iram), 0, 0, 0);
        heart.setNoGravity(true);
        heart.setGlowingTag(true);
        heart.setPickUpDelay(30);
        world.addFreshEntity(heart);
        return heart;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack heart = user.getItemInHand(hand);
        if (!Iram.is(world)) {
            return InteractionResultHolder.fail(heart);
        }
        if (user instanceof ServerPlayer player && !Nightmares.leaveIram(player)) {
            return InteractionResultHolder.fail(heart);
        }
        return InteractionResultHolder.sidedSuccess(user.getItemInHand(hand), world.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack stack, /*? if >=26.1 {*//*net.minecraft.server.level.ServerLevel world, Entity holder, net.minecraft.world.entity.EquipmentSlot slot*//*?} else {*/Level world, Entity holder, int slot, boolean selected/*?}*/) {
        if (!world.isClientSide() && !Iram.is(world)) {
            stack.setCount(0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, /*? if >=1.21 {*/TooltipContext context/*?} else {*//*Level world*//*?}*/, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("item.antha.heart_of_iram.hint").withStyle(ChatFormatting.GRAY));
    }
}
