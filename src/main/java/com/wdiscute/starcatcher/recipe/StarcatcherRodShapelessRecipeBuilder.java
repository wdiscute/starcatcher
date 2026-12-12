package com.wdiscute.starcatcher.recipe;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StarcatcherRodShapelessRecipeBuilder implements RecipeBuilder
{
    private final HolderGetter<Item> items;
    private final RecipeCategory category;
    private final ItemStackTemplate result;
    private final List<Ingredient> ingredients = new ArrayList<>();
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
    private @Nullable String group;

    public static StarcatcherRodShapelessRecipeBuilder shapeless(HolderGetter<Item> items, RecipeCategory category, ItemLike result)
    {
        return new StarcatcherRodShapelessRecipeBuilder(items, category, new ItemStackTemplate(result.asItem(), 1));
    }

    public StarcatcherRodShapelessRecipeBuilder(HolderGetter<Item> items, RecipeCategory category, ItemStackTemplate result)
    {
        this.items = items;
        this.category = category;
        this.result = result;
    }

    public StarcatcherRodShapelessRecipeBuilder requires(ItemLike item)
    {
        this.ingredients.add(Ingredient.of(item));
        return this;
    }

    public StarcatcherRodShapelessRecipeBuilder requires(TagKey<Item> tag)
    {
        this.ingredients.add(Ingredient.of(this.items.getOrThrow(tag)));
        return this;
    }

    @Override
    public StarcatcherRodShapelessRecipeBuilder unlockedBy(String name, Criterion<?> criterion)
    {
        this.advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public StarcatcherRodShapelessRecipeBuilder group(@Nullable String groupName)
    {
        this.group = groupName;
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId()
    {
        return RecipeBuilder.getDefaultRecipeId(this.result);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id)
    {
        StarcatcherRodShapelessRecipe recipe = new StarcatcherRodShapelessRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                RecipeBuilder.createCraftingBookInfo(this.category, this.group),
                this.result,
                this.ingredients
        );
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }
}
