package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.function.BiConsumer;

public class DGSCChestLootTableProvider implements LootTableSubProvider
{
    public static final ResourceKey<LootTable> SHIPWRECK_HATS = ResourceKey.create(Registries.LOOT_TABLE, Starcatcher.rl("chests/shipwreck_hats"));

    HolderLookup.Provider registries;

    public DGSCChestLootTableProvider(HolderLookup.Provider registries)
    {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output)
    {
        //random hat, half of the time
        output.accept(SHIPWRECK_HATS, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(0.5f))
                .add(TagEntry.expandTag(SCTags.HATS))));

        //easy mora jai box
        output.accept(MoraJai.Difficulty.EASY.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(12).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(12).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8))))
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(3))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(3))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(12).apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(20, 30)))))
                .withPool(extras(ConstantValue.exactly(1))));

        //medium mora jai box
        output.accept(MoraJai.Difficulty.MEDIUM.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(12).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                        .add(LootItem.lootTableItem(Items.EMERALD).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(8, 14))))
                        .add(LootItem.lootTableItem(Items.GOLDEN_APPLE).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(5))
                        .add(LootItem.lootTableItem(Items.SHULKER_SHELL).setWeight(5).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.TOTEM_OF_UNDYING).setWeight(4))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(2))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(12).apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(30, 39))))
                        .add(LootItem.lootTableItem(Items.TRIDENT).setWeight(4).apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(30, 39)))))
                .withPool(extras(UniformGenerator.between(1, 2))));

        //hard mora jai box
        output.accept(MoraJai.Difficulty.HARD.lootTable, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIAMOND).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(6, 10))))
                        .add(LootItem.lootTableItem(SCItems.LEGENDARY_BAIT).setWeight(6).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 6))))
                        .add(LootItem.lootTableItem(Items.NETHERITE_SCRAP).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.HEART_OF_THE_SEA).setWeight(6))
                        .add(LootItem.lootTableItem(Items.SHULKER_SHELL).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.TOTEM_OF_UNDYING).setWeight(8))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(6))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(10).apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(40, 50))))
                        .add(LootItem.lootTableItem(Items.TRIDENT).setWeight(6).apply(EnchantWithLevelsFunction.enchantWithLevels(registries, UniformGenerator.between(40, 50)))))
                .withPool(extras(UniformGenerator.between(2, 3))));
    }

    //smaller prizes for every mora jai box
    private static LootPool.Builder extras(NumberProvider rolls)
    {
        return LootPool.lootPool().setRolls(rolls)
                .add(LootItem.lootTableItem(Items.EXPERIENCE_BOTTLE).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.ALMIGHTY_WORM).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8))))
                .add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8))))
                .add(LootItem.lootTableItem(SCItems.SEEKING_WORM).setWeight(6).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                .add(LootItem.lootTableItem(SCItems.METEOROLOGICAL_BAIT).setWeight(6).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                .add(LootItem.lootTableItem(Items.NAUTILUS_SHELL).setWeight(6).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))));
    }
}
