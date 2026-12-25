package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.wdiscute.starcatcher.minigame.AmbientFakeParticle;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.utils.Utils;

public abstract class AbstractAmbientParticlesModifier extends AbstractMinigameModifier
{
    public float chancePerTick;

    protected AbstractAmbientParticlesModifier(float chancePerTick, String translationOverride)
    {
        super(translationOverride);
        this.chancePerTick = chancePerTick;
    }

    public abstract AmbientFakeParticle createParticle();

    public boolean canSpawn()
    {
        return true;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);

        //start with 5 seconds worth of particles
        for (int i = 100; i > 0; i--)
        {
            if (Utils.r.nextFloat() < chancePerTick && canSpawn())
            {
                AmbientFakeParticle particle = createParticle();
                boolean gone = false;

                for (int j = 0; j < i; j++)
                    if (!gone) gone = particle.tick();

                if (!gone) instance.addAmbientParticle(particle);
            }
        }
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        if (Utils.r.nextFloat() < chancePerTick && canSpawn())
            instance.addAmbientParticle(createParticle());
    }
}
