package com.wdiscute.starcatcher.blocks.clam;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.SCParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ClamBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, EntityBlock
{
    public static final BooleanProperty HAS_PEARL = BooleanProperty.create("has_pearl");
    public static final BooleanProperty GOLDEN = BooleanProperty.create("golden");

    public ClamBlock()
    {
        super(Properties.of()
                .destroyTime(0.2f)
                .noOcclusion()
                .noCollission()
                .pushReaction(PushReaction.DESTROY)
                .sound(SoundType.BONE_BLOCK)
                .randomTicks()
        );
        registerDefaultState(defaultBlockState()
                .setValue(GOLDEN, false)
                .setValue(HAS_PEARL, false)
                .setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new ClamBlockEntity(pos, state);
    }

    public static void popPearl(Level level, BlockPos pos, Vec3 vec3, boolean golden)
    {
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS);
        level.playSound(null, pos, SoundEvents.BONE_BLOCK_PLACE, SoundSource.BLOCKS, 0.6f, 0.6f);
        ItemStack stack = level.random.nextFloat() > 0.01f ? SCItems.PEARL.value().getDefaultInstance() : SCItems.PEARL_SMITHING_TEMPLATE.value().getDefaultInstance();

        //golden clams always drop a golden pearl
        if (golden)
        {
            stack = SCItems.PEARL.value().getDefaultInstance();
            SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
        }

        ItemEntity itementity = new ItemEntity(level, vec3.x(), vec3.y(), vec3.z(), stack);
        itementity.setDefaultPickUpDelay();
        level.addFreshEntity(itementity);
    }

    //stores the size and percentile
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof ClamBlockEntity cbe)
            cbe.applyImplicitComponents(stack);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params)
    {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof ClamBlockEntity cbe)
            for (ItemStack stack : drops)
                if (stack.is(asItem()))
                    cbe.saveToItem(stack);
        return drops;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return Block.box(3, 0, 3, 13, 3, 13);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        if (!state.getValue(HAS_PEARL) && random.nextFloat() > 0.99f && !level.isClientSide() && level.getBlockState(pos.below()).is(BlockTags.SAND))
        {
            level.setBlockAndUpdate(pos, state.setValue(HAS_PEARL, true));
        }
        super.randomTick(state, level, pos, random);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        if (random.nextFloat() > 0.1f) return;
        if (!state.getValue(HAS_PEARL)) return;

        //sparkle around the open clam
        double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
        double y = pos.getY() + 0.15 + random.nextDouble() * 0.25;
        double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(SCParticles.SPARKLE.get(), x, y, z, 0, 0, 0);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        if (state.getValue(HAS_PEARL))
        {
            level.setBlockAndUpdate(pos, state.setValue(HAS_PEARL, false));
            popPearl(level, pos, Vec3.atLowerCornerWithOffset(pos, 0.5F, 0.4, 0.5F).offsetRandom(level.random, 0.7F), state.getValue(GOLDEN));
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide())
            level.destroyBlock(pos, true, player);

        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state)
    {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
        builder.add(BlockStateProperties.WATERLOGGED);
        builder.add(HAS_PEARL);
        builder.add(GOLDEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState bs = defaultBlockState();
        bs = bs.setValue(HAS_PEARL, false);
        bs = bs.setValue(GOLDEN, Rarity.isGolden(context.getItemInHand()));
        bs = bs.setValue(FACING, context.getHorizontalDirection().getOpposite());
        bs = bs.setValue(BlockStateProperties.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
        return bs;
    }
}
