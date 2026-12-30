package com.wdiscute.starcatcher.morajai;

import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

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
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);

        MoraJai.Difficulty difficulty = SCDataComponents.get(stack, SCDataComponents.MORA_JAI_DIFFICULTY);
        if (difficulty != null)
            tooltipComponents.accept(Component.translatable("emi.starcatcher.mora_jai." + difficulty.key).withStyle(ChatFormatting.DARK_GRAY));
    }

    //box with an item inside
    public static MaybeStack withTreasure(MaybeStack treasure)
    {
        return new MaybeStack(SCBlocks.MORA_JAI_BOX.getId(), 1,
                DataComponentPatch.builder().set(SCDataComponents.MORA_JAI_TREASURE.get(), List.of(treasure)).build());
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
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot)
    {
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI_DIFFICULTY)) return;
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI)) return;
        SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.random(MoraJai.getAllPuzzles(), level.getRandom()));
    }
}
