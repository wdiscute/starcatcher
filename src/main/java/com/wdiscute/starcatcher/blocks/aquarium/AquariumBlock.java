package com.wdiscute.starcatcher.blocks.aquarium;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.blocks.TickableBlockEntity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.registry.items.StarcaughtBucket;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.world.item.ItemUtils;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class AquariumBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");

    public AquariumBlock()
    {
        super(Properties.of()
                .pushReaction(PushReaction.IGNORE)
                .sound(SoundType.GLASS)
                .strength(2.0F)
                .noOcclusion());
    }

    @Override
    protected float getShadeBrightness(BlockState p_308911_, BlockGetter p_308952_, BlockPos p_308918_)
    {
        return 1.0F;
    }

    protected VoxelShape getVisualShape(BlockState p_309057_, BlockGetter p_308936_, BlockPos p_308956_, CollisionContext p_309006_)
    {
        return Shapes.empty();
    }

    @Override //1.21 only
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        if(level.getBlockEntity(pos) instanceof AquariumBlockEntity abe)
            abe.preRemoveSideEffects(pos, state);

        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack pickupBlock(@Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state)
    {
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid)
    {
        return false;
    }

    @Override
    public boolean hasDynamicShape()
    {
        return true;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid)
    {
        return level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    private static final VoxelShape BOTTOM_SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    private static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 14, 16, 16, 16);

    private static final VoxelShape WEST_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    private static final VoxelShape EAST_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    private static final VoxelShape[] SHAPES = new VoxelShape[32];

    static
    {
        for (int i = 0; i < 32; i++)
        {
            VoxelShape shape = Shapes.empty();

            if ((i & 1) == 0)
                shape = Shapes.or(shape, BOTTOM_SHAPE);

            if ((i & 2) == 0)
                shape = Shapes.or(shape, NORTH_SHAPE);

            if ((i & 4) == 0)
                shape = Shapes.or(shape, SOUTH_SHAPE);

            if ((i & 8) == 0)
                shape = Shapes.or(shape, WEST_SHAPE);

            if ((i & 16) == 0)
                shape = Shapes.or(shape, EAST_SHAPE);

            SHAPES[i] = shape.optimize();
        }
    }

    private static int getShapeIndex(BlockState state)
    {
        int index = 0;

        if (state.getValue(BOTTOM)) index |= 1;
        if (state.getValue(NORTH)) index |= 2;
        if (state.getValue(SOUTH)) index |= 4;
        if (state.getValue(WEST)) index |= 8;
        if (state.getValue(EAST)) index |= 16;

        return index;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (context instanceof EntityCollisionContext e)
        {
            if (e.getEntity() != null)
            {
                return SHAPES[getShapeIndex(state)];
            }
        }

        return Shapes.block();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        VoxelShape shape = SHAPES[getShapeIndex(state)];
        if (context instanceof EntityCollisionContext ecc)
        {
            if (ecc.getEntity() instanceof LivingEntity le)
                if (le.getMainHandItem().is(Tags.Items.BUCKETS_EMPTY) || le.getMainHandItem().is(Items.WATER_BUCKET) || le.getMainHandItem().is(SCBlocks.AQUARIUM.asItem()))
                    return Shapes.block();
                else
                    return shape;
        }
        if (shape.isEmpty())
            return Shapes.block();
        return shape;
    }

    @Override
    public boolean shouldDisplayFluidOverlay(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluidState)
    {
        return false;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state)
    {
        return false;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos)
    {
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult)
    {
        //remove
        if (hand.equals(InteractionHand.MAIN_HAND) && stack.isEmpty() && player.isCrouching())
        {
            if (level.getBlockEntity(pos) instanceof AquariumBlockEntity abe)
            {
                if (abe.decoration != null)
                {
                    abe.decoration.type().onDestroyed(abe.decoration, abe, player);
                    abe.setChanged();
                    return ItemInteractionResult.SUCCESS;
                }

                if (abe.ground != null)
                {
                    ItemStack oldGround = abe.groundStack.toStack();

                    playGroundSound(level, pos, player, oldGround, false);

                    //give the ground back to the player
                    if (!level.isClientSide() && !oldGround.isEmpty() && !player.isCreative())
                        player.getInventory().placeItemBackInInventory(oldGround.copy());

                    abe.ground = null;
                    abe.groundStack = MaybeStack.EMPTY;

                    if (!level.isClientSide())
                        level.sendBlockUpdated(pos, state, state, 0);

                    abe.setChanged();
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }

        //use the decoration
        if (hand.equals(InteractionHand.MAIN_HAND) && stack.isEmpty() && !player.isCrouching())
        {
            if (level.getBlockEntity(pos) instanceof AquariumBlockEntity abe && abe.decoration != null)
            {
                if (abe.decoration.type().use(abe, player, hitResult))
                {
                    if (!level.isClientSide())
                        level.sendBlockUpdated(pos, state, state, 0);

                    abe.setChanged();
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }

        //starcaught bucket places the fish in the first empty aquarium found in this one or any connected to it
        if (stack.getItem() instanceof StarcaughtBucket && stack.get(SCDataComponents.BUCKETED_FISH) instanceof MaybeStack fish)
        {
            AquariumBlockEntity empty = findAquarium(level, pos, o -> o.getFish().isEmpty());
            if (empty != null)
            {
                empty.setFish(fish.toStack());
                empty.setChanged();
                BlockState emptyState = level.getBlockState(empty.getBlockPos());
                level.sendBlockUpdated(empty.getBlockPos(), emptyState, emptyState, 0);
                player.setItemInHand(hand, BucketItem.getEmptySuccessItem(stack, player));
                level.playSound(player, pos, SoundEvents.BUCKET_EMPTY_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                return ItemInteractionResult.SUCCESS;
            }

            //no space, still consume so the bucket doesnt place the fish in front of the aquarium
            if (level.isClientSide())
                player.displayClientMessage(Component.translatable("block.starcatcher.aquarium.full"), true);
            return ItemInteractionResult.CONSUME;
        }

        //empty or water bucket takes the first fish found in this aquarium or any connected to it
        if (stack.is(Tags.Items.BUCKETS_EMPTY) || stack.is(Items.WATER_BUCKET))
        {
            AquariumBlockEntity withFish = findAquarium(level, pos, o -> !o.getFish().isEmpty());
            if (withFish != null)
            {
                if (!level.isClientSide())
                {
                    ItemStack bucket = new ItemStack(SCItems.STARCAUGHT_BUCKET.asItem());
                    SCDataComponents.set(bucket, SCDataComponents.BUCKETED_FISH, new MaybeStack(withFish.getFish().copy()));
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, bucket));

                    withFish.setFish(ItemStack.EMPTY);
                    withFish.setChanged();
                    BlockState fishState = level.getBlockState(withFish.getBlockPos());
                    level.sendBlockUpdated(withFish.getBlockPos(), fishState, fishState, 3);
                }

                level.playSound(player, pos, SoundEvents.BUCKET_FILL_FISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (stack.getItem() instanceof BucketItem bucket && !(stack.getItem() instanceof StarcaughtBucket) && !stack.is(Tags.Items.BUCKETS_EMPTY))
        {
            bucket.checkExtraContent(player, level, stack, pos);
            player.setItemInHand(hand, BucketItem.getEmptySuccessItem(stack, player));
            return ItemInteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(pos) instanceof AquariumBlockEntity abe)
        {
            Decoration dec = SCDataMaps.getOrDefault(stack, SCDataMaps.AQUARIUM_DECORATION, null);
            //if can place
            Decoration.Placed before = abe.decoration;
            if (dec != null && dec.place(abe, stack, player))
            {
                boolean consume = dec.type().consumesItem(before);

                //keep the item that was used so it can be given back
                if (abe.decoration != null)
                {
                    Decoration.Placed after = abe.decoration;

                    if (before == null)
                        after = after.withItem(new MaybeStack(stack.copyWithCount(1)));
                    else if (consume && ItemStack.isSameItem(before.item().toStack(), stack))
                        //more of the same item added, like sea pickles
                        after = after.withItem(new MaybeStack(stack.copyWithCount(before.item().count() + 1)));
                    else if (after.item().isEmpty())
                        //rotated or grown, keeps what was stored
                        after = after.withItem(before.item());

                    abe.decoration = after;
                }

                if (consume && !level.isClientSide() && !player.isCreative())
                    stack.shrink(1);

                //new decorations get random offsets, scale, tilt and so on that the server picks and syncs back, the client
                //only plays the sound and swing so it doesnt show its own random values first and then teleport to the server's
                if (level.isClientSide() && before == null)
                    abe.decoration = null;

                if(!level.isClientSide())
                    level.sendBlockUpdated(pos, state, state, 0);

                abe.setChanged();
                return ItemInteractionResult.SUCCESS;
            }

            ResourceLocation ground = SCDataMaps.getOrDefault(stack, SCDataMaps.AQUARIUM_GROUND, null);
            //same block is already the ground, nothing to do
            if (ground != null && abe.ground != null && ItemStack.isSameItemSameComponents(abe.groundStack.toStack(), stack))
                return ItemInteractionResult.FAIL;

            if (ground != null)
            {
                ItemStack oldGround = abe.groundStack.toStack();

                //datamap holds the full texture path, minecraft:textures/block/stone.png
                abe.ground = ground;

                //store the item used as ground and consume it
                abe.groundStack = new MaybeStack(stack.copyWithCount(1));
                playGroundSound(level, pos, player, stack, true);

                if (!level.isClientSide() && !player.isCreative())
                {
                    //swapping ground gives the old one back
                    if (!oldGround.isEmpty())
                        player.getInventory().placeItemBackInInventory(oldGround.copy());

                    stack.shrink(1);
                }

                if(!level.isClientSide())
                    level.sendBlockUpdated(pos, state, state, 0);

                abe.setChanged();
                return ItemInteractionResult.SUCCESS;
            }
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    //flood fills through connected aquariums starting at the clicked one, returns the first that matches
    @Nullable
    static AquariumBlockEntity findAquarium(Level level, BlockPos start, Predicate<AquariumBlockEntity> predicate)
    {
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && visited.size() < 67)
        {
            BlockPos current = queue.poll();

            if (level.getBlockEntity(current) instanceof AquariumBlockEntity abe && predicate.test(abe))
                return abe;

            for (Direction dir : Direction.values())
            {
                BlockPos next = current.relative(dir);
                if (!visited.contains(next) && level.getBlockState(next).is(SCBlocks.AQUARIUM))
                {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        return null;
    }

    private static void playGroundSound(Level level, BlockPos pos, Player player, ItemStack groundStack, boolean place)
    {
        if (groundStack.getItem() instanceof BlockItem groundItem)
        {
            SoundType soundType = groundItem.getBlock().defaultBlockState().getSoundType(level, pos, player);

            level.playLocalSound(pos,
                    place ? soundType.getPlaceSound() : soundType.getBreakSound(),
                    SoundSource.BLOCKS,
                    1.0F, 1.0F,
                    false);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        if (state.getValue(WATERLOGGED))
        {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected FluidState getFluidState(BlockState state)
    {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState bs = defaultBlockState();

        bs = bs.setValue(WATERLOGGED, true);

        bs = bs.setValue(BOTTOM, level.getBlockState(pos.below()).is(SCBlocks.AQUARIUM));
        bs = bs.setValue(TOP, level.getBlockState(pos.above()).is(SCBlocks.AQUARIUM));
        bs = bs.setValue(EAST, level.getBlockState(pos.east()).is(SCBlocks.AQUARIUM));
        bs = bs.setValue(WEST, level.getBlockState(pos.west()).is(SCBlocks.AQUARIUM));
        bs = bs.setValue(NORTH, level.getBlockState(pos.north()).is(SCBlocks.AQUARIUM));
        bs = bs.setValue(SOUTH, level.getBlockState(pos.south()).is(SCBlocks.AQUARIUM));

        return bs;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED, NORTH, SOUTH, EAST, WEST, BOTTOM, TOP);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston)
    {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);

        BlockState stateBellow = level.getBlockState(pos.below());

        //update connections
        state = state.setValue(BOTTOM, level.getBlockState(pos.below()).is(SCBlocks.AQUARIUM));
        state = state.setValue(TOP, level.getBlockState(pos.above()).is(SCBlocks.AQUARIUM));
        state = state.setValue(EAST, level.getBlockState(pos.east()).is(SCBlocks.AQUARIUM));
        state = state.setValue(WEST, level.getBlockState(pos.west()).is(SCBlocks.AQUARIUM));
        state = state.setValue(NORTH, level.getBlockState(pos.north()).is(SCBlocks.AQUARIUM));
        state = state.setValue(SOUTH, level.getBlockState(pos.south()).is(SCBlocks.AQUARIUM));

        level.setBlockAndUpdate(pos, state);

        //let the decoration react to its surroundings changing
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AquariumBlockEntity abe && abe.decoration != null)
            abe.decoration.type().onUpdate(abe);
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid)
    {
        return false;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec()
    {
        return null;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return SCBlockEntities.AQUARIUM.get().create(blockPos, blockState);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType)
    {
        if (level.isClientSide())
            return (level0, pos0, state0, blockEntity) ->
            {
                if (blockEntity instanceof AquariumBlockEntity abe)
                    abe.clientTick();
            };

        return TickableBlockEntity.getTicketHelper(level);
    }
}
