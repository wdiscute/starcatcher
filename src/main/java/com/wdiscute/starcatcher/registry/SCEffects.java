package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.effects.AnglersMightEffect;
import com.wdiscute.starcatcher.effects.ConchCallEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredHolder;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.function.Supplier;

public interface SCEffects
{
    DeferredRegisterTyped<MobEffect> REGISTRY =
            DeferredRegisterTyped.create(Registries.MOB_EFFECT, Starcatcher.MOD_ID);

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
