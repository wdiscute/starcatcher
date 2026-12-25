package com.wdiscute.starcatcher.blocks.tacklebox;

import com.wdiscute.starcatcher.SCTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TackleBoxRodSlot extends Slot
{
    TackleBoxMenu tackleMenu;

    public TackleBoxRodSlot(TackleBoxMenu tackleMenu, Container container, int slot, int x, int y)
    {
        super(container, slot, x, y, Section.CONTAINER);
        this.tackleMenu = tackleMenu;
        tackleMenu.update();
    }

    @Override
    public void onTake(Player player, ItemStack stack)
    {
        if(tackleMenu != null)
            tackleMenu.update();

        super.onTake(player, stack);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return stack.is(SCTags.RODS);
    }

    @Override
    public void setByPlayer(ItemStack newStack, ItemStack oldStack)
    {
        super.setByPlayer(newStack, oldStack);
        tackleMenu.onPlaceRod(newStack);
    }
}
