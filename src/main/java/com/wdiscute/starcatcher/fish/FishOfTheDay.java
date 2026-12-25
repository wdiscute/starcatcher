package com.wdiscute.starcatcher.fish;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.StarcatcherClient;
import com.wdiscute.starcatcher.data.FishOfTheDaySavedData;
import com.wdiscute.starcatcher.data.network.CBFishOfTheDayPayload;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.sky.StarData;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.loading.FMLLoader;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * One fish is picked every night, when the moon rises (overworld day time), from the stars that show on that night's moon phase.
 * Server keeps it in {@link FishOfTheDaySavedData}, client gets it synced on login and whenever it changes.
 */
public class FishOfTheDay
{
    public static final long TICKS_PER_DAY = 24000L;

    //day time the sun sets and the moon rises on the other side, solved from the overworld's celestial angle on first use
    private static long moonriseTicks = -1;

    //synced from server, MISSINGNO if none
    private static ResourceLocation clientFish = Starcatcher.MISSINGNO;

    public static void tick(MinecraftServer server)
    {
        if (server.getTickCount() % 60 != 0) return;

        ServerLevel overworld = server.overworld();
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(overworld);
        long night = getNight(overworld);

        //reroll when the moon rises, or if the fish was removed by a datapack
        boolean removed = !data.getFish().equals(Starcatcher.MISSINGNO) && FishApi.getFP(overworld, data.getFish()) == null;
        if (data.getDay() != night || removed)
            reroll(overworld, night);
    }

    /**
     * @return which night it is, goes up by one every moonrise. Daytime counts as the night before it
     */
    public static long getNight(ServerLevel level)
    {
        ServerLevel overworld = level.getServer().overworld();
        return Math.floorDiv(overworld.getDayTime() - getMoonriseTicks(overworld), TICKS_PER_DAY);
    }

    //first day time after noon where the sun reaches the horizon (celestial angle 0.25), the moon rises opposite to it
    private static long getMoonriseTicks(ServerLevel overworld)
    {
        if (moonriseTicks != -1) return moonriseTicks;

        moonriseTicks = 12000;
        for (long t = 6000; t < 18000; t++)
        {
            if (overworld.dimensionType().timeOfDay(t) >= 0.25f)
            {
                moonriseTicks = t;
                break;
            }
        }

        return moonriseTicks;
    }

    public static void reroll(ServerLevel level, long night)
    {
        ServerLevel overworld = level.getServer().overworld();
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(overworld);
        ResourceLocation old = data.getFish();

        //moon phase of that night, same one the star sky uses
        int moonPhase = overworld.dimensionType().moonPhase(night * TICKS_PER_DAY + getMoonriseTicks(overworld));

        //only fishes that can be caught somewhere and whose star is in the sky tonight
        Registry<FishProperties> registry = FishApi.getRegistry(overworld);
        List<FishProperties> fishes = new ArrayList<>();
        for (Map.Entry<ResourceKey<FishProperties>, StarData> entry : registry.getDataMap(SCDataMaps.STAR).entrySet())
        {
            FishProperties fp = registry.get(entry.getKey());
            if (fp == null) continue;
            if (!FishApi.isFish(fp)) continue;
            if (fp.baseChance() <= 0) continue;
            if (!entry.getValue().showsOnMoonPhase(moonPhase)) continue;
            fishes.add(fp);
        }

        //not the same fish twice in a row
        if (fishes.size() > 1)
            fishes.remove(FishApi.getFP(overworld, old));

        ResourceLocation rolled = Starcatcher.MISSINGNO;

        if (!fishes.isEmpty())
        {
            FishProperties fp = fishes.get(level.getRandom().nextInt(fishes.size()));
            ResourceLocation key = FishApi.getKey(level, fp);
            if (key != null) rolled = key;
        }

        data.set(night, rolled);

        if (!rolled.equals(old))
            PacketDistributorNeo.sendToAllPlayers(new CBFishOfTheDayPayload(rolled));
    }

    public static void set(ServerLevel level, ResourceLocation fish)
    {
        FishOfTheDaySavedData data = FishOfTheDaySavedData.get(level);
        data.set(getNight(level), fish);
        PacketDistributorNeo.sendToAllPlayers(new CBFishOfTheDayPayload(fish));
    }

    public static void syncToPlayer(ServerPlayer sp)
    {
        PacketDistributorNeo.sendToPlayer(sp, new CBFishOfTheDayPayload(getKey(sp.level())));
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
                level = StarcatcherClient.getLevel();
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
