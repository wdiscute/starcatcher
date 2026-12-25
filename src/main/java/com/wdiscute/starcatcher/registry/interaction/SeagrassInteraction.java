package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class SeagrassInteraction extends AbstractInteraction
{
    @Override
    public String getTypeName()
    {
        return "plant";
    }

    @Override
    public void onDestroyed(Decoration.Placed decoration, AquariumBlockEntity abe, Player player)
    {
        if (decoration.bs().is(Blocks.TALL_SEAGRASS))
        {
            DoubleBlockHalf half = decoration.bs().getOptionalValue(TallSeagrassBlock.HALF).orElse(DoubleBlockHalf.UPPER);
            BlockPos relatedBlock = half == DoubleBlockHalf.LOWER ? abe.getBlockPos().above() : abe.getBlockPos().below();

            if (abe.getLevel().getBlockEntity(relatedBlock) instanceof AquariumBlockEntity related)
            {
                //the item is stored on whichever half was placed first
                if (related.decoration != null)
                    returnItem(related.decoration.item(), related, player);

                related.decoration = null;
                related.sync();
            }
        }

        super.onDestroyed(decoration, abe, player);
    }

    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (abe.ground != null)
        {
            if (abe.decoration != null)
                return false;

            RandomSource r = abe.getLevel().getRandom();

            BlockState bs = Blocks.SEAGRASS.defaultBlockState();
            abe.decoration = new Decoration.Placed(
                    bs,
                    this,
                    getRandomOffset(decoration, r),
                    getRandomScale(decoration, r)
            );
            playPlacedSound(abe, bs);
            return true;
        }
        else
        {
            player.displayClientMessage(Component.translatable("block.starcatcher.aquarium.needs_ground"), true);
            return false;
        }
    }
}
