package com.wdiscute.starcatcher.blocks;

import com.wdiscute.starcatcher.registry.SCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HatBlockEntity extends BlockEntity
{
    //enchantments and name are kept in the block entity's components
    public HatBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.HAT.get(), pos, blockState);
    }
}
