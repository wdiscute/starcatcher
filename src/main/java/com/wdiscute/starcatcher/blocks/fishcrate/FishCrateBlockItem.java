package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.nikdo53.neobackports.utils.TooltipContext;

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

    //drops the fish when the item is destroyed
    @Override
    public void onDestroyed(ItemEntity itemEntity)
    {
        super.onDestroyed(itemEntity);

        ItemStack stack = itemEntity.getItem();
        List<MaybeStack> fishes = SCDataComponents.getOrDefault(stack, SCDataComponents.FISH_CRATE_FISHES, List.of());
        SCDataComponents.remove(stack, SCDataComponents.FISH_CRATE_FISHES);

        for (int i = 0; i < stack.getCount(); i++)
            ItemUtils.onContainerDestroyed(itemEntity, fishes.stream().map(MaybeStack::toStack).filter(o -> !o.isEmpty()));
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
