package com.wdiscute.starcatcher.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.nikdo53.neobackports.NeoBackports;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.function.Consumer;

public class WaterBottleRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final ItemStack result;
    private final NonNullList<Ingredient> ingredients = NonNullList.create();
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();
    @Nullable
    private String group;

    public static WaterBottleRecipeBuilder shapeless(RecipeCategory category, ItemLike result)
    {
        return new WaterBottleRecipeBuilder(category, new ItemStack(result));
    }

    public WaterBottleRecipeBuilder(RecipeCategory category, ItemStack result)
    {
        this.category = category;
        this.result = result;
    }

    public WaterBottleRecipeBuilder requires(ItemLike item)
    {
        this.ingredients.add(Ingredient.of(item));
        return this;
    }

    public WaterBottleRecipeBuilder requires(Ingredient ingredient)
    {
        this.ingredients.add(ingredient);
        return this;
    }

    public WaterBottleRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion)
    {
        this.advancement.addCriterion(name, criterion);
        return this;
    }

    public WaterBottleRecipeBuilder group(@Nullable String groupName)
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
    public void save(Consumer<FinishedRecipe> recipeConsumer, ResourceLocation id)
    {
        this.advancement.parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT)
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(RequirementsStrategy.OR);

        WaterBottleRecipe recipe = new WaterBottleRecipe(Objects.requireNonNullElse(this.group, ""), CraftingBookCategory.MISC, this.result, this.ingredients);
        recipeConsumer.accept(new Result(recipe, id, this.advancement, id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    public record Result(WaterBottleRecipe recipe, ResourceLocation id, Advancement.Builder advancement,
                         ResourceLocation advancementId) implements FinishedRecipe
    {
        @Override
        public void serializeRecipeData(JsonObject main)
        {
            JsonElement encoded = WaterBottleRecipe.Serializer.CODEC.codec()
                    .encodeStart(JsonOps.INSTANCE, recipe)
                    .getOrThrow(false, NeoBackports.LOGGER::error);

            encoded.getAsJsonObject().entrySet().forEach(o -> main.add(o.getKey(), o.getValue()));
        }

        @Override
        public ResourceLocation getId()
        {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getType()
        {
            return SCRecipes.WATER_BOTTLE.get();
        }

        @Nullable
        @Override
        public JsonObject serializeAdvancement()
        {
            return this.advancement.serializeToJson();
        }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId()
        {
            return this.advancementId;
        }
    }
}
