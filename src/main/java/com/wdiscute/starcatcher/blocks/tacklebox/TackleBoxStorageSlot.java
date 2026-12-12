package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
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
        //tackle boxes can never go inside tackle boxes, the held one would end up containing itself
        if (stack.is(SCTags.TACKLE_BOXES)) return false;

        return !SCConfig.RESTRICT_TACKLE_BOX_TO_TAG.get() || stack.is(SCTags.PLACEABLE_IN_TACKLE_BOX);
    }

    @Override
    public void set(ItemStack stack)
    {
        super.set(stack);
        if(container instanceof TackleBoxContainer tbc)
            tbc.updateFishSlot();
    }
}
