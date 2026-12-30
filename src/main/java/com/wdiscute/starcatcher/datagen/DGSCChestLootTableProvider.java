package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.ExtraGoldenChanceModifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.NewGoldenIncreaseModifier;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.List;

public class DGSCChestLootTableProvider implements LootTableSubProvider
{
    public static final ResourceKey<LootTable> SHIPWRECK_HATS = ResourceKey.create(Registries.LOOT_TABLE, Starcatcher.rl("chests/shipwreck_hats"));

    LootTableSubProvider.Context output;
    HolderGetter<Item> items;
    HolderGetter<Enchantment> enchantments;

    public DGSCChestLootTableProvider(LootTableSubProvider.Context output)
    {
        this.output = output;
        this.items = output.lookup(Registries.ITEM);
        this.enchantments = output.lookup(Registries.ENCHANTMENT);
    }

    @Override
    public void run()
    {
        //random hat, half of the time
        output.accept(SHIPWRECK_HATS, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .when(LootItemRandomChanceCondition.randomChance(0.5f))
                .add(TagEntry.expandTag(items.getOrThrow(SCTags.HATS)))));

        //easy mora jai box
        output.accept(MoraJai.Difficulty.EASY.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                        .add(TagEntry.expandTag(items.getOrThrow(SCTags.MORA_JAI_EASY)).setWeight(4))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(12).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(12).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(3))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(3))
                        .add(goldenWorm(SCItems.WORM, 2, 4))
                        .add(LootItem.lootTableItem(SCItems.PEARL).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.NAME_TAG).setWeight(10))
                        .add(LootItem.lootTableItem(Items.GOLDEN_CARROT).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(6, 12))))
                        .add(LootItem.lootTableItem(Items.SPONGE).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE).setWeight(4))
                        .add(LootItem.lootTableItem(Items.ECHO_SHARD).setWeight(4))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(12).apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.between(20, 30))))));

        //medium mora jai box
        output.accept(MoraJai.Difficulty.MEDIUM.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                        .add(TagEntry.expandTag(items.getOrThrow(SCTags.MORA_JAI_MEDIUM)).setWeight(4))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(12).apply(SetItemCountFunction.setCount(ContextIntProviders.between(3, 6))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(8, 14))))
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(5))
                        .add(LootItem.lootTableItem(Items.SHULKER_SHELL).setWeight(5).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.TOTEM_OF_UNDYING).setWeight(4))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(2))
                        .add(LootItem.lootTableItem(Items.ECHO_SHARD).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))))
                        .add(goldenWorm(SCItems.ALMIGHTY_WORM, 2, 4))
                        .add(LootItem.lootTableItem(Items.TRIAL_KEY).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE).setWeight(5))
                        .add(LootItem.lootTableItem(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE).setWeight(4))
                        .add(LootItem.lootTableItem(Items.SNIFFER_EGG).setWeight(3))
                        .add(LootItem.lootTableItem(Items.RECOVERY_COMPASS).setWeight(3))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(12).apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.between(30, 39))))
                        .add(LootItem.lootTableItem(Items.TRIDENT).setWeight(4).apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.between(30, 39))))));

        //hard mora jai box
        output.accept(MoraJai.Difficulty.HARD.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                        .add(TagEntry.expandTag(items.getOrThrow(SCTags.MORA_JAI_HARD)).setWeight(4))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(6, 10))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 6))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(6))
                        .add(LootItem.lootTableItem(Items.SHULKER_SHELL).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.TOTEM_OF_UNDYING).setWeight(8))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(6))
                        .add(goldenWorm(SCItems.SEEKING_WORM, 2, 4))
                        .add(LootItem.lootTableItem(Items.NETHERITE_INGOT).setWeight(6))
                        .add(LootItem.lootTableItem(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE).setWeight(6))
                        .add(LootItem.lootTableItem(Items.HEAVY_CORE).setWeight(4))
                        .add(LootItem.lootTableItem(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE).setWeight(2))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(10).apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.between(40, 50))))
                        .add(LootItem.lootTableItem(Items.TRIDENT).setWeight(6).apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.between(40, 50))))));

        output.accept(MoraJaiLoot.EXTRAS, LootTable.lootTable().withPool(extras()));
    }

    //smaller prizes for every mora jai box
    private static LootPool.Builder extras()
    {
        return LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.ALMIGHTY_WORM).setWeight(10).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(6, 12))))
                .add(LootItem.lootTableItem(Items.PRISMARINE_CRYSTALS).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(Items.WIND_CHARGE).setWeight(8).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.SEEKING_WORM).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                .add(LootItem.lootTableItem(SCItems.METEOROLOGICAL_BAIT).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 4))))
                .add(LootItem.lootTableItem(Items.NAUTILUS_SHELL).setWeight(6).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2))))
                .add(LootItem.lootTableItem(SCItems.LUSH_BAIT).setWeight(1).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.CHERRY_BAIT).setWeight(1).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.MURKWATER_BAIT).setWeight(1).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.SCULK_BAIT).setWeight(1).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.DRIPSTONE_BAIT).setWeight(1).apply(SetItemCountFunction.setCount(ContextIntProviders.between(4, 8))));
    }

    //same as the golden worms from farmland
    private static UniformContainerBase.Builder<?> goldenWorm(ItemLike worm, int min, int max)
    {
        return LootItem.lootTableItem(worm).setWeight(8)
                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)))
                .apply(SetComponentsFunction.setComponent(SCDataComponents.CAUGHT_FISH_INFO.get(), CaughtFishInfo.GOLDEN))
                .apply(SetComponentsFunction.setComponent(SCDataComponents.MODIFIERS.get(), List.of(new ExtraGoldenChanceModifier(0.1f, false, ""), new NewGoldenIncreaseModifier(5, ""))));
    }
}
