package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.utils.BackportCodecs;
import net.nikdo53.neobackports.utils.recipe.CraftingRecipeNeo;
import net.nikdo53.neobackports.utils.recipe.RecipeSerializerNeo;
import net.nikdo53.neobackports.utils.recipe.holder.CraftingRecipeHolder;
import net.nikdo53.neobackports.utils.recipe.holder.RecipeHolder;
import net.nikdo53.neobackports.utils.recipe.input.CraftingInput;

import java.util.ArrayList;
import java.util.List;

public class StarcatcherRodShapelessRecipe implements CraftingRecipeNeo
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;

    public StarcatcherRodShapelessRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients)
    {
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        if (input.ingredientCount() != this.ingredients.size())
            return false;

        List<ItemStack> nonEmptyItems = new ArrayList<>();
        for (ItemStack stack : input.items())
            if (!stack.isEmpty())
                nonEmptyItems.add(stack);

        return RecipeMatcher.findMatches(nonEmptyItems, this.ingredients) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        return StarcatcherRodCraftingRecipe.applyAttachments(this.result.copy(), input);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries)
    {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return this.ingredients;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= this.ingredients.size();
    }

    @Override
    public String getGroup()
    {
        return this.group;
    }

    @Override
    public CraftingBookCategory category()
    {
        return this.category;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.ROD_SHAPELESS.get();
    }

    public static class Serializer implements RecipeSerializerNeo<StarcatcherRodShapelessRecipe>
    {
        public static final MapCodec<StarcatcherRodShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(o -> o.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(o -> o.category),
                BackportCodecs.ITEM_STACK_RECIPE.fieldOf("result").forGetter(o -> o.result),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(
                        o ->
                        {
                            if (o.isEmpty())
                                return DataResult.error(() -> "No ingredients for shapeless recipe");

                            if (o.size() > 9)
                                return DataResult.error(() -> "Too many ingredients for shapeless recipe. The maximum is: 9");

                            return DataResult.success(NonNullList.of(Ingredient.EMPTY, o.toArray(Ingredient[]::new)));
                        },
                        DataResult::success
                ).forGetter(o -> o.ingredients)
        ).apply(instance, StarcatcherRodShapelessRecipe::new));

        public static final StreamCodec<StarcatcherRodShapelessRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork2, Serializer::fromNetwork
        );

        @Override
        public MapCodec<StarcatcherRodShapelessRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<StarcatcherRodShapelessRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        @Override
        public RecipeHolder<? extends Container, ? extends Recipe<? extends Container>> recipeHolderFactory(StarcatcherRodShapelessRecipe recipe, ResourceLocation id)
        {
            return new CraftingRecipeHolder(recipe, id);
        }

        private static StarcatcherRodShapelessRecipe fromNetwork(FriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            ingredients.replaceAll(o -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new StarcatcherRodShapelessRecipe(group, category, result, ingredients);
        }

        private static void toNetwork2(FriendlyByteBuf buffer, StarcatcherRodShapelessRecipe recipe)
        {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);
            buffer.writeVarInt(recipe.ingredients.size());

            for (Ingredient ingredient : recipe.ingredients)
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);

            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
        }
    }
}
