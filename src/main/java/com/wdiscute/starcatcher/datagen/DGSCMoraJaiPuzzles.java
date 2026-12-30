package com.wdiscute.starcatcher.datagen;

import com.wdiscute.starcatcher.morajai.MoraJai;

import java.util.List;

import static com.wdiscute.starcatcher.morajai.MoraJai.Color.*;

public interface DGSCMoraJaiPuzzles
{
    //5 to 7 clicks
    List<MoraJai> EASY = List.of(
            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    BLACK, BLACK, BLACK,
                    ORANGE, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, GRAY, ORANGE,
                    BLACK, ORANGE, BLACK,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    GRAY, BLACK, ORANGE,
                    BLACK, BLACK, PURPLE,
                    ORANGE, GRAY, BLACK),

            puzzle(BLACK,
                    ORANGE, GRAY, PURPLE,
                    BLACK, BLACK, BLACK,
                    BLACK, ORANGE, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, ORANGE,
                    BLACK, ORANGE, ORANGE,
                    BLACK, ORANGE, PURPLE),

            puzzle(BLACK,
                    BLACK, BLACK, PURPLE,
                    BLACK, ORANGE, PURPLE,
                    ORANGE, PURPLE, BLACK),

            puzzle(BLACK,
                    ORANGE, BLACK, GRAY,
                    GRAY, PURPLE, BLACK,
                    PURPLE, BLACK, BLACK),

            puzzle(BLACK,
                    ORANGE, PURPLE, GRAY,
                    BLACK, BLACK, BLACK,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    BLACK, ORANGE, GRAY,
                    BLACK, BLACK, ORANGE,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    ORANGE, GRAY, BLACK,
                    ORANGE, BLACK, BLACK,
                    ORANGE, BLACK, BLACK),

            puzzle(BLACK,
                    BLACK, GRAY, ORANGE,
                    BLACK, PURPLE, PURPLE,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    BLACK, ORANGE, GRAY,
                    ORANGE, BLACK, BLACK,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    ORANGE, GRAY, BLACK,
                    BLACK, BLACK, ORANGE,
                    ORANGE, BLACK, BLACK),

            puzzle(BLACK,
                    ORANGE, GRAY, BLACK,
                    BLACK, BLACK, BLACK,
                    PURPLE, BLACK, ORANGE),

            puzzle(BLACK,
                    ORANGE, BLACK, GRAY,
                    GRAY, BLACK, BLACK,
                    ORANGE, PURPLE, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, PURPLE,
                    PURPLE, ORANGE, BLACK,
                    ORANGE, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, ORANGE, ORANGE,
                    ORANGE, BLACK, BLACK,
                    BLACK, BLACK, PURPLE),

