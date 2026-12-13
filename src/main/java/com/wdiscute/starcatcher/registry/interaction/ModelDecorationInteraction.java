package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ModelDecorationInteraction extends AbstractInteraction
{
    @Override
    public String getTypeName()
    {
        return "building";
    }

    private final Block soundBlock;

    //soundBlock is only used for the place and break sounds, the renderer ignores it
    public ModelDecorationInteraction(Block soundBlock)
    {
        this.soundBlock = soundBlock;
    }

    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (abe.decoration != null)
            return false;

        RandomSource r = abe.getLevel().getRandom();
        BlockState bs = soundBlock.defaultBlockState();

        abe.decoration = new Decoration.Placed(
                bs,
                this,
                getRandomOffset(decoration, r),
                getRandomScale(decoration, r),
                //front faces the player
                player.getDirection().getOpposite()
        );

        playPlacedSound(abe, bs);

        return true;
    }
}
