package com.wdiscute.starcatcher.fish;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.SCItems;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record Treasure
        (
                List<WeightedLootTable> lootTables,
                List<WeightedStack> stacks,
                List<Ingredient> blacklist
        )
{
    public static final Treasure EMPTY = new Treasure(List.of(), List.of(), List.of());
    public static final Treasure VANILLA_FISHING_LOOT_TABLE = Treasure.lootTable(List.of(BuiltInLootTables.FISHING_TREASURE.location()), Items.FISHING_ROD);
    public static final Treasure EXAMPLE_TREASURE =
            new Treasure(
                    List.of(
                            new WeightedLootTable(BuiltInLootTables.FISHING.location(), 20),
                            new WeightedLootTable(BuiltInLootTables.ANCIENT_CITY.location(), 1)
                    ),
                    List.of(
                            new WeightedStack(new MaybeStack(Items.DIAMOND), 2),
                            new WeightedStack(new MaybeStack(Items.GOLD_BLOCK), 15),
                            new WeightedStack(new MaybeStack(Items.DEEPSLATE_EMERALD_ORE), 7)
                    ),
                    List.of(Ingredient.of(Items.FISHING_ROD)
                    ));


    public static final Treasure AZURE_CRYSTAL_SKIN_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.AZURE_CRYSTAL_SKIN_SMITHING_TEMPLATE.toStack()));
    public static final Treasure KIMBE_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.KIMBE_SMITHING_TEMPLATE.toStack()));
    public static final Treasure COLORFUL_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.COLORFUL_SMITHING_TEMPLATE.toStack()));
    public static final Treasure CLEAR_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.CLEAR_SMITHING_TEMPLATE.toStack()));
    public static final Treasure KING_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.KING_SMITHING_TEMPLATE.toStack()));
    public static final Treasure ICEBORN_SKIN_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.ICEBORN_SKIN_SMITHING_TEMPLATE.toStack()));
    public static final Treasure SKY_SKIN_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.SKY_SKIN_SMITHING_TEMPLATE.toStack()));
    public static final Treasure SHARK_SKIN_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.SHARKTOOTH_SKIN_SMITHING_TEMPLATE.toStack()));
    public static final Treasure LUSH_SKIN_SMITHING_TEMPLATE = Treasure.specificItem(MoraJaiItem.withTreasure(SCItems.LUSH_GLOWBERRY_SKIN_SMITHING_TEMPLATE.toStack()));

    public static final Codec<Treasure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            WeightedLootTable.CODEC.listOf().optionalFieldOf("loot_tables", List.of()).forGetter(Treasure::lootTables),
            WeightedStack.CODEC.listOf().optionalFieldOf("stacks", List.of()).forGetter(Treasure::stacks),
            Ingredient.CODEC.listOf().optionalFieldOf("blacklist", List.of()).forGetter(Treasure::blacklist)
    ).apply(instance, Treasure::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Treasure> STREAM_CODEC = StreamCodec.composite(
            WeightedLootTable.STREAM_CODEC.apply(ByteBufCodecs.list()), Treasure::lootTables,
            WeightedStack.STREAM_CODEC.apply(ByteBufCodecs.list()), Treasure::stacks,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), Treasure::blacklist,
            Treasure::new
    );

    //loot table of a rarity
    public static ResourceKey<LootTable> getRarityLootTable(Rarity rarity)
    {
        return ResourceKey.create(Registries.LOOT_TABLE, Starcatcher.rl("gameplay/treasure/" + rarity.getSerializedName()));
    }

    public static boolean isRarityLootTable(ResourceLocation rl)
    {
        if (rl == null) return false;
        if (!rl.getNamespace().equals(Starcatcher.MOD_ID)) return false;
        return rl.getPath().startsWith("gameplay/treasure/");
    }

    public static Treasure rarityTreasure(Rarity rarity)
    {
        return new Treasure(
                List.of(new WeightedLootTable(getRarityLootTable(rarity).location(), 95)),
                List.of(new WeightedStack(new MaybeStack(SCItems.MORA_JAI_BOX), 5)),
                List.of(Ingredient.of(Items.FISHING_ROD)));
    }

    public static Treasure lootTable(List<ResourceLocation> lootTables, Item... blacklist)
    {
        return new Treasure(lootTables.stream().map(o -> new WeightedLootTable(o, 1))
                .toList(), List.of(), Arrays.stream(blacklist).map(Ingredient::of).toList());
    }

    public static Treasure specificItem(ItemStack itemStack)
    {
        return new Treasure(List.of(), List.of(new WeightedStack(new MaybeStack(itemStack), 1)), List.of());
    }

    private record PoolEntry(ResourceLocation lootTable, ItemStack stack, long weight)
    {
    }

    private boolean isBlacklisted(ItemStack stack)
    {
        return blacklist.stream().anyMatch(ingredient -> ingredient.test(stack));
    }

    public ItemStack unpack(ServerPlayer player, List<AbstractCatchModifier> modifiers)
    {
        RandomSource r = player.getRandom();

        List<PoolEntry> pool = new ArrayList<>();

        for (WeightedLootTable chancedTable : this.lootTables)
        {
            if (chancedTable.weight() > 0)
                pool.add(new PoolEntry(chancedTable.resourceLocation(), null, chancedTable.weight()));
        }

        modifiers.forEach(o -> o.addToTreasureWeightedList().forEach(stack ->
        {
            if (!stack.isEmpty() && !isBlacklisted(stack))
                pool.add(new PoolEntry(null, stack, 1));
        }));

        for (WeightedStack weightedStack : this.stacks)
        {
            MaybeStack maybeStack = weightedStack.stack();
            if (weightedStack.weight() <= 0 || maybeStack.isEmpty()) continue;

            ItemStack stack = maybeStack.toStack();
            if (!isBlacklisted(stack))
                pool.add(new PoolEntry(null, stack, weightedStack.weight()));
        }

        while (!pool.isEmpty())
        {
            long total = 0;
            for (PoolEntry entry : pool) total += entry.weight();

            long roll = Math.floorMod(r.nextLong(), total);
            PoolEntry picked = pool.getLast();
            for (PoolEntry entry : pool)
            {
                if (roll < entry.weight())
                {
                    picked = entry;
                    break;
                }
                roll -= entry.weight();
            }

            if (picked.stack() != null)
                return picked.stack().copy();

            ItemStack fromTable = unpackLootTable(player, picked.lootTable(), blacklist);
            if (!fromTable.isEmpty())
                return fromTable;

            pool.remove(picked);
        }

        return ItemStack.EMPTY;
    }

    private static boolean isRod(ItemStack stack)
    {
        return stack.is(SCTags.RODS) || stack.is(Tags.Items.RODS);
    }

    private static ItemStack heldRod(ServerPlayer player)
    {
        if (isRod(player.getMainHandItem())) return player.getMainHandItem();
        if (isRod(player.getOffhandItem())) return player.getOffhandItem();
        return player.getMainHandItem();
    }

    private ItemStack unpackLootTable(ServerPlayer player, ResourceLocation rl, List<Ingredient> blacklist)
    {
        LootParams lootparams = new LootParams.Builder((ServerLevel) player.level())
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.TOOL, heldRod(player))
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.FISHING);

        LootTable table = player.level().getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, rl)
        );

        for (int i = 0; i < 100; i++)
        {
            List<ItemStack> randomItems = table.getRandomItems(lootparams).stream().filter(o -> !o.isEmpty()).toList();
            List<ItemStack> validItems = randomItems.stream()
                    .filter(stack -> blacklist.stream().noneMatch(ingredient -> ingredient.test(stack)))
                    .toList();
            if (validItems.isEmpty()) continue;
            return validItems.get(player.getRandom().nextInt(validItems.size()));
        }

        return ItemStack.EMPTY;
    }
}