            puzzle(BLACK,
                    BLACK, GRAY, ORANGE,
                    BLACK, PURPLE, BLACK,
                    ORANGE, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, GRAY, BLACK,
                    PURPLE, BLACK, GRAY,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    BLACK, BLACK, ORANGE,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    PURPLE, BLACK, GRAY,
                    BLACK, BLACK, ORANGE,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    PURPLE, BLACK, BLACK,
                    BLACK, GRAY, GRAY,
                    BLACK, ORANGE, PURPLE),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    GRAY, BLACK, ORANGE,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    BLACK, GRAY, ORANGE,
                    ORANGE, PURPLE, BLACK,
                    BLACK, BLACK, PURPLE),

            puzzle(BLACK,
                    PURPLE, ORANGE, BLACK,
                    BLACK, BLACK, BLACK,
                    ORANGE, GRAY, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, PURPLE,
                    BLACK, GRAY, GRAY,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    ORANGE, BLACK, GRAY,
                    BLACK, BLACK, BLACK,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    BLACK, ORANGE, BLACK,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    PURPLE, ORANGE, GRAY,
                    BLACK, ORANGE, BLACK,
                    PURPLE, BLACK, BLACK),

            puzzle(BLACK,
                    BLACK, PURPLE, GRAY,
                    BLACK, GRAY, BLACK,
                    ORANGE, GRAY, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    BLACK, GRAY, BLACK,
                    ORANGE, GRAY, BLACK),

            puzzle(BLACK,
                    ORANGE, PURPLE, PURPLE,
                    BLACK, BLACK, PURPLE,
                    BLACK, BLACK, PURPLE),

            puzzle(BLACK,
                    ORANGE, GRAY, BLACK,
                    BLACK, GRAY, ORANGE,
                    BLACK, BLACK, PURPLE),

            puzzle(BLACK,
                    GRAY, ORANGE, BLACK,
                    ORANGE, GRAY, PURPLE,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    BLACK, GRAY, ORANGE,
                    BLACK, BLACK, BLACK,
                    GRAY, BLACK, BLACK),

            puzzle(BLACK,
                    ORANGE, ORANGE, BLACK,
                    BLACK, GRAY, BLACK,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    BLACK, PURPLE, ORANGE,
                    BLACK, GRAY, BLACK,
                    GRAY, ORANGE, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, PURPLE,
                    BLACK, PURPLE, BLACK,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    PURPLE, GRAY, ORANGE,
                    BLACK, BLACK, GRAY,
                    BLACK, BLACK, ORANGE),

            puzzle(BLACK,
                    ORANGE, BLACK, PURPLE,
                    ORANGE, BLACK, BLACK,
                    ORANGE, GRAY, BLACK),

            puzzle(BLACK,
                    BLACK, ORANGE, GRAY,
                    PURPLE, BLACK, BLACK,
                    BLACK, ORANGE, ORANGE),

            puzzle(BLACK,
                    BLACK, BLACK, BLACK,
                    ORANGE, PURPLE, PURPLE,
                    ORANGE, BLACK, PURPLE),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    PURPLE, BLACK, BLACK,
                    ORANGE, PURPLE, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, ORANGE,
                    BLACK, GRAY, BLACK,
                    BLACK, GRAY, ORANGE),

            puzzle(BLACK,
                    ORANGE, BLACK, GRAY,
                    GRAY, BLACK, BLACK,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    GRAY, PURPLE, BLACK,
                    BLACK, BLACK, BLACK,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    ORANGE, PURPLE, ORANGE,
                    BLACK, GRAY, BLACK,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    BLACK, BLACK, GRAY,
                    PURPLE, ORANGE, BLACK,
                    BLACK, PURPLE, ORANGE),

            puzzle(BLACK,
                    PURPLE, BLACK, GRAY,
                    BLACK, GRAY, BLACK,
                    BLACK, ORANGE, GRAY),

            puzzle(BLACK,
                    BLACK, PURPLE, GRAY,
                    BLACK, ORANGE, BLACK,
                    PURPLE, BLACK, ORANGE),

            puzzle(BLACK,
                    ORANGE, GRAY, BLACK,
                    BLACK, PURPLE, PURPLE,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    GRAY, ORANGE, BLACK,
                    BLACK, BLACK, GRAY,
                    GRAY, BLACK, ORANGE),

            puzzle(BLACK,
                    BLACK, GRAY, PURPLE,
                    BLACK, GRAY, PURPLE,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, GRAY, PURPLE,
                    BLACK, GRAY, GRAY,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    BLACK, PURPLE, BLACK,
                    PURPLE, BLACK, BLACK),

            puzzle(BLACK,
                    GRAY, PURPLE, PURPLE,
                    GRAY, GRAY, BLACK,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, BLACK, GRAY,
                    PURPLE, BLACK, GRAY,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, BLACK, GRAY,
                    GRAY, GRAY, PURPLE,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, PURPLE, BLACK,
                    GRAY, GRAY, GRAY,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    BLACK, GRAY, PURPLE,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    GRAY, BLACK, PURPLE,
                    GRAY, BLACK, GRAY,
                    BLACK, BLACK, PURPLE),

            puzzle(BLACK,
                    GRAY, PURPLE, PURPLE,
                    BLACK, GRAY, BLACK,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    BLACK, PURPLE, GRAY,
                    BLACK, GRAY, GRAY,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    PURPLE, BLACK, BLACK,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    BLACK, PURPLE, GRAY,
                    GRAY, BLACK, BLACK,
                    BLACK, BLACK, GRAY),

            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    BLACK, GRAY, GRAY,
                    BLACK, BLACK, BLACK),

            puzzle(BLACK,
                    PURPLE, PURPLE, GRAY,
                    GRAY, GRAY, BLACK,
                    BLACK, BLACK, BLACK)
    );

    //8 to 11 clicks
    List<MoraJai> MEDIUM = List.of(
            puzzle(PURPLE,
                    BLACK, YELLOW, YELLOW,
                    PURPLE, PURPLE, PINK,
                    PURPLE, GRAY, PURPLE),

            puzzle(ORANGE,
                    ORANGE, ORANGE, ORANGE,
                    BLACK, ORANGE, YELLOW,
                    PURPLE, GRAY, PINK),

            puzzle(ORANGE,
                    ORANGE, ORANGE, GRAY,
                    GRAY, ORANGE, PURPLE,
                    YELLOW, PINK, ORANGE),

            puzzle(GRAY,
                    PINK, ORANGE, GRAY,
                    GRAY, GRAY, GRAY,
                    ORANGE, YELLOW, PINK),

            puzzle(ORANGE,
                    GRAY, YELLOW, ORANGE,
                    ORANGE, ORANGE, BLACK,
                    PINK, ORANGE, PINK),

            puzzle(ORANGE,
                    ORANGE, PINK, ORANGE,
                    YELLOW, ORANGE, GRAY,
                    GRAY, ORANGE, ORANGE),

            puzzle(GRAY,
                    GRAY, GRAY, PURPLE,
                    YELLOW, PINK, GRAY,
                    ORANGE, ORANGE, GRAY),

            puzzle(GRAY,
                    GRAY, PURPLE, PINK,
                    GRAY, YELLOW, GRAY,
                    PINK, GRAY, YELLOW),

            puzzle(ORANGE,
                    GRAY, ORANGE, ORANGE,
                    PURPLE, ORANGE, ORANGE,
                    YELLOW, PINK, ORANGE),

            puzzle(ORANGE,
                    ORANGE, PURPLE, PINK,
                    ORANGE, ORANGE, ORANGE,
                    PINK, YELLOW, ORANGE),

            puzzle(GRAY,
                    GRAY, GRAY, GRAY,
                    ORANGE, YELLOW, PINK,
                    PINK, GRAY, YELLOW),

            puzzle(PURPLE,
                    PINK, PURPLE, YELLOW,
                    PURPLE, PURPLE, GRAY,
                    PURPLE, ORANGE, PINK),

            puzzle(GRAY,
                    PURPLE, PINK, GRAY,
                    YELLOW, ORANGE, GRAY,
                    GRAY, GRAY, PURPLE),

            puzzle(GRAY,
                    ORANGE, YELLOW, GRAY,
                    GRAY, ORANGE, GRAY,
                    GRAY, PINK, PURPLE),

            puzzle(ORANGE,
                    YELLOW, ORANGE, PURPLE,
                    GRAY, PINK, BLACK,
                    ORANGE, ORANGE, ORANGE),

            puzzle(ORANGE,
                    YELLOW, GRAY, ORANGE,
                    ORANGE, PINK, YELLOW,
                    GRAY, ORANGE, ORANGE),

            puzzle(ORANGE,
                    ORANGE, PURPLE, YELLOW,
                    GRAY, PINK, ORANGE,
                    GRAY, ORANGE, ORANGE),

            puzzle(ORANGE,
                    GRAY, ORANGE, ORANGE,
                    GRAY, PINK, YELLOW,
                    ORANGE, GRAY, ORANGE),

            puzzle(PURPLE,
                    YELLOW, PINK, BLACK,
                    PURPLE, BLACK, PURPLE,
                    GRAY, PURPLE, PURPLE),

            puzzle(ORANGE,
                    ORANGE, ORANGE, ORANGE,
                    YELLOW, PINK, YELLOW,
                    GRAY, GRAY, ORANGE),

            puzzle(PURPLE,
                    BLACK, GREEN, GRAY,
                    BLACK, PURPLE, ORANGE,
                    PURPLE, PURPLE, PURPLE),

            puzzle(GRAY,
                    YELLOW, GREEN, GRAY,
                    GRAY, YELLOW, GRAY,
                    BLACK, GRAY, GRAY),

            puzzle(GREEN,
                    GRAY, ORANGE, YELLOW,
                    GREEN, GREEN, GREEN,
                    BLACK, BLACK, GREEN),

            puzzle(YELLOW,
                    YELLOW, PURPLE, ORANGE,
                    GREEN, YELLOW, YELLOW,
                    YELLOW, GRAY, BLACK),

            puzzle(PURPLE,
                    BLACK, GRAY, GREEN,
                    PURPLE, PURPLE, BLACK,
                    PURPLE, ORANGE, PURPLE),

            puzzle(PURPLE,
                    PURPLE, PURPLE, YELLOW,
                    GREEN, BLACK, PURPLE,
                    PURPLE, BLACK, YELLOW),

            puzzle(ORANGE,
                    BLACK, ORANGE, ORANGE,
                    PURPLE, ORANGE, GRAY,
                    GREEN, ORANGE, YELLOW),

            puzzle(GRAY,
                    GRAY, GREEN, YELLOW,
                    GRAY, GRAY, ORANGE,
                    GRAY, PURPLE, BLACK)
    );

    //12 to 18 clicks
    List<MoraJai> HARD = List.of(
            puzzle(GRAY,
                    GRAY, YELLOW, GRAY,
                    GRAY, GRAY, ORANGE,
                    PINK, GREEN, BLUE),

            puzzle(PURPLE,
                    ORANGE, BLUE, BLACK,
                    PURPLE, YELLOW, PURPLE,
                    PURPLE, YELLOW, PURPLE),

            puzzle(GRAY,
                    GRAY, BLACK, BLUE,
                    GRAY, GRAY, GRAY,
                    GREEN, BLACK, PURPLE),

            puzzle(PURPLE,
                    ORANGE, GRAY, PURPLE,
                    PURPLE, PURPLE, BLACK,
                    PURPLE, PURPLE, BLUE),

            puzzle(GRAY,
                    PINK, YELLOW, GREEN,
                    YELLOW, GRAY, GRAY,
                    BLUE, GRAY, GRAY),

            puzzle(PURPLE,
                    PURPLE, BLACK, PURPLE,
                    PURPLE, PURPLE, YELLOW,
                    ORANGE, BLUE, BLUE),

            puzzle(YELLOW,
                    YELLOW, YELLOW, YELLOW,
                    GRAY, GRAY, BLUE,
                    YELLOW, GREEN, PINK),

            puzzle(GRAY,
                    GRAY, BLUE, GRAY,
                    GREEN, YELLOW, GRAY,
                    PINK, GRAY, GRAY),

            puzzle(GREEN,
                    YELLOW, GREEN, BLUE,
                    YELLOW, GREEN, GREEN,
                    GREEN, ORANGE, PINK),

            puzzle(YELLOW,
                    GRAY, YELLOW, YELLOW,
                    YELLOW, YELLOW, BLACK,
                    BLUE, BLUE, GRAY),

            puzzle(GRAY,
                    GRAY, GRAY, PINK,
                    BLUE, PURPLE, PURPLE,
                    GRAY, GRAY, GREEN),

            puzzle(YELLOW,
                    YELLOW, YELLOW, GREEN,
                    YELLOW, GRAY, YELLOW,
                    GRAY, BLUE, PINK),

            puzzle(PURPLE,
                    PURPLE, YELLOW, ORANGE,
                    PURPLE, BLACK, PURPLE,
                    ORANGE, BLUE, PURPLE),

            puzzle(GRAY,
                    GRAY, BLUE, GRAY,
                    GREEN, GRAY, YELLOW,
                    PINK, YELLOW, GRAY),

            puzzle(GRAY,
                    BLUE, GREEN, YELLOW,
                    GRAY, GRAY, GRAY,
                    BLACK, ORANGE, GRAY),

            puzzle(ORANGE,
                    ORANGE, ORANGE, PINK,
                    ORANGE, PURPLE, BLUE,
                    GRAY, GREEN, ORANGE)
    );

    static MoraJai puzzle(MoraJai.Color goal, MoraJai.Color... tiles)
    {
        return new MoraJai(List.of(tiles), List.of(tiles), goal);
    }
}
