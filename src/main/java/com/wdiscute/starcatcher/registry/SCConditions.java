package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.compat.CreateFishCondition;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

public interface SCConditions
{
    static void register(IEventBus eventBus)
    {
        eventBus.addListener(SCConditions::registerSerializers);
    }

    static void registerSerializers(RegisterEvent event)
    {
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS))
            CraftingHelper.register(new CreateFishCondition.Serializer());
    }
}
