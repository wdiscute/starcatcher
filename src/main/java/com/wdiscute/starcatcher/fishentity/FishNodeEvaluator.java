package com.wdiscute.starcatcher.fishentity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;

public class FishNodeEvaluator extends SwimNodeEvaluator
{
    public FishNodeEvaluator()
    {
        super(false);
    }

    @Override
    public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob)
    {
        if (!mob.fireImmune()) return super.getPathTypeOfMob(context, x, y, z, mob);

        //lava fish swim through lava like it's water
        for (BlockPos bp : BlockPos.betweenClosed(x, y, z, x + entityWidth - 1, y + entityHeight - 1, z + entityDepth - 1))
        {
            if (!context.getBlockState(bp).getFluidState().is(FluidTags.LAVA)) return PathType.BLOCKED;
        }

        return PathType.WATER;
    }
}
