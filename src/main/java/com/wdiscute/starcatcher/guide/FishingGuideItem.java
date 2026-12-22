package com.wdiscute.starcatcher.guide;

import com.wdiscute.starcatcher.data.network.CBPlayerStructuresPayload;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.blocks.display.DisplayBlock;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.data.SignedGuide;
import com.wdiscute.starcatcher.registry.SCSounds;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FishingGuideItem extends Item
{
    public FishingGuideItem(Properties p)
    {
        super(p.stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        //if clicked on empty lectern
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(clickedPos);
        if (blockState.is(Blocks.LECTERN))
        {
            if (!blockState.getValue(LecternBlock.HAS_BOOK))
            {
                level.setBlockAndUpdate(clickedPos, SCBlocks.DISPLAY.get().defaultBlockState()
                        .setValue(DisplayBlock.HAS_ITEM, true)
                        .setValue(BlockStateProperties.WATERLOGGED, false)
                );

                if (level.getBlockEntity(clickedPos) instanceof DisplayBlockEntity dbe)
                {
                    dbe.setItem(context.getItemInHand().consumeAndReturn(1, context.getPlayer()));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand)
    {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level.isClientSide)
        {
            if (SCDataComponents.has(player.getItemInHand(usedHand), SCDataComponents.SIGNED_GUIDE))
                FishingGuideScreen.open(BlockPos.ZERO, SCDataComponents.get(player.getItemInHand(usedHand), SCDataComponents.SIGNED_GUIDE));
            else
                FishingGuideScreen.open(BlockPos.ZERO, null);
        }
        else
        {
            CBPlayerStructuresPayload.send((ServerPlayer) player, true);

            level.playSound(null, player.blockPosition(), SCSounds.PAGE_TURN.get(), SoundSource.PLAYERS);


            //return if not signed
            if (!SCDataComponents.has(stack, SCDataComponents.SIGNED_GUIDE))
                return InteractionResultHolder.success(stack);

            SignedGuide.onOpened(stack, (ServerPlayer) player);
        }
        return InteractionResultHolder.success(stack);
    }
}
