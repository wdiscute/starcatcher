package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public class TackleBoxDyeRecipe extends NormalCraftingRecipe
{
    public static final MapCodec<TackleBoxDyeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
                            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
                            ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result),
                            Ingredient.CODEC.fieldOf("box").forGetter(o -> o.box),
                            Ingredient.CODEC.fieldOf("dye").forGetter(o -> o.dye),
                            DyeColor.CODEC.fieldOf("color").forGetter(o -> o.color)
                    )
                    .apply(i, TackleBoxDyeRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TackleBoxDyeRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC,
            o -> o.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
            o -> o.bookInfo,
            ItemStackTemplate.STREAM_CODEC,
            o -> o.result,
            Ingredient.CONTENTS_STREAM_CODEC,
            o -> o.box,
            Ingredient.CONTENTS_STREAM_CODEC,
            o -> o.dye,
            DyeColor.STREAM_CODEC,
            o -> o.color,
            TackleBoxDyeRecipe::new
    );

    public static final RecipeSerializer<TackleBoxDyeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    //only used for display (jei, recipe book), the real result is made in assemble
    private final ItemStackTemplate result;
    private final Ingredient box;
    private final Ingredient dye;
    private final DyeColor color;

    public TackleBoxDyeRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result, Ingredient box, Ingredient dye, DyeColor color)
    {
        super(commonInfo, bookInfo);
        this.result = result;
        this.box = box;
        this.dye = dye;
        this.color = color;
    }

    @Override
    public RecipeSerializer<TackleBoxDyeRecipe> getSerializer()
    {
        return SERIALIZER;
    }

    @Override
    protected PlacementInfo createPlacementInfo()
    {
        return PlacementInfo.create(List.of(box, dye));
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
    public ItemStack assemble(CraftingInput input)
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
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input)
    {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public List<RecipeDisplay> display()
    {
        return List.of(
                new ShapelessCraftingRecipeDisplay(
                        List.of(box.display(), dye.display()),
                        new SlotDisplay.ItemStackSlotDisplay(this.result),
                        new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
                )
        );
    }
}
