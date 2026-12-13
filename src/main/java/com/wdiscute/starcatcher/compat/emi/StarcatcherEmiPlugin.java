package com.wdiscute.starcatcher.compat.emi;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.AquariumCompat;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipeHolder;
import com.wdiscute.starcatcher.recipe.StarcatcherRodShapelessRecipe;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.fish.FishProperties;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.nikdo53.neobackports.utils.recipe.holder.CraftingRecipeHolder;
import net.nikdo53.neobackports.utils.recipe.holder.RecipeHolder;

import java.util.ArrayList;
import java.util.List;

@EmiEntrypoint
public class StarcatcherEmiPlugin implements EmiPlugin
{
    public static final EmiStack MY_WORKSTATION = EmiStack.of(SCItems.ROD);
    public static final EmiRecipeCategory AQUARIUM_CATEGORY
            = new EmiRecipeCategory(
            Starcatcher.rl("aquarium"),
            EmiStack.of(SCBlocks.AQUARIUM.get()));
    public static final EmiRecipeCategory STARCATCHER_CATEGORY
            = new EmiRecipeCategory(
            Starcatcher.rl("fishing"),
            MY_WORKSTATION);

    @Override
    public void register(EmiRegistry registry)
    {
        registry.addCategory(STARCATCHER_CATEGORY);
        registry.addWorkstation(STARCATCHER_CATEGORY, MY_WORKSTATION);

        //aquarium placeables, grouped by type
        registry.addCategory(AQUARIUM_CATEGORY);
        registry.addWorkstation(AQUARIUM_CATEGORY, EmiStack.of(SCBlocks.AQUARIUM.get()));
        AquariumCompat.getPlaceables().forEach((type, items) -> registry.addRecipe(new StarcatcherEmiAquariumRecipe(type, items)));

        //bonemealing block
        List<EmiIngredient> list = new ArrayList<>(distinct(SCDataEntries.BONEMEAL_INTERACTION_ENTRY.get().stream().map(o -> o.stack().toStack()).toList()).stream().map(o -> (EmiIngredient) EmiStack.of(o)).toList());
        list.add(0, EmiIngredient.of(Ingredient.of(Items.BONE_MEAL)));
        list.add(0, EmiIngredient.of(Ingredient.of(Items.FARMLAND)));
        registry.addRecipe(new EmiInfoRecipe(list,
                List.of(
                        Component.translatable("emi.info.starcatcher.bonemeal_farmland")
                ),
                Starcatcher.rl("/bonemealing_farmland")));

        //worms info
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(SCTags.WORMS)),
                List.of(
                        Component.translatable("emi.info.starcatcher.worms.0"),
                        Component.translatable("emi.info.starcatcher.worms.1")
                ),
                Starcatcher.rl("/worms")));

        //clams info
        registry.addRecipe(new EmiInfoRecipe(List.of(
                EmiIngredient.of(Ingredient.of(SCItems.PEARL.get())),
                EmiIngredient.of(Ingredient.of(SCBlocks.CLAM.get())),
                EmiIngredient.of(Ingredient.of(ItemTags.SAND))),
                List.of(
                        Component.translatable("emi.info.starcatcher.pearls.0"),
                        Component.translatable("emi.info.starcatcher.pearls.1")
                ),
                Starcatcher.rl("/pearls")));

        //hooks, baits, bobbers
        registry.addRecipe(new EmiInfoRecipe(List.of(
                EmiIngredient.of(Ingredient.of(SCTags.HOOKS)),
                EmiIngredient.of(Ingredient.of(SCTags.BOBBERS)),
                EmiIngredient.of(Ingredient.of(SCTags.BAITS))),
                List.of(
                        Component.translatable("emi.info.starcatcher.attachments.0"),
                        Component.translatable("emi.info.starcatcher.attachments.1")
                ),
                Starcatcher.rl("/attachments")));

        //fine bones info
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(Ingredient.of(SCItems.FISH_BONES))),
                List.of(
                        Component.translatable("emi.info.starcatcher.fish_bones.0")
                ),
                Starcatcher.rl("/fish_bones")));

        //pearl template info
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(Ingredient.of(SCItems.PEARL_SMITHING_TEMPLATE))),
                List.of(
                        Component.translatable("emi.info.starcatcher.pearl_template.0")
                ),
                Starcatcher.rl("/pearl_template")));

        //aquarium info
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(Ingredient.of(SCBlocks.AQUARIUM.get()))),
                List.of(
                        Component.translatable("emi.info.starcatcher.aquarium.0"),
                        Component.translatable("emi.info.starcatcher.aquarium.1")
                ),
                Starcatcher.rl("/aquarium_info")));

        //display info
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(Ingredient.of(SCBlocks.DISPLAY.get()))),
                List.of(
                        Component.translatable("emi.info.starcatcher.display.0")
                ),
                Starcatcher.rl("/display_info")));

        //fisherman's hat
        registry.addRecipe(new EmiInfoRecipe(List.of(EmiIngredient.of(Ingredient.of(SCTags.HATS))),
                List.of(
                        Component.translatable("emi.info.starcatcher.hat.0")
                ),
                Starcatcher.rl("/hats")));

        Registry<FishProperties> fps = FishApi.getRegistry(Minecraft.getInstance().level);

        for (FishProperties fp : fps)
            registry.addRecipe(new StarcatcherEmiFPRecipe(fps.getKey(fp), fp));


        //add all smithing recipes
        //the recipe manager keeps them wrapped in a holder
        List<SmithingRecipe> smithingRecipes = registry.getRecipeManager().getAllRecipesFor(RecipeType.SMITHING);
        smithingRecipes.stream()
                .filter(o -> o instanceof StarcatcherRodRecipeHolder)
                .map(o -> ((StarcatcherRodRecipeHolder) o).getRodRecipe())
                .forEach(recipe -> registry.addRecipe(new StarcatcherEmiSmithingRecipe(recipe)));

        //rods cant be repaired by combining (crafting, anvil, grindstone), hide emi's generated repair recipes for them
        registry.removeRecipes(o -> o.getId() != null
                && o.getId().getNamespace().equals("emi")
                && o.getId().getPath().contains("/repairing/")
                && o.getOutputs().stream().anyMatch(stack -> stack.getItemStack().is(SCTags.RODS)));

        //rod crafting with any hook and bobber, replaces emi's default static version
        //the recipe manager keeps them wrapped in a CraftingRecipeHolder
        List<CraftingRecipe> craftingRecipes = registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
        craftingRecipes.stream()
                .filter(o -> o instanceof CraftingRecipeHolder)
                .map(o -> (CraftingRecipeHolder) o)
                .filter(o -> o.getRecipe() instanceof StarcatcherRodCraftingRecipe || o.getRecipe() instanceof StarcatcherRodShapelessRecipe)
                .forEach(o ->
                {
                    registry.removeRecipes(o.getId());
                    registry.addRecipe(new StarcatcherEmiRodCraftingRecipe(o.getRecipe(), o.getId()));
                });
    }

    private static List<ItemStack> distinct(List<ItemStack> stacks)
    {
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, Minecraft.getInstance().level.registryAccess());

        List<ItemStack> result = new ArrayList<>();
        List<Tag> seen = new ArrayList<>();

        for (ItemStack stack : stacks)
        {
            Tag tag = ItemStack.CODEC.encodeStart(ops, stack).result().orElse(null);

            if (tag != null && seen.contains(tag))
                continue;

            if (tag != null)
                seen.add(tag);

            result.add(stack);
        }

        return result;
    }
}
