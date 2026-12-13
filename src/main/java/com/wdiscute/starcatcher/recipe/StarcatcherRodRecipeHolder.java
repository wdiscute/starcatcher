package com.wdiscute.starcatcher.recipe;

import net.minecraft.resources.ResourceLocation;
import net.nikdo53.neobackports.utils.recipe.holder.SmithingRecipeHolder;

//own holder class so jei can match its smithing extension by class, it looks them up by exact class or instanceof
//the plain SmithingRecipeHolder is shared with every other neobackports smithing recipe
public class StarcatcherRodRecipeHolder extends SmithingRecipeHolder
{
    public StarcatcherRodRecipeHolder(StarcatcherRodRecipe recipe, ResourceLocation id)
    {
        super(recipe, id);
    }

    public StarcatcherRodRecipe getRodRecipe()
    {
        return (StarcatcherRodRecipe) getRecipe();
    }
}
