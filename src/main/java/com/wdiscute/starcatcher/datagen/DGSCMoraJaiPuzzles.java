package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.morajai.MoraJai;

import java.util.List;
import java.util.stream.Stream;

import static com.wdiscute.starcatcher.morajai.MoraJai.Color.*;

public interface DGSCMoraJaiPuzzles
{
    List<MoraJai> STARCATCHER_EASY = List.of(
            puzzle(YELLOW,
                    BLACK, BLACK, BLACK,
                    BLACK, YELLOW, BLACK,
                    YELLOW, YELLOW, YELLOW),

            puzzle(YELLOW,
                    YELLOW, ORANGE, ORANGE,
                    YELLOW, ORANGE, YELLOW,
                    ORANGE, ORANGE, YELLOW),

            puzzle(BLACK,
                    BLACK, ORANGE, ORANGE,
                    BLACK, ORANGE, BLACK,
                    BLACK, ORANGE, ORANGE),

            puzzle(GREEN,
                    GREEN, ORANGE, ORANGE,
                    ORANGE, ORANGE, ORANGE,
                    GREEN, ORANGE, ORANGE),

            puzzle(PINK,
                    PINK, PURPLE, PURPLE,
                    PINK, PURPLE, PINK,
                    PURPLE, PURPLE, PINK),

            puzzle(PINK,
                    YELLOW, PINK, YELLOW,
                    YELLOW, YELLOW, YELLOW,
                    PINK, PINK, PINK),

            puzzle(PINK,
                    BLACK, BLACK, BLACK,
                    PINK, PINK, BLACK,
                    PINK, PINK, BLACK),

            puzzle(PURPLE,
                    ORANGE, PURPLE, PURPLE,
                    ORANGE, ORANGE, ORANGE,
                    PURPLE, PURPLE, ORANGE),

            puzzle(GREEN,
                    PINK, YELLOW, PINK,
                    GREEN, GREEN, GREEN,
                    GREEN, GREEN, GREEN),

            puzzle(PINK,
                    PINK, PINK, PINK,
                    YELLOW, BLACK, YELLOW,
                    YELLOW, PINK, YELLOW),

            puzzle(ORANGE,
                    ORANGE, ORANGE, PINK,
                    ORANGE, GREEN, ORANGE,
                    ORANGE, ORANGE, PINK),

            puzzle(PURPLE,
                    PURPLE, GREEN, GREEN,
                    GREEN, PINK, PURPLE,
                    GREEN, PURPLE, PURPLE),

            puzzle(YELLOW,
                    GREEN, YELLOW, YELLOW,
                    GREEN, BLACK, GREEN,
                    GREEN, YELLOW, YELLOW),

            puzzle(GREEN,
                    GREEN, GRAY, GREEN,
                    GREEN, PURPLE, GREEN,
                    PURPLE, GRAY, PURPLE),

            puzzle(ORANGE,
                    ORANGE, GRAY, ORANGE,
                    ORANGE, GRAY, ORANGE,
                    PINK, ORANGE, PINK),

            puzzle(YELLOW,
                    YELLOW, PINK, YELLOW,
                    GRAY, YELLOW, GRAY,
                    PINK, YELLOW, PINK),

            puzzle(PINK,
                    PINK, PINK, PINK,
                    GRAY, PINK, GRAY,
                    PURPLE, GRAY, PURPLE),

            puzzle(BLACK,
                    GRAY, ORANGE, BLACK,
                    ORANGE, BLACK, ORANGE,
                    BLACK, ORANGE, GRAY),

            puzzle(PURPLE,
                    PURPLE, ORANGE, PURPLE,
                    ORANGE, GRAY, ORANGE,
                    GRAY, PURPLE, GRAY),

            puzzle(PINK,
                    GRAY, PINK, PINK,
                    GRAY, YELLOW, GRAY,
                    GRAY, PINK, PINK)
    );

    List<MoraJai> STARCATCHER_MEDIUM = List.of(
            puzzle(GREEN,
                    ORANGE, ORANGE, ORANGE,
                    ORANGE, GREEN, ORANGE,
                    ORANGE, ORANGE, GREEN),

            puzzle(BLACK,
                    ORANGE, BLACK, ORANGE,
                    ORANGE, ORANGE, ORANGE,
                    ORANGE, BLACK, ORANGE),

            puzzle(GREEN,
                    BLACK, GREEN, BLACK,
                    GREEN, PURPLE, GREEN,
                    BLACK, GREEN, BLACK)
    );

    List<MoraJai> STARCATCHER_HARD = List.of(
            puzzle(PINK,
                    ORANGE, ORANGE, PINK,
                    ORANGE, PURPLE, ORANGE,
                    PINK, ORANGE, ORANGE),

            puzzle(YELLOW,
                    YELLOW, PINK, YELLOW,
                    ORANGE, ORANGE, ORANGE,
                    ORANGE, ORANGE, ORANGE)
    );

