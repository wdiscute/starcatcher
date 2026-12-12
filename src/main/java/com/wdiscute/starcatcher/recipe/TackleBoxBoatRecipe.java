package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class TackleBoxBoatRecipe extends NormalCraftingRecipe
{
    public static final MapCodec<TackleBoxBoatRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
                            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
                            ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result),
                            Ingredient.CODEC.listOf(1, 2)
                                    .fieldOf("ingredients")
                                    .forGetter(o -> o.ingredients)
                    )
                    .apply(i, TackleBoxBoatRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TackleBoxBoatRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC,
            o -> o.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
            o -> o.bookInfo,
            ItemStackTemplate.STREAM_CODEC,
            o -> o.result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
            o -> o.ingredients,
            TackleBoxBoatRecipe::new
    );

    public List<RecipeDisplay> display()
    {
        List<SlotDisplay> list = new ArrayList<>();
        for (Ingredient ingredient : ingredients)
            list.add(ingredient.display());

        return List.of(
                new ShapelessCraftingRecipeDisplay(list,
                new SlotDisplay.ItemStackSlotDisplay(result),
                new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
                )
        );
    }

    public static final RecipeSerializer<TackleBoxBoatRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final ItemStackTemplate result;
    public final List<Ingredient> ingredients;
    private final boolean isSimple;

    public TackleBoxBoatRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result, List<Ingredient> ingredients)
    {
        super(commonInfo, bookInfo);
        this.result = result;
        this.ingredients = ingredients;
        this.isSimple = ingredients.stream().allMatch(Ingredient::isSimple);
    }

    @Override
    public RecipeSerializer<TackleBoxBoatRecipe> getSerializer()
    {
        return SERIALIZER;
    }

    @Override
    protected PlacementInfo createPlacementInfo()
    {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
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
            return net.neoforged.neoforge.common.util.RecipeMatcher.findMatches(nonEmptyItems, this.ingredients) != null;
        }
        else
        {
            return input.size() == 1 && this.ingredients.size() == 1
                    ? this.ingredients.getFirst().test(input.getItem(0))
                    : input.stackedContents().canCraft(this, null);
        }
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        ItemStack result = this.result.create();

        for (ItemStack stack : input.items())
        {
            if (stack.is(SCTags.TACKLE_BOXES))
            {
                var fishes = SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.of());
                var items = SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.of());
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_FISHES, fishes);
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_ITEMS, items);
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_COLOR,
                        TackleBoxBlock.getColorFromItem(stack.getItem()));
            }

            //un-crafting a boat, give back the tackle box with the same color and contents (boat is the craft remainder)
            if (stack.is(SCTags.TACKLE_BOX_BOATS))
            {
                var fishes = SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_FISHES, List.of());
                var items = SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_BOX_ITEMS, List.of());
                result = TackleBoxBlock.getColoredItemStack(SCDataComponents.get(stack, SCDataComponents.TACKLE_BOX_COLOR));
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_FISHES, fishes);
                SCDataComponents.set(result, SCDataComponents.TACKLE_BOX_ITEMS, items);
            }
        }

        return result;
    }
}
