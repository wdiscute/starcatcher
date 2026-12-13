package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCRecipes;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.utils.BackportCodecs;
import net.nikdo53.neobackports.utils.recipe.CraftingRecipeNeo;
import net.nikdo53.neobackports.utils.recipe.RecipeSerializerNeo;
import net.nikdo53.neobackports.utils.recipe.holder.CraftingRecipeHolder;
import net.nikdo53.neobackports.utils.recipe.holder.RecipeHolder;
import net.nikdo53.neobackports.utils.recipe.input.CraftingInput;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//rod crafting that keeps whatever hook and bobber were used
public class StarcatcherRodCraftingRecipe implements CraftingRecipeNeo, IShapedRecipe<CraftingContainer>
{
    final String group;
    final CraftingBookCategory category;
    final Map<String, Ingredient> key;
    final List<String> pattern;
    final ItemStack result;
    final boolean showNotification;

    //built from the key and pattern
    final int width;
    final int height;
    final NonNullList<Ingredient> ingredients;

    public StarcatcherRodCraftingRecipe(String group, CraftingBookCategory category, Map<String, Ingredient> key, List<String> pattern, ItemStack result, boolean showNotification)
    {
        this.group = group;
        this.category = category;
        this.key = key;
        this.pattern = pattern;
        this.result = result;
        this.showNotification = showNotification;

        int w = 0;
        for (String row : pattern)
            w = Math.max(w, row.length());

        this.width = w;
        this.height = pattern.size();
        this.ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);

        for (int y = 0; y < height; y++)
        {
            String row = pattern.get(y);
            for (int x = 0; x < row.length(); x++)
            {
                String symbol = String.valueOf(row.charAt(x));
                if (key.containsKey(symbol))
                    ingredients.set(x + y * width, key.get(symbol));
            }
        }
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        for (int x = 0; x <= input.width() - width; x++)
            for (int y = 0; y <= input.height() - height; y++)
            {
                if (matches(input, x, y, true))
                    return true;

                if (matches(input, x, y, false))
                    return true;
            }

        return false;
    }

    private boolean matches(CraftingInput input, int offsetX, int offsetY, boolean mirrored)
    {
        for (int x = 0; x < input.width(); x++)
            for (int y = 0; y < input.height(); y++)
            {
                int patternX = x - offsetX;
                int patternY = y - offsetY;
                Ingredient ingredient = Ingredient.EMPTY;

                if (patternX >= 0 && patternY >= 0 && patternX < width && patternY < height)
                {
                    if (mirrored)
                        ingredient = ingredients.get(width - patternX - 1 + patternY * width);
                    else
                        ingredient = ingredients.get(patternX + patternY * width);
                }

                if (!ingredient.test(input.getItem(x, y)))
                    return false;
            }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        return applyAttachments(this.result.copy(), input);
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
        return width >= this.width && height >= this.height;
    }

    @Override
    public int getRecipeWidth()
    {
        return this.width;
    }

    @Override
    public int getRecipeHeight()
    {
        return this.height;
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
    public boolean showNotification()
    {
        return this.showNotification;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.ROD_CRAFTING.get();
    }

    public static ItemStack applyAttachments(ItemStack rod, CraftingInput input)
    {
        for (ItemStack stack : input.items())
        {
            if (stack.is(SCTags.HOOKS))
                SCDataComponents.set(rod, SCDataComponents.HOOK, new MaybeStack(stack.copyWithCount(1)));

            if (stack.is(SCTags.BOBBERS))
                SCDataComponents.set(rod, SCDataComponents.BOBBER, new MaybeStack(stack.copyWithCount(1)));
        }

        return rod;
    }

    public static ItemStack withAttachments(ItemStack rod, ItemStack hook, ItemStack bobber)
    {
        ItemStack result = rod.copy();
        SCDataComponents.set(result, SCDataComponents.HOOK, new MaybeStack(hook.copyWithCount(1)));
        SCDataComponents.set(result, SCDataComponents.BOBBER, new MaybeStack(bobber.copyWithCount(1)));
        return result;
    }

    public static class Serializer implements RecipeSerializerNeo<StarcatcherRodCraftingRecipe>
    {
        public static final MapCodec<StarcatcherRodCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(o -> o.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(o -> o.category),
                Codec.unboundedMap(Codec.STRING, Ingredient.CODEC_NONEMPTY).fieldOf("key").forGetter(o -> o.key),
                Codec.STRING.listOf().fieldOf("pattern").forGetter(o -> o.pattern),
                BackportCodecs.ITEM_STACK_RECIPE.fieldOf("result").forGetter(o -> o.result),
                Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(o -> o.showNotification)
        ).apply(instance, StarcatcherRodCraftingRecipe::new));

        public static final StreamCodec<StarcatcherRodCraftingRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork2, Serializer::fromNetwork
        );

        @Override
        public MapCodec<StarcatcherRodCraftingRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<StarcatcherRodCraftingRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        @Override
        public RecipeHolder<? extends Container, ? extends Recipe<? extends Container>> recipeHolderFactory(StarcatcherRodCraftingRecipe recipe, ResourceLocation id)
        {
            return new CraftingRecipeHolder(recipe, id);
        }

        private static StarcatcherRodCraftingRecipe fromNetwork(FriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);

            int keySize = buffer.readVarInt();
            Map<String, Ingredient> key = new LinkedHashMap<>();
            for (int i = 0; i < keySize; i++)
                key.put(buffer.readUtf(), Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));

            int patternSize = buffer.readVarInt();
            List<String> pattern = new ArrayList<>();
            for (int i = 0; i < patternSize; i++)
                pattern.add(buffer.readUtf());

            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            boolean showNotification = buffer.readBoolean();
            return new StarcatcherRodCraftingRecipe(group, category, key, pattern, result, showNotification);
        }

        private static void toNetwork2(FriendlyByteBuf buffer, StarcatcherRodCraftingRecipe recipe)
        {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);

            buffer.writeVarInt(recipe.key.size());
            recipe.key.forEach((symbol, ingredient) ->
            {
                buffer.writeUtf(symbol);
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            });

            buffer.writeVarInt(recipe.pattern.size());
            for (String row : recipe.pattern)
                buffer.writeUtf(row);

            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeBoolean(recipe.showNotification);
        }
    }
}
