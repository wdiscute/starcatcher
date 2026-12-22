package com.wdiscute.starcatcher.registry.items;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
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
}
