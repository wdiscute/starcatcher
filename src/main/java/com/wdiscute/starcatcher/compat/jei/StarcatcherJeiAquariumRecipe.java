package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.utils.ScreenUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import java.util.List;

public class StarcatcherJeiAquariumRecipe extends AbstractRecipeCategory<StarcatcherJeiAquariumRecipe.Recipe>
{
    public StarcatcherJeiAquariumRecipe(IGuiHelper guiHelper)
    {
        super(
                Recipe.TYPE,
                Component.translatable("emi.category.starcatcher.aquarium"),
                guiHelper.createDrawableItemLike(SCBlocks.AQUARIUM),
                150,
                20
        );
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses)
    {
        builder.addInputSlot(5, 2)
                .addItemStacks(recipe.items())
                .setStandardSlotBackground()
        ;

        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 44, 2)
                .add(SCBlocks.AQUARIUM.get().asItem().getDefaultInstance())
                .setStandardSlotBackground()
        ;
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor g, double mouseX, double mouseY)
    {
        StarcatcherJeiFPRecipe.ARROW.render(g, 25, 2);

        ScreenUtils.text(g, Minecraft.getInstance().font, recipe.getTypeName(), 66, 6, 0xFF404040, false);
    }

    @Override
    public @Nullable Identifier getIdentifier(Recipe recipe)
    {
        return Starcatcher.rl("aquarium/" + recipe.type());
    }

    public record Recipe(String type, List<ItemStack> items)
    {
        public Component getTypeName()
        {
            return Component.translatable("emi.starcatcher.aquarium.type." + type);
        }

        public static final IRecipeType<Recipe> TYPE = IRecipeType.create(Starcatcher.rl("aquarium"), Recipe.class);
    }
}
