package com.wdiscute.starcatcher.locators;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.guide.SettingsScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.starcatcher.registry.SCEntities;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class FishTrackerLayer implements LayeredDraw.Layer
{

    private static final ScreenUtils.Image BACKGROUND = new ScreenUtils.Image(Starcatcher.rl("textures/gui/fish_tracker/background.png"), 155, 135);

    int uiX;
    int uiY;

    float offScreen = -150;

    Font font;

    int imageWidth = 155;
    int imageHeight = 135;

    long lastRefreshMS = 0;

    Player player;
    ClientLevel level;

    String cachedName = "";
    ItemStack cachedStack = ItemStack.EMPTY;
    Component cachedPercentage = Component.empty();
    Component cachedWeight = Component.empty();
    boolean cachedCaughtFish = false;
    boolean cachedInSettings = false;
    List<Component> cachedRestrictions = new ArrayList<>();

    FishProperties cachedFP = null;
    ResourceLocation cachedRL = null;

    private void recalculate()
    {
        lastRefreshMS = System.currentTimeMillis();

        LocalPlayer player = Minecraft.getInstance().player;
        cachedInSettings = Minecraft.getInstance().screen instanceof SettingsScreen;
        cachedRL = player.getData(SCDataAttachments.TRACKED_FISH);
        cachedCaughtFish = FishingGuideAttachment.getFishesCaught(player).containsKey(cachedRL);

        //null if the tracked fish isn't registered
        FishProperties trackedFP = FishApi.getFP(level, cachedRL);
        ItemStack rod = FishApi.getHeldRod(player);

        //bobber that is never added to the level, for the modifiers that change the pool
        FishingBobEntity fbe = new FishingBobEntity(SCEntities.FISHING_BOB.get(), level);
        fbe.player = player;
        fbe.rod = rod;
        fbe.setPos(player.position());

        List<AbstractCatchModifier> modifiers = new ArrayList<>(Modifier.getCatchModifiers(player));
        modifiers.addAll(Modifier.getDefaultCatchModifiers());

        //chances
        List<FishProperties> pool = FishApi.getFishPool(fbe, player, rod, modifiers, AbstractFishRestriction.Context.TRACKER);
        int totalChance = pool.size();
        int trackedChance = (int) pool.stream().filter(o -> o == trackedFP).count();

        double percentage = 0;
        if (totalChance > 0)
            percentage = (double) trackedChance / totalChance * 100;

        cachedPercentage = Component.literal(new DecimalFormat("0.#").format(percentage) + "%");
        cachedWeight = Component.literal(trackedChance + "/" + totalChance);

        //cache restrictions
        cachedRestrictions.clear();
        if (trackedFP != null)
            trackedFP.restrictions().stream().filter(AbstractFishRestriction::isEnabled)
                    .forEach(o -> cachedRestrictions
                            .addAll(o.getIndexHover(level, trackedFP, player, AbstractFishRestriction.Context.TRACKER)));

        //settings screen shows an empty fish
        cachedFP = trackedFP;
        if (cachedInSettings)
            cachedFP = FishProperties.empty();

        if (cachedFP == null) return;

        //cache fish + name
        cachedName = font.plainSubstrByWidth(cachedFP.getDisplayName().getString(), 77);
        cachedStack = cachedFP.catchInfo().fish().toStack();
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker)
    {
        //f1 hides the gui
        if (Minecraft.getInstance().options.hideGui) return;

        //f3 debug screen covers it
        if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) return;

        font = Minecraft.getInstance().font;
        uiX = Minecraft.getInstance().getWindow().getGuiScaledWidth() - imageWidth;
        uiY = Minecraft.getInstance().getWindow().getGuiScaledHeight() - imageHeight - 80;

        if (Minecraft.getInstance().level == null) return;
        else level = Minecraft.getInstance().level;
        if (Minecraft.getInstance().player == null) return;
        else player = Minecraft.getInstance().player;

        boolean shouldShow = player.getMainHandItem().is(SCTags.HAS_TRACKER_LAYER) || player.getOffhandItem().is(SCTags.HAS_TRACKER_LAYER);

        ResourceLocation trackedRL = Minecraft.getInstance().player.getData(SCDataAttachments.TRACKED_FISH);
        shouldShow = shouldShow && !trackedRL.equals(Starcatcher.MISSINGNO);

        boolean inSettings = Minecraft.getInstance().screen instanceof SettingsScreen;
        if (inSettings)
            shouldShow = true;

        //smoothly moves ui in and out of screen
        if (!shouldShow)
            if (offScreen > -250 + SCConfig.TRACKER_X_OFFSET.get())
                offScreen -= 15F * deltaTracker.getRealtimeDeltaTicks();
            else
            {
                offScreen = (float) (-250 + SCConfig.TRACKER_X_OFFSET.get());
                return;
            }
        else if (offScreen < 0)
            offScreen += 15F * deltaTracker.getRealtimeDeltaTicks();
        else
            offScreen = 0;

        //transform and scale from config
        g.pose().pushPose();
        g.pose().scale(((float) SCConfig.TRACKER_SCALE.getAsDouble()), ((float) SCConfig.TRACKER_SCALE.getAsDouble()), 1);
        g.pose().translate(SCConfig.TRACKER_X_OFFSET.get(), SCConfig.TRACKER_Y_OFFSET.get(), 0);

        //translate offset animation
        g.pose().translate(-offScreen, 0, 0);

        //keeps the last fish while moving out of screen
        if (shouldShow)
        {
            //recalculate every <config freq>
            boolean shouldRecalculate = System.currentTimeMillis() > lastRefreshMS + SCConfig.OVERLAY_UPDATE_FREQUENCY.get();

            //tracked fish changed
            if (!trackedRL.equals(cachedRL))
                shouldRecalculate = true;

            //settings screen opened or closed
            if (inSettings != cachedInSettings)
                shouldRecalculate = true;

            if (shouldRecalculate)
                recalculate();
        }

        if (cachedFP == null || cachedRL == null)
        {
            g.pose().popPose();
            return;
        }

        //render base background
        BACKGROUND.render(g, uiX, uiY);

        //bounds for the settings screen outline
        SettingsScreen.TRACKER.setBounds(g, uiX + 4, uiY, 151, 135);

        //render fish + name
        if (cachedCaughtFish || !SCConfig.HIDE_ENTRIES_UNTIL_FOUND.get())
        {
            ScreenUtils.text(g, font, cachedName, uiX + 77, uiY + 27, SCColors.GUIDE_TEXT_DARK, false);
            ScreenUtils.item(g, cachedStack, uiX + 42, uiY + 15, g.pose(), 2);
        }
        else
            ScreenUtils.itemSilhouette(g, cachedStack, uiX + 34, uiY + 7, 2, SCConfig.GUIDE_SILHOUETTE.get());

        //render weight
        ScreenUtils.centeredText(g, font, cachedPercentage, uiX + 34, uiY + 65, SCColors.GUIDE_TEXT_DARK, false);
        ScreenUtils.centeredText(g, font, cachedWeight, uiX + 34, uiY + 75, SCColors.GUIDE_TEXT_DARK, false);

        //render restrictions
        for (int i = 0; i < cachedRestrictions.size(); i++)
            ScreenUtils.text(g, font, cachedRestrictions.get(i), uiX + 70, uiY + 49 + i * 10, SCColors.GUIDE_TEXT_DARK, false);

        g.pose().popPose();
    }
}
