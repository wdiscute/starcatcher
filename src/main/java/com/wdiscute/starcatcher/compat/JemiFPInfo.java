package com.wdiscute.starcatcher.compat;

import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Treasure;
import com.wdiscute.starcatcher.fish.WeightedLootTable;
import com.wdiscute.starcatcher.fish.WeightedStack;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record JemiFPInfo(List<Component> treasureTooltip, List<ItemStack> treasureStacks, List<ItemStack> boxes)
{
    public static JemiFPInfo of(FishProperties fp)
    {
        List<Component> treasureTooltip = new ArrayList<>();

        Treasure treasure = FishApi.getTreasureData(Minecraft.getInstance().level, fp);
        if (treasure == null) treasure = Treasure.EMPTY;

        List<WeightedLootTable> lts = new ArrayList<>(treasure.lootTables());
        lts.sort(Comparator.comparingInt(WeightedLootTable::weight));
        lts = lts.reversed();

        if (!lts.isEmpty())
        {
            treasureTooltip.add(Component.translatable("emi.starcatcher.fp.loot_tables").withStyle(ChatFormatting.BOLD)
                    .append(Component.translatable("emi.starcatcher.fp.weight").withStyle(Style.EMPTY.withBold(false)).withStyle(ChatFormatting.DARK_GRAY)));
            for (WeightedLootTable lootTable : lts)
            {
                treasureTooltip.add(Component.literal(lootTable.weight() + " - " + lootTable.resourceLocation().getNamespace() + ":" + lootTable.resourceLocation().getPath()));
            }
        }

        List<WeightedStack> stks = new ArrayList<>(treasure.stacks());
        stks.sort(Comparator.comparingInt(WeightedStack::weight));
        stks = stks.reversed();

        List<ItemStack> stacks = new ArrayList<>();
        List<ItemStack> boxes = new ArrayList<>();

        //treasure item for loot tables
        if (!lts.isEmpty())
            stacks.add(SCItems.TREASURE.toStack());

        ItemStack fish = fp.catchInfo().fish().toStack();
        if (isBoxed(fish))
            boxes.add(fish);

        if (!stks.isEmpty())
        {
            if (!treasureTooltip.isEmpty())
                treasureTooltip.add(Component.literal(""));

            treasureTooltip.add(Component.translatable("emi.starcatcher.fp.individual_items").withStyle(ChatFormatting.BOLD)
                    .append(Component.translatable("emi.starcatcher.fp.weight").withStyle(Style.EMPTY.withBold(false)).withStyle(ChatFormatting.DARK_GRAY)));
            for (WeightedStack weightedStack : stks)
            {
                ItemStack stack = weightedStack.stack().toStack();
                MutableComponent line = Component.literal(weightedStack.weight() + " - ").append(stack.getHoverName());
                if (isBoxed(stack))
                {
                    line.append(" (").append(MoraJaiItem.getTreasure(stack).getHoverName()).append(")");
                    boxes.add(stack);
                }

                treasureTooltip.add(line);
                stacks.add(MoraJaiItem.getTreasure(stack));
            }
        }

        if (!treasure.blacklist().isEmpty())
        {
            if (!treasureTooltip.isEmpty())
                treasureTooltip.add(Component.literal(""));

            treasureTooltip.add(Component.translatable("emi.starcatcher.fp.blacklisted_items").withStyle(ChatFormatting.BOLD));
            for (Ingredient ing : treasure.blacklist())
            {
                HolderSet<Item> items = ing.getValues();
                for (Holder<Item> item : items)
                {
                    treasureTooltip.add(item.value().getName(item.value().getDefaultInstance()));
                }
            }
        }

        //treasure item if there's only blacklisted items
        if (stacks.isEmpty() && !treasureTooltip.isEmpty())
            stacks.add(SCItems.TREASURE.toStack());

        return new JemiFPInfo(treasureTooltip, stacks, boxes);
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
