package com.wdiscute.starcatcher.recipe;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.Nullable;

public class TackleBoxDyeRecipeBuilder implements RecipeBuilder
{
    private final HolderGetter<Item> items;
    private final RecipeCategory category;
    private final ItemStackTemplate result;
    private final DyeColor color;
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
    private @Nullable Ingredient box;
    private @Nullable String group;

    //result is only for display, the real result is made in assemble
    public static TackleBoxDyeRecipeBuilder dye(HolderGetter<Item> items, RecipeCategory category, ItemStackTemplate result, DyeColor color)
    {
        return new TackleBoxDyeRecipeBuilder(items, category, result, color);
    }

    public TackleBoxDyeRecipeBuilder(HolderGetter<Item> items, RecipeCategory category, ItemStackTemplate result, DyeColor color)
    {
        this.items = items;
        this.category = category;
        this.result = result;
        this.color = color;
    }

    public TackleBoxDyeRecipeBuilder box(TagKey<Item> tag)
    {
        this.box = Ingredient.of(this.items.getOrThrow(tag));
        return this;
    }

    @Override
    public TackleBoxDyeRecipeBuilder unlockedBy(String name, Criterion<?> criterion)
    {
        this.advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public TackleBoxDyeRecipeBuilder group(@Nullable String groupName)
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
        if (this.box == null)
            throw new IllegalStateException("No box for recipe " + id.identifier());

        TackleBoxDyeRecipe recipe = new TackleBoxDyeRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                RecipeBuilder.createCraftingBookInfo(this.category, this.group),
                this.result,
                this.box,
                Ingredient.of(this.items.getOrThrow(this.color.getTag())),
                this.color
        );
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }
}
