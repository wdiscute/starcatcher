package com.wdiscute.starcatcher.blocks.fishcrate;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class FishCrateStorage
{
    public List<ItemStack> fishes = new ArrayList<>();

    public int count()
    {
        int count = 0;
        for (ItemStack fish : fishes)
            count += fish.getCount();
        return count;
    }

    public boolean has(ItemStack stack, int amount)
    {
        for (ItemStack fish : fishes)
        {
            if (ItemStack.isSameItemSameComponents(fish, stack))
                amount -= fish.getCount();
            if (amount <= 0) return true;
        }

        return false;
    }

    public void add(ItemStack stack, int amount)
    {
        //fill matching stacks
        for (ItemStack fish : fishes)
        {
            if (amount > 0 && ItemStack.isSameItemSameComponents(fish, stack))
            {
                int moved = Math.min(amount, fish.getMaxStackSize() - fish.getCount());
                fish.grow(moved);
                amount -= moved;
            }
        }

        //new stacks with what's left
        while (amount > 0)
        {
            int size = Math.min(amount, stack.getMaxStackSize());
            fishes.add(stack.copyWithCount(size));
            amount -= size;
        }
    }

    //takes from the last matching stack
    public ItemStack take(ItemStack stack, int amount)
    {
        for (int i = fishes.size() - 1; i >= 0; i--)
        {
            ItemStack fish = fishes.get(i);
            if (ItemStack.isSameItemSameComponents(fish, stack))
            {
                ItemStack taken = fish.split(amount);
                if (fish.isEmpty())
                    fishes.remove(i);
                return taken;
            }
        }

        return ItemStack.EMPTY;
    }
}
