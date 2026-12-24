package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.CherryLeafFakeParticle;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.utils.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class FallingCherryLeavesModifier extends AbstractMinigameModifier
{
    public float chancePerTick;

    List<CherryLeafFakeParticle> leaves = new ArrayList<>();

    public static final MapCodec<FallingCherryLeavesModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("chance_per_tick").forGetter(o -> o.chancePerTick),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FallingCherryLeavesModifier::new));

    public FallingCherryLeavesModifier(float chancePerTick, String translationOverride)
    {
        super(translationOverride);
        this.chancePerTick = chancePerTick;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        leaves.clear();
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);

        if (Utils.r.nextFloat() < chancePerTick)
            leaves.add(new CherryLeafFakeParticle());

        leaves.removeIf(CherryLeafFakeParticle::tick);
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphics guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);
        leaves.forEach(o -> o.render(guiGraphics, partialTick, width, height));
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
