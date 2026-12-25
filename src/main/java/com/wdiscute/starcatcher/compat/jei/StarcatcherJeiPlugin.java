package com.wdiscute.starcatcher.compat.jei;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.compat.AquariumCompat;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.recipe.StarcatcherRodCraftingRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodRecipe;
import com.wdiscute.starcatcher.recipe.StarcatcherRodShapelessRecipe;
import com.wdiscute.starcatcher.recipe.TackleBoxBoatRecipe;
import com.wdiscute.starcatcher.registry.SCBlocks;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.Utils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.IExtendableSmithingRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.library.plugins.vanilla.anvil.SmithingTransformCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;
import java.util.Map;

@JeiPlugin
public class StarcatcherJeiPlugin implements IModPlugin
{
    public static List<StarcatcherJeiFPRecipe.Recipe> listRecipes = new ArrayList<>();

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration)
    {
        registration.getSmithingCategory().addExtension(StarcatcherRodRecipe.class, new StarcatcherJeiSmithingCategoryExtension());
        registration.getCraftingCategory().addExtension(StarcatcherRodCraftingRecipe.class, new StarcatcherJeiRodCraftingExtension<>());
        registration.getCraftingCategory().addExtension(StarcatcherRodShapelessRecipe.class, new StarcatcherJeiRodCraftingExtension<>());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        listRecipes.clear();

        //add all fps as a recipe to the list
        FishApi.getAllFPs(Minecraft.getInstance().level).forEach(fp -> listRecipes.add(StarcatcherJeiFPRecipe.Recipe.of(fp)));

        //register categories
        registration.addRecipeCategories(new StarcatcherJeiFPRecipe(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new StarcatcherJeiAquariumRecipe(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new StarcatcherJeiMoraJaiRecipe(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        //add fp recipes
        registration.addRecipes(StarcatcherJeiFPRecipe.Recipe.TYPE, listRecipes);

        //aquarium placeables, grouped by type
        registration.addRecipes(StarcatcherJeiAquariumRecipe.Recipe.TYPE,
                AquariumCompat.getPlaceables().entrySet().stream().map(e -> new StarcatcherJeiAquariumRecipe.Recipe(e.getKey(), e.getValue())).toList());

        //mora jai box loot
        registration.addRecipes(StarcatcherJeiMoraJaiRecipe.TYPE, MoraJaiLoot.clientLoot);

        //worms info
        List<ItemStack> worms = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.WORMS).forEach(o -> worms.add(o.value().getDefaultInstance()));
        registration.addItemStackInfo(
                worms,
                Component.translatable("emi.info.starcatcher.worms.0"),
                Component.translatable("emi.info.starcatcher.worms.1")
        );

        //bonemealing block
        List<ItemStack> list = BonemealInteractionEntry.getUniqueStacks(Minecraft.getInstance().level.registryAccess());
        list.add(0, Items.BONE_MEAL.getDefaultInstance());
        list.add(0, Items.FARMLAND.getDefaultInstance());
        registration.addItemStackInfo(list,
                Component.translatable("emi.info.starcatcher.bonemeal_farmland")
        );

        //clams info
        List<ItemStack> clams = new ArrayList<>();
        clams.add(SCItems.PEARL.get().getDefaultInstance());
        clams.add(SCBlocks.CLAM.get().asItem().getDefaultInstance());
        clams.addAll(BuiltInRegistries.ITEM.get(ItemTags.SAND).get()
                .stream().map(o -> o.value().getDefaultInstance()).toList());

        registration.addItemStackInfo(clams,
                Component.translatable("emi.info.starcatcher.pearls.0"),
                Component.translatable("emi.info.starcatcher.pearls.1")
        );

        //hooks, baits, bobbers
        List<ItemStack> attachments = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.HOOKS)
                .forEach(o -> attachments.add(o.value().getDefaultInstance()));

        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.BOBBERS)
                .forEach(o -> attachments.add(o.value().getDefaultInstance()));

        BuiltInRegistries.ITEM.getTagOrEmpty(SCTags.BAITS)
                .forEach(o -> attachments.add(o.value().getDefaultInstance()));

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
        registration.addCraftingStation(StarcatcherJeiFPRecipe.Recipe.TYPE, SCItems.ROD.get());
        //registration.addCraftingStation(StarcatcherJeiSmithingRecipe.Recipe.TYPE, Blocks.SMITHING_TABLE);
        registration.addCraftingStation(StarcatcherJeiAquariumRecipe.Recipe.TYPE, SCBlocks.AQUARIUM.get());
        registration.addCraftingStation(StarcatcherJeiMoraJaiRecipe.TYPE, SCBlocks.MORA_JAI_BOX.get());
    }

    @Override
    public Identifier getPluginUid()
    {
        return Starcatcher.rl("starcatcher_jei_plugin");
    }
}
