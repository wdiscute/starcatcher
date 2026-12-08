package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Treasure;
import net.neoforged.neoforge.common.data.DataMapProvider;

public class DGSCTreasures
{
    public static void addTreasures(DataMapProvider.Builder<Treasure, FishProperties> treasures)
    {
        //add rod treasure to every fish
        treasures.add(SCTags.COMMON_ENTRIES_FP, Treasure.VANILLA_FISHING_LOOT_TABLE, false);
        treasures.add(SCTags.UNCOMMON_ENTRIES_FP, Treasure.VANILLA_FISHING_LOOT_TABLE, false);
        treasures.add(SCTags.RARE_ENTRIES_FP, Treasure.VANILLA_FISHING_LOOT_TABLE, false);
        treasures.add(SCTags.EPIC_ENTRIES_FP, Treasure.VANILLA_FISHING_LOOT_TABLE, false);
        treasures.add(SCTags.LEGENDARY_ENTRIES_FP, Treasure.VANILLA_FISHING_LOOT_TABLE, false);


        treasures.add(Starcatcher.rl("azure_crystalback_minnow"), Treasure.AZURE_CRYSTAL_SKIN_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("willish"), Treasure.KIMBE_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("vesani"), Treasure.COLORFUL_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("boreal"), Treasure.CLEAR_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("cerberay"), Treasure.KING_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("aurora"), Treasure.ICEBORN_SKIN_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("cloudfin"), Treasure.SKY_SKIN_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("joel"), Treasure.SHARK_SKIN_SMITHING_TEMPLATE, false);
        treasures.add(Starcatcher.rl("lush_pike"), Treasure.LUSH_SKIN_SMITHING_TEMPLATE, false);
    }
}
