package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Treasure;
import com.wdiscute.starcatcher.fish.WeightedLootTable;
import com.wdiscute.starcatcher.fish.WeightedStack;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.apache.commons.lang3.text.WordUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public record JemiFPInfo(TreasureTooltipRenderer.TreasureTooltip treasureTooltip, List<ItemStack> treasureStacks, List<ItemStack> boxes)
{
    public static JemiFPInfo of(FishProperties fp)
    {
        Treasure treasure = FishApi.getTreasureData(Minecraft.getInstance().level, fp);
        if (treasure == null) treasure = Treasure.EMPTY;

        List<ItemStack> stacks = new ArrayList<>();
        List<ItemStack> boxes = new ArrayList<>();

        ItemStack fish = fp.catchInfo().fish().toStack();
        if (isBoxed(fish))
            boxes.add(fish);

        //hides the trash loot table
        List<WeightedLootTable> lts = treasure.lootTables().stream()
                .filter(o -> o.weight() > 0 && !o.resourceLocation().equals(Treasure.getRarityLootTable(Rarity.TRASH).location()))
                .toList();
        List<WeightedStack> stks = treasure.stacks().stream()
                .filter(o -> o.weight() > 0 && !o.stack().isEmpty())
                .toList();

        //remove blacklisted items
        if (!treasure.blacklist().isEmpty())
        {
            List<Ingredient> blacklist = treasure.blacklist();
            stks = stks.stream().filter(o -> blacklist.stream().noneMatch(ing -> ing.test(o.stack().toStack()))).toList();
        }

        //total weight of the pool
        long total = 0;
        for (WeightedLootTable lootTable : lts)
            total += lootTable.weight();
        for (WeightedStack weightedStack : stks)
            total += weightedStack.weight();

        List<TreasureTooltipRenderer.Entry> entries = new ArrayList<>();

        for (WeightedLootTable lootTable : lts)
        {
            entries.add(new TreasureTooltipRenderer.Entry(SCItems.TREASURE.toStack(), ItemStack.EMPTY,
                    getLootTableName(lootTable.resourceLocation()), lootTable.resourceLocation(), (float) lootTable.weight() / total));
        }

        //treasure item for loot tables
        if (!lts.isEmpty())
            stacks.add(SCItems.TREASURE.toStack());

        for (WeightedStack weightedStack : stks)
        {
            ItemStack stack = weightedStack.stack().toStack();
            ItemStack inside = MoraJaiItem.getTreasure(stack);
            ItemStack box = ItemStack.EMPTY;

            //box with an item from a missing mod
            if (inside.isEmpty())
                inside = stack;

            if (isBoxed(stack))
            {
                box = stack;
                boxes.add(stack);
            }

            //name with the rarity color
            Component name = Component.empty().append(inside.getHoverName()).withStyle(inside.getRarity().getStyleModifier());
            entries.add(new TreasureTooltipRenderer.Entry(inside, box, name, null, (float) weightedStack.weight() / total));
            stacks.add(inside);
        }

        //most likely first
        entries.sort(Comparator.comparing(TreasureTooltipRenderer.Entry::chance).reversed());

        List<List<ItemStack>> blacklisted = new ArrayList<>();
        for (Ingredient ing : treasure.blacklist())
        {
            List<ItemStack> items = Arrays.stream(ing.getItems()).filter(o -> !o.isEmpty()).toList();
            if (!items.isEmpty())
                blacklisted.add(items);
        }

        return new JemiFPInfo(new TreasureTooltipRenderer.TreasureTooltip(entries, blacklisted), stacks, boxes);
    }

    //minecraft:chests/ancient_city -> Ancient City
    private static Component getLootTableName(ResourceLocation rl)
    {
        String path = rl.getPath().substring(rl.getPath().lastIndexOf('/') + 1);
        return Component.translatableWithFallback(
                "loot_table." + rl.toLanguageKey().replace('/', '.'),
                WordUtils.capitalizeFully(path.replace('_', ' ')));
    }

    //mora jai box with an item inside
    public static boolean isBoxed(ItemStack stack)
    {
        return SCDataComponents.has(stack, SCDataComponents.MORA_JAI_TREASURE);
    }

    //fish name + each restriction, green or red for where the player is now
    public static List<Component> getRestrictions(FishProperties fp)
    {
        List<Component> restrictions = new ArrayList<>();

        //Aurora
        restrictions.add(fp.getDisplayName());

        //❌ Dimension
        //✅ Biome
        fp.restrictions().stream().filter(AbstractFishRestriction::isEnabled).forEach(o ->
                restrictions.addAll(
                        o.getIndexHover(
                                Minecraft.getInstance().level,
                                fp,
                                Minecraft.getInstance().player,
                                AbstractFishRestriction.Context.JEMI)
                )
        );

        return restrictions;
    }
}
