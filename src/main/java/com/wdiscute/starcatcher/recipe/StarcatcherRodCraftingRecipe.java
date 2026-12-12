package com.wdiscute.starcatcher.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

//rod crafting that keeps whatever hook and bobber were used
public class StarcatcherRodCraftingRecipe extends NormalCraftingRecipe
{
    public static final MapCodec<StarcatcherRodCraftingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
                            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
                            ShapedRecipePattern.MAP_CODEC.forGetter(o -> o.pattern),
                            ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result)
                    )
                    .apply(i, StarcatcherRodCraftingRecipe::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, StarcatcherRodCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC,
            o -> o.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
            o -> o.bookInfo,
            ShapedRecipePattern.STREAM_CODEC,
            o -> o.pattern,
            ItemStackTemplate.STREAM_CODEC,
            o -> o.result,
            StarcatcherRodCraftingRecipe::new
    );

    public static final RecipeSerializer<StarcatcherRodCraftingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public final ShapedRecipePattern pattern;
    private final ItemStackTemplate result;

    public StarcatcherRodCraftingRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        super(commonInfo, bookInfo);
        this.pattern = pattern;
        this.result = result;
    }

    @Override
    public RecipeSerializer<StarcatcherRodCraftingRecipe> getSerializer()
    {
        return SERIALIZER;
    }

    @Override
    protected PlacementInfo createPlacementInfo()
    {
        return PlacementInfo.createFromOptionals(this.pattern.ingredients());
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        return this.pattern.matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        return applyAttachments(this.result.create(), input);
    }

    public ItemStack result()
    {
        return this.result.create();
    }

    public List<Optional<Ingredient>> getIngredients()
    {
        return this.pattern.ingredients();
    }

    public int getWidth()
    {
        return this.pattern.width();
    }

    public int getHeight()
    {
        return this.pattern.height();
    }

    @Override
    public List<RecipeDisplay> display()
    {
        return List.of(
                new ShapedCraftingRecipeDisplay(
                        this.pattern.width(),
                        this.pattern.height(),
                        this.pattern.ingredients().stream().map(o -> o.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList(),
                        new SlotDisplay.ItemStackSlotDisplay(this.result),
                        new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
                )
        );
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
}
