package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.AmbientFakeParticle;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.resources.ResourceLocation;

public class MyceliumParticlesModifier extends AbstractAmbientParticlesModifier
{
    public static final MapCodec<MyceliumParticlesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, MyceliumParticlesModifier::new));

    public MyceliumParticlesModifier(float chancePerTick, String translationOverride)
    {
        super(chancePerTick, translationOverride);
    }

    @Override
    public AmbientFakeParticle createParticle()
    {
        AmbientFakeParticle particle = new AmbientFakeParticle(new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/particle/generic_0.png"), 8, 8));
        particle.color = 0xff7a7378;
        particle.speedX = Utils.r.nextFloat() * 0.1f - 0.05f;
        particle.speedY = Utils.r.nextFloat() * 0.1f - 0.05f;
        particle.scale = 1 + Utils.r.nextFloat();
        particle.lifetime = 40 + Utils.r.nextInt(60);
        return particle;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("mycelium_particles");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[MyceliumParticlesModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chancePerTick + ")";
    }
}
