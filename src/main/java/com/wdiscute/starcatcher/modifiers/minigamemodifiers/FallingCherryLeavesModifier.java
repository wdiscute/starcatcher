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

public class FallingCherryLeavesModifier extends AbstractAmbientParticlesModifier
{
    public static final MapCodec<FallingCherryLeavesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FallingCherryLeavesModifier::new));

    public FallingCherryLeavesModifier(float chancePerTick, String translationOverride)
    {
        super(chancePerTick, translationOverride);
    }

    @Override
    public AmbientFakeParticle createParticle()
    {
        AmbientFakeParticle particle = new AmbientFakeParticle(new ScreenUtils.Image(ResourceLocation.withDefaultNamespace("textures/particle/cherry_" + Utils.r.nextInt(12) + ".png"), 3, 3));
        particle.speedX = -0.2f - Utils.r.nextFloat() * 0.4f;
        particle.speedY = 0.5f + Utils.r.nextFloat() * 0.5f;
        particle.rotation = Utils.r.nextFloat() * 360;
        particle.rotationSpeed = Utils.r.nextFloat() * 10 - 5;
        particle.scale = 1 + Utils.r.nextFloat();
        return particle;
    }

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("falling_cherry_leaves");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FallingCherryLeavesModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chancePerTick + ")";
    }
}
