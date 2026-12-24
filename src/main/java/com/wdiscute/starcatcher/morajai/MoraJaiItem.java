package com.wdiscute.starcatcher.morajai;

import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class MoraJaiItem extends BlockItem
{
    public MoraJaiItem(Properties p)
    {
        super(SCBlocks.MORA_JAI_BOX.get(), p.stacksTo(1));
    }

    //box with an item inside
    public static ItemStack withTreasure(ItemStack treasure)
    {
        ItemStack stack = SCBlocks.MORA_JAI_BOX.toStack();
        if (!treasure.isEmpty())
            SCDataComponents.set(stack, SCDataComponents.MORA_JAI_TREASURE, List.of(new MaybeStack(treasure)));
        return stack;
    }

    //the item inside, or the stack itself if it isn't a box with an item
    public static ItemStack getTreasure(ItemStack stack)
    {
        List<MaybeStack> treasure = SCDataComponents.getOrDefault(stack, SCDataComponents.MORA_JAI_TREASURE, List.of());
        if (treasure.isEmpty()) return stack;
        return treasure.getFirst().toStack();
    }

    //picks a puzzle for new boxes
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)
    {
        if (level.isClientSide) return;
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI)) return;
        SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.random(MoraJai.getAllPuzzles(), level.random));
    }
}
