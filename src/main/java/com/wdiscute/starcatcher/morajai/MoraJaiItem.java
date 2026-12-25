package com.wdiscute.starcatcher.morajai;

import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MoraJaiItem extends BlockItem
{
    public MoraJaiItem(Properties p)
    {
        super(SCBlocks.MORA_JAI_BOX.get(), p.stacksTo(1));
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
        if (SCDataComponents.has(stack, SCDataComponents.MORA_JAI)) return;
        SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.random(MoraJai.getAllPuzzles(), level.getRandom()));
    }
}
