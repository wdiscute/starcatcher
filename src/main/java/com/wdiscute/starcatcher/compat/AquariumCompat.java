package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.blocks.aquarium.Decoration;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

//shared by the jei and emi aquarium recipes
public class AquariumCompat
{
    //everything that can be placed in the aquarium, grouped by type (see AbstractInteraction.getTypeName)
    public static Map<String, List<ItemStack>> getPlaceables()
    {
        Map<String, List<ItemStack>> types = new TreeMap<>();

        BuiltInRegistries.ITEM.listElements().forEach(holder ->
        {
            Decoration decoration = holder.getData(SCDataMaps.AQUARIUM_DECORATION);
            if (decoration != null)
                types.computeIfAbsent(decoration.type().getTypeName(), k -> new ArrayList<>()).add(holder.value().getDefaultInstance());

            if (holder.getData(SCDataMaps.AQUARIUM_GROUND) != null)
                types.computeIfAbsent("ground", k -> new ArrayList<>()).add(holder.value().getDefaultInstance());
        });

        return types;
    }
}
