package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.AmbientFakeParticle;
import com.wdiscute.starcatcher.minigame.FireflyFakeParticle;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class FirefliesModifier extends AbstractAmbientParticlesModifier
{
    public static final MapCodec<FirefliesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FirefliesModifier::new));

    public FirefliesModifier(float chancePerTick, String translationOverride)
    {
        super(chancePerTick, translationOverride);
    }

    @Override
    public AmbientFakeParticle createParticle()
    {
        FireflyFakeParticle particle = new FireflyFakeParticle(new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/particle/drip_fall.png"), 8, 8));
        particle.color = 0xffd8f060;
        return particle;
    }

    //only at night
    @Override
    public boolean canSpawn()
    {
        return Minecraft.getInstance().level.dayTime() % 24000 >= 12700;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("fireflies");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FirefliesModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chancePerTick + ")";
    }
}
