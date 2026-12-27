package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.fish.Treasure;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.List;

public class DGSCTreasures
{
    public static void addTreasures(DataMapProvider.Builder<Treasure, FishProperties> treasures)
    {
        //trash, empty loot table
        treasures.add(SCTags.TRASH_ENTRIES_FP, Treasure.lootTable(List.of(Treasure.getRarityLootTable(Rarity.TRASH).identifier())), false);

        //add rod treasure to every fish
        treasures.add(SCTags.COMMON_ENTRIES_FP, Treasure.rarityTreasure(Rarity.COMMON), false);
        treasures.add(SCTags.UNCOMMON_ENTRIES_FP, Treasure.rarityTreasure(Rarity.UNCOMMON), false);
        treasures.add(SCTags.RARE_ENTRIES_FP, Treasure.rarityTreasure(Rarity.RARE), false);
        treasures.add(SCTags.EPIC_ENTRIES_FP, Treasure.rarityTreasure(Rarity.EPIC), false);
        treasures.add(SCTags.LEGENDARY_ENTRIES_FP, Treasure.rarityTreasure(Rarity.LEGENDARY), false);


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
