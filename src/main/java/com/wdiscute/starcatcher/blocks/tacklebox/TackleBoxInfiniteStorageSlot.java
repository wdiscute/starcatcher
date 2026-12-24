package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TackleBoxInfiniteStorageSlot extends Slot
{
    public TackleBoxInfiniteStorageSlot(Container container, int slot, int x, int y)
    {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return stack.is(SCTags.STORABLE_FISHES);
    }

    @Override
    public void onTake(Player player, ItemStack stack)
    {
        super.onTake(player, stack);
        if(container instanceof TackleBoxContainer tbc)
            tbc.updateFishSlot();
    }
}
