package com.wdiscute.starcatcher.registry.items;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.baitentity.ThrownBaitEntity;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.IncreaseChanceModifier;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class TargetedBaitItem extends Item
{
    public TargetedBaitItem(Properties p)
    {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);

        //config
        if (!SCConfig.ENABLE_TARGETED_BAIT_THROWING.get()) return InteractionResultHolder.pass(stack);

        FishProperties fp = getFish(level, stack);

        //only bucketable fish can be spawned
        if (fp == null) return InteractionResultHolder.pass(stack);
        if (!fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES)) return InteractionResultHolder.pass(stack);

        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SCSounds.BOTTLE_THROW_WHOOSH.get(),
                SoundSource.NEUTRAL,
                0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
        );

        if (!level.isClientSide())
        {
            ThrownBaitEntity tbe = new ThrownBaitEntity(level, player);
            tbe.setItem(stack);
            tbe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F, 1.0F);
            level.addFreshEntity(tbe);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static FishProperties getFish(Level level, ItemStack stack)
    {
        for (Modifier modifier : SCDataComponents.getOrDefault(stack, SCDataComponents.MODIFIERS, List.of()))
            if (modifier instanceof IncreaseChanceModifier icm)
                return level.registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).get(icm.rl);

        return null;
    }
}
