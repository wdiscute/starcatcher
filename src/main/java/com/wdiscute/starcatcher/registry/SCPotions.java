package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface SCPotions
{
    DeferredRegister<Potion> REGISTRY = DeferredRegister.create(Registries.POTION, Starcatcher.MOD_ID);

    //3 minutes
    Holder<Potion> ANGLERS_MIGHT = REGISTRY.register("anglers_might", () -> new Potion("anglers_might", new MobEffectInstance(SCEffects.ANGLERS_MIGHT, 3600)));

    //8 minutes, + redstone
    Holder<Potion> LONG_ANGLERS_MIGHT = REGISTRY.register("long_anglers_might", () -> new Potion("anglers_might", new MobEffectInstance(SCEffects.ANGLERS_MIGHT, 9600)));

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
