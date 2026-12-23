package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

public class WaterBottleRecipe extends ShapelessRecipe
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;

    public WaterBottleRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients)
    {
        super(group, category, result, ingredients);
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }

    //gives the empty bottle back
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input)
    {
        NonNullList<ItemStack> list = super.getRemainingItems(input);

        for (int i = 0; i < input.size(); i++)
            if (input.getItem(i).is(Items.POTION))
                list.set(i, new ItemStack(Items.GLASS_BOTTLE));

        return list;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.WATER_BOTTLE.get();
    }

    public static class Serializer implements RecipeSerializer<WaterBottleRecipe>
    {
        private static final MapCodec<WaterBottleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(o -> o.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(o -> o.category),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.result),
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
        ).apply(instance, WaterBottleRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, WaterBottleRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override
        public MapCodec<WaterBottleRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, WaterBottleRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        private static WaterBottleRecipe fromNetwork(RegistryFriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            ingredients.replaceAll(o -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new WaterBottleRecipe(group, category, result, ingredients);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, WaterBottleRecipe recipe)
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
