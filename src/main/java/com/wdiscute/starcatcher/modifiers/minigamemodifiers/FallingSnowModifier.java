package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.AmbientFakeParticle;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;

public class FallingSnowModifier extends AbstractAmbientParticlesModifier
{
    public static final MapCodec<FallingSnowModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FallingSnowModifier::new));

    public FallingSnowModifier(float chancePerTick, String translationOverride)
    {
        super(chancePerTick, translationOverride);
    }

    @Override
    public AmbientFakeParticle createParticle()
    {
        AmbientFakeParticle particle = new AmbientFakeParticle(new ScreenUtils.Image(Identifier.withDefaultNamespace("textures/environment/snow.png"), 64, 256));
        particle.size = 3;

        int shape = Utils.r.nextInt(4);

        //plus
        if (shape == 0)
        {
            particle.textureX = 23;
            particle.textureY = 19;
        }
        //cross
        else if (shape == 1)
        {
            particle.textureX = 55;
            particle.textureY = 15;
        }
        //ring
        else if (shape == 2)
        {
            particle.textureX = 42;
            particle.textureY = 0;
        }
        //dot
        else
        {
            particle.textureX = 36;
            particle.textureY = 14;
        }

        particle.speedX = Utils.r.nextFloat() * 0.4f - 0.2f;
        particle.speedY = 0.6f + Utils.r.nextFloat() * 0.5f;
        return particle;
    }

    //only while it's snowing on the player
    @Override
    public boolean canSpawn()
    {
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos bp = Minecraft.getInstance().player.blockPosition();

        if (!level.isRaining()) return false;
        return level.getBiome(bp).value().getPrecipitationAt(bp, level.getSeaLevel()) == Biome.Precipitation.SNOW;
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("falling_snow");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[FallingSnowModifier@" + Integer.toHexString(hashCode()) + "] (chance: " + chancePerTick + ")";
    }
}
