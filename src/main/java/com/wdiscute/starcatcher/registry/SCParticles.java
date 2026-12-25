package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


public interface SCParticles
{
    DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, Starcatcher.MOD_ID);


    DeferredHolder<ParticleType<?>, SimpleParticleType> VALLEY_NOTIFICATION =
            PARTICLE_TYPES.register("valley_notification", () -> new SimpleParticleType(true));

    DeferredHolder<ParticleType<?>, SimpleParticleType> FISHING_BITING =
            PARTICLE_TYPES.register("fishing_biting", () -> new SimpleParticleType(true));

    DeferredHolder<ParticleType<?>, SimpleParticleType> FISHING_BITING_LAVA =
            PARTICLE_TYPES.register("fishing_biting_lava", () -> new SimpleParticleType(true));

    //vanilla bubble column particle that doesnt collide with the aquarium
    DeferredHolder<ParticleType<?>, SimpleParticleType> AQUARIUM_BUBBLE =
            PARTICLE_TYPES.register("aquarium_bubble", () -> new SimpleParticleType(false));

    DeferredHolder<ParticleType<?>, SimpleParticleType> SPARKLE =
            PARTICLE_TYPES.register("sparkle", () -> new SimpleParticleType(false));

    static void register(IEventBus eventBus)
    {
        PARTICLE_TYPES.register(eventBus);
    }

}
