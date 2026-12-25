package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.blocks.*;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlock;
import com.wdiscute.starcatcher.blocks.calendar.CalendarBlock;
import com.wdiscute.starcatcher.blocks.clam.ClamBlock;
import com.wdiscute.starcatcher.blocks.clam.ConchBlock;
import com.wdiscute.starcatcher.blocks.clam.PearlBlock;
import com.wdiscute.starcatcher.blocks.display.DisplayBlock;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateBlock;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateBlockItem;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlock;
import com.wdiscute.starcatcher.blocks.stand.StandBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlock;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockItem;
import com.wdiscute.starcatcher.morajai.MoraJaiBlock;
import com.wdiscute.starcatcher.registry.items.HatItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.nikdo53.neobackports.io.components.DataComponents;
import net.nikdo53.neobackports.io.components.ItemContainerContents;
import net.nikdo53.neobackports.registry.DeferredBlock;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.function.Function;
import java.util.function.Supplier;

public interface SCBlocks
{
    DeferredRegisterTyped.Blocks BLOCKS = DeferredRegisterTyped.createBlocks(Starcatcher.MOD_ID);
    DeferredRegisterTyped.Blocks HATS = DeferredRegisterTyped.createBlocks(Starcatcher.MOD_ID);
    DeferredRegisterTyped.Blocks TACKLE_BOXES = DeferredRegisterTyped.createBlocks(Starcatcher.MOD_ID);
    DeferredRegisterTyped.Blocks FISH_PLAQUES = DeferredRegisterTyped.createBlocks(Starcatcher.MOD_ID);

    DeferredBlock<Block> TROPHY_OF_THE_OLDER_ANGLER = registerTrophy("trophy_of_the_older_angler", TrophyOfTheOlderAngler::new);
    DeferredBlock<Block> TROPHY_DIAMOND = registerTrophy("trophy_diamond", TrophyBlock::new);
    DeferredBlock<Block> TROPHY_EMERALD = registerTrophy("trophy_emerald", TrophyBlock::new);
    DeferredBlock<Block> TROPHY_GOLD = registerTrophy("trophy_gold", TrophyBlock::new);
    DeferredBlock<Block> TROPHY_IRON = registerTrophy("trophy_iron", TrophyBlock::new);
    DeferredBlock<Block> TROPHY_COPPER = registerTrophy("trophy_copper", TrophyBlock::new);

    DeferredBlock<Block> STAND = registerBlock("tournament_stand", StandBlock::new);

    DeferredBlock<Block> DISPLAY = registerBlock("display", DisplayBlock::new);

    DeferredBlock<Block> AQUARIUM = registerBlock("aquarium", AquariumBlock::new);

    DeferredBlock<Block> FISH_CRATE = registerFishCrate("fish_crate", FishCrateBlock::new);

    DeferredBlock<Block> MORA_JAI_BOX = BLOCKS.register("mora_jai_box", MoraJaiBlock::new);

    DeferredBlock<Block> CLAM = registerBlock("clam", ClamBlock::new);

    DeferredBlock<Block> CONCH = BLOCKS.register("conch", ConchBlock::new);

    DeferredBlock<Block> PEARL_BLOCK = BLOCKS.register("pearl", PearlBlock::new);

    DeferredBlock<Block> FISH_OF_THE_DAY_CALENDAR = registerBlock("fish_of_the_day_calendar", () -> new CalendarBlock(BlockBehaviour.Properties.of()));

