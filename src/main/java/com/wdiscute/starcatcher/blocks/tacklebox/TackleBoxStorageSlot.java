package com.wdiscute.starcatcher.blocks.tacklebox;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TackleBoxStorageSlot extends Slot
{
    public TackleBoxStorageSlot(Container container, int slot, int x, int y)
    {
        super(container, slot, x, y, Section.CONTAINER);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return TackleBoxContainer.canStore(stack);
    }

    @Override
    public void set(ItemStack stack)
    {
        super.set(stack);
        if(container instanceof TackleBoxContainer tbc)
            tbc.updateFishSlot();
    }
}
