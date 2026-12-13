package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.utils.BackportCodecs;
import net.nikdo53.neobackports.utils.recipe.CraftingRecipeNeo;
import net.nikdo53.neobackports.utils.recipe.RecipeSerializerNeo;
import net.nikdo53.neobackports.utils.recipe.holder.CraftingRecipeHolder;
import net.nikdo53.neobackports.utils.recipe.holder.RecipeHolder;
import net.nikdo53.neobackports.utils.recipe.input.CraftingInput;

import java.util.List;

public class TackleBoxDyeRecipe implements CraftingRecipeNeo
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final Ingredient box;
    final Ingredient dye;
    final DyeColor color;

    public TackleBoxDyeRecipe(String group, CraftingBookCategory category, ItemStack result, Ingredient box, Ingredient dye, DyeColor color)
    {
        this.group = group;
        this.category = category;
        this.result = result;
        this.box = box;
        this.dye = dye;
        this.color = color;
    }

    @Override
    public RecipeSerializer<?> getSerializer()
    {
        return SCRecipes.TACKLE_BOX_DYE.get();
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

    //only used for display (jei, recipe book), the real result is made in assemble
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries)
    {
        return this.result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients()
    {
        return NonNullList.of(Ingredient.EMPTY, box, dye);
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        int boxes = 0;
        int dyes = 0;

        for (ItemStack stack : input.items())
        {
            if (stack.isEmpty())
                continue;

            if (box.test(stack))
                boxes++;
            else if (dye.test(stack))
                dyes++;
            else
                return false;
        }

        return boxes == 1 && dyes == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries)
    {
        for (ItemStack stack : input.items())
        {
            //boat keeps the same item
            if (stack.is(SCTags.TACKLE_BOX_BOATS))
            {
                ItemStack result = stack.copyWithCount(1);
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_COLOR, color);
                return result;
            }

            //block changes item
            if (stack.is(SCTags.TACKLE_BOXES))
            {
                ItemStack result = TackleBoxBlock.getColoredItemStack(color);
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_FISHES, SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.of()));
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_ITEMS, SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.of()));
                return result;
            }
        }

        return ItemStack.EMPTY;
    }

    //tackle box boats have the vanilla boat as craft remainder (for un-crafting), dyeing should not give it back
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container)
    {
        return NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width * height >= 2;
    }

    public static class Serializer implements RecipeSerializerNeo<TackleBoxDyeRecipe>
    {
        public static final MapCodec<TackleBoxDyeRecipe> CODEC = RecordCodecBuilder.mapCodec(
                o -> o.group(
                                Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.group),
                                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(r -> r.category),
                                BackportCodecs.ITEM_STACK_RECIPE.fieldOf("result").forGetter(r -> r.result),
                                Ingredient.CODEC_NONEMPTY.fieldOf("box").forGetter(r -> r.box),
                                Ingredient.CODEC_NONEMPTY.fieldOf("dye").forGetter(r -> r.dye),
                                DyeColor.CODEC.fieldOf("color").forGetter(r -> r.color)
                        )
                        .apply(o, TackleBoxDyeRecipe::new)
        );

        public static final StreamCodec<TackleBoxDyeRecipe> STREAM_CODEC = StreamCodec.of(
                TackleBoxDyeRecipe.Serializer::toNetwork2, TackleBoxDyeRecipe.Serializer::fromNetwork
        );

        @Override
        public MapCodec<TackleBoxDyeRecipe> codec()
        {
            return CODEC;
        }

        @Override
        public StreamCodec<TackleBoxDyeRecipe> streamCodec()
        {
            return STREAM_CODEC;
        }

        @Override
        public RecipeHolder<? extends Container, ? extends Recipe<? extends Container>> recipeHolderFactory(TackleBoxDyeRecipe recipe, ResourceLocation id)
        {
            return new CraftingRecipeHolder(recipe, id);
        }

        private static TackleBoxDyeRecipe fromNetwork(FriendlyByteBuf buffer)
        {
            String group = buffer.readUtf();
            CraftingBookCategory category = buffer.readEnum(CraftingBookCategory.class);
            ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
            Ingredient box = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
            Ingredient dye = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
            DyeColor color = buffer.readEnum(DyeColor.class);
            return new TackleBoxDyeRecipe(group, category, result, box, dye, color);
        }

        private static void toNetwork2(FriendlyByteBuf buffer, TackleBoxDyeRecipe recipe)
        {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.box);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.dye);
            buffer.writeEnum(recipe.color);
        }
    }
}
