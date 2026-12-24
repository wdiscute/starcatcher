package com.wdiscute.starcatcher.tooltips;

import com.wdiscute.libtooltips.Tooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class SCPlayer
{
    //adds the name of the player reading it after the text
    public static MutableComponent process(String text, ItemStack stack, Entity entity)
    {
        return Tooltips.resolveTagsToComponent(text, stack, entity).append(Minecraft.getInstance().getUser().getName());
    }
}
