package com.wdiscute.starcatcher.morajai;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.nikdo53.neobackports.utils.FastColorNeo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record MoraJai(
        List<Color> tiles,
        List<Color> startingTiles,
        Color goal
)
{
    //shown on boxes without a puzzle yet
    public static final MoraJai EXAMPLE = new MoraJai(
            List.of(Color.GREEN, Color.GRAY, Color.YELLOW, Color.PINK, Color.ORANGE, Color.BLACK, Color.YELLOW, Color.PURPLE, Color.YELLOW),
            List.of(Color.GREEN, Color.GRAY, Color.YELLOW, Color.PINK, Color.ORANGE, Color.BLACK, Color.YELLOW, Color.PURPLE, Color.YELLOW),
            Color.YELLOW);

    //box with the thank you letter
    public static final MoraJai LAST_BOX = new MoraJai(
            List.of(Color.GREEN, Color.YELLOW, Color.ORANGE, Color.YELLOW, Color.YELLOW, Color.YELLOW, Color.PINK, Color.YELLOW, Color.GREEN),
            List.of(Color.GREEN, Color.YELLOW, Color.ORANGE, Color.YELLOW, Color.YELLOW, Color.YELLOW, Color.PINK, Color.YELLOW, Color.GREEN),
            Color.YELLOW);

    public static final Codec<MoraJai> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ExtraCodecs.validate(Color.CODEC.listOf(), o -> Util.fixedSize(o, 9)).fieldOf("tiles").forGetter(MoraJai::tiles),
                    ExtraCodecs.validate(Color.CODEC.listOf(), o -> Util.fixedSize(o, 9)).fieldOf("starting_tiles").forGetter(MoraJai::startingTiles),
                    Color.CODEC.fieldOf("goal").forGetter(MoraJai::goal)
            ).apply(instance, MoraJai::new));

    //goal and 3 rows of tiles like "black yellow black", used by the puzzle files
    public static final Codec<MoraJai> PUZZLE_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Color.CODEC.fieldOf("goal").forGetter(MoraJai::goal),
                    ExtraCodecs.validate(Codec.STRING.listOf(), o -> Util.fixedSize(o, 3)).comapFlatMap(MoraJai::readRows, MoraJai::writeRows).fieldOf("tiles").forGetter(MoraJai::startingTiles)
            ).apply(instance, (goal, tiles) -> new MoraJai(tiles, tiles, goal)));

    private static DataResult<List<Color>> readRows(List<String> rows)
    {
        List<Color> list = new ArrayList<>();
        for (String row : rows)
        {
            String[] names = row.trim().split("\\s+");
            if (names.length != 3) return DataResult.error(() -> "Row needs 3 colors: " + row);

            for (String name : names)
            {
                Color color = Color.CODEC.byName(name);
                if (color == null) return DataResult.error(() -> "Unknown color: " + name);
                list.add(color);
            }
        }
        return DataResult.success(List.copyOf(list));
    }

    private static List<String> writeRows(List<Color> tiles)
    {
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < 9; i += 3)
            rows.add(tiles.get(i).key + " " + tiles.get(i + 1).key + " " + tiles.get(i + 2).key);
        return rows;
    }

    //every puzzle from the easy, medium and hard files
    public static List<MoraJai> getAllPuzzles()
    {
        List<MoraJai> list = new ArrayList<>(SCDataEntries.MORA_JAI_EASY.get());
        list.addAll(SCDataEntries.MORA_JAI_MEDIUM.get());
        list.addAll(SCDataEntries.MORA_JAI_HARD.get());
        return list;
    }

    //rarer fish have harder puzzles
    public static MoraJai randomForRarity(Rarity rarity, RandomSource r)
    {
        float medium = 0.2f;
        float hard = 0;

        if (rarity == Rarity.UNCOMMON)
        {
            medium = 0.35f;
            hard = 0.05f;
        }

        if (rarity == Rarity.RARE)
        {
            medium = 0.5f;
            hard = 0.2f;
        }

        if (rarity == Rarity.EPIC)
        {
            medium = 0.45f;
            hard = 0.4f;
        }

        if (rarity == Rarity.LEGENDARY)
        {
            medium = 0.4f;
            hard = 0.6f;
        }

        float roll = r.nextFloat();
        if (roll < hard) return random(SCDataEntries.MORA_JAI_HARD.get(), r);
        if (roll < hard + medium) return random(SCDataEntries.MORA_JAI_MEDIUM.get(), r);
        return random(SCDataEntries.MORA_JAI_EASY.get(), r);
    }

    public static MoraJai random(List<MoraJai> puzzles, RandomSource r)
    {
        if (puzzles.isEmpty()) return EXAMPLE;
        return puzzles.get(r.nextInt(puzzles.size()));
    }

    //file the puzzle is in, easy if it's in none
    public Difficulty getDifficulty()
    {
        if (reset().equals(LAST_BOX)) return Difficulty.HARD;
        if (SCDataEntries.MORA_JAI_HARD.get().contains(reset())) return Difficulty.HARD;
        if (SCDataEntries.MORA_JAI_MEDIUM.get().contains(reset())) return Difficulty.MEDIUM;
        return Difficulty.EASY;
    }

    public int countCorners()
    {
        int count = 0;
        for (int i = 0; i < 4; i++)
            if (isCornerCorrect(i))
                count++;
        return count;
    }

    public boolean isCornerCorrect(int corner)
    {
        return tiles.get(getCornerTile(corner)) == goal;
    }

    //corners and tiles go left to right, top to bottom
    public static int getCornerTile(int corner)
    {
        return corner / 2 * 6 + corner % 2 * 2;
    }

    public boolean isSolved()
    {
        return countCorners() == 4;
    }

    public MoraJai clickTile(int tile)
    {
        List<Color> list = new ArrayList<>(tiles);
        Color color = tiles.get(tile);
        int row = tile / 3;
        int col = tile % 3;

        //moves the row right
        if (color == Color.BLACK)
            Collections.rotate(list.subList(row * 3, row * 3 + 3), 1);

        //swaps with the tile above
        if (color == Color.YELLOW && row > 0)
            Collections.swap(list, tile, tile - 3);

        //swaps with the tile below
        if (color == Color.PURPLE && row < 2)
            Collections.swap(list, tile, tile + 3);

        //swaps with the opposite tile
        if (color == Color.GREEN)
            Collections.swap(list, tile, 8 - tile);

        //rotates the tiles around it clockwise
        if (color == Color.PINK)
        {
            List<Integer> around = new ArrayList<>();
            addTile(around, row - 1, col - 1);
            addTile(around, row - 1, col);
            addTile(around, row - 1, col + 1);
            addTile(around, row, col + 1);
            addTile(around, row + 1, col + 1);
            addTile(around, row + 1, col);
            addTile(around, row + 1, col - 1);
            addTile(around, row, col - 1);

            for (int i = 0; i < around.size(); i++)
                list.set(around.get((i + 1) % around.size()), tiles.get(around.get(i)));
        }

        //becomes the most common color next to it, nothing on a tie
        if (color == Color.ORANGE)
        {
            List<Integer> sides = new ArrayList<>();
            addTile(sides, row - 1, col);
            addTile(sides, row, col + 1);
            addTile(sides, row + 1, col);
            addTile(sides, row, col - 1);

            Color mostCommon = null;
            int highest = 0;
            for (Color c : Color.values())
            {
                int count = 0;
                for (int side : sides)
                    if (tiles.get(side) == c)
                        count++;

                if (count == highest)
                    mostCommon = null;

                if (count > highest)
                {
                    mostCommon = c;
                    highest = count;
                }
            }

            if (mostCommon != null)
                list.set(tile, mostCommon);
        }

        return new MoraJai(list, startingTiles, goal);
    }

    public MoraJai reset()
    {
        return new MoraJai(startingTiles, startingTiles, goal);
    }

    private static void addTile(List<Integer> list, int row, int col)
    {
        if (row < 0) return;
        if (row > 2) return;
        if (col < 0) return;
        if (col > 2) return;
        list.add(row * 3 + col);
    }

    //1 to 9 are tiles, 10 to 13 are corners
    public int getTint(int index)
    {
        if (index < 1) return -1;
        if (index < 10) return tiles.get(index - 1).color;

        //darker when sunk
        if (isCornerCorrect(index - 10)) return goal.color;
        return FastColorNeo.ARGB32.multiply(goal.color, 0xff808080);
    }

    public enum Difficulty
    {
        //30 seconds, 2 minutes and 10 minutes of angler's might
        EASY("easy", 600),
        MEDIUM("medium", 2400),
        HARD("hard", 12000);

        public final ResourceLocation lootTable;
        final int mightTicks;

        Difficulty(String key, int mightTicks)
        {
            this.lootTable = Starcatcher.rl("gameplay/mora_jai_box/" + key);
            this.mightTicks = mightTicks;
        }
    }

    public enum Color implements StringRepresentable
    {
        GRAY("gray", 0xffa7a7a7),
        BLACK("black", 0xff282828),
        GREEN("green", 0xff1b8529),
        ORANGE("orange", 0xffb1712b),
        PURPLE("purple", 0xff762485),
        YELLOW("yellow", 0xffbcba2f),
        PINK("pink", 0xffbe79c4);

        public static final EnumCodec<Color> CODEC = StringRepresentable.fromEnum(Color::values);
        final String key;
        final int color;

        Color(String key, int color)
        {
            this.key = key;
            this.color = color;
        }

        @Override
        public String getSerializedName()
        {
            return key;
        }
    }
}
