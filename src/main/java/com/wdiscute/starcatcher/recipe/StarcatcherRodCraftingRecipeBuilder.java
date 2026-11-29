package com.wdiscute.starcatcher.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class StarcatcherRodCraftingRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final Item result;
    private final ItemStack resultStack;
    private final List<String> rows = new ArrayList<>();
    private final Map<Character, Ingredient> key = new LinkedHashMap<>();
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    @Nullable
    private String group;

    public static StarcatcherRodCraftingRecipeBuilder shaped(RecipeCategory category, ItemLike result)
    {
        return new StarcatcherRodCraftingRecipeBuilder(category, new ItemStack(result));
    }

    public StarcatcherRodCraftingRecipeBuilder(RecipeCategory category, ItemStack result)
    {
        this.category = category;
        this.result = result.getItem();
        this.resultStack = result;
    }

    public StarcatcherRodCraftingRecipeBuilder define(Character symbol, ItemLike item)
    {
        this.key.put(symbol, Ingredient.of(item));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder define(Character symbol, TagKey<Item> tag)
    {
        this.key.put(symbol, Ingredient.of(tag));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder pattern(String pattern)
    {
        this.rows.add(pattern);
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder unlockedBy(String name, Criterion<?> criterion)
    {
        this.criteria.put(name, criterion);
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder group(@Nullable String groupName)
    {
        this.group = groupName;
        return this;
    }

    @Override
    public Item getResult()
    {
        return this.result;
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id)
    {
        this.ensureValid(id);
        Advancement.Builder advancement$builder = recipeOutput.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);

        this.criteria.forEach(advancement$builder::addCriterion);

        StarcatcherRodCraftingRecipe recipe = new StarcatcherRodCraftingRecipe(
                Objects.requireNonNullElse(this.group, ""),
                RecipeBuilder.determineBookCategory(this.category),
                ShapedRecipePattern.of(this.key, this.rows),
                this.resultStack,
                true
        );
        recipeOutput.accept(id, recipe, advancement$builder.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void ensureValid(ResourceLocation id)
    {
        if (this.criteria.isEmpty())
        {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
    }
}
