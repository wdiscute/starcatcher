package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.DripstoneSweetSpotBehaviour;
import com.wdiscute.starcatcher.registry.sweetspotbehaviour.TreasureSweetSpotBehaviour;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.List;

public class BurningSpotModifier extends AbstractInstancedMinigameModifier
{
    public final ActiveSweetSpot burningSpot;
    private final float multiplier;
    private int ticks = 0;

    public BurningSpotModifier(ActiveSweetSpot burningSpot, float multiplier)
    {
        this.burningSpot = burningSpot;
        this.multiplier = multiplier;
    }

    //sets a random spot on fire, null if none can burn
    public static BurningSpotModifier light(FishingMinigameScreen instance, ActiveSweetSpot spotToSkip, float multiplier)
    {
        List<ActiveSweetSpot> spots = instance.getActiveSweetSpots().stream().filter(o -> o != spotToSkip && canBurn(instance, o)).toList();
        if (spots.isEmpty()) return null;

        BurningSpotModifier fire = new BurningSpotModifier(spots.get(Utils.r.nextInt(spots.size())), multiplier);
        instance.addModifier(fire);
        return fire;
    }

    private static boolean canBurn(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        if (ass.removed) return false;
        if (!ass.canHit) return false;
        if (ass.reward <= 0) return false;
        if (ass.behaviour instanceof TreasureSweetSpotBehaviour) return false;

        //already burning
        return instance.getModifiers().stream().noneMatch(o -> o instanceof BurningSpotModifier fire && !fire.removed && fire.burningSpot == ass);
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        ticks++;

        if (burningSpot.removed) removed = true;
    }

    //was hit, or the spot is gone or can't be hit anymore
    public boolean isOut()
    {
        if (removed) return true;
        if (burningSpot.removed) return true;
        return !burningSpot.canHit;
    }

    @Override
    public int modifyHitbox(FishingMinigameScreen instance, ActiveSweetSpot ass, int size)
    {
        if (ass != burningSpot) return size;
        if (removed) return size;

        //width of the flames
        return Math.max(size, 34);
    }

    @Override
    public float modifyReward(FishingMinigameScreen instance, ActiveSweetSpot ass, float reward)
    {
        if (ass != burningSpot) return reward;
        if (removed) return reward;

        instance.addParticles(ass.pos, 30, 0xffff8400);
        burnHandle(instance);

        //goes out when hit
        removed = true;
        return reward * multiplier;
    }

    private void burnHandle(FishingMinigameScreen instance)
    {
        //already burning, start over
        for (AbstractMinigameModifier mod : instance.getModifiers())
        {
            if (mod instanceof BurnHandleWhileActiveModifier burn)
            {
                burn.restart();
                return;
            }
        }

        //2 seconds
        instance.addModifier(new BurnHandleWhileActiveModifier(40, 10, 7.5f, false));
    }

    @Override
    public void renderOnSweetSpot(FishingMinigameScreen instance, GuiGraphics guiGraphics, PoseStack poseStack, ActiveSweetSpot ass, float partialTick)
    {
        super.renderOnSweetSpot(instance, guiGraphics, poseStack, ass, partialTick);
        if (ass != burningSpot) return;
        if (ass.removed) return;
        if (removed) return;

        //2 flames covering the spot, 32 frames
        int frame = (int) (System.currentTimeMillis() / 60 % 32);
        int frame2 = (frame + 12) % 32;

        //quick fade in
        float alpha = Mth.clamp((ticks + partialTick) / 5, 0, 1);

        //outer layers of the wheel
        int yOffset = -9 * (int) ass.extraData.getOrDefault(53, 0);

        poseStack.pushPose();

        //falls with the dripstone
        if (ass.behaviour instanceof DripstoneSweetSpotBehaviour dssb && dssb.falling)
            poseStack.translate(0, dssb.fallTicks + partialTick, 0);

        ScreenUtils.setAlphaF(alpha);
        BurnHandleWhileActiveModifier.FIRE.render(guiGraphics, -8, -40 + yOffset, 0, 16 * frame, 16, 16);

        ScreenUtils.setAlphaF(alpha);
        BurnHandleWhileActiveModifier.FIRE.render(guiGraphics, -8, -33 + yOffset, 0, 16 * frame2, 16, 16);

        poseStack.popPose();
    }

    @Override
    public String toString()
    {
        return "[BurningSpotModifier@" + Integer.toHexString(hashCode()) + "] (multiplier: " + multiplier + " / ticks: " + ticks + ")";
    }
}
