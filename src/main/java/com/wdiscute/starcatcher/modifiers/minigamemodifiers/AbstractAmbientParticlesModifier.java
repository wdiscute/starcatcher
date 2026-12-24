package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.wdiscute.starcatcher.minigame.AmbientFakeParticle;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.utils.Utils;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractAmbientParticlesModifier extends AbstractMinigameModifier
{
    public float chancePerTick;

    List<AmbientFakeParticle> particles = new ArrayList<>();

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
        particles.clear();

        //start with 5 seconds worth of particles
        for (int i = 0; i < 100; i++)
            tickParticles();
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        tickParticles();
    }

    private void tickParticles()
    {
        if (Utils.r.nextFloat() < chancePerTick && canSpawn())
            particles.add(createParticle());

        particles.removeIf(AmbientFakeParticle::tick);
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);
        particles.forEach(o -> o.render(guiGraphics, partialTick, width, height));
    }
}
