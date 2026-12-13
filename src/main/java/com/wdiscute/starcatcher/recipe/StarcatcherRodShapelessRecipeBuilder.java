package com.wdiscute.starcatcher.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.nikdo53.neobackports.NeoBackports;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class StarcatcherRodShapelessRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final Item result;
    private final ItemStack resultStack;
    private final NonNullList<Ingredient> ingredients = NonNullList.create();
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();
    private String group = "";

    public static StarcatcherRodShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result)
    {
        return new StarcatcherRodShapelessRecipeBuilder(category, new ItemStack(result));
    }

    public StarcatcherRodShapelessRecipeBuilder(RecipeCategory category, ItemStack result)
    {
        this.category = category;
        this.result = result.getItem();
        this.resultStack = result;
    }

    public StarcatcherRodShapelessRecipeBuilder requires(ItemLike item)
    {
        this.ingredients.add(Ingredient.of(item));
        return this;
    }

    public StarcatcherRodShapelessRecipeBuilder requires(TagKey<Item> tag)
    {
        this.ingredients.add(Ingredient.of(tag));
        return this;
    }

    public StarcatcherRodShapelessRecipeBuilder unlockedBy(String criterionName, CriterionTriggerInstance criterionTrigger)
    {
        this.advancement.addCriterion(criterionName, criterionTrigger);
        return this;
    }

    public StarcatcherRodShapelessRecipeBuilder group(@Nullable String groupName)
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

        StarcatcherRodShapelessRecipe recipe = new StarcatcherRodShapelessRecipe(
                this.group,
                StarcatcherRodCraftingRecipeBuilder.determineBookCategory(this.category),
                this.resultStack,
                this.ingredients
        );
        recipeConsumer.accept(new Result(recipe, location, this.advancement, location.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    public record Result(StarcatcherRodShapelessRecipe recipe, ResourceLocation id,
                         Advancement.Builder advancement,
                         ResourceLocation advancementId) implements FinishedRecipe
    {
        public void serializeRecipeData(JsonObject main)
        {
            JsonElement encoded = StarcatcherRodShapelessRecipe.Serializer.CODEC.codec()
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
            return SCRecipes.ROD_SHAPELESS.get();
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
