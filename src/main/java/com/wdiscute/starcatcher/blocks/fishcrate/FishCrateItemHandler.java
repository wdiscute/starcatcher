package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.SCTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public class FishCrateItemHandler implements IItemHandler
{
    FishCrateBlockEntity be;

    public FishCrateItemHandler(FishCrateBlockEntity be)
    {
        this.be = be;
    }

    //slot 0 is always empty and takes new fish, the others are the stored stacks
    @Override
    public int getSlots()
    {
        return be.storage.fishes.size() + 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot)
    {
        if (slot < 1) return ItemStack.EMPTY;
        if (slot >= getSlots()) return ItemStack.EMPTY;
        return be.storage.fishes.get(slot - 1);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
    {
        if (!isItemValid(slot, stack)) return stack;

        int amount = Math.min(stack.getCount(), be.getFreeSpace());
        if (!simulate)
            be.addFish(stack);

        return stack.copyWithCount(stack.getCount() - amount);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate)
    {
        ItemStack fish = getStackInSlot(slot).copyWithCount(1);
        amount = Math.min(amount, getStackInSlot(slot).getCount());
        if (amount <= 0) return ItemStack.EMPTY;

        //matching fish can be split between stacks
        if (!simulate)
        {
            int taken = 0;
            while (taken < amount)
                taken += be.takeFish(fish, amount - taken).getCount();
        }

        return fish.copyWithCount(amount);
    }

    @Override
    public int getSlotLimit(int slot)
    {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack)
    {
        return slot == 0 && stack.is(SCTags.STORABLE_FISHES);
    }
}
