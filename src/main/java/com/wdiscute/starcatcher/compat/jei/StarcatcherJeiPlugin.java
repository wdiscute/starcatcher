package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.AquariumCompat;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipeHolder;
import com.wdiscute.starcatcher.recipe.StarcatcherRodShapelessRecipe;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nikdo53.neobackports.utils.recipe.holder.CraftingRecipeHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@JeiPlugin
public class StarcatcherJeiPlugin implements IModPlugin
{
    public static List<StarcatcherJeiFPRecipe.Recipe> listRecipes = new ArrayList<>();

    public static IRecipesGui iRecipesGui = null;
    public static IFocusFactory iFocusFactory = null;

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime)
    {
        iRecipesGui = jeiRuntime.getRecipesGui();
        iFocusFactory = jeiRuntime.getJeiHelpers().getFocusFactory();
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration)
    {
        //the recipe manager keeps them wrapped in a holder, jei sees the holder and not the recipe itself
        registration.getSmithingCategory().addExtension(StarcatcherRodRecipeHolder.class, new StarcatcherJeiSmithingCategoryExtension());

        //rod crafting with any hook and bobber, the recipe manager keeps them wrapped in a CraftingRecipeHolder
        registration.getCraftingCategory().addCategoryExtension(
                CraftingRecipeHolder.class,
                o -> o.getRecipe() instanceof StarcatcherRodCraftingRecipe || o.getRecipe() instanceof StarcatcherRodShapelessRecipe,
                o -> new StarcatcherJeiRodCraftingExtension(o.getRecipe()));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        listRecipes.clear();

        //add all fps as a recipe to the list
        Registry<FishProperties> fpRegistry = Minecraft.getInstance().level.registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY);
        fpRegistry.stream().forEach(fp -> listRecipes.add(StarcatcherJeiFPRecipe.Recipe.of(fp)));

        //register categories
        registration.addRecipeCategories(new StarcatcherJeiFPRecipe(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new StarcatcherJeiAquariumRecipe(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        //add fp recipes
        registration.addRecipes(StarcatcherJeiFPRecipe.Recipe.TYPE, listRecipes);

        //aquarium placeables, grouped by type
        registration.addRecipes(StarcatcherJeiAquariumRecipe.Recipe.TYPE,
                AquariumCompat.getPlaceables().entrySet().stream().map(e -> new StarcatcherJeiAquariumRecipe.Recipe(e.getKey(), e.getValue())).toList());

        //worms info
        registration.addItemStackInfo(
                BuiltInRegistries.ITEM.getTag(SCTags.WORMS).get()
                        .stream().map(o -> o.value().getDefaultInstance()).toList(),
                Component.translatable("emi.info.starcatcher.worms.0"),
                Component.translatable("emi.info.starcatcher.worms.1")
        );

        //bonemealing block
        List<ItemStack> list = new ArrayList<>(distinct(SCDataEntries.BONEMEAL_INTERACTION_ENTRY.get().stream().map(o -> o.stack().toStack()).toList()));
        list.add(0, Items.BONE_MEAL.getDefaultInstance());
        list.add(0, Items.FARMLAND.getDefaultInstance());
        registration.addItemStackInfo(list,
                Component.translatable("emi.info.starcatcher.bonemeal_farmland")
        );

        //clams info
        registration.addItemStackInfo(List.of(SCItems.PEARL.get().getDefaultInstance(),
                        SCBlocks.CLAM.get().asItem().getDefaultInstance()),
                Component.translatable("emi.info.starcatcher.pearls.0"),
                Component.translatable("emi.info.starcatcher.pearls.1")
        );

        //hooks, baits, bobbers
        List<ItemStack> attachments = new ArrayList<>();
        attachments.addAll(BuiltInRegistries.ITEM.getTag(SCTags.HOOKS).get()
                .stream().map(o -> o.value().getDefaultInstance()).toList());

        attachments.addAll(BuiltInRegistries.ITEM.getTag(SCTags.BOBBERS).get()
                .stream().map(o -> o.value().getDefaultInstance()).toList());

        attachments.addAll(BuiltInRegistries.ITEM.getTag(SCTags.BAITS).get()
                .stream().map(o -> o.value().getDefaultInstance()).toList());

        registration.addItemStackInfo(attachments,
                Component.translatable("emi.info.starcatcher.attachments.0"),
                Component.translatable("emi.info.starcatcher.attachments.1")
        );

        //fine bones info
        registration.addItemStackInfo(SCItems.FISH_BONES.get().getDefaultInstance(),
                Component.translatable("emi.info.starcatcher.fish_bones.0")
        );

        //fine bones info
        registration.addItemStackInfo(SCItems.PEARL_SMITHING_TEMPLATE.get().getDefaultInstance(),
                Component.translatable("emi.info.starcatcher.pearl_template.0")
        );

        //aquarium info
        registration.addItemStackInfo(SCBlocks.AQUARIUM.get().asItem().getDefaultInstance(),
                Component.translatable("emi.info.starcatcher.aquarium.0"),
                Component.translatable("emi.info.starcatcher.aquarium.1")
        );

        //display info
        registration.addItemStackInfo(SCBlocks.DISPLAY.get().asItem().getDefaultInstance(),
                Component.translatable("emi.info.starcatcher.display.0")
        );

        //fisherman's hat
        SCBlocks.HATS.getEntries().forEach(o ->
        {
            registration.addItemStackInfo(o.get().asItem().getDefaultInstance(),
                    Component.translatable("emi.info.starcatcher.hat.0")
            );
        });
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        registration.addRecipeCatalyst(SCItems.ROD.get(), StarcatcherJeiFPRecipe.Recipe.TYPE);
        registration.addRecipeCatalyst(SCBlocks.AQUARIUM.get().asItem(), StarcatcherJeiAquariumRecipe.Recipe.TYPE);
    }

    @Override
    public ResourceLocation getPluginUid()
    {
        return Starcatcher.rl("starcatcher_jei_plugin");
    }

    //removes stacks that are the same item with the same components, keeping the first of each
    //the bonemeal drops list has the same item once per block it can come from (farmland, rich soil), which showed up as duplicates in the info pages
    //compared by their serialized form, the modifier components dont implement equals so parsing the same worm twice gave stacks that werent equal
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
