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

public class SeaPickleInteraction extends AbstractInteraction
{
    @Override
    public String getTypeName()
    {
        return "plant";
    }

    //adding more pickles to an existing one also uses up the item
    @Override
    public boolean consumesItem(@org.jetbrains.annotations.Nullable Decoration.Placed before)
    {
        return true;
    }

    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (abe.ground != null)
        {
            //if there's already a sea pickle there
            if (abe.decoration != null && abe.decoration.bs().is(Blocks.SEA_PICKLE))
            {
                int pickles = abe.decoration.bs().getOptionalValue(SeaPickleBlock.PICKLES).orElse(1);
                if (pickles == 4)
                    return false;

                abe.decoration = abe.decoration
                        .withBS(abe.decoration.bs()
                                .setValue(SeaPickleBlock.PICKLES, pickles + 1));

                playPlacedSound(abe, abe.decoration.bs());
                return true;
            }

            //if there's a decoration and it is not a sea pickle, return false
            if (abe.decoration != null)
                return false;

            RandomSource r = abe.getLevel().getRandom();

            BlockState bs = Blocks.SEA_PICKLE.defaultBlockState();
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
