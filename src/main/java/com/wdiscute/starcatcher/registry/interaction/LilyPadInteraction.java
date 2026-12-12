package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class LilyPadInteraction extends AbstractInteraction
{
    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (abe.decoration != null)
            return false;

        RandomSource r = abe.getLevel().getRandom();
        BlockState bs = Blocks.LILY_PAD.defaultBlockState();

        //faces exactly where the player was looking, like boats
        abe.decoration = new Decoration.Placed(
                bs,
                this,
                getRandomOffset(decoration, r),
                getRandomScale(decoration, r)
        ).withYaw(player.getYRot());

        playPlacedSound(abe, bs);

        return true;
    }
}
