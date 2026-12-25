package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.effects.AnglersMightEffect;
import com.wdiscute.starcatcher.effects.ConchCallEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface SCEffects
{
    DeferredRegister<MobEffect> REGISTRY =
            DeferredRegister.create(Registries.MOB_EFFECT, Starcatcher.MOD_ID);

    DeferredHolder<MobEffect, MobEffect> ANGLERS_MIGHT = register("anglers_might", AnglersMightEffect::new);
    DeferredHolder<MobEffect, MobEffect> CONCH_CALL = register("conch_call", ConchCallEffect::new);

    static DeferredHolder<MobEffect, MobEffect> register(String name, Supplier<MobEffect> sup)
    {
        return REGISTRY.register(name, sup);
    }

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
