package com.wdiscute.starcatcher.blocks.clam;

import com.wdiscute.starcatcher.registry.SCEffects;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class ConchItem extends BlockItem
{
    public ConchItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);

        if (!level.isClientSide())
        {
            level.playSound(null, player.blockPosition(), SCSounds.CONCH_HORN.get(), SoundSource.PLAYERS, 4f, 1f);

            //players within 16 blocks get a minute of faster bites
            for (Player p : level.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(16)))
                p.addEffect(new MobEffectInstance(SCEffects.CONCH_CALL, 1200));
        }

        //one minute cooldown
        player.getCooldowns().addCooldown(stack, 1200);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack)
    {
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity)
    {
        return 40;
    }
}
