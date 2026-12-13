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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.nikdo53.neobackports.NeoBackports;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class TackleBoxDyeRecipeBuilder implements RecipeBuilder
{
    private final RecipeCategory category;
    private final ItemStack result;
    private final DyeColor color;
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();
    private Ingredient box = Ingredient.EMPTY;
    private String group = "";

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

    public TackleBoxDyeRecipeBuilder unlockedBy(String criterionName, CriterionTriggerInstance criterionTrigger)
    {
        this.advancement.addCriterion(criterionName, criterionTrigger);
        return this;
    }

    public TackleBoxDyeRecipeBuilder group(@Nullable String groupName)
    {
        this.group = groupName == null ? "" : groupName;
        return this;
    }

    @Override
    public Item getResult()
    {
        return this.result.getItem();
    }

    @Override
    public void save(Consumer<FinishedRecipe> recipeConsumer, ResourceLocation location)
    {
        if (this.advancement.getCriteria().isEmpty())
            throw new IllegalStateException("No way of obtaining recipe " + location);

        if (this.box.isEmpty())
            throw new IllegalStateException("No box for recipe " + location);

        this.advancement.parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(location)).rewards(AdvancementRewards.Builder.recipe(location)).requirements(RequirementsStrategy.OR);

        TackleBoxDyeRecipe recipe = new TackleBoxDyeRecipe(
                this.group,
                StarcatcherRodCraftingRecipeBuilder.determineBookCategory(this.category),
                this.result,
                this.box,
                Ingredient.of(this.color.getTag()),
                this.color
        );

        recipeConsumer.accept(new Result(recipe, location, this.advancement, location.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }

    public record Result(TackleBoxDyeRecipe recipe, ResourceLocation id,
                         Advancement.Builder advancement,
                         ResourceLocation advancementId) implements FinishedRecipe
    {
        public void serializeRecipeData(JsonObject main)
        {
            JsonElement encoded = TackleBoxDyeRecipe.Serializer.CODEC.codec()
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
            return SCRecipes.TACKLE_BOX_DYE.get();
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
