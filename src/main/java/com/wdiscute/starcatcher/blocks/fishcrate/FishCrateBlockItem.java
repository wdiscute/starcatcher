package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class FishCrateBlockItem extends BlockItem
{
    public FishCrateBlockItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public boolean canFitInsideContainerItems()
    {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        int count = 0;
        for (MaybeStack fish : SCDataComponents.getOrDefault(stack, SCDataComponents.FISH_CRATE_FISHES, List.<MaybeStack>of()))
            count += fish.count();

        if (count > 0)
            tooltipComponents.add(Component.translatable("block.starcatcher.fish_crate.stored", count).withStyle(ChatFormatting.GRAY));
    }
}
