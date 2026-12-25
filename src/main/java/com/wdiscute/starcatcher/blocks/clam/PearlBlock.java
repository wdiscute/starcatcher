package com.wdiscute.starcatcher.blocks.clam;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCParticles;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.DeferredSoundType;

public class PearlBlock extends Block implements SimpleWaterloggedBlock
{
    public PearlBlock(Properties p)
    {
        super(p
                .instabreak()
                .noOcclusion()
                .noCollision()
                .pushReaction(PushReaction.DESTROY)
                .sound(new DeferredSoundType(1f, 1f, SCSounds.PEARL_BREAK, SCSounds.PEARL_STEP, SCSounds.PEARL_PLACE, SCSounds.PEARL_HIT, SCSounds.PEARL_FALL))
        );
        registerDefaultState(defaultBlockState()
                .setValue(ClamBlock.GOLDEN, false)
                .setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return Block.box(6, 0, 6, 10, 3, 10);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        if (random.nextFloat() > 0.1f) return;

        //sparkle around the pearl
        double x = pos.getX() + 0.35 + random.nextDouble() * 0.3;
        double y = pos.getY() + 0.1 + random.nextDouble() * 0.25;
        double z = pos.getZ() + 0.35 + random.nextDouble() * 0.3;
        level.addParticle(SCParticles.SPARKLE.get(), x, y, z, 0, 0, 0);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));

        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state)
    {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected MapCodec<? extends Block> codec()
    {
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.WATERLOGGED);
        builder.add(ClamBlock.GOLDEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState bs = defaultBlockState();
        bs = bs.setValue(ClamBlock.GOLDEN, Rarity.isGolden(context.getItemInHand()));
        bs = bs.setValue(BlockStateProperties.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
        return bs;
    }
}
