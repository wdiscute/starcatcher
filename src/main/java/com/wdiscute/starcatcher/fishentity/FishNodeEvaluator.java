package com.wdiscute.starcatcher.fishentity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public class FishNodeEvaluator extends SwimNodeEvaluator
{
    public FishNodeEvaluator()
    {
        super(false);
    }

    @Override
    public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z, Mob mob)
    {
        if (!mob.fireImmune()) return super.getBlockPathType(level, x, y, z, mob);

        //lava fish swim through lava like it's water
        for (BlockPos bp : BlockPos.betweenClosed(x, y, z, x + entityWidth - 1, y + entityHeight - 1, z + entityDepth - 1))
        {
            if (!level.getFluidState(bp).is(FluidTags.LAVA)) return BlockPathTypes.BLOCKED;
        }

        return BlockPathTypes.WATER;
    }
}
