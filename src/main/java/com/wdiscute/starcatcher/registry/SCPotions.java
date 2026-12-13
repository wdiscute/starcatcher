package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredHolder;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

public interface SCPotions
{
    DeferredRegisterTyped<Potion> REGISTRY = DeferredRegisterTyped.create(Registries.POTION, Starcatcher.MOD_ID);

    //3 minutes
    DeferredHolder<Potion, Potion> ANGLERS_MIGHT = REGISTRY.register("anglers_might", () -> new Potion("anglers_might", new MobEffectInstance(SCEffects.ANGLERS_MIGHT.get(), 3600)));

    //8 minutes, + redstone
    DeferredHolder<Potion, Potion> LONG_ANGLERS_MIGHT = REGISTRY.register("long_anglers_might", () -> new Potion("anglers_might", new MobEffectInstance(SCEffects.ANGLERS_MIGHT.get(), 9600)));

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
