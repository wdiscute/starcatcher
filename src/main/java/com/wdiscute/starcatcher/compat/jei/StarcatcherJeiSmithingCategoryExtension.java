package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipeHolder;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.nikdo53.neobackports.utils.recipe.input.SmithingRecipeInput;

public class StarcatcherJeiSmithingCategoryExtension implements ISmithingCategoryExtension<StarcatcherRodRecipeHolder>
{
    @Override
    public <T extends IIngredientAcceptor<T>> void setTemplate(StarcatcherRodRecipeHolder holder, T ingredientAcceptor)
    {
        StarcatcherRodRecipe recipe = holder.getRodRecipe();
        ingredientAcceptor.addIngredients(recipe.template());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setBase(StarcatcherRodRecipeHolder holder, T ingredientAcceptor)
    {
        StarcatcherRodRecipe recipe = holder.getRodRecipe();
        ingredientAcceptor.addIngredients(recipe.rod());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setAddition(StarcatcherRodRecipeHolder holder, T ingredientAcceptor)
    {
        StarcatcherRodRecipe recipe = holder.getRodRecipe();
        ingredientAcceptor.addIngredients(recipe.material());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setOutput(StarcatcherRodRecipeHolder holder, T ingredientAcceptor)
    {
        StarcatcherRodRecipe recipe = holder.getRodRecipe();
        //every template on every rod
        for (ItemStack template : recipe.template().getItems())
            for (ItemStack rod : recipe.rod().getItems())
                ingredientAcceptor.addItemStack(recipe.assembledNoRegistries(new SmithingRecipeInput(template, rod, ItemStack.EMPTY)));
    }

    @Override
    public void onDisplayedIngredientsUpdate(StarcatcherRodRecipeHolder holder, IRecipeSlotDrawable templateSlot, IRecipeSlotDrawable baseSlot,
                                             IRecipeSlotDrawable additionSlot, IRecipeSlotDrawable outputSlot, IFocusGroup focuses)
    {
        ItemStack template = templateSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
        ItemStack rod = baseSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
        ItemStack addition = additionSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);

        //result of the rod being shown
        if (!rod.isEmpty())
            outputSlot.createDisplayOverrides().addItemStack(holder.getRodRecipe().assembledNoRegistries(new SmithingRecipeInput(template, rod, addition)));
    }
}
