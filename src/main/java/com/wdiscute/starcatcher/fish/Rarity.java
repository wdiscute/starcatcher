package com.wdiscute.starcatcher.fish;

import com.mojang.serialization.Codec;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.List;

public enum Rarity implements StringRepresentable
{
    NONE("none", 0, 0),
    TRASH("trash", 0, 0),
    COMMON("common", 4, 1),
    UNCOMMON("uncommon", 8, 2),
    RARE("rare", 12, 3),
    EPIC("epic", 20, 4),
    LEGENDARY("legendary", 50, 5),
    GOLDEN("golden", 0, 0);

    public static final Codec<Rarity> CODEC = StringRepresentable.fromEnum(Rarity::values);
    public static final StreamCodec<FriendlyByteBuf, Rarity> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Rarity.class);
    private final String key;
    private final int xp;
    private final int anglerScore;

    Rarity(String key, int xp, int anglerScore)
    {
        this.key = key;
        this.xp = xp;
        this.anglerScore = anglerScore;
    }

    public String wrapWithRarityMarkdownAsString(String s)
    {
        return "<sc" + getSerializedName() + ">" + s + "</sc" + getSerializedName() + ">";
    }

    public String getSerializedName()
    {
        return this.key;
    }

    public int getXp()
    {
        return xp;
    }

    public int getAnglerScore()
    {
        return anglerScore;
    }

    //rarity names separated by commas, for tooltips
    public static MutableComponent getNames(List<Rarity> rarities)
    {
        MutableComponent list = Component.empty();

        for (int i = 0; i < rarities.size(); i++)
        {
            if (i > 0)
            {
                if (i == rarities.size() - 1)
                    list.append(Component.translatable("tooltip.modifier.starcatcher.allowed_rarities.list_last_separator"));
                else
                    list.append(Component.translatable("tooltip.modifier.starcatcher.allowed_rarities.list_separator"));
            }

            list.append(Component.translatable("tooltip.modifier.starcatcher.rarity." + rarities.get(i).getSerializedName()));
        }

        return list;
    }

    public static boolean isGolden(ItemStack stack)
    {
        if (stack.has(SCDataComponents.CAUGHT_FISH_INFO))
        {
            CaughtFishInfo caughtFishInfo = stack.get(SCDataComponents.CAUGHT_FISH_INFO);
            return caughtFishInfo != null && caughtFishInfo.rarity().equals(GOLDEN);
        }
        return false;
    }
}
