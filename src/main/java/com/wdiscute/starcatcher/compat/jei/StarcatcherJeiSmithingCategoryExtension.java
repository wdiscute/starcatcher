package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipe;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipeInput;

import java.util.List;

public class StarcatcherJeiSmithingCategoryExtension implements ISmithingCategoryExtension<StarcatcherRodRecipe>
{
    @Override
    public <T extends IIngredientAcceptor<T>> void setTemplate(StarcatcherRodRecipe recipe, T ingredientAcceptor)
    {
        ingredientAcceptor.add(recipe.template);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setBase(StarcatcherRodRecipe recipe, T ingredientAcceptor)
    {
        ingredientAcceptor.add(recipe.rod);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setAddition(StarcatcherRodRecipe recipe, T ingredientAcceptor)
    {
        ingredientAcceptor.add(recipe.material);
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setOutput(StarcatcherRodRecipe recipe, T ingredientAcceptor)
    {
        //every template on every rod
        for (ItemStack template : getItems(recipe.template))
            for (ItemStack rod : getItems(recipe.rod))
                ingredientAcceptor.add(recipe.assembledNoRegistries(new SmithingRecipeInput(template, rod, ItemStack.EMPTY)));
    }

    private static List<ItemStack> getItems(Ingredient ingredient)
    {
        return ingredient.items().map(o -> o.value().getDefaultInstance()).toList();
    }

    @Override
    public void onDisplayedIngredientsUpdate(StarcatcherRodRecipe recipe, IRecipeSlotDrawable templateSlot, IRecipeSlotDrawable baseSlot,
                                             IRecipeSlotDrawable additionSlot, IRecipeSlotDrawable outputSlot, IFocusGroup focuses)
    {
        ItemStack template = templateSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
        ItemStack rod = baseSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);
        ItemStack addition = additionSlot.getDisplayedItemStack().orElse(ItemStack.EMPTY);

        //result of the rod being shown
        if (!rod.isEmpty())
            outputSlot.createDisplayOverrides().add(recipe.assembledNoRegistries(new SmithingRecipeInput(template, rod, addition)));
    }
}
