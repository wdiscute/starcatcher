package com.wdiscute.starcatcher.data;

import com.google.common.hash.Hashing;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.world.entity.player.Player;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

public class HallOfFameCode
{
    public static String create(Player player)
    {
        int totalCatches = 0;
        List<Long> firstCatches = new ArrayList<>();
        for (FishCaughtCounter fcc : FishingGuideAttachment.getFishesCaught(player).values())
        {
            totalCatches += fcc.count();
            if (fcc.count() > 0 && fcc.firstCatch() > 0)
                firstCatches.add(fcc.firstCatch());
        }
        Collections.sort(firstCatches);

        //real time between the first and last new fish
        long seconds = 0;
        if (!firstCatches.isEmpty())
            seconds = firstCatches.get(firstCatches.size() - 1) - firstCatches.get(0);

        //new fish caught less than 5 seconds after another one
        int fastNewFish = 0;
        for (int i = 1; i < firstCatches.size(); i++)
            if (firstCatches.get(i) - firstCatches.get(i - 1) < 5)
                fastNewFish++;

        //most new fish in 24 hours
        int bestDay = 0;
        for (long start : firstCatches)
        {
            int count = 0;
            for (long time : firstCatches)
                if (time >= start && time < start + 86400)
                    count++;
            bestDay = Math.max(bestDay, count);
        }

        //guide fish never caught golden
        int missingGolden = 0;
        for (FishProperties fp : FishApi.getFishes(player.level()))
        {
            if (fp.hasGuideEntry() && !fp.catchInfo().alwaysSpawnEntity())
            {
                FishCaughtCounter fcc = FishApi.getCaughtCounter(player, fp);
                if (fcc == null || fcc.goldenCatches() == 0)
                    missingGolden++;
            }
        }

        int flags = 0;
        if (FishingGuideAttachment.getCheated(player))
            flags += 1;
        if (!hasCaught(player, "trophy_of_the_older_angler"))
            flags += 2;
        if (!hasCaught(player, "last_mora_jai_box"))
            flags += 4;

        ByteBuffer buffer = ByteBuffer.allocate(13);
        buffer.put((byte) flags);
        buffer.put((byte) Math.min(255, missingGolden));
        buffer.put((byte) Math.min(255, fastNewFish));
        buffer.putShort((short) Math.min(65535, firstCatches.size()));
        buffer.putShort((short) Math.min(65535, bestDay));
        buffer.putShort((short) Math.min(65535, totalCatches));
        buffer.putInt((int) seconds);

        return encode(player.getGameProfile().getName(), buffer.array());
    }

    public static boolean hasCaught(Player player, String fish)
    {
        FishCaughtCounter fcc = FishCaughtCounter.get(player, Starcatcher.rl(fish));
        return fcc != null && fcc.count() > 0;
    }

    //3 bytes of checksum, then the data scrambled with it
    public static String encode(String name, byte[] data)
    {
        String checksum = HexFormat.of().formatHex(hash(name, HexFormat.of().formatHex(data)), 0, 3);
        byte[] mask = hash(name, checksum);

        byte[] scrambled = new byte[data.length];
        for (int i = 0; i < data.length; i++)
            scrambled[i] = (byte) (data[i] ^ mask[i]);

        return checksum + HexFormat.of().formatHex(scrambled);
    }

    private static byte[] hash(String name, String text)
    {
        String full = "the fish are watching " + name.toLowerCase(Locale.ROOT) + " " + text;
        return Hashing.sha256().hashString(full, StandardCharsets.UTF_8).asBytes();
    }
}
