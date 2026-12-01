package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.blocks.clam.ClamBlock;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FacingInteraction extends AbstractInteraction
{
    @Override
    public boolean interact(Decoration decoration, AquariumBlockEntity abe, ItemStack is, Player player)
    {
        if (is.getItem() instanceof BlockItem block)
        {
            if (abe.decoration != null)
                return false;

            RandomSource r = abe.getLevel().getRandom();

            BlockState bs = block.getBlock().defaultBlockState();

            //clams are placed without a pearl
            if (bs.hasProperty(ClamBlock.HAS_PEARL))
                bs = bs.setValue(ClamBlock.HAS_PEARL, false);

            abe.decoration = new Decoration.Placed(
                    bs,
                    this,
                    getRandomOffset(decoration, r),
                    getRandomScale(decoration, r),
                    player.getDirection().getOpposite()
            );

            if (bs.hasProperty(SkullBlock.ROTATION))
            {
                abe.decoration = abe.decoration.withBS(bs.setValue(SkullBlock.ROTATION, 0));

                float yaw = Math.round((player.getYRot() + 180f) / 22.5f) * 22.5f;
                abe.decoration = abe.decoration.withYaw(yaw);
            }

            abe.getLevel().playLocalSound(abe.getBlockPos(),
                    bs.getSoundType(abe.getLevel(), abe.getBlockPos(), player).getPlaceSound(),
                    SoundSource.BLOCKS,
                    1.0F, 1.0F,
                    false);

            return true;
        }

        return false;
    }
}
