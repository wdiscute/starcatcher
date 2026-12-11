package com.wdiscute.starcatcher.fish;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.FishOfTheDaySavedData;
import com.wdiscute.starcatcher.data.network.CBFishOfTheDayPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * One fish is picked every minecraft day (overworld day time).
 * Server keeps it in {@link FishOfTheDaySavedData}, client gets it synced on login and whenever it changes.
 */
public class FishOfTheDay
{
    public static final long TICKS_PER_DAY = 24000L;

    //synced from server, MISSINGNO if none
    private static ResourceLocation clientFish = Starcatcher.MISSINGNO;

    public static void tick(MinecraftServer server)
    {
        //once per second is plenty
        if (server.getTickCount() % 20 != 0) return;

        ServerLevel overworld = server.overworld();
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(overworld);
        long day = overworld.getDayTime() / TICKS_PER_DAY;

        //reroll on a new day, or if the fish was removed by a datapack
        boolean removed = !data.getFish().equals(Starcatcher.MISSINGNO) && FishApi.getFP(overworld, data.getFish()) == null;
        if (data.getDay() != day || removed)
            reroll(overworld, day);
    }

    public static void reroll(ServerLevel level, long day)
    {
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(level);
        ResourceLocation old = data.getFish();

        //only fishes that can actually be caught somewhere
        List<FishProperties> fishes = FishApi.getFishes(level).stream().filter(o -> o.baseChance() > 0).toList();

        ResourceLocation rolled = Starcatcher.MISSINGNO;

        if (!fishes.isEmpty())
        {
            FishProperties fp = fishes.get(level.getRandom().nextInt(fishes.size()));
            ResourceLocation key = FishApi.getKey(level, fp);
            if (key != null) rolled = key;
        }

        data.set(day, rolled);

        if (!rolled.equals(old))
            PacketDistributor.sendToAllPlayers(new CBFishOfTheDayPayload(rolled));
    }

    public static void set(ServerLevel level, ResourceLocation fish)
    {
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(level);
        data.set(level.getServer().overworld().getDayTime() / TICKS_PER_DAY, fish);
        PacketDistributor.sendToAllPlayers(new CBFishOfTheDayPayload(fish));
    }

    public static void syncToPlayer(ServerPlayer sp)
    {
        PacketDistributor.sendToPlayer(sp, new CBFishOfTheDayPayload(getKey(sp.level())));
    }

    /**
     * @param level any level, client or server. If null it uses the client level or the running server
     * @return the fish of the day key, MISSINGNO if none
     */
    public static ResourceLocation getKey(@Nullable Level level)
    {
        if (level == null)
        {
            if (FMLLoader.getDist().isClient())
                return clientFish;

            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) return Starcatcher.MISSINGNO;
            level = server.overworld();
        }

        if (level.isClientSide) return clientFish;

        return FishOfTheDaySavedData.get((ServerLevel) level).getFish();
    }

    /**
     * @return the fish of the day, or null if none
     */
    @Nullable
    public static FishProperties getFP(@Nullable Level level)
    {
        ResourceLocation key = getKey(level);
        if (key.equals(Starcatcher.MISSINGNO)) return null;

        if (level == null)
        {
            if (FMLLoader.getDist().isClient())
                level = Starcatcher.Client.getLevel();
            else if (ServerLifecycleHooks.getCurrentServer() != null)
                level = ServerLifecycleHooks.getCurrentServer().overworld();
        }

        if (level == null) return null;

        return FishApi.getFP(level, key);
    }

    public static boolean is(@Nullable Level level, @Nullable FishProperties fp)
    {
        if (fp == null) return false;
        FishProperties fotd = getFP(level);
        return fotd != null && fotd.equals(fp);
    }

    public static boolean is(@Nullable Level level, ItemStack stack)
    {
        if (stack.isEmpty()) return false;
        FishProperties fotd = getFP(level);
        return fotd != null && fotd.catchInfo().fish().toStack().is(stack.getItem());
    }

    public static ResourceLocation getClientFish()
    {
        return clientFish;
    }

    public static void setClientFish(ResourceLocation fish)
    {
        clientFish = fish;
    }
}
