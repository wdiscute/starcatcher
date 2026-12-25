package com.wdiscute.starcatcher.guide;

public enum Sort
{
    ALPHABETICAL_UP("gui.guide.sort.alphabetical_up"),
    ALPHABETICAL_DOWN("gui.guide.sort.alphabetical_down"),
    MOD_UP("gui.guide.sort.mod_up"),
    MOD_DOWN("gui.guide.sort.mod_down"),
    RARITY_UP("gui.guide.sort.rarity_up"),
    RARITY_DOWN("gui.guide.sort.rarity_down"),
    CAUGHT_UP("gui.guide.sort.caught_up"),
    CAUGHT_DOWN("gui.guide.sort.caught_down"),
    CAUGHT_GOLDEN_UP("gui.guide.sort.caught_golden_up"),
    CAUGHT_GOLDEN_DOWN("gui.guide.sort.caught_golden_down"),
    TIMES_CAUGHT_UP("gui.guide.sort.times_caught_up"),
    TIMES_CAUGHT_DOWN("gui.guide.sort.times_caught_down"),
    NEWEST_UP("gui.guide.sort.newest_up"),
    NEWEST_DOWN("gui.guide.sort.newest_down"),
    BIGGEST_UP("gui.guide.sort.biggest_up"),
    BIGGEST_DOWN("gui.guide.sort.biggest_down"),
    ;

    private static final Sort[] vals = values();

    private final String translationKey;

    String getTranslationKey()
    {
        return this.translationKey;
    }

    Sort(String translationKey)
    {
        this.translationKey = translationKey;
    }

    public Sort previous()
    {
        int lenght = vals.length;
        if (this.ordinal() == 0) return vals[lenght - 1];
        return vals[(this.ordinal() - 1) % lenght];
    }

    public Sort next()
    {
        int lenght = vals.length;
        return vals[(this.ordinal() + 1) % lenght];
    }
}
