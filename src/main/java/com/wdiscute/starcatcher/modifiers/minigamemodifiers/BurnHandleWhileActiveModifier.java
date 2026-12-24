package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.sounds.SoundEvents;

public class BurnHandleWhileActiveModifier extends AbstractTimedModifier
{
    public static final ScreenUtils.Image FIRE = new ScreenUtils.Image(
            Starcatcher.rl("textures/gui/minigame/modifiers/burn_fire.png"), 16, 512
    );

    private int rampTime;
    private float extraSpeed;

    public BurnHandleWhileActiveModifier(int length, int rampTime, float extraSpeed)
    {
        super(length);
        this.length = length;
        this.rampTime = rampTime;
        this.extraSpeed = extraSpeed;
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
        super.renderForeground(instance, guiGraphics, partialTick, width, height);

        float alpha = getAlpha(partialTick);

        long animationTime = System.currentTimeMillis() % 2000;
        int offset = (int) (animationTime * 33 / 2000);
        int offset2 = (offset + 12) % 33;

        ScreenUtils.setColorF(alpha, 1, 1, 1);
        FIRE.render(guiGraphics, width / 2 - 8, height / 2 - 16, 0, 16 * offset, 16, 16);

        ScreenUtils.setColorF(alpha, 1, 1, 1);
        FIRE.render(guiGraphics, width / 2 - 8, height / 2 - 8, 0, 16 * offset2, 16, 16);
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        restart();
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        super.tick(instance);
        tickAlpha(rampTime);

        float currentSpeed = instance.handleSpeed;

        float increaseValueEveryTick = Math.abs(extraSpeed) / rampTime;

        float targetSpeed = instance.handleBaseSpeed + extraSpeed;

        //who knows wtf is going on here tbh
        //speed up / starting
        if (tickCount <= rampTime)
        {
            //if the increase is bigger than the target speed, set to target speed, otherwise increase by the value every tick
            instance.handleSpeed = Math.abs(currentSpeed) + increaseValueEveryTick > targetSpeed ? targetSpeed : currentSpeed + Math.signum(currentSpeed) * increaseValueEveryTick;
        }

        //slowdown / ending
        if (tickCount >= length - rampTime)
        {
            float newHandleSpeed = currentSpeed - Math.signum(currentSpeed) * increaseValueEveryTick;
            instance.handleSpeed = Math.abs(instance.handleBaseSpeed) < newHandleSpeed ? newHandleSpeed : instance.handleBaseSpeed;
        }
    }

    //start over when burned again, keeps the strongest burn
    @Override
    public boolean onModifierAdded(FishingMinigameScreen instance, AbstractMinigameModifier mod)
    {
        if (!(mod instanceof BurnHandleWhileActiveModifier burn)) return false;

        if (Math.abs(burn.extraSpeed) > Math.abs(extraSpeed))
        {
            length = burn.length;
            rampTime = burn.rampTime;
            extraSpeed = burn.extraSpeed;
        }

        restart();
        return true;
    }

    public void restart()
    {
        tickCount = 0;
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_BURN.get(), 0.9f, 1f);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_BURN_SHOOT.get(), 0.3f, 0.6f);
        Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_BURN_EXTINGUISH.get(), 0.2f, 0.7f);
    }

    @Override
    public void onRemove(FishingMinigameScreen instance)
    {
        super.onRemove(instance);
        instance.handleSpeed = instance.handleBaseSpeed;
    }

    @Override
    public String toString()
    {
        return "[BurnHandleWhileActiveModifier@" + Integer.toHexString(hashCode()) + "] (rampTime: " + rampTime + " / extraSpeed: " + extraSpeed + ")";
    }
}
