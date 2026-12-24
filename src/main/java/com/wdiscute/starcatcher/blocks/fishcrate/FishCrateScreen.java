package com.wdiscute.starcatcher.blocks.fishcrate;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.network.SBFishCrateClickPayload;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FishCrateScreen extends AbstractContainerScreen<FishCrateMenu>
{
    private static final ScreenUtils.Image TEXTURE = new ScreenUtils.Image(Starcatcher.rl("textures/gui/fish_crate.png"), 256, 256);
    private static final int COLUMNS = 8;
    private static final int ROWS = 6;

    //everything in the grid, the entries of the expanded fish come right after it
    List<Cell> cells = new ArrayList<>();
    @Nullable
    Item expanded = null;
    int fishCount = 0;
    int scroll = 0;
    boolean draggingScrollbar = false;

    public FishCrateScreen(FishCrateMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);
        this.imageHeight = 224;
    }

    private void refresh()
    {
        fishCount = menu.storage.count();
        cells.clear();

        //group by type
        Map<Item, List<ItemStack>> map = new HashMap<>();
        for (ItemStack fish : menu.storage.fishes)
            map.computeIfAbsent(fish.getItem(), o -> new ArrayList<>()).add(fish);

        //nothing left to expand
        if (expanded != null && map.getOrDefault(expanded, List.of()).size() < 2)
            expanded = null;

        //sort by name
        List<List<ItemStack>> groups = new ArrayList<>(map.values());
        groups.sort(Comparator.comparing(o -> o.getFirst().getItem().getDescription().getString()));

        for (List<ItemStack> group : groups)
        {
            //golden first, then biggest to smallest
            group.sort(Comparator.comparing(FishCrateScreen::getSortValue));

            int count = 0;
            for (ItemStack fish : group)
                count += fish.getCount();

            cells.add(new Cell(group.getFirst(), count, group.size() > 1));

            if (group.getFirst().is(expanded))
                for (ItemStack fish : group)
                    cells.add(new Cell(fish, fish.getCount(), false));
        }

        scroll = Mth.clamp(scroll, 0, getMaxScroll());
    }

    private static float getSortValue(ItemStack fish)
    {
        CaughtFishInfo cfi = SCDataComponents.get(fish, SCDataComponents.CAUGHT_FISH_INFO);
        if (cfi == null) return 101;
        if (cfi.golden()) return -1;
        return cfi.percentile();
    }

    private int getMaxScroll()
    {
        return Math.max(0, Mth.positiveCeilDiv(cells.size(), COLUMNS) - ROWS);
    }

    private boolean isOverGrid(double mouseX, double mouseY)
    {
        double x = mouseX - leftPos - 7;
        double y = mouseY - topPos - 17;
        return x >= 0 && y >= 0 && x < COLUMNS * 18 && y < ROWS * 18;
    }

    @Nullable
    private Cell getHoveredCell(double mouseX, double mouseY)
    {
        if (!isOverGrid(mouseX, mouseY)) return null;

        int column = (int) (mouseX - leftPos - 7) / 18;
        int row = (int) (mouseY - topPos - 17) / 18;
        int index = (row + scroll) * COLUMNS + column;
        if (index >= cells.size()) return null;

        return cells.get(index);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick)
    {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        Cell cell = getHoveredCell(mouseX, mouseY);
        if (cell != null && menu.getCarried().isEmpty())
        {
            if (cell.group)
            {
                String key = cell.stack.is(expanded) ? "gui.starcatcher.fish_crate.close" : "gui.starcatcher.fish_crate.expand";
                ScreenUtils.Tooltip.add(cell.stack.getItem().getDescription());
                ScreenUtils.Tooltip.add(Component.translatable(key, cell.count).withStyle(ChatFormatting.GRAY));
            }
            else
                ScreenUtils.Tooltip.set(cell.stack);

            ScreenUtils.Tooltip.render(guiGraphics, font, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY)
    {
        //title
        ScreenUtils.text(guiGraphics, font, title, 8, 6, SCColors.GUIDE_WHITE);

        //fish count
        String count = fishCount + "/" + SCConfig.MAX_FISH_CRATE_STORAGE.get();
        ScreenUtils.text(guiGraphics, font, count, 168 - font.width(count), 6, SCColors.GUIDE_WHITE);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY)
    {
        if (menu.changed)
        {
            menu.changed = false;
            refresh();
        }

        //background
        TEXTURE.render(guiGraphics, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        //scrollbar
        int maxScroll = getMaxScroll();
        if (maxScroll > 0)
            TEXTURE.render(guiGraphics, leftPos + 156, topPos + 18 + 91 * scroll / maxScroll, 176, 18, 12, 15);
        else
            TEXTURE.render(guiGraphics, leftPos + 156, topPos + 18, 188, 18, 12, 15);

        //fish
        for (int i = 0; i < COLUMNS * ROWS; i++)
        {
            int index = i + scroll * COLUMNS;
            if (index < cells.size())
            {
                Cell cell = cells.get(index);
                int x = leftPos + 8 + i % COLUMNS * 18;
                int y = topPos + 18 + i / COLUMNS * 18;

                //slot of the expanded fish and its entries
                if (cell.stack.is(expanded))
                    TEXTURE.render(guiGraphics, x - 1, y - 1, cell.group ? 176 : 194, 0, 18, 18);

                ScreenUtils.item(guiGraphics, cell.stack, x, y);

                //count
                String count = "";
                if (cell.count > 1) count = "" + cell.count;
                if (cell.count > 999) count = cell.count / 1000 + "k";
                guiGraphics.renderItemDecorations(font, cell.stack, x, y, count);

                //plus on slots with several fish, minus when expanded
                if (cell.group)
                {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0, 0, 200);
                    TEXTURE.render(guiGraphics, x + 9, y, cell.stack.is(expanded) ? 219 : 212, 0, 7, 7);
                    guiGraphics.pose().popPose();
                }

                if (cell == getHoveredCell(mouseX, mouseY))
                    renderSlotHighlight(guiGraphics, x, y, 0);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        //scrollbar
        if (button == 0 && getMaxScroll() > 0 && isHovering(156, 18, 12, 106, mouseX, mouseY))
        {
            draggingScrollbar = true;
            scrollToMouse(mouseY);
            return true;
        }

        if (isOverGrid(mouseX, mouseY) && (button == 0 || button == 1))
        {
            clickGrid(getHoveredCell(mouseX, mouseY), button);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void clickGrid(@Nullable Cell cell, int button)
    {
        //store carried fish
        if (!menu.getCarried().isEmpty())
        {
            if (menu.getCarried().is(SCTags.STORABLE_FISHES))
                sendClick(ItemStack.EMPTY, button == 0 ? FishCrateMenu.Action.STORE : FishCrateMenu.Action.STORE_ONE);
            return;
        }

        if (cell == null) return;

        //move to inventory
        if (hasShiftDown())
            sendClick(cell.stack, cell.group ? FishCrateMenu.Action.MOVE_ALL : FishCrateMenu.Action.MOVE);
        //take one
        else if (button == 1)
            sendClick(cell.stack, FishCrateMenu.Action.TAKE_ONE);
        //expand or close
        else if (cell.group)
        {
            expanded = cell.stack.is(expanded) ? null : cell.stack.getItem();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            refresh();
        }
        //take
        else
            sendClick(cell.stack, FishCrateMenu.Action.TAKE);
    }

    private void sendClick(ItemStack fish, FishCrateMenu.Action action)
    {
        PacketDistributor.sendToServer(new SBFishCrateClickPayload(fish.copy(), action));
    }

    private void scrollToMouse(double mouseY)
    {
        //centered on the scroller
        double progress = (mouseY - topPos - 18 - 7.5) / 91;
        scroll = Mth.clamp((int) Math.round(progress * getMaxScroll()), 0, getMaxScroll());
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
    {
        if (draggingScrollbar)
        {
            scrollToMouse(mouseY);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        draggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, getMaxScroll());
        return true;
    }

    record Cell(ItemStack stack, int count, boolean group)
    {
    }
}
