package com.wdiscute.starcatcher.morajai;

import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.nikdo53.neobackports.utils.TooltipContext;

import java.util.List;

public class MoraJaiItem extends BlockItem
{
    public MoraJaiItem(Properties p)
    {
        super(SCBlocks.MORA_JAI_BOX.get(), p.stacksTo(1));
    }

    public static ItemStack withDifficulty(MoraJai.Difficulty difficulty)
    {
        ItemStack stack = SCBlocks.MORA_JAI_BOX.toStack();
        SCDataComponents.set(stack, SCDataComponents.MORA_JAI_DIFFICULTY, difficulty);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

        MoraJai.Difficulty difficulty = SCDataComponents.get(stack, SCDataComponents.MORA_JAI_DIFFICULTY);
        if (difficulty != null)
            tooltipComponents.add(Component.translatable("emi.starcatcher.mora_jai." + difficulty.key).withStyle(ChatFormatting.DARK_GRAY));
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
        return treasure.get(0).toStack();
    }

    //picks a puzzle for new boxes
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)
    {
        if (level.isClientSide) return;
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI_DIFFICULTY)) return;
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI)) return;
        SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.random(MoraJai.getAllPuzzles(), level.random));
    }
}
