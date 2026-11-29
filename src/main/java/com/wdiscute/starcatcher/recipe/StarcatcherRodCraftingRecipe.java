package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCRecipes;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

//rod crafting that keeps whatever hook and bobber were used
public class StarcatcherRodCraftingRecipe extends ShapedRecipe
{
    final String group;
    final CraftingBookCategory category;
    final ShapedRecipePattern pattern;
    final ItemStack result;
    final boolean showNotification;

    public StarcatcherRodCraftingRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification)
    {
        super(group, category, pattern, result, showNotification);
        this.group = group;
        this.category = category;
        this.pattern = pattern;
        this.result = result;
        this.showNotification = showNotification;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        return applyAttachments(this.result.copy(), input);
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

    public static class Serializer implements RecipeSerializer<StarcatcherRodCraftingRecipe>
    {
        private static final MapCodec<StarcatcherRodCraftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(o -> o.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(o -> o.category),
                ShapedRecipePattern.MAP_CODEC.forGetter(o -> o.pattern),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.result),
                Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(o -> o.showNotification)
        ).apply(instance, StarcatcherRodCraftingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StarcatcherRodCraftingRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override
        public MapCodec<StarcatcherRodCraftingRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StarcatcherRodCraftingRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        private static StarcatcherRodCraftingRecipe fromNetwork(RegistryFriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            boolean showNotification = buffer.readBoolean();
            return new StarcatcherRodCraftingRecipe(group, category, pattern, result, showNotification);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, StarcatcherRodCraftingRecipe recipe)
        {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);
            ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeBoolean(recipe.showNotification);
        }
    }
}
