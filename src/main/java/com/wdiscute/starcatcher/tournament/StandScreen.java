package com.wdiscute.starcatcher.tournament;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.network.tournament.SBRequestFinishedTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandRemovePlayerPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandTournamentNameChangePayload;
import com.wdiscute.starcatcher.guide.TapAnimation;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import org.lwjgl.glfw.GLFW;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StandScreen extends AbstractContainerScreen<StandMenu>
{
    //the one on screen, can be a past tournament
    public Tournament currentTournament;
    //last one received from the stand
    public Tournament standTournament;

    //past tournament of the current page, requested from the server
    public Tournament finishedTournament;
    public int finishedCount;

    public boolean viewingPastTournament;
    public int tournamentPage;

    private EditBox nameEditBox;

    //cancel needs a second click
    private long cancelClickedMS = 0;

    private final TapAnimation medalTap = new TapAnimation();

    private static final ScreenUtils.Image BACKGROUND = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/background.png"), 420, 260);

    private static final ScreenUtils.Image LEFT_ARROW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_left.png"), 12, 9);
    private static final ScreenUtils.Image LEFT_ARROW_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_left_highlight.png"), 12, 9);
    private static final ScreenUtils.Image RIGHT_ARROW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_right.png"), 12, 9);
    private static final ScreenUtils.Image RIGHT_ARROW_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_right_highlight.png"), 12, 9);

    private static final ScreenUtils.Image INDEX_ARROW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_index.png"), 24, 15);
    private static final ScreenUtils.Image INDEX_ARROW_HIGHLIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/arrow_index_highlight.png"), 24, 15);

    private static final ScreenUtils.Image TINY_ARROW_RIGHT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/tiny_arrow_right.png"), 6, 5);
    private static final ScreenUtils.Image TINY_ARROW_LEFT = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/tiny_arrow_left.png"), 6, 5);

    private static final ScreenUtils.Image SCORING_PAPER = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/scoring_paper.png"), 138, 73);
    private static final ScreenUtils.Image SCORING_HEADER = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/scoring_header.png"), 138, 12);
    private static final ScreenUtils.Image SCORING_ROW = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/scoring_row.png"), 138, 13);

    private static final ScreenUtils.Image BUTTON = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/button.png"), 83, 15);
    private static final ScreenUtils.Image BUTTON_PRESSED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/button_pressed.png"), 83, 15);
    private static final ScreenUtils.Image BUTTON_DISABLED = new ScreenUtils.Image(Starcatcher.rl("textures/gui/tournament/stand/button_disabled.png"), 83, 15);

    int uiX;
    int uiY;
    boolean isOwner = false;

    boolean mouseDown = false;

    int playerListPage = 0;

    @Override
    protected void init()
    {
        super.init();
        uiX = (width - imageWidth) / 2;
        uiY = (height - imageHeight) / 2;
        subInit();
    }

    protected void subInit()
    {
        //keep the name that was being typed when the window is resized
        String typed = "";
        if (nameEditBox != null)
        {
            sendName();
            typed = nameEditBox.getValue();
        }

        nameEditBox = new EditBox(this.font, uiX + 53, uiY + 36, 210, 12, Component.empty());
        nameEditBox.setCanLoseFocus(true);
        nameEditBox.setTextColor(SCColors.GUIDE_TEXT_DARK);
        nameEditBox.setBordered(false);
        nameEditBox.setMaxLength(20);
        nameEditBox.setTextShadow(false);
        nameEditBox.setValue(typed);
        nameEditBox.setEditable(canRename());
        addWidget(this.nameEditBox);
    }

    //entry cost slot right of the gold button, the index arrow takes its place on past tournaments
    //1.20.1 has no gui sprites, the slot is taken from the vanilla chest texture
    private static final ResourceLocation SLOT_TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int COST_X = 167;
    private static final int COST_Y = 191;

    private boolean isOverEntryCost(double x, double y)
    {
        return !viewingPastTournament && x >= COST_X && x < COST_X + 18 && y >= COST_Y && y < COST_Y + 18;
    }

    private boolean canEditEntryCost()
    {
        return canEdit() && !currentTournament.isEntryCostLocked();
    }

    //owner changing the settings before it starts
    private boolean canEdit()
    {
        if (currentTournament == null) return false;
        if (viewingPastTournament) return false;
        return isOwner && currentTournament.status == Tournament.Status.PREPARING;
    }

    private boolean canRename()
    {
        if (currentTournament == null) return false;
        if (viewingPastTournament) return false;
        return isOwner && !currentTournament.status.isDone();
    }

    //already in a different active tournament
    private boolean isPlayingAnother()
    {
        if (TournamentLayer.tournament == null) return false;
        return !TournamentLayer.tournament.tournamentUUID.equals(currentTournament.tournamentUUID);
    }

    private static boolean isOverGoldButton(double x, double y)
    {
        return x > 79 && x < 163 && y > 192 && y < 208;
    }

    //red x after the organizer's name
    private boolean isOverGiveUp(double x, double y)
    {
        return canEdit() && x > 116 && x < 126 && y > 54 && y < 64;
    }

    //player whose red x is under the mouse, null if none
    private Tournament.PlayerScore getPlayerToRemoveAt(double x, double y)
    {
        if (!canEdit()) return null;
        if (x <= 206 || x >= 217) return null;

        for (int i = playerListPage * 8; i < Math.min(currentTournament.playerScores.size(), playerListPage * 8 + 8); i++)
        {
            Tournament.PlayerScore playerScore = currentTournament.playerScores.get(i);
            int rowY = 57 + i * 12 - playerListPage * 8 * 12;
            if (y >= rowY - 1 && y < rowY + 9 && !playerScore.uuid.equals(currentTournament.owner)) return playerScore;
        }

        return null;
    }

    private void requestFinishedTournament()
    {
        PacketDistributorNeo.sendToServer(new SBRequestFinishedTournamentPayload(tournamentPage));
    }

    public static void onFinishedTournamentReceived(int index, int total, Tournament tournament)
    {
        if (!(Minecraft.getInstance().screen instanceof StandScreen ss)) return;

        ss.finishedCount = total;

        //page changed before the answer arrived
        if (index != ss.tournamentPage) return;
        ss.finishedTournament = tournament;
    }

    private static String formatDate(long epoch)
    {
        return Instant.ofEpochMilli(epoch)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm:ss"));
    }

    private void renderEntryCostSlot(GuiGraphics g, double x, double y, List<Component> tooltips)
    {
        if (viewingPastTournament) return;

        ItemStack cost = currentTournament.entryCost;
        boolean editable = canEditEntryCost();

        //free tournaments only show the slot to the owner so they can set it
        if (cost.isEmpty() && !editable) return;

        g.blit(SLOT_TEXTURE, uiX + COST_X, uiY + COST_Y, 7, 17, 18, 18);
        if (!cost.isEmpty())
        {
            g.renderItem(cost, uiX + COST_X + 1, uiY + COST_Y + 1);
            g.renderItemDecorations(this.font, cost, uiX + COST_X + 1, uiY + COST_Y + 1);
        }

        if (!isOverEntryCost(x, y)) return;

        if (cost.isEmpty())
            tooltips.add(translatable("gui.starcatcher.tournament.entry_cost.free"));
        else
            addEntryCostTooltip(tooltips);

        if (editable)
        {
            ScreenUtils.outline(g, uiX + COST_X - 1, uiY + COST_Y - 1, 20, 20, SCColors.WHITE);

            //empty can only be set, once set it can only be changed or cleared
            if (cost.isEmpty())
            {
                tooltips.add(translatable("gui.starcatcher.tournament.entry_cost.set").withColor(SCColors.TOOLTIP_GRAY));
            }
            else
            {
                tooltips.add(translatable("gui.starcatcher.tournament.entry_cost.scroll").withColor(SCColors.TOOLTIP_GRAY));
                tooltips.add(translatable("gui.starcatcher.tournament.entry_cost.clear").withColor(SCColors.TOOLTIP_GRAY));
            }
        }
        else if (canEdit())
            tooltips.add(translatable("gui.starcatcher.tournament.entry_cost.locked").withColor(SCColors.TOOLTIP_GRAY));
    }

    //Cost: 1x Diamond, the item part is green if the player can afford it and red if not
    private void addEntryCostTooltip(List<Component> tooltips)
    {
        ItemStack cost = currentTournament.entryCost;
        if (cost.isEmpty()) return;

        //plain string so the item's own name color doesn't override it
        Component item = Component.literal(cost.getCount() + "x " + cost.getHoverName().getString())
                .withColor(canAfford(cost) ? SCColors.SCORE_UP : SCColors.SCORE_DOWN);

        tooltips.add(Component.translatable("gui.starcatcher.tournament.entry_cost", item));
    }

    //same check as the server, only the item type matters, components are ignored
    private static boolean canAfford(ItemStack cost)
    {
        Inventory inventory = Minecraft.getInstance().player.getInventory();

        int has = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (ItemStack.isSameItem(inventory.getItem(i), cost)) has += inventory.getItem(i).getCount();

        return has >= cost.getCount();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY)
    {
        super.renderBackground(guiGraphics);
    }

    //sends the typed name, an empty one goes back to the current name
    private void sendName()
    {
        if (!canRename()) return;

        if (nameEditBox.getValue().isBlank())
        {
            nameEditBox.setValue(currentTournament.name);
            return;
        }

        if (nameEditBox.getValue().equals(currentTournament.name)) return;
        PacketDistributorNeo.sendToServer(new SBStandTournamentNameChangePayload(currentTournament.tournamentUUID, nameEditBox.getValue()));
    }

    private void updateNameEditBox()
    {
        nameEditBox.setEditable(canRename());
        if (!canRename() || !nameEditBox.isFocused())
            nameEditBox.setValue(currentTournament.name);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick)
    {
        super.render(g, mouseX, mouseY, partialTick);

        //render background
        BACKGROUND.render(g, uiX, uiY);

        //update every frame for when server sends a new tournament
        if (standTournament != menu.sbe.tournament) onTournamentReceived();
        if (currentTournament == null) return;

        double x = mouseX - uiX;
        double y = mouseY - uiY;
        List<Component> tooltips = new ArrayList<>();

        //render tournament name
        nameEditBox.render(g, mouseX, mouseY, partialTick);


        //organizer
        Component organizer = Component.literal(currentTournament.ownerName);
        if (!currentTournament.hasOwner())
            organizer = translatable("gui.starcatcher.tournament.no_organizer");
        ScreenUtils.scrollingText(g, this.font, organizer,
                uiX + 55, uiX + 116, uiY + 56, SCColors.GUIDE_TEXT_DARK, false);

        ScreenUtils.text(g, this.font, translatable("gui.starcatcher.tournament.organizer"), uiX + 55, uiY + 68, SCColors.GUIDE_TEXT_LIGHT, false);

        //give up the stand
        if (canEdit())
            renderCross(g, uiX + 119, uiY + 57, isOverGiveUp(x, y));
        if (isOverGiveUp(x, y))
            tooltips.add(translatable("gui.starcatcher.tournament.give_up"));

        //status
        ScreenUtils.text(g, this.font, translatable(currentTournament.status.getSerializedName()), uiX + 130, uiY + 56, SCColors.GUIDE_TEXT_DARK, false);
        ScreenUtils.text(g, this.font, translatable("gui.starcatcher.tournament.status"), uiX + 130, uiY + 68, SCColors.GUIDE_TEXT_LIGHT, false);

        boolean editing = canEdit();
        Tournament.EndCondition endCondition = currentTournament.endCondition;

        //end condition value, duration or target score
        String endValue = Utils.calculateRealLifeTimeFromTicks(currentTournament.durationInTicks);
        if (endCondition == Tournament.EndCondition.SCORE)
            endValue = String.valueOf(currentTournament.targetScore);

        if (editing)
        {
            TINY_ARROW_LEFT.render(g, uiX + 54, uiY + 89);
            TINY_ARROW_RIGHT.render(g, uiX + 109, uiY + 89);
            ScreenUtils.centeredText(g, this.font, endValue, uiX + 85, uiY + 88, SCColors.GUIDE_TEXT_DARK, false);
        }
        else
        {
            ScreenUtils.text(g, this.font, endValue, uiX + 55, uiY + 88, SCColors.GUIDE_TEXT_DARK, false);
        }

        //end condition, time or first to x score
        if (editing)
        {
            TINY_ARROW_LEFT.render(g, uiX + 54, uiY + 101);
            TINY_ARROW_RIGHT.render(g, uiX + 109, uiY + 101);
            ScreenUtils.centeredText(g, this.font, translatable(endCondition.getTranslationKey()),
                    uiX + 85, uiY + 100, SCColors.GUIDE_TEXT, false);
        }
        else
        {
            ScreenUtils.text(g, this.font, translatable(endCondition.getTranslationKey()),
                    uiX + 55, uiY + 100, SCColors.GUIDE_TEXT_LIGHT, false);
        }

        //duration hover
        if (endCondition == Tournament.EndCondition.TIME && x > 52 && x < 116 && y > 85 && y < 97)
        {
            tooltips.add(Component.translatable("gui.starcatcher.tournament.duration.ticks", currentTournament.durationInTicks));

            MutableComponent durationComp = Component.literal(String.format("%.2f ", (float) currentTournament.durationInTicks / 24000));
            if (currentTournament.durationInTicks % 24000 == 0)
                durationComp = Component.literal(currentTournament.durationInTicks / 24000 + " ");
            tooltips.add(durationComp.append(translatable("gui.starcatcher.tournament.duration.days")));
        }

        //end condition hover
        if (x > 52 && x < 120 && y > 97 && y < 109)
            tooltips.add(translatable(endCondition.getTranslationKey() + ".description"));

        String startDate = formatDate(currentTournament.startTimeEpoch);

        //start date
        if (currentTournament.startTimeEpoch != 0)
            ScreenUtils.scrollingText(g, this.font, Component.literal(startDate),
                    uiX + 130, uiX + 190, uiY + 88, SCColors.GUIDE_TEXT_DARK, false);
        else
            ScreenUtils.text(g, this.font, Component.literal("---"),
                    uiX + 130, uiY + 88, SCColors.GUIDE_TEXT, false);
        ScreenUtils.text(g, this.font, translatable("gui.starcatcher.tournament.start_date"),
                uiX + 130, uiY + 100, SCColors.GUIDE_TEXT, false);

        //start date hover, the scrolling text doesn't fit the full date
        if (currentTournament.startTimeEpoch != 0 && x > 128 && x < 192 && y > 85 && y < 97)
            tooltips.add(Component.literal(startDate));


        TournamentScoreSettings.Mode mode = currentTournament.scoreSettings.mode;

        //every mode but complex covers the rarity table and keeps only the header row
        if (mode != TournamentScoreSettings.Mode.COMPLEX)
        {
            SCORING_PAPER.render(g, uiX + 52, uiY + 112);
            SCORING_HEADER.render(g, uiX + 52, uiY + 112);
        }

        //scoring mode
        if (editing)
        {
            TINY_ARROW_LEFT.render(g, uiX + 54, uiY + 115);
            TINY_ARROW_RIGHT.render(g, uiX + 181, uiY + 115);
            ScreenUtils.centeredText(g, this.font, translatable(mode.getTranslationKey()),
                    uiX + 121, uiY + 114, SCColors.GUIDE_TEXT, false);
        }
        else
        {
            ScreenUtils.text(g, this.font, translatable(mode.getTranslationKey()),
                    uiX + 56, uiY + 114, SCColors.GUIDE_TEXT, false);
        }

        //scoring mode hover
        if (x > 52 && x < 189 && y > 112 && y < 122)
        {
            tooltips.add(translatable("gui.starcatcher.tournament.scoring"));

            //the other modes already show their description on the page
            if (mode == TournamentScoreSettings.Mode.COMPLEX)
                tooltips.add(translatable(mode.getTranslationKey() + ".description"));
        }

        //complex, score per rarity and multipliers
        if (mode == TournamentScoreSettings.Mode.COMPLEX)
        {
            //trash
            ScreenUtils.scrollingText(g, this.font,
                    translatable("gui.guide.rarity.trash"),
                    uiX + 56, uiX + 104, uiY + 126, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.trashScore),
                    uiX + 107, uiY + 126, SCColors.GUIDE_TEXT_DARK, false);

            //common
            ScreenUtils.scrollingText(g, this.font, translatable("gui.guide.rarity.common"),
                    uiX + 124, uiX + 172, uiY + 126, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.commonScore),
                    uiX + 174, uiY + 126, SCColors.GUIDE_TEXT_DARK, false);

            //uncommon
            ScreenUtils.scrollingText(g, this.font, translatable("gui.guide.rarity.uncommon"),
                    uiX + 56, uiX + 104, uiY + 138, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.uncommonScore),
                    uiX + 107, uiY + 138, SCColors.GUIDE_TEXT_DARK, false);

            //rare
            ScreenUtils.scrollingText(g, this.font, translatable("gui.guide.rarity.rare"),
                    uiX + 124, uiX + 172, uiY + 138, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.rareScore),
                    uiX + 174, uiY + 138, SCColors.GUIDE_TEXT_DARK, false);

            //epic
            ScreenUtils.scrollingText(g, this.font, translatable("gui.guide.rarity.epic"),
                    uiX + 56, uiX + 104, uiY + 150, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.epicScore),
                    uiX + 107, uiY + 150, SCColors.GUIDE_TEXT_DARK, false);

            //legendary
            ScreenUtils.scrollingText(g, this.font, translatable("gui.guide.rarity.legendary"),
                    uiX + 124, uiX + 172, uiY + 150, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.legendaryScore),
                    uiX + 174, uiY + 150, SCColors.GUIDE_TEXT_DARK, false);

            //percentile
            ScreenUtils.scrollingText(g, this.font, translatable("gui.starcatcher.tournament.scoring.percentile"),
                    uiX + 56, uiX + 172, uiY + 162, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.percentileMultiplier),
                    uiX + 174, uiY + 162, SCColors.GUIDE_TEXT_DARK, false);

            //perfect catch
            ScreenUtils.scrollingText(g, this.font, translatable("gui.starcatcher.tournament.scoring.perfect"),
                    uiX + 56, uiX + 172, uiY + 174, SCColors.GUIDE_TEXT, false, 3000);

            ScreenUtils.text(g, this.font, String.format("%.1f", currentTournament.scoreSettings.perfectCatchMultiplier),
                    uiX + 174, uiY + 174, SCColors.GUIDE_TEXT_DARK, false);

            //complex settings hover
            if (editing && getComplexSettingAt(x, y) != 0)
                tooltips.add(translatable("gui.starcatcher.tournament.scoring.scroll_to_change"));
        }

        //total catches, perfect catches can count double
        int descriptionY = 127;
        if (mode == TournamentScoreSettings.Mode.TOTAL_CATCHES)
        {
            SCORING_ROW.render(g, uiX + 52, uiY + 123);

            ScreenUtils.scrollingText(g, this.font, translatable("gui.starcatcher.tournament.scoring.perfect_doubles"),
                    uiX + 56, uiX + 170, uiY + 126, SCColors.GUIDE_TEXT, false, 3000);

            if (currentTournament.scoreSettings.perfectCatchDoubles)
                renderCheck(g, uiX + 177, uiY + 126);

            descriptionY = 139;
        }

        //description of the mode under the table
        if (mode != TournamentScoreSettings.Mode.COMPLEX)
        {
            List<FormattedCharSequence> lines = this.font.split(translatable(mode.getTranslationKey() + ".description"), 130);
            for (int i = 0; i < lines.size(); i++)
                g.drawString(this.font, lines.get(i), uiX + 56, uiY + descriptionY + i * 10, SCColors.GUIDE_TEXT, false);
        }

        renderGoldButton(g, x, y, tooltips);

        //entry cost
        renderEntryCostSlot(g, x, y, tooltips);

        //player list
        //signed up
        ScreenUtils.text(g, this.font, currentTournament.status.equals(Tournament.Status.PREPARING) ?
                        translatable("gui.starcatcher.tournament.signed_up") : translatable("gui.starcatcher.tournament.scores"),
                uiX + 220, uiY + 45, SCColors.GUIDE_TEXT, false);

        //page can be gone after players leave
        playerListPage = Math.min(playerListPage, Math.max(currentTournament.playerScores.size() - 1, 0) / 8);

        //render names with offset based on page selected
        for (int i = playerListPage * 8; i < Math.min(currentTournament.playerScores.size(), playerListPage * 8 + 8); i++)
            ScreenUtils.scrollingText(g, this.font, Component.literal(currentTournament.playerScores.get(i).name),
                    uiX + 220, uiX + 292, uiY + 57 + i * 12 - playerListPage * 8 * 12, SCColors.GUIDE_TEXT, false);

        //render score and place changes, arrow on the margin and +X before the score column
        for (int i = playerListPage * 8; i < Math.min(currentTournament.playerScores.size(), playerListPage * 8 + 8); i++)
        {
            UUID uuid = currentTournament.playerScores.get(i).uuid;
            int rowY = uiY + 57 + i * 12 - playerListPage * 8 * 12;
            TournamentScoreChanges.renderPlaceChange(g, currentTournament, uuid, uiX + 207, rowY + 2, true);
            TournamentScoreChanges.renderScoreChange(g, this.font, currentTournament, uuid, uiX + 313, rowY, true, SCColors.GUIDE_GREEN, SCColors.GUIDE_RED, false);
        }

        //red x to remove signed up players, not on the owner
        if (editing)
        {
            Tournament.PlayerScore toRemove = getPlayerToRemoveAt(x, y);
            for (int i = playerListPage * 8; i < Math.min(currentTournament.playerScores.size(), playerListPage * 8 + 8); i++)
            {
                Tournament.PlayerScore playerScore = currentTournament.playerScores.get(i);
                if (!playerScore.uuid.equals(currentTournament.owner))
                    renderCross(g, uiX + 209, uiY + 58 + i * 12 - playerListPage * 8 * 12, playerScore == toRemove);
            }

            if (toRemove != null)
                tooltips.add(Component.translatable("gui.starcatcher.tournament.remove_player", toRemove.name));
        }

        //render scores
        for (int i = playerListPage * 8; i < Math.min(currentTournament.playerScores.size(), playerListPage * 8 + 8); i++)
            ScreenUtils.scrollingText(g, this.font, Component.literal(currentTournament.scoreSettings.format(currentTournament.playerScores.get(i).score)),
                    uiX + 319, uiX + 345, uiY + 57 + i * 12 - playerListPage * 8 * 12, SCColors.GUIDE_TEXT, false);

        //previous arrow
        if (playerListPage > 0)
        {
            if (x > 215 && x < 230 && y > 151 && y < 163)
                LEFT_ARROW_HIGHLIGHT.render(g, uiX + 218, uiY + 153);
            else
                LEFT_ARROW.render(g, uiX + 218, uiY + 153);
        }

        //next arrow
        if (playerListPage < (currentTournament.playerScores.size() - 1) / 8)
        {
            if (x > 330 && x < 347 && y > 151 && y < 163)
                RIGHT_ARROW_HIGHLIGHT.render(g, uiX + 333, uiY + 153);
            else
                RIGHT_ARROW.render(g, uiX + 333, uiY + 153);
        }

        //page count, hidden like the arrows when everyone fits on one page
        int playerListPages = (currentTournament.playerScores.size() - 1) / 8 + 1;
        if (playerListPages > 1)
            ScreenUtils.centeredText(g, this.font, Component.literal(playerListPage + 1 + "/" + playerListPages),
                    uiX + 280, uiY + 153, SCColors.GUIDE_TEXT, false);


        //previous tournaments
        ScreenUtils.text(g, this.font, translatable("gui.starcatcher.tournament.previous_tournaments"),
                uiX + 220, uiY + 175, SCColors.GUIDE_TEXT, false);

        if (viewingPastTournament)
        {
            if (x > 164 && x < 188 && y > 193 && y < 208)
            {
                INDEX_ARROW_HIGHLIGHT.render(g, uiX + 164, uiY + 193);
                tooltips.add(translatable("gui.starcatcher.tournament.button.back"));
            }
            else
                INDEX_ARROW.render(g, uiX + 164, uiY + 193);
        }

        if (finishedTournament != null)
        {
            //click to view
            if (x > 214 && x < 347 && y > 184 && y < 196)
            {
                tooltips.add(translatable("gui.starcatcher.tournament.click_to_view"));
                tooltips.add(Component.literal(""));
                tooltips.add(Component.literal(finishedTournament.name));
                tooltips.add(Component.translatable("gui.starcatcher.tournament.by", finishedTournament.ownerName));
                tooltips.add(Component.literal(formatDate(finishedTournament.startTimeEpoch)));
            }

            //previous arrow
            if (tournamentPage > 0)
            {
                if (x > 215 && x < 230 && y > 196 && y < 208)
                    LEFT_ARROW_HIGHLIGHT.render(g, uiX + 218, uiY + 198);
                else
                    LEFT_ARROW.render(g, uiX + 218, uiY + 198);
            }

            //next arrow
            if (finishedCount > tournamentPage + 1)
            {
                if (x > 330 && x < 347 && y > 196 && y < 208)
                    RIGHT_ARROW_HIGHLIGHT.render(g, uiX + 333, uiY + 198);
                else
                    RIGHT_ARROW.render(g, uiX + 333, uiY + 198);
            }

            //previous tournament name
            ScreenUtils.text(g, this.font, Component.literal(finishedTournament.name),
                    uiX + 220, uiY + 187, SCColors.GUIDE_TEXT_DARK, false);
        }

        medalTap.render(g, SCColors.GUIDE_WHITE);

        //render tooltip
        ScreenUtils.Tooltip.set(tooltips);
        ScreenUtils.Tooltip.render(g, this.font, mouseX, mouseY);
    }

    //start, cancel, sign up or withdraw
    private void renderGoldButton(GuiGraphics g, double x, double y, List<Component> tooltips)
    {
        if (viewingPastTournament) return;
        if (currentTournament.status.isDone()) return;

        boolean isActive = currentTournament.status == Tournament.Status.ACTIVE;
        boolean isSignedUp = currentTournament.isPlayerSignedUp(Minecraft.getInstance().player);

        String key = "gui.starcatcher.tournament.button.sign_up";
        if (isSignedUp)
            key = "gui.starcatcher.tournament.button.unsign";
        if (isOwner)
            key = "gui.starcatcher.tournament.button.start";
        if (isOwner && isActive)
            key = "gui.starcatcher.tournament.button.cancel";
        if (isOwner && isActive && isConfirmingCancel())
            key = "gui.starcatcher.tournament.button.cancel.confirm";

        boolean canClick = canClickGoldButton();
        if (!canClick)
            BUTTON_DISABLED.render(g, uiX + 80, uiY + 193);
        else if (mouseDown)
            BUTTON_PRESSED.render(g, uiX + 80, uiY + 193);
        else
            BUTTON.render(g, uiX + 80, uiY + 193);

        MutableComponent comp = translatable(key);
        if (isOverGoldButton(x, y))
        {
            boolean willPay = !isSignedUp || (isOwner && !isActive);
            if (willPay && isPlayingAnother())
                tooltips.add(translatable("gui.starcatcher.tournament.already_playing"));
            else if (willPay)
                addEntryCostTooltip(tooltips);

            //white outline
            if (canClick)
            {
                ScreenUtils.centeredScrollingText(g, this.font, comp, uiX + 120, uiX + 83, uiX + 160, uiY + 196, SCColors.WHITE, false);
                ScreenUtils.centeredScrollingText(g, this.font, comp, uiX + 120, uiX + 83, uiX + 160, uiY + 198, SCColors.WHITE, false);
                ScreenUtils.centeredScrollingText(g, this.font, comp, uiX + 119, uiX + 82, uiX + 159, uiY + 197, SCColors.WHITE, false);
                ScreenUtils.centeredScrollingText(g, this.font, comp, uiX + 121, uiX + 84, uiX + 161, uiY + 197, SCColors.WHITE, false);
                ScreenUtils.outline(g, uiX + 79, uiY + 192, 85, 17, SCColors.WHITE);
            }
        }

        ScreenUtils.centeredScrollingText(g, this.font, comp, uiX + 120, uiX + 83, uiX + 160, uiY + 197, SCColors.GUIDE_TEXT_DARK, false);
    }

    private boolean canClickGoldButton()
    {
        if (currentTournament == null) return false;
        if (viewingPastTournament) return false;
        if (currentTournament.status.isDone()) return false;

        boolean isActive = currentTournament.status == Tournament.Status.ACTIVE;

        //cancel, or start when not playing somewhere else
        if (isOwner) return isActive || !isPlayingAnother();

        //withdraw, only before it starts
        if (currentTournament.isPlayerSignedUp(Minecraft.getInstance().player)) return !isActive;

        //sign up, also after it started
        return !isPlayingAnother();
    }

    private boolean isConfirmingCancel()
    {
        return System.currentTimeMillis() - cancelClickedMS < 3000;
    }

    private void clickGoldButton()
    {
        if (!isOwner || currentTournament.status != Tournament.Status.ACTIVE)
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 67);
            return;
        }

        //first click on cancel asks to confirm
        if (!isConfirmingCancel())
        {
            cancelClickedMS = System.currentTimeMillis();
            return;
        }

        cancelClickedMS = 0;
        minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 68);
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        medalTap.tick();
    }

    public void onTournamentReceived()
    {
        boolean sameTournament = standTournament != null && menu.sbe.tournament != null
                && standTournament.tournamentUUID.equals(menu.sbe.tournament.tournamentUUID);
        standTournament = menu.sbe.tournament;
        if (standTournament == null) return;

        //compare with the last update for the +X and place animations
        TournamentScoreChanges.onTournamentReceived(standTournament, Minecraft.getInstance().player.getUUID());
        isOwner = standTournament.owner.equals(Minecraft.getInstance().player.getUUID());

        //refresh the previous tournaments when opening the screen and when one ends
        if (!sameTournament || standTournament.status.isDone())
            requestFinishedTournament();

        if (viewingPastTournament) return;

        currentTournament = standTournament;
        updateNameEditBox();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta)
    {
        double x = mouseX - uiX;
        double y = mouseY - uiY;

        //entry cost amount, scrolling up increases, shift does x10
        if (canEditEntryCost() && isOverEntryCost(x, y))
        {
            int id = delta > 0 ? 302 : 303;
            if (Utils.hasShiftDown())
                id += 2;
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            return true;
        }

        if (canEdit())
        {
            //end condition value decrease, shift does x10
            if (x > 53 && x < 117 && y > 85 && y < 97 && delta < -0.5f)
            {
                decreaseEndValue();
                return true;
            }

            //end condition value increase, shift does x10
            if (x > 53 && x < 117 && y > 85 && y < 97 && delta > 0.5f)
            {
                increaseEndValue();
                return true;
            }

            //end condition
            if (x > 53 && x < 117 && y > 97 && y < 109)
            {
                minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 100);
                return true;
            }

            //scoring mode
            if (x > 52 && x < 189 && y > 112 && y < 122)
            {
                if (delta < 0.5f)
                    minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 280);
                else
                    minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 281);
                return true;
            }

            //perfect catches count double
            if (currentTournament.scoreSettings.mode == TournamentScoreSettings.Mode.TOTAL_CATCHES && x > 54 && x < 187 && y > 124 && y < 134)
            {
                minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 290);
                return true;
            }

            //complex settings, scrolling up increases, shift does x10
            int setting = getComplexSettingAt(x, y);
            if (setting != 0)
            {
                int id = setting;
                if (delta < 0)
                    id += 1;
                if (hasShiftDown())
                    id += 2;
                minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        if (button == 0)
        {
            double x = mouseX - uiX;
            double y = mouseY - uiY;
            boolean wasDown = mouseDown;
            mouseDown = false;

            //gold button click
            if (wasDown && isOverGoldButton(x, y) && canClickGoldButton())
            {
                clickGoldButton();
                return true;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        double x = mouseX - uiX;
        double y = mouseY - uiY;
        assert minecraft != null;
        assert minecraft.gameMode != null;

        //nothing received yet
        if (currentTournament == null) return super.mouseClicked(mouseX, mouseY, button);

        //every click finishes typing the name, super focuses it again when clicking it
        sendName();
        setFocused(null);

        //entry cost slot, left click sets it to the held item when empty and right click makes it free
        if (canEditEntryCost() && isOverEntryCost(x, y))
        {
            boolean empty = currentTournament.entryCost.isEmpty();
            if (button == 0 && empty)
                minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 300);
            if (button == 1 && !empty)
                minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 301);
            return true;
        }

        //complex settings, click increases, right click decreases, shift does x10
        int setting = getComplexSettingAt(x, y);
        if (setting != 0 && canEdit() && (button == 0 || button == 1))
        {
            int id = setting;
            if (button == 1)
                id += 1;
            if (hasShiftDown())
                id += 2;
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            return true;
        }

        //everything else is left click only
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        //gold button click
        if (isOverGoldButton(x, y))
        {
            mouseDown = true;
            return true;
        }

        //give up the stand
        if (isOverGiveUp(x, y))
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 310);
            return true;
        }

        //remove a signed up player
        Tournament.PlayerScore toRemove = getPlayerToRemoveAt(x, y);
        if (toRemove != null)
        {
            PacketDistributorNeo.sendToServer(new SBStandRemovePlayerPayload(toRemove.uuid));
            return true;
        }

        //index button
        if (x > 164 && x < 188 && y > 193 && y < 208 && viewingPastTournament)
        {
            viewingPastTournament = false;
            currentTournament = standTournament;
            playerListPage = 0;
            updateNameEditBox();
            return true;
        }

        //previous tournaments next arrow
        if (finishedCount > tournamentPage + 1 && x > 330 && x < 347 && y > 196 && y < 208)
        {
            tournamentPage++;
            requestFinishedTournament();
            return true;
        }

        //previous tournaments previous arrow
        if (tournamentPage > 0 && x > 215 && x < 230 && y > 196 && y < 208)
        {
            tournamentPage--;
            requestFinishedTournament();
            return true;
        }

        //view the past tournament
        if (finishedTournament != null && x > 214 && x < 347 && y > 184 && y < 196)
        {
            currentTournament = finishedTournament;
            viewingPastTournament = true;
            playerListPage = 0;
            updateNameEditBox();
            return true;
        }

        //player list page previous
        if (playerListPage > 0 && x > 215 && x < 230 && y > 151 && y < 163)
        {
            playerListPage--;
            return true;
        }

        //player list page next
        if (playerListPage < (currentTournament.playerScores.size() - 1) / 8 && x > 330 && x < 347 && y > 151 && y < 163)
        {
            playerListPage++;
            return true;
        }


        //medal
        if (x > 349 && x < 396 && y > 48 && y < 95)
        {
            medalTap.start(mouseX, mouseY);
            minecraft.player.playSound(SCSounds.STAND_MEDAL.get(), 0.1f, 1.2f);
            minecraft.player.playSound(SCSounds.UI_GLASS_LAYER.get(), 0.4f, 1.2f);
            return true;
        }

        //end condition value decrease, shift does x10
        if (x > 50 && x < 60 && y > 86 && y < 96 && canEdit())
        {
            decreaseEndValue();
            return true;
        }

        //end condition value increase, shift does x10
        if (x > 109 && x < 119 && y > 86 && y < 96 && canEdit())
        {
            increaseEndValue();
            return true;
        }

        //end condition, only two so both arrows do the same
        if (x > 50 && x < 60 && y > 98 && y < 108 && canEdit())
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 100);
            return true;
        }

        if (x > 109 && x < 119 && y > 98 && y < 108 && canEdit())
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 100);
            return true;
        }

        //perfect catches count double
        if (currentTournament.scoreSettings.mode == TournamentScoreSettings.Mode.TOTAL_CATCHES && x > 54 && x < 187 && y > 124 && y < 134 && canEdit())
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 290);
            return true;
        }

        //scoring mode previous
        if (x > 50 && x < 62 && y > 112 && y < 122 && canEdit())
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 281);
            return true;
        }

        //scoring mode next
        if (x > 177 && x < 189 && y > 112 && y < 122 && canEdit())
        {
            minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 280);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    //button id of the complex setting under the mouse, 0 if none
    private int getComplexSettingAt(double x, double y)
    {
        if (currentTournament.scoreSettings.mode != TournamentScoreSettings.Mode.COMPLEX) return 0;

        //trash
        if (x > 54 && x < 120 && y > 124 && y < 134) return 200;

        //common
        if (x > 122 && x < 187 && y > 124 && y < 134) return 210;

        //uncommon
        if (x > 54 && x < 120 && y > 136 && y < 146) return 220;

        //rare
        if (x > 122 && x < 187 && y > 136 && y < 146) return 230;

        //epic
        if (x > 54 && x < 120 && y > 148 && y < 158) return 240;

        //legendary
        if (x > 122 && x < 187 && y > 148 && y < 158) return 250;

        //percentile
        if (x > 54 && x < 187 && y > 160 && y < 170) return 260;

        //perfect catch
        if (x > 54 && x < 187 && y > 172 && y < 182) return 270;

        return 0;
    }

    //small check mark
    private void renderCheck(GuiGraphics g, int x, int y)
    {
        ScreenUtils.fill(g, x + 1, y + 3, 1, 1, SCColors.GUIDE_TEXT_DARK);
        ScreenUtils.fill(g, x + 2, y + 4, 1, 1, SCColors.GUIDE_TEXT_DARK);
        ScreenUtils.fill(g, x + 3, y + 3, 1, 1, SCColors.GUIDE_TEXT_DARK);
        ScreenUtils.fill(g, x + 4, y + 2, 1, 1, SCColors.GUIDE_TEXT_DARK);
        ScreenUtils.fill(g, x + 5, y + 1, 1, 1, SCColors.GUIDE_TEXT_DARK);
    }

    //small red x
    private void renderCross(GuiGraphics g, int x, int y, boolean highlighted)
    {
        int color = SCColors.GUIDE_RED;
        if (highlighted)
            color = SCColors.WHITE;

        for (int i = 0; i < 5; i++)
        {
            ScreenUtils.fill(g, x + i, y + i, 1, 1, color);
            ScreenUtils.fill(g, x + 4 - i, y + i, 1, 1, color);
        }
    }

    //duration or target score, shift does x10
    private void decreaseEndValue()
    {
        int id = 105;
        if (currentTournament.endCondition == Tournament.EndCondition.TIME)
            id = 101;

        //the x10 id is always the next one
        if (hasShiftDown())
            id++;

        minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
    }

    private void increaseEndValue()
    {
        int id = 107;
        if (currentTournament.endCondition == Tournament.EndCondition.TIME)
            id = 103;

        //the x10 id is always the next one
        if (hasShiftDown())
            id++;

        minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY)
    {
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE)
        {
            onClose();
            return true;
        }

        //enter finishes typing the name
        if (nameEditBox.isFocused() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER))
        {
            sendName();
            setFocused(null);
            return true;
        }

        if (nameEditBox.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (nameEditBox.canConsumeInput()) return true;
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose()
    {
        //sent before the menu closes
        sendName();
        super.onClose();
    }

    public StandScreen(StandMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);
        imageWidth = 420;
        imageHeight = 260;
    }

    public MutableComponent translatable(String key)
    {
        return Tooltips.resolveTagsToComponentFromTranslationKey(key);
    }
}
