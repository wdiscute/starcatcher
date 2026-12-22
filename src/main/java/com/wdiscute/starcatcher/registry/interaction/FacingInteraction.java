package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.blocks.clam.ClamBlock;
import com.wdiscute.starcatcher.fish.Rarity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FacingInteraction extends AbstractInteraction
{
    @Override
    public void onServerTick(AquariumBlockEntity abe)
    {
        BlockState bs = abe.decoration.bs();
        if (!bs.hasProperty(ClamBlock.HAS_PEARL)) return;
        if (bs.getValue(ClamBlock.HAS_PEARL)) return;

        //same odds as a random tick on a placed clam
        Level level = abe.getLevel();
        if (level.random.nextInt(4096) >= level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING)) return;
        if (level.random.nextFloat() <= 0.99f) return;

        //needs sand ground
        if (!abe.groundStack.toStack().is(ItemTags.SAND)) return;

        abe.decoration = abe.decoration.withBS(bs.setValue(ClamBlock.HAS_PEARL, true));
        abe.setChanged();
        level.sendBlockUpdated(abe.getBlockPos(), abe.getBlockState(), abe.getBlockState(), 0);
    }

    @Override
    public boolean use(AquariumBlockEntity abe, Player player, BlockHitResult hitResult)
    {
        BlockState bs = abe.decoration.bs();
        if (!bs.hasProperty(ClamBlock.HAS_PEARL)) return false;
        if (!bs.getValue(ClamBlock.HAS_PEARL)) return false;

        abe.decoration = abe.decoration.withBS(bs.setValue(ClamBlock.HAS_PEARL, false));

        //pops out of the clicked face
        if (!abe.getLevel().isClientSide())
        {
            Vec3 vec3 = hitResult.getLocation().add(Vec3.atLowerCornerOf(hitResult.getDirection().getNormal()).scale(0.25));
            ClamBlock.popPearl(abe.getLevel(), abe.getBlockPos(), vec3, bs.getValue(ClamBlock.GOLDEN));
        }

        return true;
    }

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

            //golden clams and conches
            if (bs.hasProperty(ClamBlock.GOLDEN))
                bs = bs.setValue(ClamBlock.GOLDEN, Rarity.isGolden(is));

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
