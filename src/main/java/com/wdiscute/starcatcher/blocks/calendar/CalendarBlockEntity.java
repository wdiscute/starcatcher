package com.wdiscute.starcatcher.blocks.calendar;

import com.wdiscute.starcatcher.registry.SCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

//no data, the fish shown comes from the synced fish of the day. only exists for the renderer
public class CalendarBlockEntity extends BlockEntity
{
    public CalendarBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.FISH_OF_THE_DAY_CALENDAR.get(), pos, blockState);
    }
}
