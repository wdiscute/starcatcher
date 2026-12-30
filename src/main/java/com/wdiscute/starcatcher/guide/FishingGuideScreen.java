package com.wdiscute.starcatcher.guide;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.sellingbin.registry.SBBlocks;
import com.wdiscute.starcatcher.*;
import com.wdiscute.starcatcher.data.SignedGuide;
import com.wdiscute.starcatcher.fish.*;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.HallOfFameCode;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.data.network.SBGuideOpenedPayload;
import com.wdiscute.starcatcher.data.network.SBSpeedReaderPayload;
import com.wdiscute.starcatcher.data.network.SBTrackFishPayload;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.messageinabottle.message.MessageScreen;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.data.network.SignGuidePayload;
import com.wdiscute.starcatcher.data.network.SBFPsSeenPayload;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.joml.Matrix3x2fStack;

import java.net.URI;
import java.awt.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class FishingGuideScreen extends Screen
{
    private static final ScreenUtils.Image BACKGROUND_COVER = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_cover.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_LAST_PAGE = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_last_page.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_INDEX_FIRST = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_index_first.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_INDEX_SECOND = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_index_second.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_ENTRY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_entry.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_ENTRY_2 = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_entry_2.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_ENTRY_3 = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_entry_3.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_ENTRY_4 = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_entry_4.png"), 420, 260);
    private static final ScreenUtils.Image BACKGROUND_BASICS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/background_basics.png"), 420, 260);

    private static final ScreenUtils.Image COMPASS_CLOSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/compass_closed.png"), 420, 260);
    private static final ScreenUtils.Image COMPASS_OPEN = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/background/compass_open.png"), 420, 260);

    private static final ScreenUtils.Image COMPASS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/compass.png"), 32, 32);

    private static final ScreenUtils.Image HIGHLIGHT_LEFT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/highlight_page_left.png"), 420, 260);
    private static final ScreenUtils.Image HIGHLIGHT_RIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/highlight_page_right.png"), 420, 260);

    private static final ScreenUtils.Image FISHES_IN_AREA_TOP_RIGHT_DECORATION = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/fishes_in_area_top_right_decoration.png"), 420, 260);
    private static final ScreenUtils.Image FISHES_IN_AREA_BOTTOM_LEFT_DECORATION = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/fishes_in_area_bottom_left_decoration.png"), 420, 260);
    private static final ScreenUtils.Image FISHES_IN_AREA_BOTTOM_DECORATION = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/fishes_in_area_bottom_decoration.png"), 420, 260);
    private static final ScreenUtils.Image FISHES_IN_AREA_FISH_DECORATION = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/fishes_in_area_fish_decoration.png"), 420, 260);

    private static final ScreenUtils.Image HELP_PAGE_BASICS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_basics.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_SWEETSPOTS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_sweetspots.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_TREASURE = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_treasure.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_UPGRADES = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_upgrades.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_TACKLE_BOX = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_tackle_box.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_HOOKS_BOBBERS_BAITS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_hooks_bobbers_baits.png"), 420, 260);

    private static final ScreenUtils.Image HELP_PAGE_COSMETICS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_cosmetics.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_TOURNAMENTS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_tournaments.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_MESSAGES = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_messages.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_SELLING = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_selling.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_AQUARIUM = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_aquarium.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_DISPLAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_display.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_TROPHIES_WIKI = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_trophies_wiki.png"), 420, 260);
    private static final ScreenUtils.Image WIKI_BUTTON = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/button.png"), 83, 15);
    private static final ScreenUtils.Image WIKI_BUTTON_PRESSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/button_pressed.png"), 83, 15);
    private static final ScreenUtils.Image HELP_PAGE_STATS_LEADERBOARD = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_stats_leaderboard.png"), 420, 260);
    private static final ScreenUtils.Image HELP_PAGE_FISH_OF_THE_DAY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/help/help_fotd_golden.png"), 420, 260);

    private static final ScreenUtils.Image ARROW_PREVIOUS = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_previous.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_PREVIOUS_PRESSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_previous_pressed.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_PREVIOUS_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_previous_highlight.png"), 420, 260);

    private static final ScreenUtils.Image ARROW_LEFT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_left.png"), 16, 16);
    private static final ScreenUtils.Image ARROW_LEFT_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_left_highlight.png"), 16, 16);
    private static final ScreenUtils.Image ARROW_RIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_right.png"), 16, 16);
    private static final ScreenUtils.Image ARROW_RIGHT_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_right_highlight.png"), 16, 16);

    private static final ScreenUtils.Image ARROW_NEXT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_next.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_NEXT_PRESSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_next_pressed.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_NEXT_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_next_highlight.png"), 420, 260);

    private static final ScreenUtils.Image ARROW_INDEX = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_index.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_INDEX_PRESSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_index_pressed.png"), 420, 260);
    private static final ScreenUtils.Image ARROW_INDEX_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/arrow_index_highlight.png"), 420, 260);

    private static final ScreenUtils.Image NEW_FISH = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/new_fish.png"), 32, 32);
    private static final ScreenUtils.Image GLOW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/glow.png"), 18, 18);
    private static final ScreenUtils.Image TRACKED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/tracked.png"), 48, 48);

    private static final ScreenUtils.Image BUCKET = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/bucketable.png"), 14, 14);
    private static final ScreenUtils.Image ENTITY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/entity.png"), 14, 14);
    private static final ScreenUtils.Image ALWAYS_ENTITY = new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/always_entity.png"), 14, 14);

    public static final int MAX_HELP_PAGES = 14;
    public static final int MAX_RESTRICTIONS_SHOWN = 6;
    public static final String WIKI_URL = "https://cloudywd.dev/mods/starcatcher/wiki/";

    private final List<ItemStack> tackleBoxes = new ArrayList<>();
    private final List<ItemStack> baits = new ArrayList<>();
    private final List<ItemStack> hooksBobbers = new ArrayList<>();
    private final List<ItemStack> cosmetics = new ArrayList<>();
    private final List<ItemStack> aquariumInteractions = new ArrayList<>();
    private final List<ItemStack> templates = new ArrayList<>();
    private final List<ItemStack> bottles;

    private static ItemStack rodIcon;
    private static ItemStack sweetspotsIcon;
    private static ItemStack fishOfTheDayIcon;
    private static ItemStack goldenFishIcon;
    private static ItemStack treasureIcon;
    private static ItemStack standIcon;
    private static ItemStack letterIcon;
    private static ItemStack aquariumIcon;
    private static ItemStack displayIcon;
    private static ItemStack guideIcon;
    private static ItemStack lightningRodIcon;
    private static ItemStack sellingBinIcon;
    private static ItemStack trophyIcon;
    private static ItemStack leaderboardIcon;
    private static ItemStack cosmeticsIcon;
    private static ItemStack tackleBoxIcon;
    private static ItemStack hookIcon;
    private static ItemStack baitIcon;
    private static ItemStack templateIcon;
    private static ItemStack upgradeIcon;

    //stats
    private int commonCaught;
    private int uncommonCaught;
    private int rareCaught;
    private int epicCaught;
    private int legendaryCaught;

    private int goldenFishesCaught;
    private int perfectFishesCaught;

    private int fishesCaught;
    private int treasuresCaught;
    private int moraJaiBoxesSolved;
    private int fishMissed;
    private int bestFrenzy;
    private int timeSpent;

    //server leaderboards, sent by the server when the guide opens
    public static Map<LeaderboardSavedData.Type, LeaderboardSavedData.Board> leaderboards = Map.of();
    public static LeaderboardSavedData.Type leaderboardType = LeaderboardSavedData.Type.ANGLER_SCORE;

    private final List<Pair<ItemStack, String>> indexEntries;

    int uiX;
    int uiY;

    int imageWidth;
    int imageHeight;

    boolean clicked;
    boolean rightClicked;

    //init runs again on resize and when coming back from another screen
    boolean opened = false;

    //clicks happen on release, only count it if the press was also in this screen
    boolean pressedInGuide;

    int leftPageScroll = 0;
    int rightPageScroll = 0;

    //first restriction shown on each entry
    int leftRestrictionsScroll = 0;
    int rightRestrictionsScroll = 0;

    //entry that was just jumped to
    FishProperties highlightedFP = null;
    long highlightMS = 0;

    //last time the hall of fame code was copied
    long codeCopiedMS = 0;

    //speed reader advancement
    long speedReaderStart = -1;

    int arrowPressedFromScrollDecay;
    boolean arrowPreviousPressed;
    boolean arrowNextPressed;
    boolean arrowIndexPressed;

    MenuEntry menu = MenuEntry.INDEX;
    int page = 0;

    public SignedGuide signedGuide;
    final BlockPos displayBP;

    boolean isCompassOpen = true;
    static float compassRotation = 0;

    ClientLevel level;
    LocalPlayer player;

    List<Identifier> fpsSeen = new ArrayList<>();
    List<FishProperties> entries = new ArrayList<>(999);
    List<FishProperties> trophies = new ArrayList<>(999);
    List<ItemStack> trophiesIS = new ArrayList<>(999);
    List<ItemStack> messages = new ArrayList<>(999);
    List<FishProperties> fishInArea = new ArrayList<>();
    Map<Identifier, FishCaughtCounter> fishCaughtCounterMap = new HashMap<>();

    EditBox signedNameEditBox;

    final TapAnimation compassTap = new TapAnimation();

    FishProperties trackedFP;
    Identifier trackedRL;

    //set when opened from jei/emi, jumps to this fish's entry on init
    FishProperties openOnEntry = null;

    //set when opened from jei/emi, closing goes back to it
    Screen parent = null;

    @Override
    protected void init()
    {
        super.init();

        imageWidth = 420;
        imageHeight = 260;

        uiX = (width - imageWidth) / 2;
        uiY = (height - imageHeight) / 2;

        //editbox for cover, keep whatever was typed if the screen is rebuilt
        String signedName = signedNameEditBox != null ? signedNameEditBox.getValue() : (signedGuide == null ? "" : signedGuide.signature());
        this.signedNameEditBox = new EditBox(this.font, uiX + 240, uiY + 102, 103, 12, translatable("container.repair"));
        this.signedNameEditBox.setTextColor(SCColors.GUIDE_TEXT_FADED);
        this.signedNameEditBox.setBordered(false);
        this.signedNameEditBox.setMaxLength(20);
        this.signedNameEditBox.setTextShadow(false);
        this.signedNameEditBox.setCanLoseFocus(false);
        this.signedNameEditBox.setValue(signedName);
        this.addWidget(this.signedNameEditBox);
        this.signedNameEditBox.setEditable(signedGuide == null);
        this.signedNameEditBox.setVisible(menu.equals(MenuEntry.COVER) && canSign());

        entries = new ArrayList<>();

        level = Minecraft.getInstance().level;
        player = Minecraft.getInstance().player;

        fishInArea = new ArrayList<>();

        for (FishProperties fp : FishApi.getAvailableFPs(player, ItemStack.EMPTY, AbstractFishRestriction.Context.GUIDE_FISHES_IN_AREA))
            if (fp.hasGuideEntry())
                fishInArea.add(fp);

        for (FishProperties fp : FishApi.getAllFPs(level)) if (fp.hasGuideEntry()) entries.add(fp);
        entries = sortEntries(SCConfig.SORT.get(), entries);
        fishInArea = sortEntries(SCConfig.SORT.get(), fishInArea);

        //set caught trophies
        trophies = FishApi.getTrophies(level);

        trophiesIS = new ArrayList<>();
        trophies.forEach(t -> trophiesIS.add(t.catchInfo().fish().toStack()));

        if (trophies.isEmpty()) trophies = List.of(FishProperties.empty());
        if (trophiesIS.isEmpty()) trophiesIS = List.of(Items.BARRIER.getDefaultInstance());

        //set caught messages
        //built-in messages
        messages = new ArrayList<>(FishApi.getMessages(level).stream().map(o ->
                {
                    if (fishCaughtCounterMap.containsKey(FishApi.getRegistry(level).getKey(o)))
                    {
                        //create message itemstack with message data from FP
                        ItemStack stack = SCItems.MESSAGE.toStack();
                        SCDataComponents.set(stack, SCDataComponents.MESSAGE,
                                SCDataComponents.getOrDefault(o.catchInfo().fish().toStack(), SCDataComponents.MESSAGE, Message.DEFAULT));
                        return stack;
                    }
                    else
                        //message without text, shown as a silhouette
                        return SCItems.MESSAGE.toStack();
                }
        ).toList()
        );

        //player written messages
        messages.addAll(SCDataAttachments.get(player, SCDataAttachments.MESSAGES_CAUGHT).stream().map(o ->
        {
            ItemStack stack = SCItems.MESSAGE.toStack();
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, o);
            return stack;
        }).toList());

        //if there are no registered messages add an empty missingno
        if (messages.isEmpty())
            messages.add(Items.BARRIER.getDefaultInstance());

        //tracked fp
        resolveTrackedFP();

        //open on the tracked fish, other players' signed guides stay on the cover
        if (!opened && !menu.equals(MenuEntry.COVER) && entries.contains(trackedFP))
        {
            menu = MenuEntry.ENTRY;
            page = entries.indexOf(trackedFP) / 2;
        }
        opened = true;

        //opened from jei/emi, go to that entry instead of the tracked one
        if (openOnEntry != null)
        {
            goToEntry(openOnEntry);

            //only once, init runs again when the window is resized
            openOnEntry = null;
        }
    }

    //turns to the page of that entry and highlights it, does nothing if it has no entry
    private void goToEntry(FishProperties fp)
    {
        if (!entries.contains(fp)) return;

        menu = MenuEntry.ENTRY;
        page = entries.indexOf(fp) / 2;
        resetRestrictionsScroll();
        highlightedFP = fp;
        highlightMS = System.currentTimeMillis();
    }

    //the cover can only be signed in a display or with an unsigned guide in hand
    private boolean canSign()
    {
        if (signedGuide != null) return false;
        if (!displayBP.equals(BlockPos.ZERO)) return true;
        return !SignedGuide.getUnsignedGuideInHand(Minecraft.getInstance().player).isEmpty();
    }

    public void resolveTrackedFP()
    {
        Identifier newTrackedRL = player.getData(SCDataAttachments.TRACKED_FISH);
        if (trackedFP != null && newTrackedRL.equals(trackedRL)) return;

        trackedRL = newTrackedRL;
        trackedFP = FishApi.getFP(level, trackedRL);
        if (trackedFP == null)
            trackedFP = FishProperties.empty();
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        InputConstants.Key key = InputConstants.getKey(event);
        if (this.minecraft.options.keyInventory.isActiveAndMatches(key) && !signedNameEditBox.canConsumeInput())
        {
            if (menu.equals(MenuEntry.INDEX))
                this.onClose();
            else
            {
                menu = MenuEntry.INDEX;
                page = 0;
            }
            return true;
        }

        if (event.key() == InputConstants.KEY_ESCAPE && this.shouldCloseOnEsc())
        {
            if (menu.equals(MenuEntry.INDEX))
                this.onClose();
            else
            {
                menu = MenuEntry.INDEX;
                page = 0;
            }
            return true;
        }

        return super.keyPressed(event);
    }

    //first index page has 49 fish, the others have 98
    private int getLastIndexPage()
    {
        if (entries.size() <= 49) return 0;
        return 1 + (entries.size() - 50) / 98;
    }

    private void resetRestrictionsScroll()
    {
        leftRestrictionsScroll = 0;
        rightRestrictionsScroll = 0;
    }

    public void previousPage()
    {
        resetRestrictionsScroll();

        switch (menu)
        {
            case COVER ->
            {

            }

            case INDEX ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());

                if (page == 0)
                    menu = MenuEntry.COVER;
                else
                    page--;
            }

            case HELP ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());

                if (page == 0)
                {
                    page = getLastIndexPage();
                    menu = MenuEntry.INDEX;
                }
                else
                    page--;
            }

            case ENTRY ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());

                if (page == 0)
                {
                    if (SCConfig.ENABLE_GUIDE_HELP_PAGES.get())
                    {
                        menu = MenuEntry.HELP;
                        page = MAX_HELP_PAGES;
                    }
                    else
                    {
                        page = getLastIndexPage();
                        menu = MenuEntry.INDEX;
                    }
                }
                else
                    page--;
            }

            case LAST ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());
                page = Math.max((entries.size() + 1) / 2 - 1, 0);
                menu = MenuEntry.ENTRY;
            }

        }
    }

    public void nextPage()
    {
        resetRestrictionsScroll();

        switch (menu)
        {
            case COVER ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());
                menu = MenuEntry.INDEX;
                page = 0;
            }

            case INDEX ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());

                //if there is next page
                if (page < getLastIndexPage())
                {
                    page++;
                }
                else
                {
                    page = 0;
                    //if help is enabled, go to help
                    if (SCConfig.ENABLE_GUIDE_HELP_PAGES.get())
                        menu = MenuEntry.HELP;
                    else
                        menu = MenuEntry.ENTRY;
                }
            }

            case HELP ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());
                if (page == MAX_HELP_PAGES)
                {
                    menu = MenuEntry.ENTRY;
                    page = 0;
                }
                else
                {
                    page++;
                }
            }

            case ENTRY ->
            {
                player.playSound(SCSounds.PAGE_TURN.get());

                int entriesOnCurrentAndPreviousPages = (page + 1) * 2;

                //if there's next page
                if (entries.size() > entriesOnCurrentAndPreviousPages)
                    page++;
                else
                {
                    menu = MenuEntry.LAST;
                    page = 0;
                }
            }

            case LAST ->
            {

            }
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        if (event.button() != 1) return super.mouseReleased(event);

        //ignore releases from a press on another screen, like the "open in browser" button of the wiki link
        if (!pressedInGuide) return super.mouseReleased(event);
        pressedInGuide = false;

        double x = event.x() - uiX;
        double y = event.y() - uiY;

        arrowIndexPressed = false;
        arrowNextPressed = false;
        arrowPreviousPressed = false;

        //clicking instead of scrolling doesnt count for the speed reader
        speedReaderStart = -1;

        //previous arrow
        if (x > 49 && x < 69 && y > 203 && y < 217)
        {
            previousPage();
            return true;
        }

        //next arrow
        if (x > 336 && x < 356 && y > 202 && y < 216)
        {
            nextPage();
            return true;
        }

        //index arrow
        if (!(menu.equals(MenuEntry.INDEX) && page == 0) && !menu.equals(MenuEntry.COVER) && x > 174 && x < 196 && y > 202 && y < 216)
        {
            player.playSound(SCSounds.PAGE_TURN.get());
            menu = MenuEntry.INDEX;
            page = 0;
            return true;
        }

        //track fish left
        if (menu.equals(MenuEntry.ENTRY) && x > 50 && x < 67 && y > 111 && y < 128)
            trackEntry(page * 2);

        //track fish right
        if (menu.equals(MenuEntry.ENTRY) && x > 210 && x < 227 && y > 111 && y < 128)
            trackEntry(page * 2 + 1);

        if (event.button() == 1)
            clicked = true;

        if (event.button() == 3)
            rightClicked = true;

        return super.mouseReleased(event);
    }

    //tracks the fish, or stops tracking if it already was
    private void trackEntry(int entry)
    {
        if (entry >= entries.size()) return;

        Identifier key = FishApi.getKey(level, entries.get(entry));
        if (key != null)
            ClientPacketDistributor.sendToServer(new SBTrackFishPayload(key));
        player.playSound(SCSounds.GUIDE_TRACK_FISH.get());
        player.playSound(SCSounds.UI_AMETHYST_LAYER.get(), 0.3f, 0.6f);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        double x = mouseX - uiX;
        double y = mouseY - uiY;

        //if hovering restrictions on left
        if (menu.equals(MenuEntry.ENTRY) && x > 52 && x < 195 && y > 130 && y < 202 && page * 2 < entries.size())
        {
            FishProperties fp = entries.get(page * 2);
            if (getShownRestrictions(fp).size() > MAX_RESTRICTIONS_SHOWN)
            {
                leftRestrictionsScroll = scrollRestrictions(fp, leftRestrictionsScroll, scrollY);
                return true;
            }
        }

        //if hovering restrictions on right
        if (menu.equals(MenuEntry.ENTRY) && x > 212 && x < 355 && y > 130 && y < 202 && page * 2 + 1 < entries.size())
        {
            FishProperties fp = entries.get(page * 2 + 1);
            if (getShownRestrictions(fp).size() > MAX_RESTRICTIONS_SHOWN)
            {
                rightRestrictionsScroll = scrollRestrictions(fp, rightRestrictionsScroll, scrollY);
                return true;
            }
        }

        //if hovering scrollable on left
        if (x > 53 && x < 189 && y > 155 && y < 200 && menu.equals(MenuEntry.HELP) &&
            (page == 1 || page == 6 || page == 7 || page == 11 || page == 14))
        {
            if (scrollY < 0)
                leftPageScroll++;
            else
                leftPageScroll--;
        }
        else
        {
            //if hovering scrollable on right
            if (x > 212 && x < 356 && y > 155 && y < 200 && menu.equals(MenuEntry.HELP) &&
                (page == 6 || page == 7 || page == 9))
            {
                if (scrollY < 0)
                    rightPageScroll++;
                else
                    rightPageScroll--;
            }
            else
            {
                //if not hovering either scrollables, scroll page
                if (scrollY > 0)
                {
                    previousPage();
                    arrowPreviousPressed = true;
                    arrowNextPressed = false;
                    arrowPressedFromScrollDecay = 2;
                }
                else
                {
                    //start counting when scrolling away from the cover
                    if (menu.equals(MenuEntry.COVER)) speedReaderStart = Util.getMillis();

                    nextPage();
                    arrowNextPressed = true;
                    arrowPreviousPressed = false;
                    arrowPressedFromScrollDecay = 2;

                    //reached the last page from the cover fast enough
                    if (menu.equals(MenuEntry.LAST) && speedReaderStart != -1)
                    {
                        if (Util.getMillis() - speedReaderStart <= 3000)
                            ClientPacketDistributor.sendToServer(SBSpeedReaderPayload.INSTANCE);
                        speedReaderStart = -1;
                    }
                }
            }
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if (event.button() != 1) return super.mouseClicked(event, doubleClick);
        pressedInGuide = true;

        double x = event.x() - uiX;
        double y = event.y() - uiY;

        //compass bottom
        if (x > 17 && x < 46 && y > 37 && y < 63)
        {
            compassTap.start(event.x(), event.y());

            if (isCompassOpen)
            {
                player.playSound(SCSounds.GUIDE_COMPASS.get(), 0.1f, 1.2f + level.getRandom().nextFloat() / 10);
                player.playSound(SCSounds.UI_GLASS_LAYER.get(), 0.4f, 1.2f);
                compassRotation += Utils.r.nextInt(40) - 20;
            }
            else
            {
                player.playSound(SCSounds.GUIDE_COMPASS.get(), 0.5f, 1.3f);
                player.playSound(SCSounds.UI_GLASS_LAYER.get(), 0.8f, 1.2f);
                isCompassOpen = true;
            }
        }

        //compass top
        if (x > 40 && x < 76 && y > 1 && y < 39 && isCompassOpen)
        {
            compassTap.start(event.x(), event.y());
            player.playSound(SCSounds.GUIDE_COMPASS.get(), 0.5f, 0.6f);
            player.playSound(SCSounds.UI_GLASS_LAYER.get(), 0.8f, 0.6f);
            isCompassOpen = false;
        }

        //previous arrow
        if (x > 49 && x < 69 && y > 203 && y < 217)
        {
            if (!menu.equals(MenuEntry.COVER))
            {
                arrowPreviousPressed = true;
            }
        }

        //next arrow
        if (x > 336 && x < 356 && y > 202 && y < 216)
        {
            if (!menu.equals(MenuEntry.LAST))
            {
                arrowNextPressed = true;
            }
        }

        //index arrow
        if (x > 174 && x < 196 && y > 202 && y < 216)
        {
            arrowIndexPressed = true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void tick()
    {
        super.tick();
        compassTap.tick();
        arrowPressedFromScrollDecay--;
    }

    private void renderCompass(GuiGraphicsExtractor guiGraphics, float partialTick)
    {
        if (isCompassOpen)
            COMPASS_OPEN.render(guiGraphics, uiX, uiY);
        else
        {
            COMPASS_CLOSED.render(guiGraphics, uiX, uiY);
            return;
        }

        float targetRotation = ((player.yRotO % 360.0f) + 360.0f) % 360.0f;
        float smoothing = Math.min(0.15f * partialTick, 1);   // Lower = smoother, higher = faster

        // Calculate shortest difference (-180 to 180)
        float diff = targetRotation - compassRotation;
        if (diff > 180.0f) diff -= 360.0f;
        if (diff < -180.0f) diff += 360.0f;

        // Move a fraction of the remaining distance
        compassRotation += diff * smoothing;

        // Wrap back into 0-360
        if (compassRotation < 0.0f)
            compassRotation += 360.0f;
        else if (compassRotation >= 360.0f)
            compassRotation -= 360.0f;

        Matrix3x2fStack pose = guiGraphics.pose();

        pose.pushMatrix();
        pose.translate((float) (uiX + 16 + 16.5), (float) (uiY + 16 + 34.50));
        pose.rotate((float) Math.toRadians(-compassRotation - 45 - 180));
        pose.translate(-16, -16);
        COMPASS.render(guiGraphics);
        pose.popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g)
    {
        int mouseX = g.mouseX();
        int mouseY = g.mouseY();

        super.extractRenderState(g);
        resolveTrackedFP();

        //only clickable on the cover
        signedNameEditBox.setVisible(menu.equals(MenuEntry.COVER) && canSign());

        double x = mouseX - uiX;
        double y = mouseY - uiY;

        switch (menu)
        {
            //cover page
            case COVER ->
            {
                BACKGROUND_COVER.render(g, uiX, uiY);

                if (canSign())
                    renderUnsignedCover(g, mouseX, mouseY);
                if (signedGuide != null)
                    renderSignedCover(g, mouseX, mouseY);

                if (x > 91 && x < 159 && y > 89 && y < 217 && signedGuide != null && !signedGuide.visitors().isEmpty())
                {
                    List<Component> comps = new ArrayList<>();
                    comps.add(Component.translatable("gui.guide.visitors"));

                    signedGuide.visitors().forEach(o -> comps.add(Component.literal(o.second())));

                    ScreenUtils.Tooltip.set(comps);
                }
            }

            //index pages
            case INDEX ->
            {
                if (page == 0) BACKGROUND_INDEX_FIRST.render(g, uiX, uiY);
                else BACKGROUND_INDEX_SECOND.render(g, uiX, uiY);
                renderIndex(g, mouseX, mouseY);
            }

            //help pages
            case HELP ->
            {
                BACKGROUND_BASICS.render(g, uiX, uiY);
                renderHelpPages(g, mouseX, mouseY);
            }

            //entries pages
            case ENTRY ->
            {
                //pick random background for that page from player uuid
                long seed = player.getUUID().getMostSignificantBits()
                            ^ player.getUUID().getLeastSignificantBits()
                            ^ page;

                seed ^= seed >>> 33;
                seed *= 0xff51afd7ed558ccdL;
                seed ^= seed >>> 33;
                seed *= 0xc4ceb9fe1a85ec53L;
                seed ^= seed >>> 33;

                int variant = Math.floorMod(seed, 4);

                ScreenUtils.Image background = switch (variant)
                {
                    case 0 -> BACKGROUND_ENTRY;
                    case 1 -> BACKGROUND_ENTRY_2;
                    case 2 -> BACKGROUND_ENTRY_3;
                    default -> BACKGROUND_ENTRY_4;
                };

                background.render(g, uiX, uiY);

                renderEntry(g, mouseX, mouseY, 52, page * 2);
                renderEntry(g, mouseX, mouseY, 212, page * 2 + 1);
                ScreenUtils.text(g, this.font, page + 1 + "/" + ((entries.size() + 1) / 2), uiX + 213, uiY + 206, SCColors.GUIDE_TEXT_LIGHT, false);
            }

            case LAST ->
            {
                BACKGROUND_LAST_PAGE.render(g, uiX, uiY);
            }
        }

        renderCompass(g, g.partialTicks());
        renderHighlightArrow(g);

        //previous arrow should not render on book cover
        if (!menu.equals(MenuEntry.COVER))
        {
            //previous arrow
            if (x > 49 && x < 69 && y > 203 && y < 217)
            {
                g.requestCursor(CursorTypes.POINTING_HAND);
                ARROW_PREVIOUS_HIGHLIGHT.render(g, uiX, uiY);
            }

            if (arrowPreviousPressed)
                ARROW_PREVIOUS_PRESSED.render(g, uiX, uiY);
            else
                ARROW_PREVIOUS.render(g, uiX, uiY);
        }

        //index should not render on book cover and first page of index
        if (!menu.equals(MenuEntry.COVER) && !(menu.equals(MenuEntry.INDEX) && page == 0))
        {
            if (x > 174 && x < 196 && y > 202 && y < 216)
            {
                g.requestCursor(CursorTypes.POINTING_HAND);
                ARROW_INDEX_HIGHLIGHT.render(g, uiX, uiY);
            }

            if (arrowIndexPressed)
                ARROW_INDEX_PRESSED.render(g, uiX, uiY);
            else
                ARROW_INDEX.render(g, uiX, uiY);
        }

        //next arrow should not render on LAST
        if (!(menu.equals(MenuEntry.LAST)))
        {
            if (x > 336 && x < 356 && y > 202 && y < 216)
            {
                g.requestCursor(CursorTypes.POINTING_HAND);
                ARROW_NEXT_HIGHLIGHT.render(g, uiX, uiY);
            }

            if (arrowNextPressed)
                ARROW_NEXT_PRESSED.render(g, uiX, uiY);
            else
                ARROW_NEXT.render(g, uiX, uiY);
        }

        if (arrowPressedFromScrollDecay == 0)
        {
            arrowNextPressed = false;
            arrowPreviousPressed = false;
        }

        clicked = false;
        rightClicked = false;

        compassTap.render(g, SCColors.WHITE);

        ScreenUtils.Tooltip.render(g, font, mouseX, mouseY);
    }

    public void renderUnsignedCover(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY)
    {
        String s = I18n.get("gui.guide.sign");

        int width1 = font.width(s) + 15;

        //draw fitting rectangle
        ScreenUtils.fill(guiGraphics, uiX + 285 - width1 / 2, uiY + 117, width1, 12, SCColors.GUIDE_BACKGROUND_DARK);
        ScreenUtils.centeredText(guiGraphics, font, s, uiX + 285, uiY + 119, SCColors.GUIDE_TEXT_SEMI_DARK, false);
        ScreenUtils.outline(guiGraphics, uiX + 285 - width1 / 2, uiY + 117, width1, 12, SCColors.GUIDE_TEXT);

        //if hovering sign rectangle
        if (mouseX > uiX + 285 - width1 / 2 && mouseX < uiX + 285 + width1 / 2 && mouseY > uiY + 117 && mouseY < uiY + 117 + 12)
        {
            ScreenUtils.fill(guiGraphics, uiX + 285 - width1 / 2, uiY + 117, width1, 12, SCColors.GUIDE_SCROLLABLE_ITEM_BACKGROUND);
            ScreenUtils.centeredText(guiGraphics, font, s, uiX + 285, uiY + 119, SCColors.GUIDE_TEXT_DARK, false);
            ScreenUtils.outline(guiGraphics, uiX + 285 - width1 / 2, uiY + 117, width1, 12, SCColors.GUIDE_TEXT_DARK);
            if (clicked)
            {
                SignGuidePayload payload = new SignGuidePayload(signedNameEditBox.getValue(), displayBP);
                ClientPacketDistributor.sendToServer(payload);
                onClose();
            }
        }

        signedNameEditBox.extractRenderState(guiGraphics);
    }

    public void renderSignedCover(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY)
    {
        ScreenUtils.centeredText(guiGraphics, font, signedNameEditBox.getValue(),
                uiX + 285, uiY + 102, SCColors.GUIDE_TEXT, false);
    }

    private void renderHelpText(GuiGraphicsExtractor guiGraphics, int page)
    {
        for (int i = 0; i < 40; i++)
        {
            if (!Utils.i18nExists("gui.guide.page." + page + ".left." + i)) break;
            Component comp = translatable("gui.guide.page." + page + ".left." + i).copy().withStyle(Style.EMPTY.withColor(SCColors.GUIDE_TEXT_SEMI_DARK));
            ScreenUtils.text(guiGraphics, font, comp, uiX + 52, uiY + 10 * i + 13, SCColors.BLACK, false);
        }

        for (int i = 0; i < 40; i++)
        {
            if (!Utils.i18nExists("gui.guide.page." + page + ".right." + i)) break;
            Component comp = translatable("gui.guide.page." + page + ".right." + i).copy().withStyle(Style.EMPTY.withColor(SCColors.GUIDE_TEXT_SEMI_DARK));
            ScreenUtils.text(guiGraphics, this.font, comp, uiX + 213, uiY + 10 * i + 13, SCColors.BLACK, false);
        }

        if (Utils.i18nExists("gui.guide.page." + page + ".left.title"))
            ScreenUtils.centeredText(guiGraphics, this.font, translatable("gui.guide.page." + page + ".left.title"), uiX + 116, uiY + 45, SCColors.GUIDE_TEXT_DARK, false);

        if (Utils.i18nExists("gui.guide.page." + page + ".right.title"))
            ScreenUtils.centeredText(guiGraphics, this.font, translatable("gui.guide.page." + page + ".right.title"), uiX + 270, uiY + 45, SCColors.GUIDE_TEXT_DARK, false);
    }

    private void renderHelpPages(GuiGraphicsExtractor g, int mouseX, int mouseY)
    {
        //shitty workaround for signed guides
        ScreenUtils.text(g, this.font, (page + 1) + "/" + (MAX_HELP_PAGES + 1), uiX + 213, uiY + 206, SCColors.GUIDE_TEXT_LIGHT, false);

        renderHelpText(g, page);

        switch (page)
        {
            //the basics
            case 0 ->
            {
                HELP_PAGE_BASICS.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, rodIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //tackle boxes
            case 1 ->
            {
                HELP_PAGE_TACKLE_BOX.render(g, uiX, uiY);

                //tackle boxes icon
                renderItemWithHoverAndEmi(g, tackleBoxIcon, uiX + 166, uiY + 39, mouseX, mouseY);

                //render tackle boxes
                renderScrollableItems(g, tackleBoxes, mouseX, mouseY, true);
            }

            //treasures
            case 2 ->
            {
                HELP_PAGE_TREASURE.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, treasureIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //fish of the day & golden fish
            case 3 ->
            {
                HELP_PAGE_FISH_OF_THE_DAY.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, fishOfTheDayIcon, uiX + 166, uiY + 39, mouseX, mouseY);
                renderItemWithHoverAndEmi(g, goldenFishIcon, uiX + 321, uiY + 39, mouseX, mouseY);

                Level level = Minecraft.getInstance().level;
                FishProperties fp = level == null ? null : FishOfTheDay.getFP(level);
                FishCaughtCounter fcc = fp == null ? null : fishCaughtCounterMap.get(FishApi.getKey(level, fp));

                //silhouette until found, same as the entries
                boolean hidden = FishCaughtCounter.isHidden(fcc);

                //today's fish, same layout as the calendar overlay (header, icon, name, caught) centered on the left page
                int centerX = uiX + 122;

                //moves the whole today's fish block down
                int fotdOffset = 10;

                ScreenUtils.centeredText(g, font, translatable("gui.guide.fish_of_the_day.today"),
                        centerX, uiY + 128 + fotdOffset, SCColors.GUIDE_TEXT_DARK, false);

                //no fish today
                if (fp == null)
                {
                    ScreenUtils.centeredText(g, font, translatable("gui.guide.fish_of_the_day.none"),
                            centerX, uiY + 151 + fotdOffset, SCColors.GUIDE_TEXT_SEMI_DARK, false);
                    return;
                }

                //fish icon, click to open its entry
                int iconX = centerX - 8;
                int iconY = uiY + 140 + fotdOffset;
                ItemStack fishStack = fp.catchInfo().fish().toStack();
                ScreenUtils.fill(g, iconX - 1, iconY - 1, 18, 18, SCColors.GUIDE_WHITE);
                if (hidden)
                    ScreenUtils.itemSilhouette(g, fishStack, iconX, iconY, 1, SCConfig.GUIDE_SILHOUETTE.get());
                else
                    ScreenUtils.item(g, fishStack, iconX, iconY);
                if (mouseX > iconX && mouseX < iconX + 16 && mouseY > iconY && mouseY < iconY + 16)
                {
                    ScreenUtils.outline(g, iconX - 2, iconY - 2, 20, 20, SCColors.GUIDE_HIGHLIGHT);
                    ScreenUtils.Tooltip.set(getCachedTooltipForHoverEntry(fp, fcc));

                    if (clicked)
                    {
                        clicked = false;
                        player.playSound(SCSounds.PAGE_TURN.get());
                        goToEntry(fp);
                    }
                }

                //fish name, ??? until found
                Component name = fp.getDisplayName();
                if (hidden)
                    name = translatable("gui.guide.not_caught_fish_name");
                ScreenUtils.centeredText(g, font, name,
                        centerX, uiY + 161 + fotdOffset, SCColors.GUIDE_TEXT_DARK, false);

                //times caught, same text as the overlay
                ScreenUtils.centeredText(g, font, Component.translatable("gui.starcatcher.fish_of_the_day.caught", fcc == null ? 0 : fcc.count()),
                        centerX, uiY + 172 + fotdOffset, SCColors.GUIDE_TEXT_SEMI_DARK, false);
            }

            //sweet-spot types (no index entry, only reachable by turning pages)
            case 4 ->
            {
                HELP_PAGE_SWEETSPOTS.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, sweetspotsIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //upgrades
            case 5 ->
            {
                HELP_PAGE_UPGRADES.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, upgradeIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //hooks & bobbers & baits
            case 6 ->
            {
                HELP_PAGE_HOOKS_BOBBERS_BAITS.render(g, uiX, uiY);

                //hook icon
                renderItemWithHoverAndEmi(g, hookIcon, uiX + 166, uiY + 39, mouseX, mouseY);

                //render hooks & bobbers
                renderScrollableItems(g, hooksBobbers, mouseX, mouseY, true);

                //bait icon
                renderItemWithHoverAndEmi(g, baitIcon, uiX + 321, uiY + 39, mouseX, mouseY);

                //render baits
                renderScrollableItems(g, baits, mouseX, mouseY, false);
            }

            //cosmetics
            case 7 ->
            {
                HELP_PAGE_COSMETICS.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, cosmeticsIcon, uiX + 166, uiY + 39, mouseX, mouseY);
                renderItemWithHoverAndEmi(g, templateIcon, uiX + 321, uiY + 39, mouseX, mouseY);

                //render cosmetics (hats, skins)
                renderScrollableItems(g, cosmetics, mouseX, mouseY, true);

                //render templates
                renderScrollableItems(g, templates, mouseX, mouseY, false);
            }

            //tournaments
            case 8 ->
            {
                HELP_PAGE_TOURNAMENTS.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, standIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //message-in-a-bottle
            case 9 ->
            {
                HELP_PAGE_MESSAGES.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, letterIcon, uiX + 166, uiY + 39, mouseX, mouseY);

                //letter, bottled letter, message-in-a-bottle, message
                for (int i = 0; i < 4; i++)
                {
                    if (mouseX > uiX + 241 + (i * 24) && mouseX < uiX + 241 + 16 + (i * 24) && mouseY > uiY + 130 && mouseY < uiY + 130 + 16)
                        ScreenUtils.outline(g, uiX + 241 + (i * 24) - 2, uiY + 128, 20, 20, SCColors.GUIDE_HIGHLIGHT);
                    else
                        ScreenUtils.outline(g, uiX + 239 + (i * 24), uiY + 128, 20, 20, SCColors.GUIDE_TEXT_LIGHT);

                    renderItemWithHoverAndEmi(g, bottles.get(i), uiX + 241 + (i * 24), uiY + 130, mouseX, mouseY);
                }

                //scrollable found messages
                renderScrollArrows(g, uiX + 219, uiX + 337, mouseX, mouseY, false);

                //messages found text
                ScreenUtils.centeredText(g, font, translatable("gui.guide.page.9.left.messages_found"),
                        uiX + 286, uiY + 157, SCColors.GUIDE_TEXT_DARK, false);

                //scrollable messages icons
                for (int i = 0; i < 5; i++)
                {
                    int x = uiX + 238 + (i * 20);
                    int y = uiY + 170;
                    ItemStack stack = messages.get(Math.floorMod(rightPageScroll + i, messages.size()));
                    boolean hidden = stack.is(SCItems.MESSAGE) && !SCDataComponents.has(stack, SCDataComponents.MESSAGE);

                    //scrollable background fill
                    ScreenUtils.fill(g, x - 1, y - 1, 18, 18, SCColors.GUIDE_SCROLLABLE_ITEM_BACKGROUND);
                    //render item, silhouette if not found
                    if (hidden)
                        ScreenUtils.itemSilhouette(g, stack, x, y, 1, SCConfig.GUIDE_SILHOUETTE.get());
                    else
                        ScreenUtils.item(g, stack, x, y);
                    //render hover item tooltip
                    if (mouseX > x - 2 && mouseX < x + 16 + 2 && mouseY > y - 2 && mouseY < y + 16 + 2)
                    {
                        ScreenUtils.outline(g, x - 2, y - 2, 20, 20, SCColors.GUIDE_HIGHLIGHT);

                        g.requestCursor(CursorTypes.POINTING_HAND);
                        if (hidden)
                            ScreenUtils.Tooltip.set(translatable("gui.guide.not_caught_fish_name"));
                        else
                            ScreenUtils.Tooltip.set(stack);
                        Message message = SCDataComponents.getOrDefault(stack, SCDataComponents.MESSAGE, Message.DEFAULT);
                        //if clicked open message screen
                        if (clicked && !message.equals(Message.DEFAULT))
                            Minecraft.getInstance().setScreenAndShow(
                                    new MessageScreen(message, this));
                    }
                }
            }

            //selling bin
            case 10 ->
            {
                HELP_PAGE_SELLING.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, sellingBinIcon, uiX + 166, uiY + 39, mouseX, mouseY);
            }

            //aquariums
            case 11 ->
            {
                HELP_PAGE_AQUARIUM.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, aquariumIcon, uiX + 166, uiY + 39, mouseX, mouseY);

                //render scrollable items
                renderScrollableItems(g, aquariumInteractions, mouseX, mouseY, true);
            }

            //display and fish reviving
            case 12 ->
            {
                HELP_PAGE_DISPLAY.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, displayIcon, uiX + 166, uiY + 39, mouseX, mouseY);
                renderItemWithHoverAndEmi(g, lightningRodIcon, uiX + 321, uiY + 39, mouseX, mouseY);
            }

            //stats and leaderboard
            case 13 ->
            {
                HELP_PAGE_STATS_LEADERBOARD.render(g, uiX, uiY);
                renderItemWithHoverAndEmi(g, letterIcon, uiX + 166, uiY + 39, mouseX, mouseY);

                //stats
                renderStat(g, "gui.guide.stats.fishes_caught", fishesCaught, uiY + 63);
                renderStat(g, "gui.guide.stats.common_caught", commonCaught, uiY + 73);
                renderStat(g, "gui.guide.stats.uncommon_caught", uncommonCaught, uiY + 83);
                renderStat(g, "gui.guide.stats.rare_caught", rareCaught, uiY + 93);
                renderStat(g, "gui.guide.stats.epic_caught", epicCaught, uiY + 103);
                renderStat(g, "gui.guide.stats.legendary_caught", legendaryCaught, uiY + 113);
                renderStat(g, "gui.guide.stats.golden_fishes_caught", goldenFishesCaught, uiY + 123);
                renderStat(g, "gui.guide.stats.perfect_fishes_caught", perfectFishesCaught, uiY + 133);
                renderStat(g, "gui.guide.stats.starcaught_fish_missed", fishMissed, uiY + 143);
                renderStat(g, "gui.guide.stats.treasures_caught", treasuresCaught, uiY + 153);
                renderStat(g, "gui.guide.stats.mora_jai_boxes_solved", moraJaiBoxesSolved, uiY + 163);
                renderStat(g, "gui.guide.stats.best_frenzy", bestFrenzy, uiY + 173);

                //time spent
                ScreenUtils.text(g, font, translatable("gui.guide.stats.time_spent"), uiX + 53, uiY + 183, SCColors.GUIDE_TEXT_SEMI_DARK, false);
                String text = Utils.calculateRealLifeTimeFromTicks(timeSpent);
                ScreenUtils.text(g, font, text.isEmpty() ? "---" : text, uiX + 130, uiY + 183, SCColors.GUIDE_TEXT_SEMI_DARK, false);

                //hall of fame button, only on your own guide
                boolean ownGuide = signedGuide == null || signedGuide.owner().equals(player.getUUID());
                if (ownGuide && HallOfFameCode.hasCaught(player, "trophy_of_the_older_angler"))
                    renderHallOfFameButton(g, mouseX, mouseY);

                //leaderboard icon
                renderItemWithHoverAndEmi(g, leaderboardIcon, uiX + 321, uiY + 39, mouseX, mouseY);

                //leaderboard arrows
                ARROW_LEFT.render(g, uiX + 211, uiY + 40);
                ARROW_RIGHT.render(g, uiX + 340, uiY + 40);
                boolean left = mouseX > uiX + 211 && mouseX < uiX + 227 && mouseY > uiY + 40 && mouseY < uiY + 56;
                boolean right = mouseX > uiX + 340 && mouseX < uiX + 356 && mouseY > uiY + 40 && mouseY < uiY + 56;
                if (left)
                    ARROW_LEFT_HIGHLIGHT.render(g, uiX + 211, uiY + 40);
                if (right)
                    ARROW_RIGHT_HIGHLIGHT.render(g, uiX + 340, uiY + 40);

                //leaderboard title
                int typeWidth = font.width(translatable(leaderboardType.getTranslationKey()));
                boolean title = mouseX > uiX + 270 - typeWidth / 2 - 2 && mouseX < uiX + 270 + typeWidth / 2 + 2 && mouseY > uiY + 43 && mouseY < uiY + 55;
                if (left || right || title)
                {
                    g.requestCursor(CursorTypes.POINTING_HAND);
                    ScreenUtils.Tooltip.add(translatable("gui.guide.leaderboard.change"));
                    if (clicked)
                    {
                        leaderboardType = left ? leaderboardType.previous() : leaderboardType.next();
                        player.playSound(SCSounds.UI_CLICK.get(), 0.3f, 1f);
                    }
                }
                ScreenUtils.centeredText(g, font, translatable(leaderboardType.getTranslationKey()), uiX + 270, uiY + 45, SCColors.GUIDE_TEXT_DARK, false);

                LeaderboardSavedData.Board board = leaderboards.getOrDefault(leaderboardType, new LeaderboardSavedData.Board(List.of(), 0, 0));

                //nobody has a score yet
                if (board.top().isEmpty())
                    ScreenUtils.text(g, font, translatable("gui.guide.leaderboard.empty"), uiX + 236, uiY + 63, SCColors.GUIDE_TEXT_SEMI_DARK, false);

                //top 12, same rows as the stats
                for (int i = 0; i < board.top().size(); i++)
                {
                    LeaderboardSavedData.Row row = board.top().get(i);
                    int color = SCColors.GUIDE_TEXT_SEMI_DARK;
                    if (i + 1 == board.rank())
                        color = SCColors.GUIDE_TEXT_DARK;

                    renderLeaderboardRow(g, "#" + (i + 1), row.name(), getLeaderboardScoreText(row.score()), uiY + 63 + i * 10, color);
                }

                //own rank on the last row, next to time spent
                String you = translatable("gui.guide.leaderboard.you").getString();
                if (board.rank() == 0 && leaderboardType == LeaderboardSavedData.Type.CATCH_RATE)
                {
                    //attempts still needed to be ranked
                    int attempts = player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH.get()))
                            + player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH_MISSED.get()));
                    renderLeaderboardRow(g, "-", you, attempts + "/" + LeaderboardSavedData.CATCH_RATE_MIN_ATTEMPTS, uiY + 183, SCColors.GUIDE_TEXT_DARK);
                }
                else if (board.rank() == 0)
                    renderLeaderboardRow(g, "-", you, "---", uiY + 183, SCColors.GUIDE_TEXT_DARK);
                else
                    renderLeaderboardRow(g, "#" + board.rank(), you, getLeaderboardScoreText(board.score()), uiY + 183, SCColors.GUIDE_TEXT_DARK);
            }

            //trophies and wiki
            case 14 ->
            {
                HELP_PAGE_TROPHIES_WIKI.render(g, uiX, uiY);

                //open wiki button
                boolean hoveringWiki = mouseX > uiX + 239 && mouseX < uiX + 324 && mouseY > uiY + 117 && mouseY < uiY + 133;
                if (hoveringWiki && pressedInGuide)
                    WIKI_BUTTON_PRESSED.render(g, uiX + 240, uiY + 118);
                else
                    WIKI_BUTTON.render(g, uiX + 240, uiY + 118);

                Component wikiComp = translatable("gui.guide.wiki.open");
                if (hoveringWiki)
                {
                    g.requestCursor(CursorTypes.POINTING_HAND);

                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 282, uiY + 121, SCColors.WHITE, false);
                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 282, uiY + 123, SCColors.WHITE, false);
                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 281, uiY + 122, SCColors.WHITE, false);
                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 283, uiY + 122, SCColors.WHITE, false);
                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 282, uiY + 122, SCColors.GUIDE_TEXT_DARK, false);

                    ScreenUtils.outline(g, uiX + 239, uiY + 117, 85, 17, SCColors.WHITE);

                    //opens the link, asks for confirmation first
                    if (clicked)
                    {
                        clicked = false;
                        player.playSound(SCSounds.UI_CLICK.get(), 0.3f, 1f);
                        ConfirmLinkScreen.confirmLinkNow(this, URI.create(WIKI_URL));
                    }
                }
                else
                    ScreenUtils.centeredText(g, this.font, wikiComp, uiX + 282, uiY + 122, SCColors.GUIDE_TEXT_DARK, false);

                //trophy and guide icons
                renderItemWithHoverAndEmi(g, trophyIcon, uiX + 166, uiY + 39, mouseX, mouseY);
                renderItemWithHoverAndEmi(g, guideIcon, uiX + 321, uiY + 39, mouseX, mouseY);

                //left page scroll arrows
                renderScrollArrows(g, uiX + 53, uiX + 171, mouseX, mouseY, true);

                //scrollable trophy icons
                for (int i = 0; i < 5; i++)
                {
                    int x = uiX + 72 + (i * 20);
                    int y = uiY + 170;
                    ItemStack stack = trophiesIS.get(Math.floorMod(leftPageScroll + i, trophiesIS.size()));
                    FishProperties fp = trophies.get(Math.floorMod(leftPageScroll + i, trophies.size()));
                    FishCaughtCounter fishCaughtCounter = fishCaughtCounterMap.get(FishApi.getKey(level, fp));

                    //scrollable background fill
                    ScreenUtils.fill(g, x - 1, y - 1, 18, 18, SCColors.GUIDE_SCROLLABLE_ITEM_BACKGROUND);
                    //render item, silhouette if not caught
                    if (!fp.equals(FishProperties.empty()) && FishCaughtCounter.isHidden(fishCaughtCounter))
                        ScreenUtils.itemSilhouette(g, stack, x, y, 1, SCConfig.GUIDE_SILHOUETTE.get());
                    else
                        ScreenUtils.item(g, stack, x, y);
                    //render hover item tooltip
                    if (mouseX > x && mouseX < x + 16 && mouseY > y && mouseY < y + 16)
                    {
                        ScreenUtils.outline(g, x - 2, y - 2, 20, 20, SCColors.GUIDE_HIGHLIGHT);

                        g.requestCursor(CursorTypes.POINTING_HAND);
                        if (!fp.equals(FishProperties.empty()))
                            ScreenUtils.Tooltip.set(getCachedTooltipForHoverEntry(fp, fishCaughtCounter));

                        //if clicked on a trophy, display FP
                        if (clicked && !fp.equals(FishProperties.empty()))
                            Minecraft.getInstance().setScreenAndShow(new IsolatedFPScreen(fp, this, true));
                    }
                }
            }
        }
    }

    //copies the hall of fame code when clicked
    private void renderHallOfFameButton(GuiGraphicsExtractor g, int mouseX, int mouseY)
    {
        int x = uiX + 80;
        int y = uiY + 200;
        boolean hovering = mouseX > x - 1 && mouseX < x + 84 && mouseY > y - 1 && mouseY < y + 15;

        if (hovering && pressedInGuide)
            WIKI_BUTTON_PRESSED.render(g, x, y);
        else
            WIKI_BUTTON.render(g, x, y);

        ScreenUtils.centeredText(g, font, translatable("gui.guide.hall_of_fame"), x + 42, y + 4, SCColors.GUIDE_TEXT_DARK, false);

        if (hovering)
        {
            ScreenUtils.outline(g, x - 1, y - 1, 85, 17, SCColors.WHITE);
            g.requestCursor(CursorTypes.POINTING_HAND);

            if (clicked)
            {
                clicked = false;
                codeCopiedMS = System.currentTimeMillis();
                player.playSound(SCSounds.UI_CLICK.get(), 0.3f, 1f);
                Minecraft.getInstance().keyboardHandler.setClipboard(HallOfFameCode.create(player));
            }

            if (System.currentTimeMillis() - codeCopiedMS < 2000)
                ScreenUtils.Tooltip.add(translatable("gui.guide.hall_of_fame.copied"));
            else
                ScreenUtils.Tooltip.add(translatable("gui.guide.hall_of_fame.copy"));
        }
    }

    //stat name on the left, value on the right
    private void renderStat(GuiGraphicsExtractor g, String key, int value, int y)
    {
        ScreenUtils.scrollingText(g, font, translatable(key), uiX + 53, uiX + 158, y, SCColors.GUIDE_TEXT_SEMI_DARK, false);
        ScreenUtils.text(g, font, value + "", uiX + 165, y, SCColors.GUIDE_TEXT_SEMI_DARK, false);
    }

    //catch rate as a percent, time fishing shows only its biggest unit to fit the score column
    private String getLeaderboardScoreText(int score)
    {
        if (leaderboardType == LeaderboardSavedData.Type.CATCH_RATE)
        {
            //tenths of a percent, no decimal at 100%
            if (score == 1000) return "100%";
            return score / 10 + "." + score % 10 + "%";
        }

        if (leaderboardType != LeaderboardSavedData.Type.TIME_FISHING) return score + "";

        int seconds = score / 20;
        if (seconds >= 3600) return seconds / 3600 + "h";
        if (seconds >= 60) return seconds / 60 + "m";
        return seconds + "s";
    }

    //rank, name cut to fit its column and score, one grid row
    private void renderLeaderboardRow(GuiGraphicsExtractor g, String rank, String name, String score, int y, int color)
    {
        ScreenUtils.text(g, font, rank, uiX + 214, y, color, false);
        ScreenUtils.text(g, font, font.plainSubstrByWidth(name, 79), uiX + 236, y, color, false);
        ScreenUtils.text(g, font, score, uiX + 322, y, color, false);
    }

    private void renderIndex(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY)
    {
        int xx = uiX + 55;

        //render help shortcuts, two lines of 7
        if (page == 0)
        {
            for (int i = 0; i < indexEntries.size(); i++)
            {
                //only the settings stay when help pages are disabled
                if (i != 6 && !SCConfig.ENABLE_GUIDE_HELP_PAGES.get()) continue;

                int x = xx + i % 7 * 20;
                int y = uiY + 47 + i / 7 * 20;

                ScreenUtils.fill(guiGraphics, x - 1, y - 1, 18, 18, SCColors.GUIDE_WHITE);
                ScreenUtils.item(guiGraphics, indexEntries.get(i).getFirst(), x, y);

                if (mouseX > x - 2 && mouseX < x + 17 && mouseY > y - 2 && mouseY < y + 17)
                {
                    guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
                    ScreenUtils.Tooltip.add(translatable(indexEntries.get(i).getSecond()));
                    if (clicked)
                    {
                        clicked = false;
                        player.playSound(SCSounds.PAGE_TURN.get());

                        //settings, comes back to the guide when closed
                        if (i == 6)
                        {
                            Minecraft.getInstance().setScreenAndShow(new SettingsScreen(this));
                            return;
                        }

                        menu = MenuEntry.HELP;
                        switch (i)
                        {
                            case 0 -> page = 0;
                            case 1 -> page = 1;
                            case 2 -> page = 2;
                            case 3 -> page = 3;
                            case 4 -> page = 5;
                            case 5 -> page = 6;
                            case 7 -> page = 7;
                            case 8 -> page = 8;
                            case 9 -> page = 9;
                            case 10 -> page = 10;
                            case 11 -> page = 11;
                            case 12 -> page = 13;
                            case 13 -> page = 14;
                        }
                        return;
                    }
                }
            }
        }

        //[sort] text
        if (page == 0)
        {
            ScreenUtils.centeredText(guiGraphics, this.font, translatable("gui.guide.sort"), uiX + 171, uiY + 88, SCColors.GUIDE_TEXT_FADED, false);
            if (mouseX > uiX + 145 && mouseX < uiX + 190 && mouseY > uiY + 86 && mouseY < uiY + 96)
            {
                guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
                ScreenUtils.Tooltip.add(translatable(SCConfig.SORT.get().getTranslationKey()));
                ScreenUtils.Tooltip.add(translatable("gui.guide.sort.change").withStyle(ChatFormatting.DARK_GRAY));
                if (clicked || rightClicked)
                {
                    if (clicked)
                        SCConfig.SORT.set(SCConfig.SORT.get().next());
                    else
                        SCConfig.SORT.set(SCConfig.SORT.get().previous());
                    SCConfig.SORT.save();
                    entries = sortEntries(SCConfig.SORT.get(), entries);
                    fishInArea = sortEntries(SCConfig.SORT.get(), fishInArea);
                }
            }
        }

        //render fishes in area
        {
            if (page == 0)
            {
                //render fishes in area clickable squares and stuff
                for (int i = 0; i < fishInArea.size(); i++)
                {
                    if (i >= 35) break;
                    FishProperties fp = fishInArea.get(i);

                    int xpos = uiX + 53 + (i % 7) * 20;
                    int ypos = uiY + 67 + (i / 7 * 20) + 38;

                    renderFishIndex(guiGraphics, xpos, ypos, mouseX, mouseY, fp);
                }

                //render decorations and stuff
                {
                    //render top right deco unless theres no fish in the top right slot
                    if (fishInArea.size() > 6)
                        FISHES_IN_AREA_TOP_RIGHT_DECORATION.render(guiGraphics, uiX, uiY);

                    int numberOfRows = (fishInArea.size() - 1) / 7 + 1;

                    //render bottom decoration if there's space
                    if (numberOfRows < 3)
                        FISHES_IN_AREA_BOTTOM_DECORATION.render(guiGraphics, uiX, uiY);

                    //render bottom left thingy, offset by the number of rows
                    if (!fishInArea.isEmpty() && numberOfRows < 5)
                        FISHES_IN_AREA_BOTTOM_LEFT_DECORATION.render(guiGraphics, uiX, uiY + (numberOfRows - 1) * 20 + 20);

                    //render fish skeleton unless there's no space for it
                    int xFishSkeletonOffset = 0;
                    if (fishInArea.size() % 7 > 4 || fishInArea.size() % 7 == 0) xFishSkeletonOffset = 20;
                    if (numberOfRows < 5)
                        FISHES_IN_AREA_FISH_DECORATION.render(guiGraphics, uiX, uiY + (numberOfRows - 1) * 20 + xFishSkeletonOffset + 20);
                    if (numberOfRows == 5 && fishInArea.size() % 7 < 5 && fishInArea.size() % 7 != 0)
                        FISHES_IN_AREA_FISH_DECORATION.render(guiGraphics, uiX, uiY + (numberOfRows - 1) * 20 + xFishSkeletonOffset + 20);
                }
            }

        }

        //render all fishes
        if (page == 0)
        {
            for (int i = 0; i < 49; i++)
            {
                if (i > entries.size() - 1) return;
                renderFishIndex(guiGraphics, xx + 160 + (i % 7 * 20), uiY + 56 + (i / 7 * 20), mouseX, mouseY, entries.get(i));
            }
        }
        else
        {
            //render second page, left
            for (int i = 0; i < 49; i++)
            {
                int order = i + 49 * (page * 2 - 1);
                if (order > entries.size() - 1) break;
                renderFishIndex(guiGraphics, xx + (i % 7 * 20), uiY + 56 + (i / 7 * 20), mouseX, mouseY, entries.get(order));
            }

            //render second page, right
            for (int i = 0; i < 49; i++)
            {
                int order = i + 49 + 49 * (page * 2 - 1);
                if (order > entries.size() - 1) return;
                renderFishIndex(guiGraphics, xx + 160 + (i % 7 * 20), uiY + 56 + (i / 7 * 20), mouseX, mouseY, entries.get(order));
            }
        }
    }

    //left and right arrows at the bottom of a page, clicking scrolls that page's items
    private void renderScrollArrows(GuiGraphicsExtractor g, int leftX, int rightX, int mouseX, int mouseY, boolean isLeftPage)
    {
        int y = uiY + 170;
        ARROW_LEFT.render(g, leftX, y);
        ARROW_RIGHT.render(g, rightX, y);

        //left arrow
        if (mouseX > leftX && mouseX < leftX + 16 && mouseY > y && mouseY < y + 16)
        {
            g.requestCursor(CursorTypes.POINTING_HAND);
            ARROW_LEFT_HIGHLIGHT.render(g, leftX, y);
            if (clicked)
            {
                if (isLeftPage)
                    leftPageScroll--;
                else
                    rightPageScroll--;
                player.playSound(SCSounds.UI_CLICK.get(), 0.3f, 1f);
            }
        }

        //right arrow
        if (mouseX > rightX && mouseX < rightX + 16 && mouseY > y && mouseY < y + 16)
        {
            g.requestCursor(CursorTypes.POINTING_HAND);
            ARROW_RIGHT_HIGHLIGHT.render(g, rightX, y);
            if (clicked)
            {
                if (isLeftPage)
                    leftPageScroll++;
                else
                    rightPageScroll++;
                player.playSound(SCSounds.UI_CLICK.get(), 0.3f, 1f);
            }
        }
    }

    private void renderScrollableItems(GuiGraphicsExtractor guiGraphics, List<ItemStack> stacks, int mouseX,
                                       int mouseY, boolean isLeftPage)
    {
        int offset = isLeftPage ? 0 : 161;

        //scroll arrows
        renderScrollArrows(guiGraphics, uiX + 53 + offset, uiX + 171 + offset, mouseX, mouseY, isLeftPage);

        //no items to show
        if (stacks.isEmpty()) return;

        //scrollable icons
        for (int i = 0; i < 5; i++)
        {
            int x = uiX + 72 + offset + (i * 20);
            int y = uiY + 170;
            ItemStack stack = stacks.get(Math.floorMod((isLeftPage ? leftPageScroll : rightPageScroll) + i, stacks.size()));
            //render background
            ScreenUtils.fill(guiGraphics, x - 1, y - 1, 18, 18, SCColors.GUIDE_SCROLLABLE_ITEM_BACKGROUND);
            //render hover item tooltip
            if (mouseX > x - 2 && mouseX < x + 16 + 2 && mouseY > y - 2 && mouseY < y + 16 + 2)
            {
                guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
                ScreenUtils.outline(guiGraphics, x - 2, y - 2, 20, 20, SCColors.GUIDE_HIGHLIGHT);
                ScreenUtils.Tooltip.set(stack);
                if (clicked)
                    ScreenUtils.displayRecipe(stack);
            }
            //render item
            ScreenUtils.item(guiGraphics, stack, x, y);
        }
    }

    private void renderFishIndex(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset, int mouseX,
                                 int mouseY, FishProperties fp)
    {
        Identifier rl = FishApi.getKey(level, fp);
        FishCaughtCounter fcc = fishCaughtCounterMap.get(rl);
        ItemStack is = fp.catchInfo().fish().toStack();

        if (fcc != null && fcc.goldenCatches() > 0 && SCConfig.SHOW_GOLDEN_IN_GUIDE.get())
            SCDataComponents.set(is, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);

        //handle click
        boolean hovering = mouseX > xOffset - 3 && mouseX < xOffset + 21 - 3 && mouseY > yOffset - 3 && mouseY < yOffset + 21 - 3;
        if (hovering)
        {
            guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
            if (clicked)
            {
                clicked = false;
                player.playSound(SCSounds.PAGE_TURN.get());
                goToEntry(fp);
            }
        }

        //render fill
        ScreenUtils.fill(guiGraphics, xOffset - 1, yOffset - 1, 18, 18, SCColors.GUIDE_BACKGROUND_DARK);

        //render glow
        ScreenUtils.setColor(getGlowColor(fp.rarity(), 50, 255));
        GLOW.render(guiGraphics, xOffset - 1, yOffset - 1);

        //render fish with black silhouette if not caught
        if (!FishCaughtCounter.isHidden(fcc))
            ScreenUtils.item(guiGraphics, is, xOffset, yOffset);
        else
            ScreenUtils.itemSilhouette(guiGraphics, is, xOffset, yOffset, 1, SCConfig.GUIDE_SILHOUETTE.get());

        //render fish notification icon
        if (fcc != null && fcc.hasGuideNotification() && !fpsSeen.contains(FishApi.getKey(level, fp)))
            ScreenUtils.outline(guiGraphics, xOffset - 1, yOffset - 1, 18, 18, SCColors.GUIDE_NOTIFICATION);

        //render outline and tooltip
        if (hovering)
        {
            ScreenUtils.outline(guiGraphics, xOffset - 2, yOffset - 2, 20, 20, SCColors.WHITE);
            ScreenUtils.Tooltip.set(getCachedTooltipForHoverEntry(fp, fcc));
            ScreenUtils.Tooltip.add(1, translatable("gui.guide.rarity." + fp.rarity().getSerializedName()));
            ScreenUtils.Tooltip.add(translatable("gui.guide.click").withStyle(ChatFormatting.DARK_GRAY));

            if (fcc != null && fcc.hasGuideNotification() && SCConfig.REMOVE_NOTIFICATION_ON_HOVER.get() && !fpsSeen.contains(rl))
                fpsSeen.add(rl);
        }
    }

    private FishProperties cachedFp = null;
    private List<Component> cachedHoverList = List.of();

    private List<Component> getCachedTooltipForHoverEntry(FishProperties fp, FishCaughtCounter fcc)
    {
        if (fp == cachedFp && cachedFp != null) return cachedHoverList;
        cachedFp = fp;

        List<Component> components = new ArrayList<>();
        int caught = fcc == null ? 0 : fcc.count();

        boolean isFish = FishApi.isFish(fp);
        if (FishCaughtCounter.isHidden(fcc))
        {
            components.add(translatable("gui.guide.not_caught_fish_name"));
            if (isFish)
                components.add(translatable("gui.guide.not_caught_yet").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
        }
        else
        {
            MutableComponent name = translatable(fp.catchInfo().fish().toStack().getItem().getDescriptionId());
            if (fp.catchInfo().alwaysSpawnEntity() && !fp.catchInfo().entityToSpawn().is(Utils.holderEntity(SCEntities.FISH.get())))
                name = translatable("entity." + fp.catchInfo().entityToSpawn().getRegisteredName().replace(":", "."));

            //golden name when golden fish aren't shown
            if (fcc != null && fcc.goldenCatches() > 0 && !SCConfig.SHOW_GOLDEN_IN_GUIDE.get())
                name.withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GOLDEN));

            components.add(name);

            if (isFish && caught == 0)
                components.add(translatable("gui.guide.not_caught_yet").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)));
            else if (isFish)
                components.add(translatable("gui.guide.caught").append(Component.literal(" [" + caught + "]")).withStyle(Style.EMPTY.withColor(SCColors.GUIDE_GREEN)));
        }

        //Aurora
        //Legendary
        //Not Caught yet!
        //
        //✅ dimension
        //❌ biome
        //Not in Season!

        components.add(Component.empty());
        for (AbstractFishRestriction restriction : fp.restrictions())
        {
            if (!restriction.isEnabled()) continue;
            List<Component> indexHover = restriction.getIndexHover(level, fp, player, AbstractFishRestriction.Context.GUIDE_FISHES_HOVER);
            components.addAll(indexHover);
        }

        if (components.getLast().equals(Component.empty())) components.removeLast();

        cachedHoverList = components;
        return components;
    }

    private void renderEntry(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int xOffset, int entry)
    {
        if (level == null) level = getMinecraft().level;

        if (entries.size() <= entry) return;

        FishProperties fp = entries.get(entry);

        Identifier loc = FishApi.getKey(level, fp);
        FishCaughtCounter fishCaughtCounter = fishCaughtCounterMap.get(loc);
        if (fishCaughtCounter != null && !fpsSeen.contains(loc) && fishCaughtCounter.hasGuideNotification())
            fpsSeen.add(loc);

        //get fishCaughtCount
        FishCaughtCounter fcc = fishCaughtCounterMap.get(loc);

        ItemStack is = FishCaughtCounter.isHidden(fcc) ? ItemStack.EMPTY : entries.get(entry).catchInfo().fish().toStack();
        if (fcc != null && fcc.goldenCatches() > 0 && SCConfig.SHOW_GOLDEN_IN_GUIDE.get())
            SCDataComponents.set(is, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);

        int restrictionsScroll = leftRestrictionsScroll;
        if (entry % 2 == 1)
            restrictionsScroll = rightRestrictionsScroll;

        renderFishEntryPage(guiGraphics, fp, is, fcc, uiX + xOffset, uiY, mouseX, mouseY, restrictionsScroll);

        int x = mouseX - uiX;
        int y = mouseY - uiY;

        //render fish tracker icon if tracked fish matches fp being rendered
        if (trackedFP.equals(fp))
        {
            //render tracked icon
            TRACKED.render(guiGraphics, uiX + 112 + xOffset, uiY + 20);

            //sound on clicking
            if (x > 124 + xOffset && x < 145 + xOffset && y > 44 && y < 64 && clicked)
                Minecraft.getInstance().player.playSound(SCSounds.UI_AMETHYST_LAYER.get(), 0.4f, 1.5f);
            //spyglass background if tracked
            ScreenUtils.fill(guiGraphics, uiX + xOffset - 1, uiY + 111, 16, 16, SCColors.GUIDE_TEXT);
        }

        //render spyglass
        ScreenUtils.item(guiGraphics, new ItemStack(Items.SPYGLASS), uiX + xOffset - 1, uiY + 111);

        //render spyglass hover text
        if (x > xOffset - 3 && x < 17 + xOffset - 2 && y > 111 && y < 128)
        {
            ScreenUtils.Tooltip.add(translatable("gui.guide.track"));
            guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
        }

        if (fp.equals(highlightedFP))
            renderHighlight(guiGraphics, xOffset, entry % 2 == 0);
    }

    //page flash and gold frame around the fish
    private void renderHighlight(GuiGraphicsExtractor g, int xOffset, boolean isLeftPage)
    {
        long msSince = System.currentTimeMillis() - highlightMS;
        if (msSince > 3000) return;

        //white page flash on the first second
        if (msSince < 1000)
        {
            ScreenUtils.setColorF(0.5f * (1000 - msSince) / 1000, 1, 1, 1);
            if (isLeftPage)
                HIGHLIGHT_LEFT.render(g, uiX, uiY);
            else
                HIGHLIGHT_RIGHT.render(g, uiX, uiY);
        }

        //gold frame, 2 pixels thick
        int gold = ARGB.color(getHighlightAlpha(msSince), SCColors.GUIDE_GOLDEN);
        ScreenUtils.outline(g, uiX + xOffset + 1, uiY + 47, 67, 63, gold);
        ScreenUtils.outline(g, uiX + xOffset + 2, uiY + 48, 65, 61, gold);
    }

    //bouncing arrow next to the fish name, over the compass
    private void renderHighlightArrow(GuiGraphicsExtractor g)
    {
        if (!menu.equals(MenuEntry.ENTRY)) return;
        if (highlightedFP == null) return;

        long msSince = System.currentTimeMillis() - highlightMS;
        if (msSince > 3000) return;

        int entry = entries.indexOf(highlightedFP);
        if (entry / 2 != page) return;

        int xOffset = 52;
        if (entry % 2 == 1)
            xOffset = 212;

        int bounce = (int) Math.round(Math.sin(msSince / 120d) * 2);
        ScreenUtils.setColor(ARGB.color(getHighlightAlpha(msSince), SCColors.WHITE));
        ARROW_RIGHT_HIGHLIGHT.render(g, uiX + xOffset + 8 + bounce, uiY + 32);
    }

    //fade out on the last second
    private int getHighlightAlpha(long msSince)
    {
        if (msSince > 2000) return (int) ((3000 - msSince) * 255 / 1000);
        return 255;
    }

    private void renderItemWithHoverAndEmi(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y, int mouseX,
                                           int mouseY)
    {
        ScreenUtils.item(guiGraphics, stack, x, y);
        if (mouseX > x && mouseX < x + 16 && mouseY > y && mouseY < y + 16)
        {
            guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
            ScreenUtils.Tooltip.set(stack);
            if (clicked)
                ScreenUtils.displayRecipe(stack);
        }
    }

    @Override
    public void onClose()
    {
        ClientPacketDistributor.sendToServer(new SBFPsSeenPayload(fpsSeen));

        //go back to jei/emi if opened from there
        if (parent != null)
            minecraft.setScreenAndShow(parent);
        else
            super.onClose();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    protected boolean shouldNarrateNavigation()
    {
        return false;
    }

    private FishCaughtCounter getCounter(FishProperties fp)
    {
        return fishCaughtCounterMap.get(FishApi.getKey(level, fp));
    }

    //0 if it was never caught or only unlocked by a teammate
    private int getTimesCaught(FishProperties fp)
    {
        FishCaughtCounter fcc = getCounter(fp);
        if (fcc == null) return 0;
        return fcc.count();
    }

    public List<FishProperties> sortEntries(Sort sort, List<FishProperties> entriesToSort)
    {
        Comparator<FishProperties> name = Comparator.comparing(o -> BuiltInRegistries.ITEM.getKey(o.catchInfo().fish().toItem()).getPath());
        Comparator<FishProperties> mod = Comparator.comparing(o -> BuiltInRegistries.ITEM.getKey(o.catchInfo().fish().toItem()).getNamespace());
        Comparator<FishProperties> rarity = Comparator.comparing(FishProperties::rarity);

        //false goes first, so these start with the caught ones
        Comparator<FishProperties> caught = Comparator.comparing(o -> getCounter(o) == null);
        Comparator<FishProperties> caughtGolden = Comparator.comparing(o -> getCounter(o) == null || getCounter(o).goldenCatches() == 0);
        Comparator<FishProperties> caughtOnce = Comparator.comparing(o -> getTimesCaught(o) == 0);

        Comparator<FishProperties> timesCaught = Comparator.comparing(this::getTimesCaught);
        Comparator<FishProperties> firstCatch = Comparator.comparing(o -> getTimesCaught(o) == 0 ? 0 : getCounter(o).firstCatch());
        Comparator<FishProperties> percentile = Comparator.comparing(o -> getTimesCaught(o) == 0 ? 100 : getCounter(o).percentile());

        Comparator<FishProperties> comparator = switch (sort)
        {
            case ALPHABETICAL_UP -> name;
            case ALPHABETICAL_DOWN -> name.reversed();
            case MOD_UP -> mod;
            case MOD_DOWN -> mod.reversed();
            case RARITY_UP -> rarity;
            case RARITY_DOWN -> rarity.reversed();
            case CAUGHT_UP -> caught;
            case CAUGHT_DOWN -> caught.reversed();
            case CAUGHT_GOLDEN_UP -> caughtGolden;
            case CAUGHT_GOLDEN_DOWN -> caughtGolden.reversed();
            case TIMES_CAUGHT_UP -> timesCaught.reversed();
            case TIMES_CAUGHT_DOWN -> timesCaught;
            //never caught stay at the end both ways
            case NEWEST_UP -> caughtOnce.thenComparing(firstCatch.reversed());
            case NEWEST_DOWN -> caughtOnce.thenComparing(firstCatch);
            case BIGGEST_UP -> caughtOnce.thenComparing(percentile);
            case BIGGEST_DOWN -> caughtOnce.thenComparing(percentile.reversed());
        };

        //alphabetical inside each group
        return entriesToSort.stream().sorted(comparator.thenComparing(name)).toList();
    }

    public static void open(BlockPos displayBP, SignedGuide signedGuide)
    {
        Minecraft.getInstance().setScreenAndShow(new FishingGuideScreen(displayBP, signedGuide));
    }

    //whether the guide can open on this fish entry, caught or not
    public static boolean canOpenOnEntry(FishProperties fp)
    {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return false;
        if (!fp.hasGuideEntry()) return false;

        //guide is available if the keybind is allowed or there's a guide in the inventory
        if (!SCConfig.ALLOW_GUIDE_KEYBIND.get() && !player.getInventory().hasAnyMatching(o -> o.is(SCItems.GUIDE)))
            return false;

        return true;
    }

    //used by jei/emi and the star sky, opens the guide on the fish entry if possible
    public static boolean tryOpenOnEntry(FishProperties fp)
    {
        if (!canOpenOnEntry(fp)) return false;

        FishingGuideScreen screen = new FishingGuideScreen(BlockPos.ZERO, null);
        screen.openOnEntry = fp;
        screen.parent = Minecraft.getInstance().gui.screen();
        Minecraft.getInstance().setScreenAndShow(screen);
        return true;
    }

    public FishingGuideScreen(BlockPos displayBP, SignedGuide signedGuide)
    {
        super(Component.empty());
        this.displayBP = displayBP;
        this.signedGuide = signedGuide;

        LocalPlayer player = Minecraft.getInstance().player;
        boolean shouldUseLocalMap = signedGuide == null || signedGuide.owner().equals(player.getUUID());
        this.fishCaughtCounterMap = shouldUseLocalMap ?
                FishingGuideAttachment.getFishesCaught(player) : signedGuide.fishesCaught();

        if (!shouldUseLocalMap)
            menu = MenuEntry.COVER;

        rodIcon = new ItemStack(SCItems.ROD.get());
        sweetspotsIcon = new ItemStack(SCItems.AURORA.get());
        fishOfTheDayIcon = new ItemStack(Items.SPYGLASS);
        goldenFishIcon = new ItemStack(SCItems.DOWNFALL_BREAM.get());
        SCDataComponents.set(goldenFishIcon, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.GOLDEN);
        tackleBoxIcon = new ItemStack(SCBlocks.TACKLE_BOX.get());
        treasureIcon = new ItemStack(Items.DIAMOND);
        cosmeticsIcon = new ItemStack(SCBlocks.FISHERMAN_HAT_BLUE.get());
        templateIcon = new ItemStack(SCItems.PEARL_SMITHING_TEMPLATE.get());
        baitIcon = new ItemStack(SCItems.CHERRY_BAIT.get());
        upgradeIcon = new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
        hookIcon = new ItemStack(SCItems.HOOK.get());
        standIcon = new ItemStack(SCBlocks.STAND.get());
        var fishermanHatIcon = new ItemStack(SCBlocks.FISHERMAN_HAT_BLUE.get());
        var settingsIcon = new ItemStack(SCItems.SETTINGS.get());
        letterIcon = new ItemStack(SCItems.LETTER.get());
        var letterBottleIcon = new ItemStack(SCItems.BOTTLED_LETTER.get());
        var messageBottleIcon = new ItemStack(SCItems.MESSAGE_IN_A_BOTTLE.get());
        var messageIcon = new ItemStack(SCItems.MESSAGE.get());
        sellingBinIcon = new ItemStack(SBBlocks.SELLING_BIN.get());
        aquariumIcon = new ItemStack(SCBlocks.AQUARIUM.get());
        displayIcon = new ItemStack(SCBlocks.DISPLAY.get());
        guideIcon = new ItemStack(SCItems.GUIDE.get());
        lightningRodIcon = new ItemStack(Items.LIGHTNING_ROD.weathering().unaffected());
        trophyIcon = new ItemStack(SCBlocks.TROPHY_GOLD.get());
        leaderboardIcon = new ItemStack(Items.PAPER);

        //ask the server for the leaderboard and the structures the player is in
        ClientPacketDistributor.sendToServer(SBGuideOpenedPayload.INSTANCE);

        //populate lists
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.TACKLE_BOXES).forEach(i -> tackleBoxes.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.HOOKS).forEach(i -> hooksBobbers.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.BOBBERS).forEach(i -> hooksBobbers.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.BAITS).forEach(i -> baits.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.TEMPLATES).forEach(i -> templates.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.RODS).forEach(i -> cosmetics.add(i.value().getDefaultInstance()));
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.HATS).forEach(i -> cosmetics.add(i.value().getDefaultInstance()));

        BuiltInRegistries.ITEM.forEach(o ->
        {
            if(o.builtInRegistryHolder().getData(SCDataMaps.AQUARIUM_DECORATION) != null)
                aquariumInteractions.add(o.getDefaultInstance());
        });

        indexEntries = new ArrayList<>(List.of(
                Pair.of(rodIcon, "gui.guide.index.basics"),
                Pair.of(tackleBoxIcon, "gui.guide.index.tackle_box"),
                Pair.of(treasureIcon, "gui.guide.index.treasures"),
                Pair.of(fishOfTheDayIcon, "gui.guide.index.fish_of_the_day"),
                Pair.of(upgradeIcon, "gui.guide.index.upgrades"),
                Pair.of(hookIcon, "gui.guide.index.hooks_bobbers_baits"),
                Pair.of(settingsIcon, "gui.guide.index.settings"),

                Pair.of(fishermanHatIcon, "gui.guide.index.cosmetics"),
                Pair.of(standIcon, "gui.guide.index.tournaments"),
                Pair.of(letterIcon, "gui.guide.index.messages"),
                Pair.of(sellingBinIcon, "gui.guide.index.selling_bin"),
                Pair.of(aquariumIcon, "gui.guide.index.aquarium"),
                Pair.of(guideIcon, "gui.guide.index.stats_leaderboard"),
                Pair.of(trophyIcon, "gui.guide.index.trophies_wiki")
        ));

        bottles = List.of(letterIcon, letterBottleIcon, messageBottleIcon, messageIcon);

        if (player == null || Minecraft.getInstance().level == null)
            return;

        List<Pair<Rarity, FishCaughtCounter>> list = new ArrayList<>();

        for (Map.Entry<Identifier, FishCaughtCounter> entry : fishCaughtCounterMap.entrySet())
        {
            FishProperties fp = FishApi.getFP(Minecraft.getInstance().level, entry.getKey());
            if (fp != null && FishApi.isFish(fp) && fp.hasGuideEntry())
                list.add(Pair.of(fp.rarity(), entry.getValue()));
        }

        fishesCaught = 0;
        commonCaught = 0;
        uncommonCaught = 0;
        rareCaught = 0;
        epicCaught = 0;
        legendaryCaught = 0;

        timeSpent = 0;
        goldenFishesCaught = 0;
        perfectFishesCaught = 0;

        for (var entry : list)
        {
            switch (entry.getFirst())
            {
                case COMMON -> commonCaught++;
                case UNCOMMON -> uncommonCaught++;
                case RARE -> rareCaught++;
                case EPIC -> epicCaught++;
                case LEGENDARY -> legendaryCaught++;
            }

            FishCaughtCounter ffc = entry.getSecond();
            if (ffc.goldenCatches() > 0)
                goldenFishesCaught++;

            perfectFishesCaught += ffc.perfectCatches();

            fishesCaught += ffc.count();
        }

        if (signedGuide != null)
        {
            timeSpent = signedGuide.stats().timeSpent();
            treasuresCaught = signedGuide.stats().treasuresCaught();
            moraJaiBoxesSolved = signedGuide.stats().moraJaiBoxesSolved();
            fishMissed = signedGuide.stats().fishMissed();
            bestFrenzy = signedGuide.stats().bestFrenzy();
        }
        else
        {
            timeSpent = player.getStats().getValue(Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get()));
            treasuresCaught = player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_TREASURES.get()));
            moraJaiBoxesSolved = player.getStats().getValue(Stats.CUSTOM.get(SCStats.MORA_JAI_BOXES_SOLVED.get()));
            fishMissed = player.getStats().getValue(Stats.CUSTOM.get(SCStats.STARCAUGHT_FISH_MISSED.get()));
            bestFrenzy = player.getStats().getValue(Stats.CUSTOM.get(SCStats.BEST_FISHING_FRENZY.get()));
        }
    }

    //restrictions with a line to show in the entry
    private static List<AbstractFishRestriction> getShownRestrictions(FishProperties fp)
    {
        List<AbstractFishRestriction> restrictions = new ArrayList<>();
        for (var restriction : fp.restrictions())
        {
            if (!restriction.isEnabled()) continue;

            Component description = restriction.getDescription(Minecraft.getInstance().level, fp, Minecraft.getInstance().player, AbstractFishRestriction.Context.GUIDE_ENTRY);
            if (description.equals(Component.empty())) continue;

            restrictions.add(restriction);
        }
        return restrictions;
    }

    //moves the scroll by one, stays the same at the top and bottom
    public static int scrollRestrictions(FishProperties fp, int scroll, double scrollY)
    {
        if (scrollY > 0 && scroll > 0) return scroll - 1;
        if (scrollY < 0 && scroll < getShownRestrictions(fp).size() - MAX_RESTRICTIONS_SHOWN) return scroll + 1;
        return scroll;
    }

    public static void renderFishEntryPage(GuiGraphicsExtractor g, FishProperties fp, ItemStack fishToDisplay,
                                           FishCaughtCounter fcc, int x, int y, int absoluteMouseX, int absoluteMouseY,
                                           int restrictionsScroll)
    {
        Level level = Minecraft.getInstance().level;
        Font font = Minecraft.getInstance().font;

        int mouseX = absoluteMouseX - x;
        int mouseY = absoluteMouseY - y;

        //render caught:
        //caught:
        ScreenUtils.text(g, font, translatable("gui.guide.caught"), x + 73, y + 64, SCColors.GUIDE_TEXT_LIGHT, false);

        //render caught count
        if (fcc == null)
        {
            //------
            ScreenUtils.text(g, font, translatable("gui.guide.not_caught"), x + 73, y + 73, SCColors.GUIDE_TEXT_LIGHT, false);
        }
        else
        {
            //[324]
            Component c = Component.literal("[" + fcc.count() + "]").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_TEXT_DARK));
            ScreenUtils.text(g, font, Component.empty().append(c), x + 73, y + 73, 0, false);
        }

        //render rarity (always shown)
        //rarity:
        ScreenUtils.text(g,
                font, translatable("gui.guide.rarity"),
                x + 73, y + 84, SCColors.GUIDE_TEXT_LIGHT, false);

        //common
        ScreenUtils.text(g,
                font, translatable("gui.guide.rarity." + fp.rarity().getSerializedName()),
                x + 73, y + 93, 0, false);

        //render bucketable
        if (!fp.catchInfo().bucketedFish().isEmpty())
        {
            BUCKET.render(g, x + 77, y + 103);
            if (mouseX > 75 && mouseX < 93 && mouseY > 105 && mouseY < 115)
                ScreenUtils.Tooltip.set(translatable("gui.guide.bucketable"));
        }

        //render almighty wormable
        if ((!fp.catchInfo().entityToSpawn().equals(Utils.holderEntity("starcatcher", "fish")) && !fp.catchInfo().alwaysSpawnEntity())
            || (fp.catchInfo().entityToSpawn().equals(Utils.holderEntity("starcatcher", "fish")) && fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES)))
        {
            ENTITY.render(g, x + 93, y + 103);
            if (mouseX > 92 && mouseX < 107 && mouseY > 105 && mouseY < 115)
                ScreenUtils.Tooltip.set(translatable("gui.guide.entity"));
        }

        //render sword
        if (fp.catchInfo().alwaysSpawnEntity())
        {
            ALWAYS_ENTITY.render(g, x + 93, y + 103);
            if (mouseX > 92 && mouseX < 107 && mouseY > 105 && mouseY < 115)
                ScreenUtils.Tooltip.set(translatable("gui.guide.always_entity"));
        }

        //render debug fish name
        if (SCConfig.DEBUG_MINIGAME.get())
        {
            ScreenUtils.text(g, font, fp.hashCode() + "", x + 6, y + 60, SCColors.GUIDE_TEXT_DARK, false);
            ScreenUtils.text(g, font, fp.getDisplayName(), x + 6, y + 70, SCColors.GUIDE_TEXT_DARK, false);
            ScreenUtils.text(g, font, fishToDisplay.toString(), x + 6, y + 80, SCColors.GUIDE_TEXT_DARK, false);
            ScreenUtils.text(g, font, fp.catchInfo().entityToSpawn().getRegisteredName(), x + 6, y + 90, SCColors.GUIDE_TEXT_DARK, false);
        }

        //render glow
        if (fcc != null)
        {
            ScreenUtils.setColor(getGlowColor(fp.rarity(), 60, 200));
            GLOW.render(g, x + 8, y + 53, 3);
        }

        //render fish & name at the top
        if (fishToDisplay != ItemStack.EMPTY)
        {
            //golden name when golden fish aren't shown
            int nameColor = SCColors.GUIDE_TEXT_DARK;
            if (fcc != null && fcc.goldenCatches() > 0 && !SCConfig.SHOW_GOLDEN_IN_GUIDE.get())
                nameColor = SCColors.GUIDE_GOLDEN;

            ScreenUtils.item(g, fishToDisplay, x + 19, y + 64, g.pose(), 3);
            ScreenUtils.scrollingText(g, font, fp.getDisplayName(), x + 28, x + 141, y + 36, nameColor, false);
        }
        else
            ScreenUtils.itemSilhouette(g, fp.catchInfo().fish().toStack(), x + 11, y + 56, 3, SCConfig.GUIDE_SILHOUETTE.get());

        //render new fish icon
        if (fcc != null && fcc.hasGuideNotification())
            NEW_FISH.render(g, x + 120, y + 95);

        int yOffset = y + 132;
        List<AbstractFishRestriction> restrictions = getShownRestrictions(fp);
        int lastShown = Math.min(restrictionsScroll + MAX_RESTRICTIONS_SHOWN, restrictions.size());

        //render restrictions
        for (int i = restrictionsScroll; i < lastShown; i++)
        {
            AbstractFishRestriction restriction = restrictions.get(i);
            boolean hoveringMain = mouseX > 0 && mouseX < 126 && mouseY > yOffset - y - 2 && mouseY < yOffset - y - 2 + 12;
            boolean hoveringBlacklist = mouseX > 128 && mouseX < 139 && mouseY > yOffset - y - 2 && mouseY < yOffset - y - 2 + 12;

            Component description = restriction.getDescription(level, fp, Minecraft.getInstance().player, AbstractFishRestriction.Context.GUIDE_ENTRY);

            ScreenUtils.scrollingText(g, font, description, x, x + 128, yOffset, SCColors.GUIDE_TEXT_DARK, false);

            //if has hover and cursor is hovering
            if (hoveringMain)
            {
                List<Component> hover = restriction.getHover(level, fp, Minecraft.getInstance().player, AbstractFishRestriction.Context.GUIDE_ENTRY);
                if (!hover.isEmpty())
                    ScreenUtils.Tooltip.setScrollable(hover, 12);
            }

            //if blacklist then render [!]
            if (restriction.hasBlacklist(level, fp, Minecraft.getInstance().player, AbstractFishRestriction.Context.GUIDE_ENTRY))
            {
                ScreenUtils.text(g, font, "[!]", x + 129, yOffset, SCColors.GUIDE_RED, false);
                if (hoveringBlacklist)
                    ScreenUtils.Tooltip.setScrollable(restriction.getBlacklist(level, fp, Minecraft.getInstance().player, AbstractFishRestriction.Context.GUIDE_ENTRY), 12);
            }

            yOffset += 12;
        }

        //render restrictions scrollbar
        if (restrictions.size() > MAX_RESTRICTIONS_SHOWN)
        {
            int barHeight = 71 * MAX_RESTRICTIONS_SHOWN / restrictions.size();
            int barOffset = (71 - barHeight) * restrictionsScroll / (restrictions.size() - MAX_RESTRICTIONS_SHOWN);
            ScreenUtils.fill(g, x + 141, y + 131, 2, 71, SCColors.GUIDE_SCROLLABLE_ITEM_BACKGROUND);
            ScreenUtils.fill(g, x + 141, y + 131 + barOffset, 2, barHeight, SCColors.GUIDE_TEXT_DARK);
        }

        //+2 more
        if (restrictions.size() > lastShown)
            ScreenUtils.centeredText(g, font, Component.translatable("gui.guide.more_restrictions", restrictions.size() - lastShown), x + 101, y + 206, SCColors.GUIDE_TEXT_LIGHT, false);

        //render fish tooltip
        if (mouseX > 6 && mouseX < 61 && mouseY > 51 && mouseY < 105)
        {
            if (fp.catchInfo().alwaysSpawnEntity() && !FishCaughtCounter.isHidden(fcc))
                ScreenUtils.Tooltip.set(fp.getDisplayName());
            else if (fishToDisplay != ItemStack.EMPTY)
                ScreenUtils.Tooltip.set(fishToDisplay);
        }

        //render stats tooltip (at the end because of the scissor bug), not for entries only unlocked by a teammate
        if (mouseX > 70 && mouseX < 132 && mouseY > 62 && mouseY < 100 && fcc != null && fcc.count() > 0)
        {
            List<Component> components = new ArrayList<>();
            float averageTicks = (int) ((fcc.averageTicks() / 20) * 100) / 100.0f;

            String size = SCConfig.SIZE_UNIT.get().getSizeAsString(fp.sizeWeight().getSizeForPercentile(fcc.percentile()));
            String weight = SCConfig.WEIGHT_UNIT.get().getWeightAsString(fp.sizeWeight().getWeightForPercentile(fcc.percentile()));

            //format first catch
            Instant instant = Instant.ofEpochSecond(fcc.firstCatch());
            ZonedDateTime zdt = instant.atZone(ZoneId.systemDefault());
            String firstCatch = zdt.format(DateTimeFormatter.ofPattern("MMMM d, yyyy - hh:mma"));

            //first catch
            components.add(translatable("gui.guide.first").withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)));
            components.add(Component.literal(firstCatch));
            components.add(Component.empty());

            //catches
            components.add(statLine("gui.guide.stats.caught", String.valueOf(fcc.count()), SCColors.WHITE));
            components.add(statLine("gui.guide.stats.golden", String.valueOf(fcc.goldenCatches()), SCColors.GUIDE_GOLDEN));
            components.add(statLine("gui.guide.stats.perfect", String.valueOf(fcc.perfectCatches()), SCColors.PERFECT_CATCH));
            components.add(Component.empty());

            //times
            components.add(statLine("gui.guide.fastest", (((float) fcc.fastestTicks()) / 20) + "s", SCColors.WHITE));
            components.add(statLine("gui.guide.average", averageTicks + "s", SCColors.WHITE));
            components.add(Component.empty());

            //size & weight
            components.add(statLine("gui.guide.biggest", size, SCColors.WHITE));
            components.add(statLine("gui.guide.heaviest", weight, SCColors.WHITE));
            components.add(statLine("gui.guide.percentile", Starcatcher.FORMAT.format(fcc.percentile()) + "%", SCColors.WHITE));

            ScreenUtils.Tooltip.set(components);
        }
    }

    //black for common fish, rainbow for legendary
    private static int getGlowColor(Rarity rarity, int commonAlpha, int alpha)
    {
        return switch (rarity)
        {
            case TRASH, COMMON, NONE -> ARGB.color(commonAlpha, SCColors.BLACK);
            case UNCOMMON -> ARGB.color(alpha, SCColors.GUIDE_GLOW_UNCOMMON);
            case RARE -> ARGB.color(alpha, SCColors.GUIDE_GLOW_RARE);
            case EPIC -> ARGB.color(alpha, SCColors.GUIDE_GLOW_EPIC);
            case LEGENDARY, GOLDEN ->
                    ARGB.color(175, Color.HSBtoRGB((float) Util.getMillis() / 10000, 1, 1));
        };
    }

    //gray label, colored value
    static Component statLine(String key, String value, int color)
    {
        return translatable(key).withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)).append(Component.literal(value).withStyle(Style.EMPTY.withColor(color)));
    }

    enum MenuEntry
    {
        COVER,
        INDEX,
        HELP,
        ENTRY,
        LAST
    }

    public static MutableComponent translatable(String key)
    {
        return Tooltips.resolveTagsToComponentFromTranslationKey(key);
    }

    public static void onStructuresReceived()
    {
        //rebuildWidgets clears the old widgets first, calling init directly left a second invisible editbox stealing the clicks
        if (Minecraft.getInstance().gui.screen() instanceof FishingGuideScreen screen)
            screen.rebuildWidgets();
    }
}
