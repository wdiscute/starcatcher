package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Nullable;

public class TackleBoxItemHandler extends SidedInvWrapper
{
    TackleBoxContainer container;

    public TackleBoxItemHandler(TackleBoxContainer container, @Nullable Direction side)
    {
        super(container, side);
        this.container = container;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack)
    {
        super.setStackInSlot(slot, stack);
        container.updateFishSlot();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
    {
        //move the fish in the fish slot to the infinite storage to fit the new one
        if (getSlot(container, slot, side) == TackleBoxContainer.FISH_SLOT
            && stack.is(SCTags.STORABLE_FISHES)
            && container.isBlocking(stack)
            && container.fishes.size() < SCConfig.MAX_TACKLE_BOX_FISH_STORAGE.get())
        {
            if (simulate) return ItemStack.EMPTY;
            container.storeIfBlocking(stack);
        }

        ItemStack remainder = super.insertItem(slot, stack, simulate);
        if (!simulate)
            container.updateFishSlot();
        return remainder;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate)
    {
        ItemStack stack = super.extractItem(slot, amount, simulate);
        if (!simulate)
            container.updateFishSlot();
        return stack;
    }
}
