package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.recipe.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.function.Supplier;

public interface SCRecipes
{
    DeferredRegisterTyped<RecipeSerializer<?>> REGISTRY =
            DeferredRegisterTyped.create(Registries.RECIPE_SERIALIZER, Starcatcher.MOD_ID);

     Supplier<RecipeSerializer<StarcatcherRodRecipe>> FISHING_ROD_SMITHING =
            REGISTRY.register("starcatcher_rod_smithing_recipe", StarcatcherRodRecipe.Serializer::new);

     Supplier<RecipeSerializer<BottledLetterRecipe>> BOTTLED_LETTER =
            REGISTRY.register("bottled_letter", BottledLetterRecipe.Serializer::new);

    Supplier<RecipeSerializer<TargetedBaitRecipe>> TARGETED_BAIT =
            REGISTRY.register("targeted_bait", TargetedBaitRecipe.Serializer::new);

    Supplier<RecipeSerializer<TackleBoxBoatRecipe>> TACKLE_BOX_BOAT =
            REGISTRY.register("tackle_box_boat", TackleBoxBoatRecipe.Serializer::new);

    Supplier<RecipeSerializer<TackleBoxDyeRecipe>> TACKLE_BOX_DYE =
            REGISTRY.register("tackle_box_dye", TackleBoxDyeRecipe.Serializer::new);

    Supplier<RecipeSerializer<StarcatcherRodCraftingRecipe>> ROD_CRAFTING =
            REGISTRY.register("rod_crafting", StarcatcherRodCraftingRecipe.Serializer::new);

    Supplier<RecipeSerializer<StarcatcherRodShapelessRecipe>> ROD_SHAPELESS =
            REGISTRY.register("rod_shapeless", StarcatcherRodShapelessRecipe.Serializer::new);

    Supplier<RecipeSerializer<WormRecipe>> WORM =
            REGISTRY.register("worm", WormRecipe.Serializer::new);

    Supplier<RecipeSerializer<WaterBottleRecipe>> WATER_BOTTLE =
            REGISTRY.register("water_bottle", WaterBottleRecipe.Serializer::new);

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