    //plaques
    DeferredBlock<Block> OAK_FISH_PLAQUE = registerPlaque("oak_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> DARK_OAK_FISH_PLAQUE = registerPlaque("dark_oak_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> CHERRY_FISH_PLAQUE = registerPlaque("cherry_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> ACACIA_FISH_PLAQUE = registerPlaque("acacia_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> BAMBOO_FISH_PLAQUE = registerPlaque("bamboo_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> JUNGLE_FISH_PLAQUE = registerPlaque("jungle_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> BIRCH_FISH_PLAQUE = registerPlaque("birch_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> SPRUCE_FISH_PLAQUE = registerPlaque("spruce_fish_plaque", PlaqueBlock::new);
    DeferredBlock<Block> MANGROVE_FISH_PLAQUE = registerPlaque("mangrove_fish_plaque", PlaqueBlock::new);

    //tackle boxes
    DeferredBlock<Block> TACKLE_BOX = registerTackleBox("tackle_box", () -> new TackleBoxBlock(null, MapColor.TERRACOTTA_WHITE));
    DeferredBlock<Block> TACKLE_BOX_WHITE = registerTackleBox("tackle_box_white", () -> new TackleBoxBlock(DyeColor.WHITE, MapColor.SNOW));
    DeferredBlock<Block> TACKLE_BOX_LIME = registerTackleBox("tackle_box_lime", () -> new TackleBoxBlock(DyeColor.LIME, MapColor.COLOR_LIGHT_GREEN));
    DeferredBlock<Block> TACKLE_BOX_ORANGE = registerTackleBox("tackle_box_orange", () -> new TackleBoxBlock(DyeColor.ORANGE, MapColor.COLOR_ORANGE));
    DeferredBlock<Block> TACKLE_BOX_RED = registerTackleBox("tackle_box_red", () -> new TackleBoxBlock(DyeColor.RED, MapColor.COLOR_RED));
    DeferredBlock<Block> TACKLE_BOX_GRAY = registerTackleBox("tackle_box_gray", () -> new TackleBoxBlock(DyeColor.GRAY, MapColor.COLOR_GRAY));
    DeferredBlock<Block> TACKLE_BOX_LIGHT_GRAY = registerTackleBox("tackle_box_light_gray", () -> new TackleBoxBlock(DyeColor.LIGHT_GRAY, MapColor.COLOR_LIGHT_GRAY));
    DeferredBlock<Block> TACKLE_BOX_BLACK = registerTackleBox("tackle_box_black", () -> new TackleBoxBlock(DyeColor.BLACK, MapColor.COLOR_BLACK));
    DeferredBlock<Block> TACKLE_BOX_BROWN = registerTackleBox("tackle_box_brown", () -> new TackleBoxBlock(DyeColor.BROWN, MapColor.COLOR_BROWN));
    DeferredBlock<Block> TACKLE_BOX_YELLOW = registerTackleBox("tackle_box_yellow", () -> new TackleBoxBlock(DyeColor.YELLOW, MapColor.COLOR_YELLOW));
    DeferredBlock<Block> TACKLE_BOX_PINK = registerTackleBox("tackle_box_pink", () -> new TackleBoxBlock(DyeColor.PINK, MapColor.COLOR_PINK));
    DeferredBlock<Block> TACKLE_BOX_MAGENTA = registerTackleBox("tackle_box_magenta", () -> new TackleBoxBlock(DyeColor.MAGENTA, MapColor.COLOR_MAGENTA));
    DeferredBlock<Block> TACKLE_BOX_PURPLE = registerTackleBox("tackle_box_purple", () -> new TackleBoxBlock(DyeColor.PURPLE, MapColor.TERRACOTTA_PURPLE));
    DeferredBlock<Block> TACKLE_BOX_BLUE = registerTackleBox("tackle_box_blue", () -> new TackleBoxBlock(DyeColor.BLUE, MapColor.COLOR_BLUE));
    DeferredBlock<Block> TACKLE_BOX_LIGHT_BLUE = registerTackleBox("tackle_box_light_blue", () -> new TackleBoxBlock(DyeColor.LIGHT_BLUE, MapColor.COLOR_LIGHT_BLUE));
    DeferredBlock<Block> TACKLE_BOX_CYAN = registerTackleBox("tackle_box_cyan", () -> new TackleBoxBlock(DyeColor.CYAN, MapColor.COLOR_CYAN));
    DeferredBlock<Block> TACKLE_BOX_GREEN = registerTackleBox("tackle_box_green", () -> new TackleBoxBlock(DyeColor.GREEN, MapColor.COLOR_GREEN));

    //hats
    DeferredBlock<Block> FISHERMAN_HAT_WHITE = registerHat("fisherman_hat_white", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_LIME = registerHat("fisherman_hat_lime", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_ORANGE = registerHat("fisherman_hat_orange", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_RED = registerHat("fisherman_hat_red", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_GRAY = registerHat("fisherman_hat_gray", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_LIGHT_GRAY = registerHat("fisherman_hat_light_gray", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_BLACK = registerHat("fisherman_hat_black", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_BROWN = registerHat("fisherman_hat_brown", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_YELLOW = registerHat("fisherman_hat_yellow", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_PINK = registerHat("fisherman_hat_pink", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_MAGENTA = registerHat("fisherman_hat_magenta", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_PURPLE = registerHat("fisherman_hat_purple", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_BLUE = registerHat("fisherman_hat_blue", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_LIGHT_BLUE = registerHat("fisherman_hat_light_blue", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_CYAN = registerHat("fisherman_hat_cyan", HatBlock::new);
    DeferredBlock<Block> FISHERMAN_HAT_GREEN = registerHat("fisherman_hat_green", HatBlock::new);

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block)
    {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        SCItems.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerFishCrate(String name, Supplier<T> block)
    {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        SCItems.ITEMS.register(name, () -> new FishCrateBlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    private static DeferredBlock<Block> registerPlaque(String name, Function<BlockBehaviour.Properties, Block> block)
    {
        DeferredBlock<Block> toReturn = FISH_PLAQUES.registerBlock(name, block);
        SCItems.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerTrophy(String name, Supplier<T> block)
    {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        SCItems.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties().fireResistant()));
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerHat(String name, Supplier<T> block)
    {
        DeferredBlock<T> toReturn = HATS.register(name, block);
            SCItems.ITEMS.register(name, () -> new HatItem(toReturn.get()));
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerTackleBox(String name, Supplier<T> block)
    {
        DeferredBlock<T> toReturn = TACKLE_BOXES.register(name, block);
        SCItems.ITEMS.register(name, () -> new TackleBoxBlockItem(toReturn.get(), new Item.Properties()
                .stacksTo(1)
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
        ));
        return toReturn;
    }

    static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
        HATS.register(eventBus);
        TACKLE_BOXES.register(eventBus);
        FISH_PLAQUES.register(eventBus);
    }
}