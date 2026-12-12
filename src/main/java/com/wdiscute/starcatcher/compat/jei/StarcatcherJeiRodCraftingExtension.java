package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodShapelessRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;

public class StarcatcherJeiRodCraftingExtension<R extends CraftingRecipe> implements ICraftingCategoryExtension<R>
{
    @Override
    public List<SlotDisplay> getIngredients(RecipeHolder<R> recipeHolder)
    {
        R recipe = recipeHolder.value();

        if (recipe instanceof StarcatcherRodCraftingRecipe shaped)
            return shaped.getIngredients().stream().map(o -> o.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList();

        if (recipe instanceof StarcatcherRodShapelessRecipe shapeless)
            return shapeless.ingredients.stream().map(Ingredient::display).toList();

        return List.of();
    }

    @Override
    public void setRecipe(RecipeHolder<R> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses)
    {
        craftingGridHelper.createAndSetOutputs(builder, List.of(rod(recipeHolder.value())));
        craftingGridHelper.createAndSetIngredientsFromDisplays(builder, getIngredients(recipeHolder), getWidth(recipeHolder), getHeight(recipeHolder));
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
                .add(StarcatcherRodCraftingRecipe.withAttachments(rod(recipeHolder.value()), hook, bobber));
    }

    @Override
    public int getWidth(RecipeHolder<R> recipeHolder)
    {
        return recipeHolder.value() instanceof StarcatcherRodCraftingRecipe shaped ? shaped.getWidth() : 0;
    }

    @Override
    public int getHeight(RecipeHolder<R> recipeHolder)
    {
        return recipeHolder.value() instanceof StarcatcherRodCraftingRecipe shaped ? shaped.getHeight() : 0;
    }

    private static ItemStack rod(CraftingRecipe recipe)
    {
        if (recipe instanceof StarcatcherRodCraftingRecipe shaped)
            return shaped.result();

        if (recipe instanceof StarcatcherRodShapelessRecipe shapeless)
            return shapeless.result();

        return ItemStack.EMPTY;
    }
}
