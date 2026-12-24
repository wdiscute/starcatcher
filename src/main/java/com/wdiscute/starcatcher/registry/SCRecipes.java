package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.recipe.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface SCRecipes
{
    DeferredRegister<RecipeSerializer<?>> REGISTRY =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Starcatcher.MOD_ID);

     Supplier<RecipeSerializer<StarcatcherRodRecipe>> FISHING_ROD_SMITHING =
            REGISTRY.register("starcatcher_rod_smithing_recipe", () -> StarcatcherRodRecipe.SERIALIZER);

     Supplier<RecipeSerializer<BottledLetterRecipe>> BOTTLED_LETTER =
            REGISTRY.register("bottled_letter", () -> BottledLetterRecipe.SERIALIZER);

    Supplier<RecipeSerializer<TargetedBaitRecipe>> TARGETED_BAIT =
            REGISTRY.register("targeted_bait", () -> TargetedBaitRecipe.SERIALIZER);

    Supplier<RecipeSerializer<TackleBoxBoatRecipe>> TACKLE_BOX_BOAT =
            REGISTRY.register("tackle_box_boat", () -> TackleBoxBoatRecipe.SERIALIZER);

    Supplier<RecipeSerializer<TackleBoxDyeRecipe>> TACKLE_BOX_DYE =
            REGISTRY.register("tackle_box_dye", () -> TackleBoxDyeRecipe.SERIALIZER);

    Supplier<RecipeSerializer<StarcatcherRodCraftingRecipe>> ROD_CRAFTING =
            REGISTRY.register("rod_crafting", () -> StarcatcherRodCraftingRecipe.SERIALIZER);

    Supplier<RecipeSerializer<StarcatcherRodShapelessRecipe>> ROD_SHAPELESS =
            REGISTRY.register("rod_shapeless", () -> StarcatcherRodShapelessRecipe.SERIALIZER);

    Supplier<RecipeSerializer<WormRecipe>> WORM =
            REGISTRY.register("worm", () -> WormRecipe.SERIALIZER);

    Supplier<RecipeSerializer<WaterBottleRecipe>> WATER_BOTTLE =
            REGISTRY.register("water_bottle", () -> WaterBottleRecipe.SERIALIZER);

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
