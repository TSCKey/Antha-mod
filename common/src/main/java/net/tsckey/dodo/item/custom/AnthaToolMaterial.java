package net.tsckey.dodo.item.custom;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
//? if <26.1 {
import net.minecraft.world.item.Tier;
//?}
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.tsckey.dodo.item.ModItems;

public enum AnthaToolMaterial /*? if <26.1 {*/implements Tier/*?}*/ {
    BASIC(367, 10.0F, 15),
    SLAYED(700, 12.0F, 15),
    KALKABOT(1100, 14.0F, 15),
    MIRAJ(1600, 16.0F, 15),
    NASNAS(2031, 18.0F, 15);

    private final int durability;
    private final float attackDamage;
    private final int enchantability;

    AnthaToolMaterial(int durability, float attackDamage, int enchantability) {
        this.durability = durability;
        this.attackDamage = attackDamage;
        this.enchantability = enchantability;
    }

    //? if >=26.1 {
    /*// The damage is added to the player's base damage of 1. What repairs it is set with the item.
    public net.minecraft.world.item.ToolMaterial asToolMaterial() {
        return new net.minecraft.world.item.ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, durability, 1.0F, attackDamage, enchantability,
                net.minecraft.tags.ItemTags.WOODEN_TOOL_MATERIALS);
    }
    *///?} else {
    @Override
    public int getUses() {
        return durability;
    }

    @Override
    public float getSpeed() {
        return 1.0F;
    }

    /** Added to the player's base damage of 1. */
    @Override
    public float getAttackDamageBonus() {
        return attackDamage;
    }

    //? if >=1.21 {
    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_WOODEN_TOOL;
    }
    //?} else {
    /*@Override
    public int getLevel() {
        return 0;
    }
    *///?}

    @Override
    public int getEnchantmentValue() {
        return enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(ModItems.Antha_Head);
    }
    //?}
}
