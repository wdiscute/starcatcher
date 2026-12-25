package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.Utils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.nikdo53.neobackports.registry.DeferredItem;

import java.util.List;

public interface CreateCompat
{
    DeferredItem<Item> COGGILL = SCItems.registerBucketFish("coggill");
    DeferredItem<Item> MECHANICAL_BRASS_SNAIL = SCItems.registerBucketFish("mechanical_brass_snail");
    DeferredItem<Item> MECHANICAL_SNAIL = SCItems.registerBucketFish("mechanical_snail");
    DeferredItem<Item> PHILLIPSFISH = SCItems.registerBucketFish("phillipsfish");
    DeferredItem<Item> VALVE = SCItems.registerBucketFish("valve");
    DeferredItem<Item> PIPEHEAD = SCItems.registerBucketFish("pipehead");
    DeferredItem<Item> COGTOPUS = SCItems.registerBucketFish("cogtopus");
    DeferredItem<Item> EEL_DYNAMO = SCItems.registerNonBucketFish("eel_dynamo");
    DeferredItem<Item> DRIVE_PIKE = SCItems.registerLavaBucketFish("drive_pike");
    DeferredItem<Item> BRASSGILL = SCItems.registerLavaBucketFish("brassgill");
    DeferredItem<Item> MEKA_AGAVE_BREAM = SCItems.registerBucketFish("meka_agave_bream");

    List<DeferredItem<Item>> CREATE_COMPAT_FISH = List.of(
            COGGILL,
            MECHANICAL_BRASS_SNAIL,
            MECHANICAL_SNAIL,
            PHILLIPSFISH,
            VALVE,
            PIPEHEAD,
            COGTOPUS,
            EEL_DYNAMO,
            DRIVE_PIKE,
            BRASSGILL,
            MEKA_AGAVE_BREAM
    );

    static void register()
    {
    }

    //create fish that can't be caught in this world
    static boolean isDisabled(Item item, RegistryAccess registryAccess)
    {
        if (CREATE_COMPAT_FISH.stream().noneMatch(o -> o.get().equals(item))) return false;
        return !FishApi.getRegistry(registryAccess).containsKey(Utils.rl("create", BuiltInRegistries.ITEM.getKey(item).getPath()));
    }
}
