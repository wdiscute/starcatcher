package com.wdiscute.starcatcher.compat.emi;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.GeneratedSlotWidget;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class StarcatcherEmiRodCraftingRecipe extends EmiPatternCraftingRecipe
{
    private final List<Ingredient> grid;
    private final List<ItemStack> hooks = tagStacks(SCTags.HOOKS);
    private final List<ItemStack> bobbers = tagStacks(SCTags.BOBBERS);
    private final ItemStack rod;

    public StarcatcherEmiRodCraftingRecipe(RecipeHolder<? extends CraftingRecipe> holder)
    {
        super(
                gridOf(holder.value()).stream().map(EmiIngredient::of).toList(),
                EmiStack.of(holder.value().getResultItem(Minecraft.getInstance().level.registryAccess())),
                Starcatcher.rl("/" + holder.id().getPath()),
                !(holder.value() instanceof ShapedRecipe));

        this.grid = gridOf(holder.value());
        this.rod = holder.value().getResultItem(Minecraft.getInstance().level.registryAccess());
    }

    @Override
    public SlotWidget getInputWidget(int slot, int x, int y)
    {
        Ingredient ingredient = grid.get(slot);

        if (isTag(ingredient, SCTags.HOOKS))
            return new GeneratedSlotWidget(r -> EmiStack.of(randomHook(r)), unique, x, y);

        if (isTag(ingredient, SCTags.BOBBERS))
            return new GeneratedSlotWidget(r ->
            {
                randomHook(r);
                return EmiStack.of(randomBobber(r));
            }, unique, x, y);

        return new SlotWidget(EmiIngredient.of(ingredient), x, y);
    }

    @Override
    public SlotWidget getOutputWidget(int x, int y)
    {
        //same random order as the inputs so the output always matches the hook and bobber shown
        return new GeneratedSlotWidget(r ->
        {
            ItemStack hook = randomHook(r);
            ItemStack bobber = randomBobber(r);
            return EmiStack.of(StarcatcherRodCraftingRecipe.withAttachments(rod, hook, bobber));
        }, unique, x, y);
    }

    private ItemStack randomHook(Random r)
    {
        return hooks.get(r.nextInt(hooks.size()));
    }

    private ItemStack randomBobber(Random r)
    {
        return bobbers.get(r.nextInt(bobbers.size()));
    }

    //lays ingredients out on a 3x3 grid
    private static List<Ingredient> gridOf(CraftingRecipe recipe)
    {
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        List<Ingredient> grid = new ArrayList<>();
        for (int i = 0; i < 9; i++)
            grid.add(Ingredient.EMPTY);

        List<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size(); i++)
            grid.set(i % width + (i / width) * 3, ingredients.get(i));

        return grid;
    }

    private static boolean isTag(Ingredient ingredient, TagKey<Item> tag)
    {
        return ingredient.getItems().length > 0 && Arrays.stream(ingredient.getItems()).allMatch(o -> o.is(tag));
    }

    private static List<ItemStack> tagStacks(TagKey<Item> tag)
    {
        return BuiltInRegistries.ITEM.getTag(tag).get()
                .stream().map(o -> o.value().getDefaultInstance()).toList();
    }
}
