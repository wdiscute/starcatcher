package com.wdiscute.starcatcher.morajai;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCEffects;
import com.wdiscute.starcatcher.registry.SCStats;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MoraJaiBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    private static final VoxelShape SHAPE = makeShape();
    private static final VoxelShape OPEN_SHAPE = Shapes.join(
            Block.box(0.5, 0, 0.5, 15.5, 7, 15.5),
            Block.box(2.5, 2, 2.5, 13.5, 7, 13.5),
            BooleanOp.ONLY_FIRST);

    private static VoxelShape makeShape()
    {
        //box
        VoxelShape shape = Block.box(0.5, 0, 0.5, 15.5, 9, 15.5);

        //tiles
        for (int i = 0; i < 9; i++)
        {
            double x = 2.5 + i % 3 * 4;
            double z = 2.5 + i / 3 * 4;
            shape = Shapes.or(shape, Block.box(x, 9, z, x + 3, 9.75, z + 3));
        }

        //corners
        for (int i = 0; i < 4; i++)
        {
            double x = i % 2 * 13;
            double z = i / 2 * 13;
            shape = Shapes.or(shape, Block.box(x, 9, z + 0.5, x + 3, 10, z + 2.5));
            shape = Shapes.or(shape, Block.box(x + 0.5, 9, z, x + 2.5, 10, z + 3));
        }

        return shape;
    }

    public MoraJaiBlock()
    {
        super(Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .strength(2)
                .sound(SoundType.WOOD)
                .noOcclusion()
                .dynamicShape()
        );
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof MoraJaiBlockEntity mjbe && mjbe.isOpen()) return OPEN_SHAPE;
        return SHAPE;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType pathComputationType)
    {
        return false;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult)
    {
        int tile = getTile(state, pos, hitResult.getLocation());
        int corner = getCorner(state, pos, hitResult.getLocation());
        if (tile == -1 && corner == -1) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (level.getBlockEntity(pos) instanceof MoraJaiBlockEntity mjbe && mjbe.moraJai != null && !mjbe.moraJai.isSolved() && !mjbe.isResetting())
        {
            //reset
            if (corner != -1)
            {
                mjbe.reset();
                level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                return InteractionResult.SUCCESS;
            }

            int corners = mjbe.moraJai.countCorners();
            mjbe.click(tile);
            level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 1.0F, 1.0F);

            //solved
            if (mjbe.moraJai.isSolved())
            {
                level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);

                MoraJai.Difficulty difficulty = mjbe.moraJai.getDifficulty();

                //rolls the loot table for boxes with nothing inside
                if (mjbe.treasure.isEmpty())
                {
                    int rolls = SCConfig.MORA_JAI_LOOT_ROLLS.get(difficulty);
                    List<MaybeStack> treasure = new ArrayList<>();
                    for (int i = 0; i < rolls; i++)
                        treasure.addAll(rollLoot((ServerLevel) level, pos, player, difficulty.lootTable));

                    int extras = level.random.nextIntBetweenInclusive(difficulty.minExtraRolls(), difficulty.maxExtraRolls());
                    for (int i = 0; i < extras; i++)
                        treasure.addAll(rollLoot((ServerLevel) level, pos, player, MoraJaiLoot.EXTRAS));
                    mjbe.treasure = treasure;
                }

                int seconds = SCConfig.ANGLERS_MIGHT_DURATION.get(difficulty);
                if (seconds > 0)
                    player.addEffect(new MobEffectInstance(SCEffects.ANGLERS_MIGHT.get(), seconds * 20));

                saveMessages(player, mjbe.treasure);
                awardOpened((ServerLevel) level, pos, difficulty);

                //treasure comes out when the lid is open
                level.scheduleTick(pos, this, 10);
            }
            //new corner raised
            else if (mjbe.moraJai.countCorners() > corners)
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return InteractionResult.SUCCESS;
    }

    private static List<MaybeStack> rollLoot(ServerLevel level, BlockPos pos, Player player, ResourceLocation lootTable)
    {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, pos.getCenter())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);

        LootTable table = level.getServer().getLootData().getLootTable(lootTable);

        //rerolls if other mods removed everything
        for (int i = 0; i < 100; i++)
        {
            List<MaybeStack> items = table.getRandomItems(params).stream()
                    .filter(o -> !o.isEmpty())
                    .map(MoraJaiLoot::reward)
                    .toList();
            if (!items.isEmpty()) return items;
        }

        return List.of();
    }

    //adds letters inside the box to the guide
    private static void saveMessages(Player player, List<MaybeStack> treasure)
    {
        List<Message> messages = new ArrayList<>(SCDataAttachments.get(player, SCDataAttachments.MESSAGES_CAUGHT));
        for (MaybeStack stack : treasure)
        {
            Message message = SCDataComponents.get(stack.toStack(), SCDataComponents.MESSAGE);
            if (message != null && !messages.contains(message))
            {
                messages.add(message);
                SCDataAttachments.set(player, SCDataAttachments.MESSAGES_CAUGHT, messages);
            }
        }
    }

    //stat and advancements for every player within 32 blocks
    private static void awardOpened(ServerLevel level, BlockPos pos, MoraJai.Difficulty difficulty)
    {
        for (ServerPlayer sp : level.players())
        {
            if (sp.distanceToSqr(pos.getCenter()) <= 32 * 32)
            {
                sp.awardStat(SCStats.MORA_JAI_BOXES_SOLVED.get());
                sp.getStats().sendStats(sp);
                awardAdvancement(sp, "open_mora_jai_box");
                if (difficulty == MoraJai.Difficulty.HARD)
                    awardAdvancement(sp, "open_hard_mora_jai_box");
            }
        }
    }

    private static void awardAdvancement(ServerPlayer sp, String name)
    {
        Advancement advancement = sp.server.getAdvancements().getAdvancement(Starcatcher.rl(name));
        if (advancement == null) return;
        sp.getAdvancements().award(advancement, name);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        if (level.getBlockEntity(pos) instanceof MoraJaiBlockEntity mjbe && mjbe.isOpen())
        {
            //breaks a second after the lid is open
            if (mjbe.treasure.isEmpty())
            {
                level.destroyBlock(pos, false);
                return;
            }

            mjbe.popTreasure();
            level.scheduleTick(pos, this, 22);
        }
    }

    //-1 if not on a corner
    public static int getCorner(BlockState state, BlockPos pos, Vec3 hit)
    {
        if (hit.y - pos.getY() < 8.9 / 16) return -1;
        if (getTile(state, pos, hit) != -1) return -1;
        double x = getX(state, pos, hit);
        double y = getY(state, pos, hit);

        if (x > 3 && x < 13) return -1;
        if (y > 3 && y < 13) return -1;

        int corner = 0;
        if (x >= 13)
            corner += 1;
        if (y >= 13)
            corner += 2;
        return corner;
    }

    //-1 if not on a tile
    public static int getTile(BlockState state, BlockPos pos, Vec3 hit)
    {
        if (hit.y - pos.getY() < 8.9 / 16) return -1;
        double x = getX(state, pos, hit);
        double y = getY(state, pos, hit);

        if (x < 2.5 || x > 13.5) return -1;
        if (y < 2.5 || y > 13.5) return -1;
        return (int) ((y - 2) / 4) * 3 + (int) ((x - 2) / 4);
    }

    //pixels from the left, looking at the front
    private static double getX(BlockState state, BlockPos pos, Vec3 hit)
    {
        Direction right = state.getValue(FACING).getCounterClockWise();
        Vec3 offset = hit.subtract(pos.getCenter());
        return 8 + 16 * (offset.x * right.getStepX() + offset.z * right.getStepZ());
    }

    //pixels from the back, looking at the front
    private static double getY(BlockState state, BlockPos pos, Vec3 hit)
    {
        Direction front = state.getValue(FACING);
        Vec3 offset = hit.subtract(pos.getCenter());
        return 8 + 16 * (offset.x * front.getStepX() + offset.z * front.getStepZ());
    }

    //stores the puzzle, treasure and name
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof MoraJaiBlockEntity mjbe)
            mjbe.applyImplicitComponents(stack);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params)
    {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MoraJaiBlockEntity mjbe)
            for (ItemStack stack : drops)
                if (stack.is(asItem()))
                    mjbe.saveToItem(stack);
        return drops;
    }

    //drops the box in creative with its puzzle
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        if (!level.isClientSide && player.isCreative() && level.getBlockEntity(pos) instanceof MoraJaiBlockEntity mjbe)
        {
            ItemStack stack = new ItemStack(this);
            mjbe.saveToItem(stack);
            ItemEntity itementity = new ItemEntity(level, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, stack);
            itementity.setDefaultPickUpDelay();
            level.addFreshEntity(itementity);
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new MoraJaiBlockEntity(pos, state);
    }
}
