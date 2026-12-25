package com.wdiscute.starcatcher.compat.emi;

import com.google.common.collect.Lists;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.JemiFPInfo;
import com.wdiscute.starcatcher.compat.TreasureTooltipRenderer;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.Utils;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StarcatcherEmiFPRecipe implements EmiRecipe
{

    public static final EmiTexture ARROW = new EmiTexture(Starcatcher.rl("textures/gui/jemi/arrow.png"),
            0, 0, 16, 16, 16, 16, 16, 16);
    private static final EmiTexture SLOT_BACKGROUND_FILLED = new EmiTexture(Starcatcher.rl("textures/gui/jemi/slot_background_filled.png"),
            0, 0, 18, 18, 18, 18, 18, 18);

    private final ResourceLocation id;
    private final List<EmiStack> outputs = new ArrayList<>();
    private final EmiIngredient rod = EmiIngredient.of(Ingredient.of(SCItems.ROD));
    private final ItemStack is;
    private final EmiIngredient treasureIngredient;
    private final FishProperties fp;

    TreasureTooltipRenderer.TreasureTooltip treasureTooltip;

    public StarcatcherEmiFPRecipe(ResourceLocation id, FishProperties fp)
    {
        this.id = id;
        this.is = MoraJaiItem.getTreasure(fp.catchInfo().fish().toStack());

        JemiFPInfo info = JemiFPInfo.of(fp);
        this.treasureTooltip = info.treasureTooltip();

        this.treasureIngredient = EmiIngredient.of(Ingredient.of(info.treasureStacks().stream()));

        this.fp = fp;

        this.outputs.addAll(EmiIngredient.of(Ingredient.of(is)).getEmiStacks());
        if (!treasureIngredient.isEmpty())
            this.outputs.addAll(treasureIngredient.getEmiStacks());

        //boxes the items come in
        info.boxes().forEach(o -> this.outputs.add(EmiStack.of(o)));
    }

    @Override
    public EmiRecipeCategory getCategory()
    {
        return StarcatcherEmiPlugin.STARCATCHER_CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId()
    {
        return Utils.rl(id.getNamespace(), "/" + id.getPath());
    }

    @Override
    public List<EmiIngredient> getInputs()
    {
        return List.of();
    }

    @Override
    public List<EmiIngredient> getCatalysts()
    {
        return List.of(rod);
    }

    @Override
    public List<EmiStack> getOutputs()
    {
        return outputs;
    }

    @Override
    public int getDisplayWidth()
    {
        return 118;
    }

    @Override
    public int getDisplayHeight()
    {
        return 22;
    }


    @Override
    public void addWidgets(WidgetHolder widgets)
    {
        //rod
        widgets.addSlot(rod, 5, 2);

        //arrow + restrictions hover
        widgets.addTexture(ARROW, 25, 2).tooltip((mouseX, mouseY) ->
                JemiFPInfo.getRestrictions(fp).stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList());

        //render treasure if available, cycles through every stack
        if (!treasureTooltip.entries().isEmpty())
        {
            widgets.addTexture(SLOT_BACKGROUND_FILLED, 64, 2).tooltip((mouseX, mouseY) -> List.of(
                    ClientTooltipComponent.create(SCItems.TREASURE.toStack().getHoverName().copy().withStyle(ChatFormatting.GOLD).getVisualOrderText()),
                    new TreasureTooltipRenderer(treasureTooltip)));
            widgets.addDrawable(65, 3, 16, 16, (g, mouseX, mouseY, delta) ->
                    treasureIngredient.render(g, 0, 0, delta, EmiIngredient.RENDER_ICON));
        }


        //fish
        SlotWidget fishSlot = widgets.addSlot(EmiIngredient.of(Ingredient.of(is)), 44, 2).recipeContext(this);
        if (JemiFPInfo.isBoxed(fp.catchInfo().fish().toStack()))
            fishSlot.appendTooltip(Component.translatable("emi.starcatcher.inside_mora_jai_box").withStyle(ChatFormatting.GRAY));


        //render slot background
        widgets.addTexture(SLOT_BACKGROUND_FILLED, 84, 2);
        //render guide book
        widgets.add(new StarcatcherRenderItemEmiWidget(85, 3, SCItems.GUIDE.toStack()));
        //show in guide hover
        widgets.add(new StarcatcherShowInGuideEmiWidget(83, 1, fp));


        if (fp.catchInfo().alwaysSpawnEntity())
        {
            List<Component> components = List.of(Component.translatable("emi.starcatcher.entity_entry", fp.getDisplayName()));

            widgets.addText(Component.literal("[!]").withStyle(Style.EMPTY.withColor(SCColors.GUIDE_RED)), 106, 13, 0x000000, false);
            widgets.addTooltip(components.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList(),
                    106, 13, 9, 9);
        }

    }
}
