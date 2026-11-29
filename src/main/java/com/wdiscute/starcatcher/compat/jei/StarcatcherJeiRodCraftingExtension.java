package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.List;

public class StarcatcherJeiRodCraftingExtension<R extends CraftingRecipe> implements ICraftingCategoryExtension<R>
{
    @Override
    public void setRecipe(RecipeHolder<R> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses)
    {
        R recipe = recipeHolder.value();
        craftingGridHelper.createAndSetOutputs(builder, List.of(rod(recipe)));
        craftingGridHelper.createAndSetIngredients(builder, recipe.getIngredients(), getWidth(recipeHolder), getHeight(recipeHolder));
    }

    //called every time the slots cycle, makes the output show the hook and bobber currently displayed
    @Override
    public void onDisplayedIngredientsUpdate(RecipeHolder<R> recipeHolder, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses)
    {
        ItemStack hook = ItemStack.EMPTY;
        ItemStack bobber = ItemStack.EMPTY;
        IRecipeSlotDrawable outputSlot = null;

        for (IRecipeSlotDrawable slot : recipeSlots)
        {
            if (slot.getRole() == RecipeIngredientRole.OUTPUT)
            {
                outputSlot = slot;
                continue;
            }

            ItemStack stack = slot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
            if (stack.is(SCTags.HOOKS))
                hook = stack;
            if (stack.is(SCTags.BOBBERS))
                bobber = stack;
        }

        if (outputSlot == null || hook.isEmpty() || bobber.isEmpty())
            return;

        outputSlot.createDisplayOverrides()
                .addItemStack(StarcatcherRodCraftingRecipe.withAttachments(rod(recipeHolder.value()), hook, bobber));
    }

    @Override
    public int getWidth(RecipeHolder<R> recipeHolder)
    {
        return recipeHolder.value() instanceof ShapedRecipe shaped ? shaped.getWidth() : 0;
    }

    @Override
    public int getHeight(RecipeHolder<R> recipeHolder)
    {
        return recipeHolder.value() instanceof ShapedRecipe shaped ? shaped.getHeight() : 0;
    }

    private static ItemStack rod(CraftingRecipe recipe)
    {
        return recipe.getResultItem(Minecraft.getInstance().level.registryAccess());
    }
}
