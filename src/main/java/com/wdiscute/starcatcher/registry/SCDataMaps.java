package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Treasure;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.starcatcher.sky.StarData;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import java.util.List;

public interface SCDataMaps
{
    DataMapType<Item, Decoration> AQUARIUM_DECORATION = DataMapType.builder(
            Starcatcher.rl("aquarium_decoration"), Registries.ITEM, Decoration.CODEC)
            .synced(Decoration.CODEC, true).build();

    DataMapType<Item, Identifier> AQUARIUM_GROUND = DataMapType.builder(
                    Starcatcher.rl("aquarium_ground"), Registries.ITEM, Identifier.CODEC)
            .synced(Identifier.CODEC, true).build();

    DataMapType<Item, List<Modifier>> ITEM_MODIFIERS = DataMapType.builder(
            Starcatcher.rl("modifiers"), Registries.ITEM, Modifier.CODEC.listOf()
    ).synced(Modifier.CODEC.listOf(), true).build();

    DataMapType<MobEffect, List<Modifier>> EFFECT_MODIFIERS = DataMapType.builder(
            Starcatcher.rl("modifiers"), Registries.MOB_EFFECT, Modifier.CODEC.listOf()
    ).synced(Modifier.CODEC.listOf(), true).build();

    DataMapType<Enchantment, List<Modifier>> ENCHANTMENT_MODIFIERS = DataMapType.builder(
            Starcatcher.rl("modifiers"), Registries.ENCHANTMENT, Modifier.CODEC.listOf()
    ).synced(Modifier.CODEC.listOf(), true).build();

    DataMapType<Item, AbstractTackleSkin> TACKLE_SKIN = DataMapType.builder(
            Starcatcher.rl("tackle_skin"), Registries.ITEM, Starcatcher.TACKLE_SKIN_REGISTRY.byNameCodec()
    ).synced(Starcatcher.TACKLE_SKIN_REGISTRY.byNameCodec(), true).build();

    DataMapType<FishProperties, Treasure> TREASURE = DataMapType.builder(
            Starcatcher.rl("treasures"), Starcatcher.FISH_REGISTRY_KEY, Treasure.CODEC
    ).synced(Treasure.CODEC, true).build();

    DataMapType<FishProperties, StarData> STAR = DataMapType.builder(
            Starcatcher.rl("star"), Starcatcher.FISH_REGISTRY_KEY, StarData.CODEC
    ).synced(StarData.CODEC, true).build();

    DataMapType<DimensionType, Identifier> MESSAGE_BACKGROUND = DataMapType.builder(
            Starcatcher.rl("message_background"), Registries.DIMENSION_TYPE, Identifier.CODEC
    ).build();

    static <T> T getOrDefault(ItemStack stack, DataMapType<Item, T> dataMap, T d)
    {
        T data = stack.getItem().builtInRegistryHolder().getData(dataMap);
        if (data == null) return d;
        return data;
    }

}
