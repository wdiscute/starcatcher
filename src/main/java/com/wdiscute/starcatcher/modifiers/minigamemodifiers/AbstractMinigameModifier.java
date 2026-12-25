package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

import java.util.List;

public abstract class AbstractMinigameModifier implements Modifier
{
    final String translationOverride;

    @Override
    public final List<Component> getDescription(boolean shift)
    {
        if(translationOverride.equals("hide")) return List.of();

        if(translationOverride.isEmpty())
        {
            return getNonOverriddenDescription(shift);
        }

        return List.of(Component.translatable(translationOverride));
    }

    public List<Component> getNonOverriddenDescription(boolean shift)
    {
        return List.of(Component.translatable("tooltip.modifier." + getIdentifier().toLanguageKey()));
    }

    public void mouseScrolled(FishingMinigameScreen instance, double mouseX, double mouseY, double scrollX, double scrollY)
    {
    }

    protected AbstractMinigameModifier(String translationOverride)
    {
        this.translationOverride = translationOverride;
    }

    public void onAdd(FishingMinigameScreen instance)
    {
    }

    /**
     * Runs on every active modifier when another one is about to be added.
     * Use it to refresh or merge with the new modifier
     *
     * @return whether the new modifier was taken in, it doesn't get added
     */
    public boolean onModifierAdded(FishingMinigameScreen instance, AbstractMinigameModifier mod)
    {
        return false;
    }

    /**
     * Runs when removed or the minigame ends
     */
    public void onRemove(FishingMinigameScreen instance)
    {
    }

    /**
     * Transforms an ActiveSweetSpot before it gets added.
     * Setting spot removed to true cancels it
     */
    public ActiveSweetSpot onSpotAdded(FishingMinigameScreen instance, ActiveSweetSpot spot)
    {
        return spot;
    }

    /**
     * Runs right before the sweetSpotBehaviour hit
     *
     * @return whether the hit should be cancelled, the spot is skipped and it's a miss if no other spot is hit
     */
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        return false;
    }

    public void onMiss(FishingMinigameScreen instance)
    {
    }

    /**
     * Changes the size of the hitbox of a spot, in degrees.
     * Spots that can't be hit still can't be hit
     */
    public int modifyHitbox(FishingMinigameScreen instance, ActiveSweetSpot ass, int size)
    {
        return size;
    }

    /**
     * Changes the progress given by a hit, only runs for spots with a positive reward.
     * Treasure spots don't give progress, so it doesn't run for them
     */
    public float modifyReward(FishingMinigameScreen instance, ActiveSweetSpot ass, float reward)
    {
        return reward;
    }

    /**
     * Runs on a miss, before anything else happens
     *
     * @return whether the miss should be ignored, onMiss doesn't run and there's no penalty
     */
    public boolean forgiveMiss(FishingMinigameScreen instance)
    {
        return false;
    }

    public void tick(FishingMinigameScreen instance)
    {
    }

    public void onKeyPress(FishingMinigameScreen instance, int key, int scanCode, int keyModifiers)
    {
    }

    public boolean shouldDarkenWheel(FishingMinigameScreen instance)
    {
        return false;
    }

    public void onKeyReleased(FishingMinigameScreen instance, int key, int scanCode, int keyModifiers)
    {
    }

    public void renderBackground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
    }

    public void renderForeground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
    }

    /**
     * Ignores the minigame scale and offset configs, so it lines up with the edges of the screen
     */
    public void renderScreenOverlay(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
    }

    /**
     * Disables rendering the included handle
     */
    public boolean disableHandleRendering(FishingMinigameScreen instance)
    {
        return false;
    }

    /**
     * Has the correctly rotated poseStack already
     */
    public void renderOnHandle(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, Matrix3x2fStack poseStack, float partialTick)
    {
    }

    public boolean disableSweetSpotRendering(FishingMinigameScreen instance, ActiveSweetSpot spot)
    {
        return false;
    }

    public void renderOnSweetSpot(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, Matrix3x2fStack poseStack, ActiveSweetSpot spot, float partialTick)
    {
    }

    public boolean forceAwardTreasure(FishingMinigameScreen instance)
    {
        return false;
    }

    public boolean skipHitParticles(FishingMinigameScreen instance)
    {
        return false;
    }

    public boolean skipMissSound(FishingMinigameScreen instance)
    {
        return false;
    }

    public boolean skipHitSound(FishingMinigameScreen instance)
    {
        return false;
    }

    public boolean flipRodAndProgressDisplay(FishingMinigameScreen instance)
    {
        return false;
    }

    public boolean preventLosingMinigame(FishingMinigameScreen fishingMinigameScreen)
    {
        return false;
    }

    public boolean canHitSpot(FishingMinigameScreen fishingMinigameScreen, ActiveSweetSpot ass)
    {
        return true;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Modifier m)) return false;

        Tag tag = Modifier.encode(this);
        if (tag == null) return false;

        //same encoded data
        return tag.equals(Modifier.encode(m));
    }

    @Override
    public int hashCode()
    {
        Tag tag = Modifier.encode(this);
        if (tag == null) return System.identityHashCode(this);

        return tag.hashCode();
    }
}
