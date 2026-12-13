package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.registry.SCBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class NavalMineInteraction extends ModelDecorationInteraction
{
    public NavalMineInteraction()
    {
        super(Blocks.IRON_BLOCK);
    }

    @Override
    public String getTypeName()
    {
        return "mine";
    }

    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        //needs a ground, or to be on the bottom aquarium
        if (abe.ground == null && abe.getLevel().getBlockState(abe.getBlockPos().below()).is(SCBlocks.AQUARIUM))
        {
            player.displayClientMessage(Component.translatable("block.starcatcher.aquarium.needs_ground"), true);
            return false;
        }

        if (!super.interact(decoration, abe, is, player))
            return false;

        //random direction and the seed picks the size
        RandomSource r = abe.getLevel().getRandom();
        abe.decoration = abe.decoration.withYaw(r.nextFloat() * 360f).withSeed(r.nextFloat());

        return true;
    }
}
