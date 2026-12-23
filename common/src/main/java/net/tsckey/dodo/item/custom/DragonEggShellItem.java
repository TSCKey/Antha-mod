package net.tsckey.dodo.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** There is only one dragon egg in a world, so its shell says how to fill it again. */
public class DragonEggShellItem extends Item {
    public DragonEggShellItem(Properties settings) {
        super(settings);
    }

    @Override
    public void appendHoverText(ItemStack stack, /*? if >=1.21 {*/TooltipContext context/*?} else {*//*Level world*//*?}*/, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("item.antha.dragon_egg_shell.refill").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.antha.dragon_egg_shell.breath").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("item.antha.dragon_egg_shell.head").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
