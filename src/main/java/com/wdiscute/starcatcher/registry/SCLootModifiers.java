package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.datagen.DGSCLootModifiers;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public interface SCLootModifiers
{
    DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Starcatcher.MOD_ID);

    Supplier<Codec<? extends IGlobalLootModifier>> ADD_TABLE =
            LOOT_MODIFIER_SERIALIZERS.register("add_table", () -> DGSCLootModifiers.AddTableModifier.CODEC);

    Supplier<Codec<? extends IGlobalLootModifier>> COPY_CATCH =
            LOOT_MODIFIER_SERIALIZERS.register("copy_catch", () -> DGSCLootModifiers.CopyCatchModifier.CODEC);

    static void register(IEventBus eventBus)
    {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
