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
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public class WaterBottleRecipe implements CraftingRecipeNeo
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;
    private final boolean isSimple;

    public WaterBottleRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients)
    {
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
        this.isSimple = ingredients.stream().allMatch(Ingredient::isSimple);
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
    public ItemStack getResultItem(HolderLookup.Provider registries)
    {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return this.ingredients;
    }

    public boolean matches(CraftingInput input, Level level)
    {
        if (input.ingredientCount() != this.ingredients.size())
        {
            return false;
        }
        else if (!isSimple)
        {
            var nonEmptyItems = new java.util.ArrayList<ItemStack>(input.ingredientCount());
            for (var item : input.items())
                if (!item.isEmpty())
                    nonEmptyItems.add(item);
            return RecipeMatcher.findMatches(nonEmptyItems, this.ingredients) != null;
        }
        else
        {
            return input.size() == 1 && this.ingredients.size() == 1
                    ? this.ingredients.get(0).test(input.getItem(0))
                    : input.stackedContents().canCraft(this, null);
        }
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        return this.result.copy();
    }

    //gives the empty bottle back
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container)
    {
        NonNullList<ItemStack> list = CraftingRecipeNeo.super.getRemainingItems(container);

        for (int i = 0; i < container.getContainerSize(); i++)
            if (container.getItem(i).is(Items.POTION))
                list.set(i, new ItemStack(Items.GLASS_BOTTLE));

        return list;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= this.ingredients.size();
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.WATER_BOTTLE.get();
    }

    public static class Serializer implements RecipeSerializerNeo<WaterBottleRecipe>
    {
        //also reads forge ingredients with nbt
        private static final Codec<Ingredient> INGREDIENT_CODEC = ExtraCodecs.JSON.xmap(o -> Ingredient.fromJson(o, false), Ingredient::toJson);

        public static final MapCodec<WaterBottleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(o -> o.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(o -> o.category),
                BackportCodecs.ITEM_STACK_RECIPE.fieldOf("result").forGetter(o -> o.result),
                INGREDIENT_CODEC.listOf().fieldOf("ingredients").flatXmap(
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
        ).apply(instance, WaterBottleRecipe::new));

        public static final StreamCodec<WaterBottleRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork2, Serializer::fromNetwork
        );

        @Override
        public MapCodec<WaterBottleRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<WaterBottleRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        @Override
        public RecipeHolder<? extends Container, ? extends Recipe<? extends Container>> recipeHolderFactory(WaterBottleRecipe recipe, ResourceLocation id)
        {
            return new CraftingRecipeHolder(recipe, id);
        }

        private static WaterBottleRecipe fromNetwork(FriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            ingredients.replaceAll(o -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new WaterBottleRecipe(group, category, result, ingredients);
        }

        private static void toNetwork2(FriendlyByteBuf buffer, WaterBottleRecipe recipe)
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
