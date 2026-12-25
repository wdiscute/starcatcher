package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.utils.ScreenUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class StarcatcherJeiMoraJaiRecipe extends AbstractRecipeCategory<MoraJaiLoot>
{
    public static final IRecipeType<MoraJaiLoot> TYPE = IRecipeType.create(Starcatcher.rl("mora_jai_box"), MoraJaiLoot.class);

    public StarcatcherJeiMoraJaiRecipe(IGuiHelper guiHelper)
    {
        super(
                TYPE,
                Component.translatable("item.starcatcher.mora_jai_box"),
                guiHelper.createDrawableItemLike(SCBlocks.MORA_JAI_BOX),
                162,
                //tallest page
                MoraJaiLoot.clientLoot.stream().mapToInt(o -> getPoolY(o, o.pools().size())).max().orElse(24)
        );
    }

    //9 items per row, rows are 24 tall with the chance under the items
    private static int getPoolY(MoraJaiLoot recipe, int index)
    {
        int y = 24;
        for (int i = 0; i < index; i++)
            y += 12 + (recipe.pools().get(i).entries().size() + 8) / 9 * 24;
        return y;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MoraJaiLoot recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(1, 1)
                .add(SCBlocks.MORA_JAI_BOX.get().asItem().getDefaultInstance())
                .setStandardSlotBackground();

        for (int i = 0; i < recipe.pools().size(); i++)
        {
            List<MoraJaiLoot.Entry> entries = recipe.pools().get(i).entries();
            int y = getPoolY(recipe, i) + 11;

            for (int j = 0; j < entries.size(); j++)
            {
                MoraJaiLoot.Entry entry = entries.get(j);
                ItemStack stack = entry.stack().toStack();
                stack.setCount(entry.maxCount());

                builder.addOutputSlot(1 + j % 9 * 18, y + j / 9 * 24)
                        .add(stack)
                        .setStandardSlotBackground()
                        .addRichTooltipCallback((_, tooltip) ->
                        {
                            //13.33% chance
                            tooltip.add(Component.translatable("emi.starcatcher.mora_jai.chance", Starcatcher.FORMAT.format(entry.chance() * 100))
                                    .withStyle(Style.EMPTY.withColor(SCColors.PERFECT_CATCH)));

                            //Amount: 3-6
                            if (entry.maxCount() > 1)
                                tooltip.add(Component.translatable("emi.starcatcher.mora_jai.amount", getRange(entry.minCount(), entry.maxCount()))
                                        .withStyle(ChatFormatting.GRAY));

                            if (entry.enchanted())
                                tooltip.add(Component.translatable("emi.starcatcher.mora_jai.enchanted").withStyle(ChatFormatting.GRAY));
                        });
            }
        }
    }

    @Override
    public void draw(MoraJaiLoot recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor g, double mouseX, double mouseY)
    {
        Font font = Minecraft.getInstance().font;

        //difficulty
        ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai." + getKey(recipe)), 24, 1, 0xFF404040, false);
        ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai.solve"), 24, 11, 0xFF808080, false);

        for (int i = 0; i < recipe.pools().size(); i++)
        {
            MoraJaiLoot.Pool pool = recipe.pools().get(i);
            int y = getPoolY(recipe, i);

            //1-2 of these
            ScreenUtils.text(g, font, Component.translatable("emi.starcatcher.mora_jai.rolls", getRange(pool.minRolls(), pool.maxRolls())),
                    1, y, 0xFF404040, false);

            //small chances under the items
            for (int j = 0; j < pool.entries().size(); j++)
            {
                String chance = getShortChance(pool.entries().get(j).chance());

                g.pose().pushMatrix();
                g.pose().translate(9 + j % 9 * 18 - font.width(chance) / 4f, y + 29 + j / 9 * 24);
                g.pose().scale(0.5f, 0.5f);
                ScreenUtils.text(g, font, chance, 0, 0, 0xFF404040, false);
                g.pose().popMatrix();
            }
        }
    }

    private static String getShortChance(float chance)
    {
        int percent = Math.round(chance * 100);
        if (percent == 0) return "<1%";
        return percent + "%";
    }

    private static String getRange(int min, int max)
    {
        if (min == max) return String.valueOf(min);
        return min + "-" + max;
    }

    private static String getKey(MoraJaiLoot recipe)
    {
        return recipe.difficulty().name().toLowerCase(Locale.ROOT);
    }

    @Override
    public @Nullable Identifier getIdentifier(MoraJaiLoot recipe)
    {
        return Starcatcher.rl("mora_jai_box/" + getKey(recipe));
    }
}
