package com.wdiscute.starcatcher.compat.emi;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//one recipe per type of thing that can be placed in the aquarium, all the items of that type cycle in the input slot
public class StarcatcherEmiAquariumRecipe implements EmiRecipe
{
    private final String type;
    private final EmiIngredient items;
    private final EmiIngredient aquarium = EmiIngredient.of(Ingredient.of(SCBlocks.AQUARIUM.get()));

    public StarcatcherEmiAquariumRecipe(String type, List<ItemStack> stacks)
    {
        this.type = type;
        this.items = EmiIngredient.of(Ingredient.of(stacks.stream()));
    }

    @Override
    public EmiRecipeCategory getCategory()
    {
        return StarcatcherEmiPlugin.AQUARIUM_CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId()
    {
        return Starcatcher.rl("/aquarium/" + type);
    }

    @Override
    public List<EmiIngredient> getInputs()
    {
        return List.of(items);
    }

    @Override
    public List<EmiIngredient> getCatalysts()
    {
        return List.of(aquarium);
    }

    @Override
    public List<EmiStack> getOutputs()
    {
        return List.of();
    }

    @Override
    public int getDisplayWidth()
    {
        return 150;
    }

    @Override
    public int getDisplayHeight()
    {
        return 22;
    }

    @Override
    public void addWidgets(WidgetHolder widgets)
    {
        widgets.addSlot(items, 5, 2);

        widgets.addTexture(StarcatcherEmiFPRecipe.ARROW, 25, 2);

        widgets.addSlot(aquarium, 44, 2).catalyst(true);

        widgets.addText(Component.translatable("emi.starcatcher.aquarium.type." + type), 66, 7, 0xff404040, false);
    }
}
