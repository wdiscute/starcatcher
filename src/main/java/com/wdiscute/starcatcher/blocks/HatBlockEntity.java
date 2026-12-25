package com.wdiscute.starcatcher.blocks;

import com.wdiscute.starcatcher.registry.SCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HatBlockEntity extends BlockEntity
{
    //enchantments and name
    CompoundTag itemTag = new CompoundTag();

    public HatBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.HAT.get(), pos, blockState);
    }

    public void applyImplicitComponents(ItemStack stack)
    {
        if (stack.hasTag())
            itemTag = stack.getTag().copy();
        setChanged();
    }

    @Override
    public void saveToItem(ItemStack stack)
    {
        if (!itemTag.isEmpty())
            stack.setTag(itemTag.copy());
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        tag.put("item_tag", itemTag);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        itemTag = tag.getCompound("item_tag");
    }
}
