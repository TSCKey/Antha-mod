package net.tsckey.dodo.item.custom;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.tsckey.dodo.item.ModItems;

public enum AnthaToolMaterial implements ToolMaterial {
    BASIC(367, 10.0F, 15);

    private final int durability;
    private final float attackDamage;
    private final int enchantability;

    AnthaToolMaterial(int durability, float attackDamage, int enchantability) {
        this.durability = durability;
        this.attackDamage = attackDamage;
        this.enchantability = enchantability;
    }

    @Override
    public int getDurability() {
        return durability;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return 1.0F;
    }

    /** Added to the player's base damage of 1. */
    @Override
    public float getAttackDamage() {
        return attackDamage;
    }

    @Override
    public TagKey<Block> getInverseTag() {
        return BlockTags.INCORRECT_FOR_WOODEN_TOOL;
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(ModItems.Antha_Head);
    }
}
