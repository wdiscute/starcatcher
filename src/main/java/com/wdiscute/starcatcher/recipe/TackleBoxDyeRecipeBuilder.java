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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class TackleBoxDyeRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final ItemStack result;
    private final DyeColor color;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private Ingredient box = Ingredient.EMPTY;
    @Nullable
    private String group;

    //result is only for display, the real result is made in assemble
    public static TackleBoxDyeRecipeBuilder dye(RecipeCategory category, ItemStack result, DyeColor color)
    {
        return new TackleBoxDyeRecipeBuilder(category, result, color);
    }

    public TackleBoxDyeRecipeBuilder(RecipeCategory category, ItemStack result, DyeColor color)
    {
        this.category = category;
        this.result = result;
        this.color = color;
    }

    public TackleBoxDyeRecipeBuilder box(TagKey<Item> tag)
    {
        this.box = Ingredient.of(tag);
        return this;
    }

    public TackleBoxDyeRecipeBuilder unlockedBy(String name, Criterion<?> criterion)
    {
        this.criteria.put(name, criterion);
        return this;
    }

    public TackleBoxDyeRecipeBuilder group(@Nullable String groupName)
    {
        this.group = groupName;
        return this;
    }

    @Override
    public Item getResult()
    {
        return this.result.getItem();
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

        TackleBoxDyeRecipe recipe = new TackleBoxDyeRecipe(
                Objects.requireNonNullElse(this.group, ""),
                RecipeBuilder.determineBookCategory(this.category),
                this.result,
                this.box,
                Ingredient.of(this.color.getTag()),
                this.color
        );
        recipeOutput.accept(id, recipe, advancement$builder.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    private void ensureValid(ResourceLocation id)
    {
        if (this.criteria.isEmpty())
            throw new IllegalStateException("No way of obtaining recipe " + id);

        if (this.box.isEmpty())
            throw new IllegalStateException("No box for recipe " + id);
    }
}
