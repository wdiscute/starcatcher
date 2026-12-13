package com.wdiscute.starcatcher.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.nikdo53.neobackports.NeoBackports;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class StarcatcherRodCraftingRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final Item result;
    private final ItemStack resultStack;
    private final List<String> rows = new ArrayList<>();
    private final Map<String, Ingredient> key = new LinkedHashMap<>();
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();
    private String group = "";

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
        this.key.put(String.valueOf(symbol), Ingredient.of(item));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder define(Character symbol, TagKey<Item> tag)
    {
        this.key.put(String.valueOf(symbol), Ingredient.of(tag));
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder pattern(String pattern)
    {
        this.rows.add(pattern);
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder unlockedBy(String criterionName, CriterionTriggerInstance criterionTrigger)
    {
        this.advancement.addCriterion(criterionName, criterionTrigger);
        return this;
    }

    public StarcatcherRodCraftingRecipeBuilder group(@Nullable String groupName)
    {
        this.group = groupName == null ? "" : groupName;
        return this;
    }

    @Override
    public Item getResult()
    {
        return this.result;
    }

    @Override
    public void save(Consumer<FinishedRecipe> recipeConsumer, ResourceLocation location)
    {
        if (this.advancement.getCriteria().isEmpty())
            throw new IllegalStateException("No way of obtaining recipe " + location);

        this.advancement.parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(location)).rewards(AdvancementRewards.Builder.recipe(location)).requirements(RequirementsStrategy.OR);

        StarcatcherRodCraftingRecipe recipe = new StarcatcherRodCraftingRecipe(
                this.group,
                determineBookCategory(this.category),
                this.key,
                this.rows,
                this.resultStack,
                true
        );

        recipeConsumer.accept(new Result(recipe, location, this.advancement, location.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    static CraftingBookCategory determineBookCategory(RecipeCategory category)
    {
        if (category == RecipeCategory.TOOLS || category == RecipeCategory.COMBAT)
            return CraftingBookCategory.EQUIPMENT;

        if (category == RecipeCategory.BUILDING_BLOCKS)
            return CraftingBookCategory.BUILDING;

        if (category == RecipeCategory.REDSTONE)
            return CraftingBookCategory.REDSTONE;

        return CraftingBookCategory.MISC;
    }

    public record Result(StarcatcherRodCraftingRecipe recipe, ResourceLocation id,
                         Advancement.Builder advancement,
                         ResourceLocation advancementId) implements FinishedRecipe
    {
        public void serializeRecipeData(JsonObject main)
        {
            JsonElement encoded = StarcatcherRodCraftingRecipe.Serializer.CODEC.codec()
                    .encodeStart(JsonOps.INSTANCE, recipe)
                    .getOrThrow(false, NeoBackports.LOGGER::error);

            encoded.getAsJsonObject().entrySet().forEach(entry -> main.add(entry.getKey(), entry.getValue()));
        }

        public ResourceLocation getId()
        {
            return this.id;
        }

        public RecipeSerializer<?> getType()
        {
            return SCRecipes.ROD_CRAFTING.get();
        }

        @Nullable
        public JsonObject serializeAdvancement()
        {
            return this.advancement.serializeToJson();
        }

        @Nullable
        public ResourceLocation getAdvancementId()
        {
            return this.advancementId;
        }
    }
}
