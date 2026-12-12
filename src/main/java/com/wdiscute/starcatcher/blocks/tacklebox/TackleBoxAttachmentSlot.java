package com.wdiscute.starcatcher.blocks.tacklebox;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class TackleBoxAttachmentSlot extends Slot
{
    Identifier background;
    TackleBoxMenu tackleMenu;
    TagKey<Item> mayPlaceTag;

    public TackleBoxAttachmentSlot(TackleBoxMenu tackleMenu, TagKey<Item> mayPlaceTag, Container container, int slot, int x, int y, Identifier background)
    {
        super(container, slot, x, y, Section.CONTAINER);
        this.background = background;
        this.tackleMenu = tackleMenu;
        this.mayPlaceTag = mayPlaceTag;
        tackleMenu.update();
    }

    @Override
    public @Nullable Identifier getNoItemIcon()
    {
        if(tackleMenu.getRod().isEmpty()) return null;
        return background;
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return stack.is(mayPlaceTag) && !tackleMenu.getRod().isEmpty() && super.mayPlace(stack);
    }

    @Override
    public void onTake(Player player, ItemStack stack)
    {
        if(tackleMenu != null)
            tackleMenu.update();

        super.onTake(player, stack);
    }

    @Override
    public void setByPlayer(ItemStack stack)
    {
        super.setByPlayer(stack);
        if(tackleMenu != null)
        {
            tackleMenu.update();
        }
    }

    //stacking onto an existing stack (shift click, clicking more bait in) only grows it and calls setChanged
    //so the rod needs to be updated here too, otherwise it keeps the old count
    //fixed github issue #170
    @Override
    public void setChanged()
    {
        super.setChanged();
        if(tackleMenu != null)
            tackleMenu.update();
    }
}