    //from blue prince
    List<MoraJai> BLUE_PRINCE_EASY = List.of(
            //tunnel
            puzzle(ORANGE,
                    BLACK, ORANGE, PINK,
                    ORANGE, ORANGE, ORANGE,
                    PINK, ORANGE, ORANGE),

            //lost and found
            puzzle(PINK,
                    PINK, PINK, PINK,
                    PINK, GRAY, PINK,
                    GRAY, GRAY, GRAY),

            //solarium
            puzzle(GREEN,
                    GREEN, GRAY, YELLOW,
                    GREEN, YELLOW, GREEN,
                    YELLOW, GRAY, GREEN),

            //clara tomb
            puzzle(PURPLE,
                    GRAY, PURPLE, GRAY,
                    GRAY, PINK, GRAY,
                    PURPLE, PURPLE, PURPLE),

            //underpass
            puzzle(BLACK,
                    BLACK, BLACK, BLACK,
                    GRAY, BLACK, GRAY,
                    YELLOW, GRAY, YELLOW),

            //the unknown 1
            puzzle(BLACK,
                    BLACK, BLACK, BLACK,
                    GREEN, BLACK, GRAY,
                    GRAY, GRAY, PINK)
    );

    List<MoraJai> BLUE_PRINCE_MEDIUM = List.of(
            //trading post
            puzzle(YELLOW,
                    PINK, GRAY, GRAY,
                    GRAY, YELLOW, YELLOW,
                    GRAY, YELLOW, YELLOW),

            //sanctum door 3
            puzzle(YELLOW,
                    BLACK, YELLOW, GRAY,
                    YELLOW, GREEN, YELLOW,
                    GRAY, YELLOW, BLACK),

            //the unknown 3
            puzzle(BLACK,
                    BLACK, BLACK, BLACK,
                    GRAY, GRAY, GRAY,
                    PINK, PURPLE, ORANGE),

            //the unknown 2
            puzzle(BLACK,
                    ORANGE, GRAY, PURPLE,
                    ORANGE, GRAY, PURPLE,
                    BLACK, BLACK, BLACK),

            //sanctum door 7
            puzzle(PINK,
                    PINK, PINK, GRAY,
                    GRAY, GRAY, GRAY,
                    ORANGE, ORANGE, ORANGE),

            //the unknown 4
            puzzle(BLACK,
                    BLACK, BLACK, BLACK,
                    ORANGE, GRAY, ORANGE,
                    YELLOW, GRAY, YELLOW),

            //the unknown 5
            puzzle(BLACK,
                    ORANGE, GRAY, PINK,
                    BLACK, GRAY, BLACK,
                    GREEN, GRAY, ORANGE)
    );

    List<MoraJai> BLUE_PRINCE_HARD = List.of(
            //sanctum door 1
            puzzle(BLACK,
                    GREEN, BLACK, GREEN,
                    BLACK, BLACK, BLACK,
                    GREEN, YELLOW, GREEN),

            //sanctum door 8
            puzzle(GREEN,
                    GREEN, GRAY, GREEN,
                    GRAY, ORANGE, ORANGE,
                    GRAY, BLACK, PURPLE),

            //sanctum door 5
            puzzle(ORANGE,
                    ORANGE, BLACK, ORANGE,
                    ORANGE, ORANGE, ORANGE,
                    PURPLE, GREEN, PURPLE),

            //the unknown 6
            puzzle(BLACK,
                    BLACK, PURPLE, BLACK,
                    GRAY, GRAY, GRAY,
                    ORANGE, GREEN, ORANGE),

            //the unknown 7
            puzzle(BLACK,
                    ORANGE, ORANGE, ORANGE,
                    BLACK, GREEN, BLACK,
                    PURPLE, GREEN, PURPLE),

            //the unknown 8
            puzzle(BLACK,
                    BLACK, GREEN, YELLOW,
                    BLACK, BLACK, BLACK,
                    GRAY, GRAY, GRAY)
    );

    //4 to 7 clicks
    List<MoraJai> EASY = Stream.concat(STARCATCHER_EASY.stream(), BLUE_PRINCE_EASY.stream()).toList();

    //8 to 11 clicks
    List<MoraJai> MEDIUM = Stream.concat(STARCATCHER_MEDIUM.stream(), BLUE_PRINCE_MEDIUM.stream()).toList();

    //12 to 18 clicks
    List<MoraJai> HARD = Stream.concat(STARCATCHER_HARD.stream(), BLUE_PRINCE_HARD.stream()).toList();

    static MoraJai puzzle(MoraJai.Color goal, MoraJai.Color... tiles)
    {
        return new MoraJai(List.of(tiles), List.of(tiles), goal);
    }
}
