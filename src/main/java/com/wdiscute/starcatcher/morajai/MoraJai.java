package com.wdiscute.starcatcher.morajai;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.registry.SCDataEntries;
import com.wdiscute.starcatcher.registry.fishrestrictions.CaughtFishRestriction;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.nikdo53.neobackports.utils.FastColorNeo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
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
    public static MoraJai randomForRarity(Player player, Rarity rarity, RandomSource r)
    {
        EnumSet<Color> colors = EnumSet.of(Color.BLACK, Color.GRAY, Color.PURPLE, Color.WHITE, Color.RED);
        if (CaughtFishRestriction.isCaught(Starcatcher.rl("message/locksmith_2"), player))
            colors.add(Color.ORANGE);
        if (CaughtFishRestriction.isCaught(Starcatcher.rl("message/locksmith_3"), player))
        {
            colors.add(Color.PINK);
            colors.add(Color.YELLOW);
        }
        if (CaughtFishRestriction.isCaught(Starcatcher.rl("message/locksmith_4"), player))
            colors.add(Color.GREEN);
        if (CaughtFishRestriction.isCaught(Starcatcher.rl("message/locksmith_5"), player))
            colors.add(Color.BLUE);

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
        if (roll < hard)
        {
            List<MoraJai> puzzles = Difficulty.HARD.getPuzzles(colors);
            if (!puzzles.isEmpty()) return random(puzzles, r);
        }

        if (roll < hard + medium)
        {
            List<MoraJai> puzzles = Difficulty.MEDIUM.getPuzzles(colors);
            if (!puzzles.isEmpty()) return random(puzzles, r);
        }

        List<MoraJai> easy = Difficulty.EASY.getPuzzles(colors);
        if (!easy.isEmpty()) return random(easy, r);

        //starter puzzle for empty pools
        List<Color> tiles = List.of(Color.PURPLE, Color.PURPLE, Color.GRAY, Color.GRAY, Color.GRAY, Color.BLACK, Color.BLACK, Color.BLACK, Color.BLACK);
        return new MoraJai(tiles, tiles, Color.BLACK);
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

        if (color == Color.BLUE)
            color = tiles.get(4);

        //swap the connected group with adjacent gray tiles
        if (color == Color.WHITE)
            spreadWhite(list, tile, tiles.get(tile));

        //white to black and black to red
        if (color == Color.RED)
        {
            for (int i = 0; i < tiles.size(); i++)
            {
                if (tiles.get(i) == Color.WHITE)
                    list.set(i, Color.BLACK);
                else if (tiles.get(i) == Color.BLACK)
                    list.set(i, Color.RED);
            }
        }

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
            List<Integer> sides = getSides(tile);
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

    void spreadWhite(List<Color> list, int tile, Color pressed)
    {
        list.set(tile, Color.GRAY);
        for (int side : getSides(tile))
        {
            if (tiles.get(side) == Color.GRAY)
                list.set(side, pressed);
            else if (tiles.get(side) == pressed && list.get(side) != Color.GRAY)
                spreadWhite(list, side, pressed);
        }
    }

    static List<Integer> getSides(int tile)
    {
        int row = tile / 3;
        int col = tile % 3;
        List<Integer> sides = new ArrayList<>();
        addTile(sides, row - 1, col);
        addTile(sides, row, col + 1);
        addTile(sides, row + 1, col);
        addTile(sides, row, col - 1);
        return sides;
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

    public enum Difficulty implements StringRepresentable
    {
        EASY("easy"),
        MEDIUM("medium"),
        HARD("hard");

        final String key;
        public final ResourceLocation lootTable;

        Difficulty(String key)
        {
            this.key = key;
            this.lootTable = Starcatcher.rl("gameplay/mora_jai_box/" + key);
        }

        @Override
        public String getSerializedName()
        {
            return key;
        }

        public int minExtraRolls()
        {
            return SCConfig.MORA_JAI_MIN_EXTRA_ROLLS.get(this);
        }

        public int maxExtraRolls()
        {
            return Math.max(minExtraRolls(), SCConfig.MORA_JAI_MAX_EXTRA_ROLLS.get(this));
        }

        List<MoraJai> getPuzzles(EnumSet<Color> colors)
        {
            return getPuzzles().stream()
                    .filter(o -> colors.contains(o.goal) && colors.containsAll(o.startingTiles))
                    .toList();
        }

        public List<MoraJai> getPuzzles()
        {
            return switch (this)
            {
                case EASY -> SCDataEntries.MORA_JAI_EASY.get();
                case MEDIUM -> SCDataEntries.MORA_JAI_MEDIUM.get();
                case HARD -> SCDataEntries.MORA_JAI_HARD.get();
            };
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
        PINK("pink", 0xffbe79c4),
        BLUE("blue", 0xff397dec),
        WHITE("white", 0xffffffff),
        RED("red", 0xffd93838);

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
