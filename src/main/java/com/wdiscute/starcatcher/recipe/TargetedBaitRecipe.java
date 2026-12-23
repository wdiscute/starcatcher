package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.IncreaseChanceModifier;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

public class TargetedBaitRecipe extends ShapelessRecipe
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;
    final int extraChance;

    public TargetedBaitRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients, int extraChance)
    {
        super(group, category, result, ingredients);
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
        this.extraChance = extraChance;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        ItemStack result = this.result.copy();

        for (ItemStack item : input.items())
        {
            if (item.is(SCTags.HAS_TARGETED_BAIT))
            {
                ResourceLocation resourceLocation = registries.lookup(Starcatcher.FISH_REGISTRY_KEY)
                        .get()
                        .filterElements(o -> o.catchInfo().fish().toStack().is(item.getItem()))
                        .listElementIds().map(ResourceKey::location)
                        .findAny()
                        .orElse(Starcatcher.MISSINGNO);

                Modifier.addModifierToItem(result, new IncreaseChanceModifier(resourceLocation, extraChance, ""));
                break;
            }
        }

        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.TARGETED_BAIT.get();
    }

    public static class Serializer implements RecipeSerializer<TargetedBaitRecipe>
    {
        private static final MapCodec<TargetedBaitRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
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
                ).forGetter(o -> o.ingredients),
                Codec.INT.fieldOf("extra_chance").forGetter(o -> o.extraChance)
        ).apply(instance, TargetedBaitRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, TargetedBaitRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override
        public MapCodec<TargetedBaitRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TargetedBaitRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        private static TargetedBaitRecipe fromNetwork(RegistryFriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            int size = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            ingredients.replaceAll(o -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            int extraChance = buffer.readVarInt();
            return new TargetedBaitRecipe(group, category, result, ingredients, extraChance);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, TargetedBaitRecipe recipe)
        {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);
            buffer.writeVarInt(recipe.ingredients.size());

            for (Ingredient ingredient : recipe.ingredients)
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);

            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeVarInt(recipe.extraChance);
        }
    }
}
