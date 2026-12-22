package com.wdiscute.starcatcher.blocks.display;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.SignedGuide;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DisplayBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty HAS_ITEM = BooleanProperty.create("has_item");
    private static final VoxelShape SHAPE_BASE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    private static final VoxelShape SHAPE_POST = Block.box(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);
    private static final VoxelShape SHAPE_TOP_PLATE = Block.box(0.0, 10.0, 0.0, 16.0, 14.0, 16.0);
    private static final VoxelShape SHAPE = Shapes.or(SHAPE_BASE, SHAPE_POST, SHAPE_TOP_PLATE);

    @Override
    public MapCodec<DisplayBlock> codec()
    {
        return null;
    }

    public DisplayBlock()
    {
        super(BlockBehaviour.Properties.of()
                .destroyTime(2)
                .sound(SoundType.WOOD)
        );
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(POWERED, false)
                        .setValue(HAS_ITEM, false)
                        .setValue(BlockStateProperties.WATERLOGGED, false)
        );
    }

    @Override
    protected FluidState getFluidState(BlockState state)
    {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state)
    {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(POWERED, HAS_ITEM, BlockStateProperties.WATERLOGGED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return SCBlockEntities.DISPLAY.get().create(pos, state);
    }

    @Override
    protected boolean isSignalSource(BlockState state)
    {
        return true;
    }

    @Override
    protected int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side)
    {
        return blockState.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side)
    {
        return side == Direction.UP && blockState.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos)
    {
        if (blockState.getValue(HAS_ITEM))
        {
            BlockEntity blockentity = level.getBlockEntity(pos);
            if (blockentity instanceof DisplayBlockEntity dbe)
                return dbe.getRedstoneSignal();
        }

        return 0;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston)
    {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)
            dbe.setChanged();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult)
    {
        //if has book, open screen
        if (state.getValue(HAS_ITEM) && !player.isCrouching())
        {
            if (level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)
            {
                ItemStack guide = dbe.getImmutableItem();
                if (guide.is(SCItems.GUIDE))
                {
                    if (level.isClientSide())
                    {
                        FishingGuideScreen.open(pos, SCDataComponents.get(dbe.getImmutableItem(), SCDataComponents.SIGNED_GUIDE));
                        return ItemInteractionResult.SUCCESS;
                    }

                    //return if not signed
                    if (!SCDataComponents.has(guide, SCDataComponents.SIGNED_GUIDE))
                        return ItemInteractionResult.SUCCESS;

                    if (player instanceof ServerPlayer sp)
                    {
                        SignedGuide.onOpened(guide, sp);
                        dbe.setItem(guide);
                    }
                }
                else
                    dbe.fishRotating = !dbe.fishRotating;
            }
            return ItemInteractionResult.SUCCESS;
        }

        //remove item if crouching
        if (state.getValue(HAS_ITEM) && player.isCrouching() && level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)
        {
            if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
            player.addItem(dbe.getImmutableItem().copy());
            dbe.clearContent();
            dbe.sync();
            level.setBlockAndUpdate(pos, state.setValue(HAS_ITEM, false));
            return ItemInteractionResult.SUCCESS;
        }

        //place book
        if (stack.is(SCTags.PLACEABLE_IN_DISPLAY) && !state.getValue(HAS_ITEM) && level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)
        {
            if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
            dbe.setItem(stack.copyWithCount(1));
            stack.shrink(1);
            level.setBlock(pos, state.setValue(HAS_ITEM, true), 0);
            dbe.sync();
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }


    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            if (state.getValue(HAS_ITEM))
                this.popItem(level, pos);

            super.onRemove(state, level, pos, newState, isMoving);
            if (state.getValue(POWERED))
                level.updateNeighborsAt(pos.below(), this);
        }
    }

    private void popItem(Level level, BlockPos pos)
    {
        if (level.getBlockEntity(pos) instanceof DisplayBlockEntity displayBlockEntity)
        {
            ItemStack itemstack = displayBlockEntity.getImmutableItem().copy();
            ItemEntity itementity = new ItemEntity(level, (double) pos.getX() + (double) 0.5F, (pos.getY() + 1), (double) pos.getZ() + (double) 0.5F, itemstack);
            itementity.setDefaultPickUpDelay();
            level.addFreshEntity(itementity);
            displayBlockEntity.clearContent();
        }
    }

    //revives the fish in the display into an entity, called when lightning strikes the block
    public static void reviveFish(ServerLevel level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        if (!state.is(SCBlocks.DISPLAY) || !state.getValue(HAS_ITEM)) return;
        if (!(level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)) return;

        ItemStack fish = dbe.getImmutableItem().copy();
        FishProperties fp = FishApi.getFPWithEntityFromItem(level.registryAccess(), fish);
        if (fp == null) return;

        Entity entity = FishApi.createEntity(fp, level);
        if (entity == null) return;

        //set fish item if it's a starcatcher fish entity
        if (entity instanceof FishEntity fe)
            fe.setFish(fish);

        //fire immunity and 10 hearts of health boost, no particles, 20 seconds
        if (entity instanceof LivingEntity le)
        {
            le.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0, false, false));
            le.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 400, 4, false, false));
            le.setHealth(le.getMaxHealth());
        }

        dbe.clearContent();
        FishApi.spawnEntity(fp, entity, level, pos.above().getBottomCenter());

        //impossible criterion, awarded to every player within 32 blocks of the display
        AdvancementHolder advancement = level.getServer().getAdvancements().get(Starcatcher.rl("revive_fish"));
        if (advancement == null) return;
        for (ServerPlayer player : level.players())
        {
            if (player.distanceToSqr(pos.getCenter()) <= 32 * 32)
                player.getAdvancements().award(advancement, "revive_fish");
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        if (random.nextFloat() > 0.1f) return;
        if (!state.getValue(HAS_ITEM)) return;
        if (!(level.getBlockEntity(pos) instanceof DisplayBlockEntity dbe)) return;
        if (!Rarity.isGolden(dbe.getImmutableItem())) return;

        //sparkle around the golden fish on top
        double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
        double y = pos.getY() + 0.9 + random.nextDouble() * 0.6;
        double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
        level.addParticle(SCParticles.SPARKLE.get(), x, y, z, 0, 0, 0);
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos)
    {
        return !state.getValue(HAS_ITEM) ? null : super.getMenuProvider(state, level, pos);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType)
    {
        return level.isClientSide() ? createTickerHelper(blockEntityType, SCBlockEntities.DISPLAY.get(), DisplayBlockEntity::bookAnimationTick) : null;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType)
    {
        return false;
    }
}
