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
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public class StarcatcherJeiRodCraftingExtension implements ICraftingCategoryExtension
{
    private final Recipe<?> recipe;

    public StarcatcherJeiRodCraftingExtension(Recipe<?> recipe)
    {
        this.recipe = recipe;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses)
    {
        craftingGridHelper.createAndSetOutputs(builder, List.of(rod()));
        craftingGridHelper.createAndSetIngredients(builder, recipe.getIngredients(), getWidth(), getHeight());
    }

    //called every time the slots cycle, makes the output show the hook and bobber currently displayed
    @Override
    public void onDisplayedIngredientsUpdate(List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses)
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

        if (outputSlot == null) return;
        if (hook.isEmpty()) return;
        if (bobber.isEmpty()) return;

        outputSlot.createDisplayOverrides()
                .addItemStack(StarcatcherRodCraftingRecipe.withAttachments(rod(), hook, bobber));
    }

    @Override
    public int getWidth()
    {
        return recipe instanceof StarcatcherRodCraftingRecipe shaped ? shaped.getRecipeWidth() : 0;
    }

    @Override
    public int getHeight()
    {
        return recipe instanceof StarcatcherRodCraftingRecipe shaped ? shaped.getRecipeHeight() : 0;
    }

    private ItemStack rod()
    {
        return recipe.getResultItem(Minecraft.getInstance().level.registryAccess());
    }
}
