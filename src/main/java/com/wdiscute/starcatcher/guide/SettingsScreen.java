package com.wdiscute.starcatcher.guide;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.tackleskin.BaseTackleSkin;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import com.wdiscute.starcatcher.tournament.TournamentScoreSettings;
import com.wdiscute.utils.ConfigScreen;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SettingsScreen extends FishingMinigameScreen
{
    //draggable ui, bounds are set by each ui while it renders
    public static Element MINIGAME = new Element("starcatcher.configuration.ui_minigame", SCConfig.MINIGAME_X_OFFSET, SCConfig.MINIGAME_Y_OFFSET, SCConfig.MINIGAME_RENDER_SCALE, false);
    public static Element TOURNAMENT = new Element("starcatcher.configuration.ui_tournament", SCConfig.TOURNAMENT_X_OFFSET, SCConfig.TOURNAMENT_Y_OFFSET, SCConfig.TOURNAMENT_SCALE, false);
    public static Element RADAR = new Element("starcatcher.configuration.ui_radar", SCConfig.RADAR_X_OFFSET, SCConfig.RADAR_Y_OFFSET, SCConfig.RADAR_SCALE, true);
    public static Element TRACKER = new Element("starcatcher.configuration.ui_tracker", SCConfig.TRACKER_X_OFFSET, SCConfig.TRACKER_Y_OFFSET, SCConfig.TRACKER_SCALE, true);
    public static Element NOTIFICATION = new Element("starcatcher.configuration.ui_notification", SCConfig.NOTIFICATION_X_OFFSET, SCConfig.NOTIFICATION_Y_OFFSET, SCConfig.NOTIFICATION_SCALE, false);
    public static Element ANNOUNCEMENT = new Element("starcatcher.configuration.ui_announcement", SCConfig.ANNOUNCEMENT_X_OFFSET, SCConfig.ANNOUNCEMENT_Y_OFFSET, SCConfig.ANNOUNCEMENT_SCALE, false);

    //checked in this order, minigame last
    static List<Element> elements = List.of(TOURNAMENT, RADAR, TRACKER, NOTIFICATION, ANNOUNCEMENT, MINIGAME);


    List<Header> headers = new ArrayList<>();
    List<Field> fields = new ArrayList<>();

    int panelX;
    int panelY;
    int panelW;
    int panelH;

    //panel position after dragging, kept while the game is open
    static boolean panelMoved = false;
    static int movedX;
    static int movedY;

    boolean dragging = false;
    double dragOffsetX;
    double dragOffsetY;

    //ui being dragged
    Element draggedElement = null;

    //screen to go back to when closed
    Screen parent;

    public SettingsScreen(Screen parent)
    {
        super(FishProperties.empty().withFish(new MaybeStack(SCItems.AURORA)), SCItems.UNKNOWN_FISH.toStack(), List.of(), new BaseTackleSkin());
        this.parent = parent;
    }

    @Override
    protected void init()
    {
        super.init();

        hitDelay = (SCConfig.HIT_DELAY.get().floatValue());

        renderBlur = false;

        //example tournament, 10 minutes in
        if (TournamentLayer.example == null)
        {
            TournamentLayer.example = new Tournament(
                    UUID.randomUUID(),
                    "example",
                    Tournament.Status.ACTIVE,
                    UUID.randomUUID(),
                    "wd",
                    List.of(
                            new Tournament.PlayerScore(UUID.randomUUID(), "day", 420),
                            new Tournament.PlayerScore(UUID.randomUUID(), "nikdo", 67),
                            new Tournament.PlayerScore(UUID.randomUUID(), "wd", 10),
                            new Tournament.PlayerScore(Minecraft.getInstance().player.getUUID(), "you", 2)
                    ),
                    TournamentScoreSettings.empty(),
                    TournamentLayer.getServerTime() - 600000,
                    36000,
                    Tournament.EndCondition.TIME,
                    50
            );
        }

        //example catch and announcement to drag around
        NotificationLayer.show(SCItems.AURORA.toStack(), Rarity.LEGENDARY, "42cm", "1.3kg", 50, true, true);
        NotificationLayer.showTournamentAnnouncement("example", true, "wd", 420, 0, false);

        headers.clear();
        fields.clear();

        //columns and rows, relative to the panel
        int left = 6;
        int middle = 112;
        int right = 218;
        int top = 23;
        int bottom = 62;

        //minigame, top left
        addSection(MINIGAME, left, top);
        fields.add(new Field(SCConfig.HIT_DELAY, "gui.starcatcher.settings.hit_delay", new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/hit_delay.png"), 7, 7), 0.1, left + 52, top + 24));

        //radar, top middle
        addSection(RADAR, middle, top);

        //notification, top right
        addSection(NOTIFICATION, right, top);

        //tournament, bottom left
        addSection(TOURNAMENT, left, bottom);

        //tracker, bottom middle
        addSection(TRACKER, middle, bottom);

        //announcement, bottom right
        addSection(ANNOUNCEMENT, right, bottom);

        //panel on the top right
        panelW = 324;
        panelH = 105;
        panelX = width - panelW - 8;
        panelY = 8;

        //dragged position, kept on screen
        if (panelMoved)
        {
            panelX = Math.clamp(movedX, 0, Math.max(0, width - panelW));
            panelY = Math.clamp(movedY, 0, Math.max(0, height - panelH));
        }
    }

    //header, x and y on the first line, scale on the second
    void addSection(Element element, int x, int y)
    {
        headers.add(new Header(element.name, x, y));
        fields.add(new Field(element.xOffset, "gui.starcatcher.settings.x_offset", new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/x_offset.png"), 7, 7), 1, x, y + 11));
        fields.add(new Field(element.yOffset, "gui.starcatcher.settings.y_offset", new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/y_offset.png"), 7, 7), 1, x + 52, y + 11));
        fields.add(new Field(element.scale, "gui.starcatcher.settings.scale", new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/scale.png"), 7, 7), 0.01, x, y + 24));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics)
    {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();

        super.extractRenderState(guiGraphics);

        //ui outlines
        Element hovered = elementAt(mouseX, mouseY);
        for (Element element : elements)
            renderOutline(guiGraphics, element, element == hovered || element == draggedElement);

        //panel
        ScreenUtils.fill(guiGraphics, panelX, panelY, panelW, panelH, SCColors.SETTINGS_PANEL);
        ScreenUtils.outline(guiGraphics, panelX, panelY, panelW, panelH, SCColors.SETTINGS_LINE);

        //drag handle
        int handleColor = SCColors.SETTINGS_TEXT_DIM;
        if (dragging || isHoveringHandle(mouseX, mouseY))
            handleColor = SCColors.SETTINGS_ACCENT;
        if (isHoveringHandle(mouseX, mouseY) && !dragging)
            ScreenUtils.Tooltip.set(Component.translatable("gui.starcatcher.settings.drag"));
        icon(guiGraphics, new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/move.png"), 7, 7), panelX + 8, panelY + 8, handleColor);

        //title
        ScreenUtils.text(guiGraphics, font, Component.translatable("gui.starcatcher.settings.title"), panelX + 20, panelY + 8, SCColors.SETTINGS_TEXT);

        //all settings button, gear and text on the top right
        Component allSettings = Component.translatable("gui.starcatcher.settings.all_settings");
        int allSettingsX = panelX + panelW - 8 - font.width(allSettings);
        int gearColor = SCColors.SETTINGS_TEXT_DIM;
        if (isHoveringGear(mouseX, mouseY))
        {
            gearColor = SCColors.SETTINGS_ACCENT;
            guiGraphics.requestCursor(CursorTypes.POINTING_HAND);
        }
        icon(guiGraphics, new ScreenUtils.Image(Starcatcher.rl("textures/gui/guide/settings/gear.png"), 7, 7), allSettingsX - 10, panelY + 8, gearColor);
        ScreenUtils.text(guiGraphics, font, allSettings, allSettingsX, panelY + 8, gearColor);

        ScreenUtils.fill(guiGraphics, panelX + 6, panelY + 19, panelW - 12, 1, SCColors.SETTINGS_LINE);

        //section headers
        for (Header header : headers)
            ScreenUtils.text(guiGraphics, font, header.text(), panelX + header.x() + 2, panelY + header.y() + 2, SCColors.SETTINGS_ACCENT);

        //fields
        for (Field field : fields)
            field.render(guiGraphics, mouseX, mouseY);

        ScreenUtils.Tooltip.render(guiGraphics, font, mouseX, mouseY);
    }

    void renderOutline(GuiGraphicsExtractor guiGraphics, Element element, boolean highlighted)
    {
        //ui wasn't rendered recently
        if (System.currentTimeMillis() - element.lastSeen > 200) return;

        int x = (int) element.left;
        int y = (int) element.top;
        int w = (int) (element.right - element.left);
        int h = (int) (element.bottom - element.top);

        int color = SCColors.SETTINGS_TEXT_DIM;
        if (highlighted)
            color = SCColors.SETTINGS_ACCENT;
        ScreenUtils.outline(guiGraphics, x, y, w, h, color);

        if (!highlighted) return;

        //name tag above the outline
        int tagW = font.width(element.name) + 6;
        ScreenUtils.fill(guiGraphics, x, y - 12, tagW, 12, SCColors.SETTINGS_ACCENT);
        ScreenUtils.text(guiGraphics, font, element.name, x + 3, y - 10, SCColors.BLACK, false);
    }

    //top ui under the mouse, null over the panel
    Element elementAt(double mouseX, double mouseY)
    {
        if (inside(mouseX, mouseY, panelX, panelY, panelW, panelH)) return null;

        for (Element element : elements)
            if (element.contains(mouseX, mouseY)) return element;

        return null;
    }

    boolean isHoveringHandle(double mouseX, double mouseY)
    {
        return inside(mouseX, mouseY, panelX + 4, panelY + 5, 14, 14);
    }

    boolean isHoveringGear(double mouseX, double mouseY)
    {
        int w = font.width(Component.translatable("gui.starcatcher.settings.all_settings")) + 16;
        return inside(mouseX, mouseY, panelX + panelW - 5 - w, panelY + 5, w, 14);
    }

    static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h)
    {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    static void icon(GuiGraphicsExtractor guiGraphics, ScreenUtils.Image image, int x, int y, int color)
    {
        ScreenUtils.setColor(color);
        image.render(guiGraphics, x, y);
        ScreenUtils.resetColor();
    }

    static void playClick()
    {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
    }

    //sets the value clamped to the config range, rounded to 3 decimals or to an int
    static void setValue(ModConfigSpec.ConfigValue<? extends Number> config, double value)
    {
        ModConfigSpec.Range<? extends Number> range = config.getSpec().getRange();
        double clamped = Math.clamp(value, range.getMin().doubleValue(), range.getMax().doubleValue());

        if (config instanceof ModConfigSpec.IntValue iv)
            iv.set((int) Math.round(clamped));
        if (config instanceof ModConfigSpec.DoubleValue dv)
            dv.set(Math.round(clamped * 1000) / 1000d);
    }

    public static class Element
    {
        Component name;
        ModConfigSpec.IntValue xOffset;
        ModConfigSpec.IntValue yOffset;
        ModConfigSpec.DoubleValue scale;

        //offset is in scaled units
        boolean offsetScaled;

        //offsets and mouse when the drag started
        int startX;
        int startY;
        double startMouseX;
        double startMouseY;

        //screen bounds from the last render
        float left;
        float top;
        float right;
        float bottom;
        long lastSeen;

        Element(String key, ModConfigSpec.IntValue xOffset, ModConfigSpec.IntValue yOffset, ModConfigSpec.DoubleValue scale, boolean offsetScaled)
        {
            this.name = Component.translatable(key);
            this.xOffset = xOffset;
            this.yOffset = yOffset;
            this.scale = scale;
            this.offsetScaled = offsetScaled;
        }

        //area in the current pose, turned into screen coordinates
        public void setBounds(GuiGraphicsExtractor guiGraphics, float x, float y, float w, float h)
        {
            Vector2f min = guiGraphics.pose().transformPosition(x, y, new Vector2f());
            Vector2f max = guiGraphics.pose().transformPosition(x + w, y + h, new Vector2f());

            left = min.x;
            top = min.y;
            right = max.x;
            bottom = max.y;
            lastSeen = System.currentTimeMillis();
        }

        boolean contains(double mouseX, double mouseY)
        {
            if (System.currentTimeMillis() - lastSeen > 200) return false;

            return mouseX >= left && mouseX < right && mouseY >= top && mouseY < bottom;
        }

        void startDrag(double mouseX, double mouseY)
        {
            startX = xOffset.get();
            startY = yOffset.get();
            startMouseX = mouseX;
            startMouseY = mouseY;
        }

        void move(double mouseX, double mouseY)
        {
            double dragX = mouseX - startMouseX;
            double dragY = mouseY - startMouseY;

            if (offsetScaled)
            {
                dragX /= scale.get();
                dragY /= scale.get();
            }

            setValue(xOffset, startX + dragX);
            setValue(yOffset, startY + dragY);
        }
    }

    record Header(Component text, int x, int y)
    {
    }

    class Field
    {
        ModConfigSpec.ConfigValue<? extends Number> config;
        Component name;
        ScreenUtils.Image image;
        double step;
        int x;
        int y;

        Field(ModConfigSpec.ConfigValue<? extends Number> config, String key, ScreenUtils.Image image, double step, int x, int y)
        {
            this.config = config;
            this.name = Component.translatable(key);
            this.image = image;
            this.step = step;
            this.x = x;
            this.y = y;
        }

        boolean hovered(double mouseX, double mouseY)
        {
            return inside(mouseX, mouseY, panelX + x, panelY + y, 48, 12);
        }

        void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY)
        {
            int left = panelX + x;
            int top = panelY + y;
            boolean hovered = hovered(mouseX, mouseY);
            boolean changed = !config.get().equals(config.getDefault());

            //background
            int background = SCColors.SETTINGS_FIELD;
            if (hovered)
                background = SCColors.SETTINGS_FIELD_HOVER;
            ScreenUtils.fill(guiGraphics, left, top, 48, 12, background);

            //icon
            icon(guiGraphics, image, left + 3, top + 3, SCColors.SETTINGS_TEXT_DIM);

            //value, accent when changed from default
            int valueColor = SCColors.SETTINGS_TEXT;
            if (changed)
                valueColor = SCColors.SETTINGS_ACCENT;
            ScreenUtils.centeredText(guiGraphics, font, Starcatcher.FORMAT.format(config.get()), left + 29, top + 2, valueColor, false);

            if (!hovered) return;

            guiGraphics.requestCursor(CursorTypes.POINTING_HAND);

            //arrows for the click halves
            ScreenUtils.text(guiGraphics, font, "<", left + 11, top + 2, SCColors.SETTINGS_TEXT_DIM, false);
            ScreenUtils.text(guiGraphics, font, ">", left + 43, top + 2, SCColors.SETTINGS_TEXT_DIM, false);

            //tooltip
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(name);
            tooltip.add(Component.translatable("gui.starcatcher.settings.adjust").withStyle(ChatFormatting.GRAY));
            if (changed)
                tooltip.add(Component.translatable("gui.starcatcher.settings.reset").withStyle(ChatFormatting.GRAY));
            ScreenUtils.Tooltip.set(tooltip);
        }

        boolean mouseClicked(double mouseX, double mouseY, int button)
        {
            if (!hovered(mouseX, mouseY)) return false;

            //right click resets
            if (button == 3)
            {
                setValue(config, config.getDefault().doubleValue());
                hitDelay = SCConfig.HIT_DELAY.get().floatValue();
                playClick();
                return true;
            }

            //left half lowers, right half raises
            if (mouseX < panelX + x + 29)
                change(-step);
            else
                change(step);

            playClick();
            return true;
        }

        boolean mouseScrolled(double mouseX, double mouseY, double scroll)
        {
            if (!hovered(mouseX, mouseY)) return false;

            change(step * scroll);
            return true;
        }

        void change(double amount)
        {
            //shift for 10x steps
            if (minecraft.hasShiftDown())
                amount *= 10;

            setValue(config, config.get().doubleValue() + amount);
            hitDelay = SCConfig.HIT_DELAY.get().floatValue();
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        for (Field field : fields)
            if (field.mouseScrolled(mouseX, mouseY, scrollY)) return true;

        //scroll on a ui changes its scale, shift for 10x steps
        Element element = elementAt(mouseX, mouseY);
        if (element != null)
        {
            double amount = 0.01 * scrollY;
            if (minecraft.hasShiftDown())
                amount *= 10;

            setValue(element.scale, element.scale.get() + amount);
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        //start dragging the panel
        if (isHoveringHandle(mouseX, mouseY))
        {
            dragging = true;
            dragOffsetX = mouseX - panelX;
            dragOffsetY = mouseY - panelY;
            return true;
        }

        //open the wdutils config screen, comes back to this screen when closed
        if (isHoveringGear(mouseX, mouseY))
        {
            playClick();
            minecraft.setScreenAndShow(new ConfigScreen(this, Starcatcher.MOD_ID, SCColors.CONFIG_ACCENT));
            return true;
        }

        for (Field field : fields)
            if (field.mouseClicked(mouseX, mouseY, button)) return true;

        //clicks on the panel stay on the panel
        if (inside(mouseX, mouseY, panelX, panelY, panelW, panelH)) return true;

        //start dragging a ui
        Element element = elementAt(mouseX, mouseY);
        if (element != null && button == 1)
        {
            draggedElement = element;
            element.startDrag(mouseX, mouseY);
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
    {
        double mouseX = event.x();
        double mouseY = event.y();

        //move the dragged ui with the mouse
        if (draggedElement != null)
        {
            draggedElement.move(mouseX, mouseY);
            return true;
        }

        if (!dragging) return super.mouseDragged(event, dragX, dragY);

        //move the panel with the mouse, kept on screen
        panelX = Math.clamp((int) (mouseX - dragOffsetX), 0, Math.max(0, width - panelW));
        panelY = Math.clamp((int) (mouseY - dragOffsetY), 0, Math.max(0, height - panelH));

        panelMoved = true;
        movedX = panelX;
        movedY = panelY;
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        //stop dragging a ui
        if (draggedElement != null)
        {
            draggedElement = null;
            return true;
        }

        //stop dragging the panel
        if (dragging)
        {
            dragging = false;
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean isSettingsScreen()
    {
        return true;
    }

    @Override
    public void tick()
    {
        super.tick();
        if (progress > 100) progress = 100;
        if (progress < 0) progress = 0;

        //keep the example catch and announcement showing
        NotificationLayer.caughtMS = System.currentTimeMillis();
        NotificationLayer.announcementMS = System.currentTimeMillis() - 1000;
    }

    @Override
    public void onClose()
    {
        modifiers.forEach(o -> o.onRemove(this));
        this.minecraft.setScreenAndShow(parent);
    }

    @Override
    public void removed()
    {
        super.removed();

        //write the changed values to the config file
        SCConfig.SPEC.save();

        TournamentLayer.example = null;

        //hide the example catch and announcement
        NotificationLayer.caughtMS = 0;
        NotificationLayer.announcementMS = 0;
    }
}
