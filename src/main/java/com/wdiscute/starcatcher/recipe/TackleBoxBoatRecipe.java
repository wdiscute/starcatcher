package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxContainer;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

public class TackleBoxBoatRecipe extends ShapelessRecipe
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;

    public TackleBoxBoatRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients)
    {
        super(group, category, result, ingredients);
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        ItemStack result = this.result.copy();

        for (ItemStack stack : input.items())
        {
            if (stack.is(SCTags.TACKLE_BOXES))
            {
                TackleBoxContainer.copyContents(stack, result);
                DyeColor color = TackleBoxBlock.getColorFromItem(stack.getItem());
                if (color != null)
                    SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_COLOR, color);
            }

            //un-crafting a boat, give back the tackle box with the same color and contents (boat is the craft remainder)
            if (stack.is(SCTags.TACKLE_BOX_BOATS))
            {
                result = TackleBoxBlock.getColoredItemStack(SCDataComponents.get(stack, SCDataComponents.TACKLE_BOX_COLOR));
                TackleBoxContainer.copyContents(stack, result);
            }
        }

        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.TACKLE_BOX_BOAT.get();
    }

    public static class Serializer implements RecipeSerializer<TackleBoxBoatRecipe>
    {
        private static final MapCodec<TackleBoxBoatRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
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
        ).apply(instance, TackleBoxBoatRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, TackleBoxBoatRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override
        public MapCodec<TackleBoxBoatRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TackleBoxBoatRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        private static TackleBoxBoatRecipe fromNetwork(RegistryFriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            ingredients.replaceAll(o -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            return new TackleBoxBoatRecipe(group, category, result, ingredients);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, TackleBoxBoatRecipe recipe)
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
