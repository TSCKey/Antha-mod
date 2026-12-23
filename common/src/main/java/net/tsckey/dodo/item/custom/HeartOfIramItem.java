package net.tsckey.dodo.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
 * What the Nasnas leaves behind, and the only way out of Iram: whoever uses it makes Iram go into a staff, or into the heart itself
 * if nobody has one. It is gone after that, and nothing else can destroy it (see HeartItemEntityMixin).
 */
public class HeartOfIramItem extends Item {
    public HeartOfIramItem(Properties settings) {
        super(settings);
    }

    /** Leaves one floating at this place. Nobody has to fetch it: Nightmare brings it to them. */
    public static ItemEntity leave(ServerLevel world, Vec3 place) {
        ItemEntity heart = new ItemEntity(world, place.x, place.y, place.z, new ItemStack(ModItems.Heart_Of_Iram), 0, 0, 0);
        heart.setNoGravity(true);
        heart.setGlowingTag(true);
        heart.setNeverPickUp();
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
    public void appendHoverText(ItemStack stack, /*? if >=1.21 {*/TooltipContext context/*?} else {*//*Level world*//*?}*/, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("item.antha.heart_of_iram.hint").withStyle(ChatFormatting.GRAY));
    }
}
