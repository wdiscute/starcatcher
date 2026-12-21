package com.wdiscute.starcatcher.blocks;

import com.wdiscute.starcatcher.registry.SCParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.nikdo53.tinymultiblocklib.block.AbstractMultiBlock;
import net.nikdo53.tinymultiblocklib.block.BaseMultiblock;
import net.nikdo53.tinymultiblocklib.block.IPreviewableMultiblock;
import net.nikdo53.tinymultiblocklib.block.shape.MultiblockShape;
import net.nikdo53.tinymultiblocklib.blockentities.AbstractMultiBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TrophyOfTheOlderAngler extends AbstractMultiBlock implements IPreviewableMultiblock
{
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public TrophyOfTheOlderAngler()
    {
        super(Properties.of()
                .destroyTime(2)
                .sound(SoundType.AMETHYST)
                .lightLevel((state) -> 15)
                .noOcclusion()
        );
    }

    public static final VoxelShape BOTTOM = Shapes.or(
            //base
            Block.box(0.0F, 0.0F, 0.0F, 16.0F, 2.0F, 16.0F),
            //pillars
            Block.box(2.0F, 2.0F, 2.0F, 5.0F, 16.0F, 5.0F),
            Block.box(11.0F, 2.0F, 2.0F, 14.0F, 16.0F, 5.0F),
            Block.box(11.0F, 2.0F, 11.0F, 14.0F, 16.0F, 14.0F),
            Block.box(2.0F, 2.0F, 11.0F, 5.0F, 16.0F, 14.0F),
            //centerpiece
            Block.box(6.0F, 2.0F, 6.0F, 10.0F, 8.0F, 10.0F),

            //base top
            Block.box(0.0F, 16.0F, 0.0F, 16.0F, 18.0F, 16.0F),
            //center top piece
            Block.box(5.0F, 18.0F, 5.0F, 11, 27.0F, 11.0F)
    );

    public static final VoxelShape TOP = Shapes.or(
            //base
            Block.box(0.0F, -16 + 0.0F, 0.0F, 16.0F, -16 + 2.0F, 16.0F),
            //pillars
            Block.box(2.0F, -16 + 2.0F, 2.0F, 5.0F, -16 + 16.0F, 5.0F),
            Block.box(11.0F, -16 + 2.0F, 2.0F, 14.0F, -16 + 16.0F, 5.0F),
            Block.box(11.0F, -16 + 2.0F, 11.0F, 14.0F, -16 + 16.0F, 14.0F),
            Block.box(2.0F, -16 + 2.0F, 11.0F, 5.0F, -16 + 16.0F, 14.0F),
            //centerpiece
            Block.box(6.0F, -16 + 2.0F, 6.0F, 10.0F, -16 + 8.0F, 10.0F),

            //base top
            Block.box(0.0F, -16 + 16.0F, 0.0F, 16.0F, -16 + 18.0F, 16.0F),
            //center top piece
            Block.box(5.0F, -16 + 18.0F, 5.0F, 11, -16 + 27.0F, 11.0F)
    );

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (state.getOptionalValue(CENTER).orElse(false))
            return BOTTOM;
        else
            return TOP;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        if (random.nextFloat() > 0.1f) return;
        if (!state.getOptionalValue(CENTER).orElse(false)) return;

        //sparkle around both blocks of the trophy
        double x = pos.getX() + 0.1 + random.nextDouble() * 0.8;
        double y = pos.getY() + 0.2 + random.nextDouble() * 1.5;
        double z = pos.getZ() + 0.1 + random.nextDouble() * 0.8;
        level.addParticle(SCParticles.SPARKLE.get(), x, y, z, 0, 0, 0);
    }

    @Override
    public List<BlockPos> makeFullBlockShape(Level level, BlockPos center, BlockState blockState, @Nullable BlockEntity blockEntity, @Nullable Direction direction)
    {
        assert direction != null;
        return List.of(center, center.above());
    }

    @Override
    public RenderShape getMultiblockRenderShape(BlockState state, boolean c)
    {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable DirectionProperty getDirectionProperty()
    {
        return FACING;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        //open reset screen
        //if (level.isClientSide) screen();

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}
