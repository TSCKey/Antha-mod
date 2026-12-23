package net.tsckey.dodo.item.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.tsckey.dodo.effect.ModEffects;
import net.tsckey.dodo.item.ModItems;

/** Eating it gives Dread and leaves the shell. */
public class CookedDragonEggItem extends Item {
    public static final FoodProperties FOOD = new FoodProperties.Builder().nutrition(8)
            /*? if >=1.21 {*/.saturationModifier(0.8F).alwaysEdible()/*?} else {*//*.saturationMod(0.8F).alwaysEat()*//*?}*/.build();

    public CookedDragonEggItem(Properties settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        ItemStack left = super.finishUsingItem(stack, world, user);
        if (!world.isClientSide()) {
            ModEffects.giveDread(user);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        ItemStack shell = new ItemStack(ModItems.Dragon_Egg_Shell);
        if (left.isEmpty()) {
            return shell;
        }
        if (user instanceof Player player && !player.getAbilities().instabuild && !player.getInventory().add(shell)) {
            player.drop(shell, false);
        }
        return left;
    }
}
