package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.tackleskin.SCTackleSkins;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public class DGSCDataMapsProvider extends DataMapProvider
{
    protected DGSCDataMapsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider)
    {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider)
    {
        //var currencies = this.builder(SBDataMaps.SELLING_BIN_CURRENCIES);
        //var sellable = this.builder(SBDataMaps.SELLING_BIN_VALUE);
        var compostable = this.builder(NeoForgeDataMaps.COMPOSTABLES);
        var tackleSkin = this.builder(SCDataMaps.TACKLE_SKIN);
        var messages = this.builder(SCDataMaps.MESSAGE_BACKGROUND);

        //messages background
        messages.add(BuiltinDimensionTypes.OVERWORLD, Message.BACKGROUND_OVERWORLD, false);
        messages.add(BuiltinDimensionTypes.NETHER, Message.BACKGROUND_NETHER, false);
        messages.add(BuiltinDimensionTypes.END, Message.BACKGROUND_END, false);

        //aquarium
        DGSCAquarium.addDecorations(this.builder(SCDataMaps.AQUARIUM_DECORATION));
        DGSCAquarium.addGround(this.builder(SCDataMaps.AQUARIUM_GROUND));

        //compostable
        compostable.add(SCTags.WORMS, new Compostable(0.65F, false), false);
        compostable.add(SCTags.BUCKETABLE_FISHES, new Compostable(0.9F, false), false);

        //selling sellable datagen
        //shouldn't be run as the JSONs are manually moved to a
        //built-in datapack instead of hard coded into the mod's resources
        //if (false)
        //{
        //    //selling sellable currencies
        //    currencies.add(Items.EMERALD.builtInRegistryHolder(), 100, false);
        //    currencies.add(Items.EMERALD_BLOCK.builtInRegistryHolder(), 900, false);
//
        //    //selling sellable fishes
        //    Map<ResourceLocation, Float> qualities = Map.of(
        //            ResourceLocation.fromNamespaceAndPath("quality_food", "diamond"), 2f,
        //            ResourceLocation.fromNamespaceAndPath("quality_food", "gold"), 1.5f,
        //            ResourceLocation.fromNamespaceAndPath("quality_food", "iron"), 1.25f
        //    );
//
        //    sellable.add(SCTags.COMMON_FISHES, new SBDataMaps.ItemValue(25, List.of(
        //            new FishProcessor(2, 10f, 10f),
        //            new QualityFoodsProcessor(qualities)
        //    )), false);
//
        //    sellable.add(SCTags.UNCOMMON_FISHES, new SBDataMaps.ItemValue(50, List.of(
        //            new FishProcessor(2, 10f, 10f),
        //            new QualityFoodsProcessor(qualities)
        //    )), false);
//
        //    sellable.add(SCTags.RARE_FISHES, new SBDataMaps.ItemValue(100, List.of(
        //            new FishProcessor(2, 10f, 10f),
        //            new QualityFoodsProcessor(qualities)
        //    )), false);
//
        //    sellable.add(SCTags.EPIC_FISHES, new SBDataMaps.ItemValue(150, List.of(
        //            new FishProcessor(2, 10f, 10f),
        //            new QualityFoodsProcessor(qualities)
        //    )), false);
//
        //    sellable.add(SCTags.LEGENDARY_FISHES, new SBDataMaps.ItemValue(200, List.of(
        //            new FishProcessor(2, 10f, 10f),
        //            new QualityFoodsProcessor(qualities)
        //    )), false);
//
        //    sellable.add(SCItems.PEARL.get().asItem().builtInRegistryHolder(), new SBDataMaps.ItemValue(50, List.of(
        //            new FishProcessor(1, 10f, 1f)
        //    )), false);
        //}

        //modifiers
        DGSCModifiers.addItemModifiers(this.builder(SCDataMaps.ITEM_MODIFIERS));
        DGSCModifiers.addEffectModifiers(this.builder(SCDataMaps.EFFECT_MODIFIERS));
        DGSCModifiers.addEnchantmentModifiers(this.builder(SCDataMaps.ENCHANTMENT_MODIFIERS));

        //tackle skins
        tackleSkin.add(SCItems.PEARL_SMITHING_TEMPLATE, SCTackleSkins.PEARL_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.KING_SMITHING_TEMPLATE, SCTackleSkins.KING_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.COLORFUL_SMITHING_TEMPLATE, SCTackleSkins.COLORFUL_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.CLEAR_SMITHING_TEMPLATE, SCTackleSkins.CLEAR_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.FROG_SMITHING_TEMPLATE, SCTackleSkins.FROG_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.KIMBE_SMITHING_TEMPLATE, SCTackleSkins.KIMBE_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.VALLEY_SMITHING_TEMPLATE, SCTackleSkins.VALLEY_TACKLE_SKIN.get(), false);
        tackleSkin.add(SCItems.SURVIVOR_SMITHING_TEMPLATE, SCTackleSkins.SURVIVOR_TACKLE_SKIN.get(), false);

        //treasures
        DGSCTreasures.addTreasures(this.builder(SCDataMaps.TREASURE));

        //stars
        DGSCConstellations.addStars(this.builder(SCDataMaps.STAR), provider);
    }

    public static TagKey<FishProperties> fp(String s)
    {
        return TagKey.create(Starcatcher.FISH_REGISTRY_KEY, Starcatcher.rl(s));
    }
}
