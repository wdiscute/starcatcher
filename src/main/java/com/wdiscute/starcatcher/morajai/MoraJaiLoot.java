package com.wdiscute.starcatcher.morajai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public record MoraJaiLoot(MoraJai.Difficulty difficulty, List<Pool> pools)
{
    public static final ResourceLocation EXTRAS = Starcatcher.rl("gameplay/mora_jai_box/extras");

    public record Entry(MaybeStack stack, int minCount, int maxCount, float chance, boolean enchanted)
    {
        public static final StreamCodec<Entry> STREAM_CODEC = StreamCodec.composite(
                MaybeStack.STREAM_CODEC, Entry::stack,
                ByteBufCodecs.VAR_INT, Entry::minCount,
                ByteBufCodecs.VAR_INT, Entry::maxCount,
                ByteBufCodecs.FLOAT, Entry::chance,
                ByteBufCodecs.BOOL, Entry::enchanted,
                Entry::new
        );
    }

    public record Pool(int minRolls, int maxRolls, List<Entry> entries)
    {
        public static final StreamCodec<Pool> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Pool::minRolls,
                ByteBufCodecs.VAR_INT, Pool::maxRolls,
                Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), Pool::entries,
                Pool::new
        );
    }

    public static final StreamCodec<MoraJaiLoot> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.map(o -> MoraJai.Difficulty.values()[o], MoraJai.Difficulty::ordinal), MoraJaiLoot::difficulty,
            Pool.STREAM_CODEC.apply(ByteBufCodecs.list()), MoraJaiLoot::pools,
            MoraJaiLoot::new
    );

    //loot of the server the player is on
    public static List<MoraJaiLoot> clientLoot = List.of();

    //reads the loot table of each difficulty
    public static List<MoraJaiLoot> getAll(MinecraftServer server)
    {
        List<MoraJaiLoot> list = new ArrayList<>();

        for (MoraJai.Difficulty difficulty : MoraJai.Difficulty.values())
        {
            int rolls = SCConfig.MORA_JAI_LOOT_ROLLS.get(difficulty);

            //modded loot can throw when encoding
            try
            {
                List<Pool> pools = getPools(server, difficulty.lootTable, rolls, rolls);
                pools.addAll(getPools(server, EXTRAS, difficulty.minExtraRolls(), difficulty.maxExtraRolls()));
                if (!pools.isEmpty())
                    list.add(new MoraJaiLoot(difficulty, pools));
            } catch (Exception e)
            {
                Starcatcher.LOGGER.warn("Couldn't read {} for JEI", difficulty.lootTable, e);
            }
        }

        return list;
    }

    private static List<Pool> getPools(MinecraftServer server, ResourceLocation id, int min, int max) throws CommandSyntaxException
    {
        List<Pool> pools = new ArrayList<>();
        if (max == 0) return pools;

        LootTable loot = server.getLootData().getLootTable(id);
        JsonObject table = LootDataType.TABLE.parser().toJsonTree(loot).getAsJsonObject();
        if (!table.has("pools")) return pools;

        for (JsonElement element : table.getAsJsonArray("pools"))
        {
            JsonObject pool = element.getAsJsonObject();
            if (!pool.has("entries")) continue;

            Utils.Duo<Integer, Integer> rolls = getRange(pool.get("rolls"));
            JsonArray array = expandTags(pool.getAsJsonArray("entries"));

            //pool that never rolls
            if (rolls.second() == 0) continue;

            long total = 0;
            for (JsonElement entry : array)
                total += getWeight(entry.getAsJsonObject());

            List<Entry> entries = new ArrayList<>();
            for (JsonElement entry : array)
            {
                JsonObject json = entry.getAsJsonObject();
                if (getWeight(json) == 0) continue;
                if (!getString(json, "type").equals("minecraft:item")) continue;

                Entry item = getEntry(json, getChance((float) getWeight(json) / total, rolls, min, max));
                if (!item.stack().isEmpty())
                    entries.add(item);
            }

            //most likely first
            entries.sort(Comparator.comparing(Entry::chance).reversed());

            if (!entries.isEmpty())
                pools.add(new Pool(rolls.first() * min, rolls.second() * max, entries));
        }

        return pools;
    }

    //one weighted entry per item in expanded tags
    private static JsonArray expandTags(JsonArray entries)
    {
        JsonArray list = new JsonArray();
        for (JsonElement element : entries)
        {
            JsonObject entry = element.getAsJsonObject();
            if (getString(entry, "type").equals("minecraft:tag") && entry.has("expand") && entry.get("expand").getAsBoolean())
            {
                ResourceLocation id = new ResourceLocation(getString(entry, "name"));
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.create(id)))
                {
                    JsonObject item = entry.deepCopy();
                    item.addProperty("type", "minecraft:item");
                    item.addProperty("name", BuiltInRegistries.ITEM.getKey(holder.value()).toString());
                    list.add(item);
                }
            }
            else
                list.add(entry);
        }
        return list;
    }

    //tide crate loot on first open
    static MaybeStack reward(ItemStack stack)
    {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id.getNamespace().equals("tide"))
        {
            String table = switch (id.getPath())
            {
                case "wooden_crate" -> "tide:chests/crates/surface_freshwater";
                case "obsidian_crate" -> "tide:chests/crates/nether";
                case "purpur_crate" -> "tide:chests/crates/end";
                default -> null;
            };

            if (table != null)
            {
                CompoundTag tag = stack.getOrCreateTagElement("BlockEntityTag");
                if (!tag.contains("LootTable") && !tag.contains("Items"))
                    tag.putString("LootTable", table);
            }
        }

        return new MaybeStack(stack);
    }

    private static Entry getEntry(JsonObject json, float chance) throws CommandSyntaxException
    {
        ItemStack stack = new MaybeStack(new ResourceLocation(getString(json, "name"))).toStack();
        Utils.Duo<Integer, Integer> count = new Utils.Duo<>(1, 1);
        boolean enchanted = false;

        for (JsonObject function : getFunctions(json.get("functions")))
        {
            String type = getString(function, "function");

            if (type.equals("minecraft:set_count"))
                count = getRange(function.get("count"));

            if (type.equals("minecraft:enchant_with_levels") || type.equals("minecraft:enchant_randomly"))
                enchanted = true;

            //golden worms
            if (type.equals("minecraft:set_nbt") && !stack.isEmpty())
                stack.getOrCreateTag().merge(TagParser.parseTag(getString(function, "tag")));
        }

        if (enchanted && stack.is(Items.BOOK))
            stack = new ItemStack(Items.ENCHANTED_BOOK);
        else if (enchanted && !stack.isEmpty())
        {
            //empty enchantment for the glint
            ListTag enchantments = new ListTag();
            enchantments.add(new CompoundTag());
            stack.getOrCreateTag().put("Enchantments", enchantments);
        }

        return new Entry(reward(stack), count.first(), Math.max(1, count.second()), chance, enchanted);
    }

    //one function or a list of them
    private static List<JsonObject> getFunctions(JsonElement json)
    {
        List<JsonObject> functions = new ArrayList<>();
        if (json == null) return functions;

        if (json.isJsonObject())
            functions.add(json.getAsJsonObject());

        if (json.isJsonArray())
            for (JsonElement element : json.getAsJsonArray())
                functions.addAll(getFunctions(element));

        return functions;
    }

    private static boolean isNumber(JsonElement json)
    {
        return json instanceof JsonPrimitive primitive && primitive.isNumber();
    }

    private static String getString(JsonObject json, String key)
    {
        return json.get(key) instanceof JsonPrimitive primitive ? primitive.getAsString() : "";
    }

    private static int getWeight(JsonObject entry)
    {
        return isNumber(entry.get("weight")) ? Math.max(0, entry.get("weight").getAsInt()) : 1;
    }

    //a number, or an object with min and max, 1 for anything else
    private static Utils.Duo<Integer, Integer> getRange(JsonElement json)
    {
        if (isNumber(json))
        {
            int value = Mth.clamp(json.getAsInt(), 0, 9999);
            return new Utils.Duo<>(value, value);
        }

        if (!(json instanceof JsonObject object)) return new Utils.Duo<>(1, 1);
        if (object.has("value")) return getRange(object.get("value"));
        if (!object.has("min")) return new Utils.Duo<>(1, 1);
        if (!object.has("max")) return new Utils.Duo<>(1, 1);

        int min = getRange(object.get("min")).first();
        int max = getRange(object.get("max")).second();
        return new Utils.Duo<>(min, Math.max(min, max));
    }

    //chance of getting it at least once, averaged over the possible rolls
    private static float getChance(float chancePerRoll, Utils.Duo<Integer, Integer> rolls, int min, int max)
    {
        float chance = 0;
        for (int i = rolls.first(); i <= rolls.second(); i++)
            chance += 1 - (float) Math.pow(1 - chancePerRoll, i);

        chance /= rolls.second() - rolls.first() + 1;

        double total = 0;
        for (int i = min; i <= max; i++)
            total += 1 - Math.pow(1 - chance, i);
        return (float) (total / (max - min + 1));
    }
}
