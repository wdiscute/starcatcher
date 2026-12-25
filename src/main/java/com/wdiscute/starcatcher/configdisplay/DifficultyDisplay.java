package com.wdiscute.starcatcher.configdisplay;

import com.mojang.math.Axis;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.Textures;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.ConfigDisplay;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.nikdo53.neobackports.utils.FastColorNeo;
import net.minecraft.util.Mth;

public class DifficultyDisplay extends ConfigDisplay
{
    Difficulty difficulty = Difficulty.EASY;
    Difficulty.SweetSpot moving = Difficulty.SweetSpot.NORMAL.moving(1);
    Difficulty.SweetSpot vanishing = Difficulty.SweetSpot.THIN.vanishing(0.1f);

    //with the multipliers being edited
    int hp;
    int penalty;
    float decay;
    float handleSpeed;
    float movingRate;
    float vanishingRate;

    long lastFrame;

    float handlePos;
    float movingPos = 90;
    float vanishingPos = 250;
    float vanishingAlpha = 1;

    float progress = 20;
    float progressSmooth = 20;

    //kimbe marker
    float markerPos;
    float markerAlpha;
    int markerColor;

    int inputs;
    float inputCooldown;

    //last change to the progress, shown next to the bar
    int change;
    long changeMS;

    public DifficultyDisplay()
    {
        super(SCConfig.SPEC_SERVER, "difficulty", 100);
    }

    @Override
    public void render(GuiGraphics guiGraphics, ConfigScreen screen, int x, int y, int w)
    {
        hp = Math.max(1, (int) (difficulty.hp() * screen.getPending(SCConfig.HP_RATE_MULTIPLIER)));
        penalty = (int) (difficulty.penalty() * screen.getPending(SCConfig.PENALTY_MULTIPLIER));
        decay = (float) (difficulty.decay() * screen.getPending(SCConfig.DECAY_RATE_MULTIPLIER));
        handleSpeed = (float) (difficulty.speed() * screen.getPending(SCConfig.HANDLE_SPEED_MULTIPLIER));
        movingRate = (float) (moving.movingRate() * screen.getPending(SCConfig.MOVING_SPEED_MULTIPLIER));
        vanishingRate = (float) (vanishing.vanishingRate() * screen.getPending(SCConfig.VANISHING_RATE_MULTIPLIER));

        //ticks since the last frame, capped for when it wasn't on screen
        long now = Util.getNanos();
        float delta = Math.min(2, (now - lastFrame) / 50000000f);
        lastFrame = now;
        update(delta);

        renderWheel(guiGraphics, x + 54, y + 50);
        renderProgress(guiGraphics, x + 112, y + 46, w - 124, screen.accent);
    }

    void renderWheel(GuiGraphics guiGraphics, int x, int y)
    {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x, y, 0);

        //wheel background
        Textures.WHEELS.render(guiGraphics, -32, -32, 0, 0, 64, 64);

        //sweet spots
        renderRotated(guiGraphics, moving.texturePath(), -48, -48, movingPos);
        ScreenUtils.setAlphaF(vanishingAlpha);
        renderRotated(guiGraphics, vanishing.texturePath(), -48, -48, vanishingPos);

        //wheel second layer
        Textures.WHEELS.render(guiGraphics, -32, -32, 64, 0, 64, 64);

        //handle
        renderRotated(guiGraphics, Textures.HANDLE, -16, -48, handlePos);

        //kimbe marker
        guiGraphics.pose().pushPose();
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(markerPos));
        ScreenUtils.outline(guiGraphics, 0, -34, 2, 34, FastColorNeo.ARGB32.color((int) markerAlpha, markerColor));
        guiGraphics.pose().popPose();

        //silver thing on top
        Textures.WHEELS.render(guiGraphics, -16, -16, 128, 16, 32, 32);

        guiGraphics.pose().popPose();
    }

    void renderRotated(GuiGraphics guiGraphics, ScreenUtils.Image image, int x, int y, float degrees)
    {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees(degrees));
        image.render(guiGraphics, x, y);
        guiGraphics.pose().popPose();
    }

    void renderProgress(GuiGraphics guiGraphics, int x, int y, int w, int accent)
    {
        Font font = Minecraft.getInstance().font;
        float filled = Mth.clamp(progressSmooth / hp, 0, 1);

        //bar background
        ScreenUtils.fill(guiGraphics, x, y, w, 6, SCColors.SETTINGS_FIELD);

        //bar
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x, y, 0);
        guiGraphics.pose().scale(filled, 1, 1);
        ScreenUtils.fill(guiGraphics, 0, 0, w, 6, accent);
        guiGraphics.pose().popPose();

        //fish on the end of the bar
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x + w * filled - 8, y - 18, 0);
        ScreenUtils.item(guiGraphics, SCItems.AURORA.toStack(), 0, 0);
        guiGraphics.pose().popPose();

        //progress
        ScreenUtils.text(guiGraphics, font, (int) progressSmooth + " / " + hp, x, y + 11, SCColors.SETTINGS_TEXT_DIM, false);

        //hit or penalty
        if (System.currentTimeMillis() - changeMS > 800) return;

        String text = "+" + change;
        int color = SCColors.SCORE_UP;
        if (change <= 0)
        {
            text = "" + change;
            color = SCColors.SCORE_DOWN;
        }
        ScreenUtils.text(guiGraphics, font, text, x + w - font.width(text), y + 11, color, false);
    }

    //rates are per tick, delta is how many ticks passed
    void update(float delta)
    {
        //move everything
        handlePos = (handlePos + handleSpeed * delta) % 360;
        movingPos = (movingPos + movingRate * delta) % 360;
        vanishingAlpha -= vanishingRate * delta;
        markerAlpha = Math.max(0, markerAlpha - 20 * delta);

        //decays every 5 ticks in the minigame
        progress -= decay * delta / 5;
        progressSmooth += (progress - progressSmooth) / 6 * delta;

        //caught or got away, start over
        if (progressSmooth > hp || progressSmooth < 0)
        {
            progress = 20;
            progressSmooth = 20;
        }

        if (inputCooldown > 0)
        {
            inputCooldown -= delta;
            return;
        }

        boolean onMoving = FishingMinigameScreen.doDegreesOverlapWithLeeway(handlePos, movingPos, moving.size() / 2);
        boolean onVanishing = FishingMinigameScreen.doDegreesOverlapWithLeeway(handlePos, vanishingPos, vanishing.size() / 2);
        if (!onMoving && !onVanishing) return;

        inputs++;
        inputCooldown = 8;

        //green on hit
        markerPos = handlePos;
        markerAlpha = 255;
        markerColor = 0xff2ce17d;

        //misses every 4th input
        if (inputs % 4 == 0)
        {
            addProgress(-penalty);
            vanishingAlpha = 1;
            markerColor = 0xffff6767;
        }
        else if (onMoving)
        {
            addProgress(moving.reward());
            movingPos = (vanishingPos + 60 + Utils.r.nextInt(240)) % 360;
        }
        else
        {
            addProgress(vanishing.reward());
            vanishingPos = (movingPos + 60 + Utils.r.nextInt(240)) % 360;
            vanishingAlpha = 1;
        }
    }

    void addProgress(int amount)
    {
        progress += amount;
        change = amount;
        changeMS = System.currentTimeMillis();
    }
}
