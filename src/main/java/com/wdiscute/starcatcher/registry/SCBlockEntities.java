package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.HatBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.clam.ClamBlockEntity;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateBlockEntity;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockEntity;
import com.wdiscute.starcatcher.blocks.calendar.CalendarBlockEntity;
import com.wdiscute.starcatcher.blocks.stand.StandBlockEntity;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockEntity;
import com.wdiscute.starcatcher.morajai.MoraJaiBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.function.Supplier;

public interface SCBlockEntities
{
    DeferredRegisterTyped<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegisterTyped.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Starcatcher.MOD_ID);

    Supplier<BlockEntityType<StandBlockEntity>> STAND = BLOCK_ENTITIES.register("stand",
            () -> BlockEntityType.Builder.of(StandBlockEntity::new,
                            SCBlocks.STAND.get()
                    ).build(null));

    Supplier<BlockEntityType<DisplayBlockEntity>> DISPLAY = BLOCK_ENTITIES.register("display",
            () -> BlockEntityType.Builder.of(DisplayBlockEntity::new,
                    SCBlocks.DISPLAY.get()
            ).build(null));

    Supplier<BlockEntityType<AquariumBlockEntity>> AQUARIUM = BLOCK_ENTITIES.register("aquarium",
            () -> BlockEntityType.Builder.of(AquariumBlockEntity::new,
                    SCBlocks.AQUARIUM.get()
            ).build(null));

    Supplier<BlockEntityType<FishCrateBlockEntity>> FISH_CRATE = BLOCK_ENTITIES.register("fish_crate",
            () -> BlockEntityType.Builder.of(FishCrateBlockEntity::new,
                    SCBlocks.FISH_CRATE.get()
            ).build(null));

    Supplier<BlockEntityType<MoraJaiBlockEntity>> MORA_JAI_BOX = BLOCK_ENTITIES.register("mora_jai_box",
            () -> BlockEntityType.Builder.of(MoraJaiBlockEntity::new,
                    SCBlocks.MORA_JAI_BOX.get()
            ).build(null));

    Supplier<BlockEntityType<TackleBoxBlockEntity>> TACKLE_BOX = BLOCK_ENTITIES.register("tackle_box",
            () -> BlockEntityType.Builder.of(TackleBoxBlockEntity::new,
                    SCBlocks.TACKLE_BOX.get(),
                    SCBlocks.TACKLE_BOX_WHITE.get(),
                    SCBlocks.TACKLE_BOX_LIME.get(),
                    SCBlocks.TACKLE_BOX_ORANGE.get(),
                    SCBlocks.TACKLE_BOX_RED.get(),
                    SCBlocks.TACKLE_BOX_GRAY.get(),
                    SCBlocks.TACKLE_BOX_LIGHT_GRAY.get(),
                    SCBlocks.TACKLE_BOX_BLACK.get(),
                    SCBlocks.TACKLE_BOX_BROWN.get(),
                    SCBlocks.TACKLE_BOX_YELLOW.get(),
                    SCBlocks.TACKLE_BOX_PINK.get(),
                    SCBlocks.TACKLE_BOX_MAGENTA.get(),
                    SCBlocks.TACKLE_BOX_PURPLE.get(),
                    SCBlocks.TACKLE_BOX_BLUE.get(),
                    SCBlocks.TACKLE_BOX_LIGHT_BLUE.get(),
                    SCBlocks.TACKLE_BOX_CYAN.get(),
                    SCBlocks.TACKLE_BOX_GREEN.get()
            ).build(null));

    Supplier<BlockEntityType<PlaqueBlockEntity>> FISH_PLAQUE = BLOCK_ENTITIES.register("fish_plaque",
            () -> BlockEntityType.Builder.of(PlaqueBlockEntity::new,
                    SCBlocks.OAK_FISH_PLAQUE.get(),
                    SCBlocks.DARK_OAK_FISH_PLAQUE.get(),
                    SCBlocks.CHERRY_FISH_PLAQUE.get(),
                    SCBlocks.ACACIA_FISH_PLAQUE.get(),
                    SCBlocks.BAMBOO_FISH_PLAQUE.get(),
                    SCBlocks.JUNGLE_FISH_PLAQUE.get(),
                    SCBlocks.BIRCH_FISH_PLAQUE.get(),
                    SCBlocks.MANGROVE_FISH_PLAQUE.get(),
                    SCBlocks.SPRUCE_FISH_PLAQUE.get()
            ).build(null));

    Supplier<BlockEntityType<CalendarBlockEntity>> FISH_OF_THE_DAY_CALENDAR = BLOCK_ENTITIES.register("fish_of_the_day_calendar",
            () -> BlockEntityType.Builder.of(CalendarBlockEntity::new,
                    SCBlocks.FISH_OF_THE_DAY_CALENDAR.get()
            ).build(null));

    Supplier<BlockEntityType<ClamBlockEntity>> CLAM = BLOCK_ENTITIES.register("clam",
            () -> BlockEntityType.Builder.of(ClamBlockEntity::new,
                    SCBlocks.CLAM.get(),
                    SCBlocks.CONCH.get()
            ).build(null));

    Supplier<BlockEntityType<HatBlockEntity>> HAT = BLOCK_ENTITIES.register("hat",
            () -> BlockEntityType.Builder.of(HatBlockEntity::new,
                    SCBlocks.HATS.getEntries().stream().map(o -> (Block) o.get()).toArray(Block[]::new)
            ).build(null));

    static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
