package com.wdiscute.starcatcher.registry.items;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class HatItem extends BlockItem implements Equipable
{
    public HatItem(Block block)
    {
        super(block, new Properties()
                .stacksTo(1)
        );
    }

    @Override
    public @NotNull EquipmentSlot getEquipmentSlot()
    {
        return EquipmentSlot.HEAD;
    }

    @Override
    public boolean isEnchantable(ItemStack stack)
    {
        return true;
    }

    //same as leather
    @Override
    public int getEnchantmentValue()
    {
        return 15;
    }

    //helmet enchantments
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment)
    {
        if (enchantment.category == EnchantmentCategory.ARMOR) return true;
        if (enchantment.category == EnchantmentCategory.ARMOR_HEAD) return true;
        if (enchantment.category == EnchantmentCategory.VANISHABLE) return true;

        return super.canApplyAtEnchantingTable(stack, enchantment);
    }
}
