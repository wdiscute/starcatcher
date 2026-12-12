package com.wdiscute.starcatcher.registry.tackleskin;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.registry.SCSounds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLLoader;

public abstract class AbstractTackleSkin
{

    public void onBiting(Player player, Entity bobber)
    {
        RandomSource random = player.level().getRandom();
        bobber.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 0.4F, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
    }

    public void onMinigameStarted(Player player)
    {
    }

    public void onCast(Player player)
    {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (player.level().getRandom().nextFloat() * 0.4F + 0.8F));
    }

    public void onRetrieve(Player player)
    {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 0.4F / (player.level().getRandom().nextFloat() * 0.4F + 0.8F));
    }

    public void onMissed(Player player)
    {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    public void onSuccessfulMinigame(Player player)
    {
        if (FMLLoader.getCurrent().getDist().isClient() && SCConfig.ENABLE_VILLAGER_SOUNDS.get())
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SCSounds.TACKLE_SKIN_CATCH.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    public void onFailedMinigame(Player player)
    {
        if (FMLLoader.getCurrent().getDist().isClient() && SCConfig.ENABLE_VILLAGER_SOUNDS.get())
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SCSounds.TACKLE_SKIN_FAIL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    public void onTick(FishingBobEntity bobEntity)
    {

    }
}
