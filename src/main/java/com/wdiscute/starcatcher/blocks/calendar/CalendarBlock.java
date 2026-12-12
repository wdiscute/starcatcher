package com.wdiscute.starcatcher.blocks.calendar;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.guide.NotificationLayer;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

//wall only, shows the fish of the day, clicking it shows the fish caught overlay for that fish
public class CalendarBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    public CalendarBlock(Properties properties)
    {
        super(properties
                .destroyTime(1)
                .sound(SoundType.WOOD)
                .noCollision()
        );
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec()
    {
        return null;
    }

    //upright page (10 wide, 14 tall) + rings sticking out the top
    private static final VoxelShape NORTH_SHAPE = Block.box(3, 1, 15, 13, 16, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(3, 1, 0, 13, 16, 1);
    private static final VoxelShape EAST_SHAPE = Block.box(15, 1, 3, 16, 16, 13);
    private static final VoxelShape WEST_SHAPE = Block.box(0, 1, 3, 1, 16, 13);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return switch (state.getValue(FACING))
        {
            case NORTH -> NORTH_SHAPE;
            case EAST -> WEST_SHAPE;
            case WEST -> EAST_SHAPE;
            default -> SOUTH_SHAPE;
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        if (!level.isClientSide()) return InteractionResult.SUCCESS;

        FishProperties fp = FishOfTheDay.getFP(level);
        if (fp != null)
            NotificationLayer.showFishOfTheDay(fp);

        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        //needs a solid wall behind it
        Direction facing = state.getValue(FACING);
        BlockPos behind = pos.relative(facing.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        if (direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();

        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        //try the clicked face first, then the closest walls the player is looking at
        for (Direction direction : context.getNearestLookingDirections())
        {
            if (!direction.getAxis().isHorizontal()) continue;

            BlockState bs = defaultBlockState().setValue(FACING, direction.getOpposite());
            if (bs.canSurvive(context.getLevel(), context.getClickedPos()))
                return bs;
        }

        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return SCBlockEntities.FISH_OF_THE_DAY_CALENDAR.get().create(pos, state);
    }
}
