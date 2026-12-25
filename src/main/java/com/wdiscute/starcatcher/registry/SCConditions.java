package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.CreateFishCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public interface SCConditions
{
    DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Starcatcher.MOD_ID);

    Supplier<MapCodec<? extends ICondition>> CREATE_FISH =
            CONDITION_CODECS.register("create_fish", () -> CreateFishCondition.CODEC);

    static void register(IEventBus eventBus)
    {
        CONDITION_CODECS.register(eventBus);
    }
}
