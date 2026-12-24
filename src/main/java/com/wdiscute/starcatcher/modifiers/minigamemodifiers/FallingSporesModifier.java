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

public class FallingSporesModifier extends AbstractAmbientParticlesModifier
{
    public static final MapCodec<FallingSporesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FallingSporesModifier::new));

    public FallingSporesModifier(float chancePerTick, String translationOverride)
    {
        super(chancePerTick, translationOverride);
    }

    @Override
    public AmbientFakeParticle createParticle()
    {
        AmbientFakeParticle particle = new AmbientFakeParticle(new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/particle/drip_fall.png"), 8, 8));
        particle.color = 0xff528038;
        particle.speedX = Utils.r.nextFloat() * 0.4f - 0.2f;
        particle.speedY = Utils.r.nextFloat() * 0.2f - 0.1f;
        particle.gravity = 0.003f;
        particle.scale = 0.8f + Utils.r.nextFloat() * 0.6f;
        return particle;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("falling_spores");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FallingSporesModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chancePerTick + ")";
    }
}
