package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.JemiMoraJaiInfo;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.registry.SCBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class StarcatcherJeiMoraJaiRecipe extends AbstractRecipeCategory<MoraJaiLoot>
{
    public static final RecipeType<MoraJaiLoot> TYPE = new RecipeType<>(Starcatcher.rl("mora_jai_box"), MoraJaiLoot.class);

    public StarcatcherJeiMoraJaiRecipe(IGuiHelper guiHelper)
    {
        super(
                TYPE,
                Component.translatable("emi.category.starcatcher.mora_jai_box"),
                guiHelper.createDrawableItemLike(SCBlocks.MORA_JAI_BOX),
                162,
                //tallest page
                MoraJaiLoot.clientLoot.stream().mapToInt(JemiMoraJaiInfo::getHeight).max().orElse(24)
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MoraJaiLoot recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(1, 1)
                .addItemStack(SCBlocks.MORA_JAI_BOX.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();

        for (int i = 0; i < recipe.pools().size(); i++)
        {
            List<MoraJaiLoot.Entry> entries = recipe.pools().get(i).entries();
            int y = JemiMoraJaiInfo.getPoolY(recipe, i) + 11;

            for (int j = 0; j < entries.size(); j++)
            {
                MoraJaiLoot.Entry entry = entries.get(j);
                ItemStack stack = entry.stack().toStack();
                stack.setCount(entry.maxCount());

                builder.addOutputSlot(1 + j % 9 * 18, y + j / 9 * 24)
                        .addItemStack(stack)
                        .setStandardSlotBackground()
                        .addRichTooltipCallback((recipeSlotView, tooltip) -> tooltip.addAll(JemiMoraJaiInfo.getTooltip(entry)));
            }
        }
    }

    @Override
    public void draw(MoraJaiLoot recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY)
    {
        JemiMoraJaiInfo.drawText(g, recipe);
    }

    @Override
    public ResourceLocation getRegistryName(MoraJaiLoot recipe)
    {
        return Starcatcher.rl("mora_jai_box/" + JemiMoraJaiInfo.getKey(recipe));
    }
}
