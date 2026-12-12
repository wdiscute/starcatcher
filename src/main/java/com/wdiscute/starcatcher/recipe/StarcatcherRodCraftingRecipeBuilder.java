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
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StarcatcherRodCraftingRecipeBuilder implements RecipeBuilder
{
    private final HolderGetter<Item> items;
    private final RecipeCategory category;
    private final ItemStackTemplate result;
    private final List<String> rows = new ArrayList<>();
    private final Map<Character, Ingredient> key = new LinkedHashMap<>();
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
    private @Nullable String group;

    public static StarcatcherRodCraftingRecipeBuilder shaped(HolderGetter<Item> items, RecipeCategory category, ItemLike result)
    {
        return new StarcatcherRodCraftingRecipeBuilder(items, category, new ItemStackTemplate(result.asItem(), 1));
    }

    public StarcatcherRodCraftingRecipeBuilder(HolderGetter<Item> items, RecipeCategory category, ItemStackTemplate result)
    {
        this.items = items;
        this.category = category;
        this.result = result;
    }

    public StarcatcherRodCraftingRecipeBuilder define(Character symbol, ItemLike item)
    {
        this.key.put(symbol, Ingredient.of(item));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder define(Character symbol, TagKey<Item> tag)
    {
        this.key.put(symbol, Ingredient.of(this.items.getOrThrow(tag)));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder pattern(String pattern)
    {
        this.rows.add(pattern);
        return this;
    }

    @Override
    public StarcatcherRodCraftingRecipeBuilder unlockedBy(String name, Criterion<?> criterion)
    {
        this.advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public StarcatcherRodCraftingRecipeBuilder group(@Nullable String groupName)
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
        StarcatcherRodCraftingRecipe recipe = new StarcatcherRodCraftingRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                RecipeBuilder.createCraftingBookInfo(this.category, this.group),
                ShapedRecipePattern.of(this.key, this.rows),
                this.result
        );
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }
}
