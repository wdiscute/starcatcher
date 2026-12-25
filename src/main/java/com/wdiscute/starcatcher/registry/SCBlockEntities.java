package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.HatBlockEntity;
import com.wdiscute.starcatcher.blocks.aquarium.AquariumBlockEntity;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateBlockEntity;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockEntity;
import com.wdiscute.starcatcher.blocks.calendar.CalendarBlockEntity;
import com.wdiscute.starcatcher.blocks.clam.ClamBlockEntity;
import com.wdiscute.starcatcher.blocks.stand.StandBlockEntity;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockEntity;
import com.wdiscute.starcatcher.morajai.MoraJaiBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


public interface SCBlockEntities
{
    DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Starcatcher.MOD_ID);

    DeferredHolder<BlockEntityType<?>, BlockEntityType<StandBlockEntity>> STAND = BLOCK_ENTITIES.register("stand",
            () -> new BlockEntityType<>(StandBlockEntity::new, SCBlocks.STAND.get()));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayBlockEntity>> DISPLAY = BLOCK_ENTITIES.register("display",
            () -> new BlockEntityType<>(DisplayBlockEntity::new,
                    SCBlocks.DISPLAY.get()));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<AquariumBlockEntity>> AQUARIUM = BLOCK_ENTITIES.register("aquarium",
            () -> new BlockEntityType<>(AquariumBlockEntity::new,
                    SCBlocks.AQUARIUM.get()));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<FishCrateBlockEntity>> FISH_CRATE = BLOCK_ENTITIES.register("fish_crate",
            () -> new BlockEntityType<>(FishCrateBlockEntity::new,
                    SCBlocks.FISH_CRATE.get()));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<MoraJaiBlockEntity>> MORA_JAI_BOX = BLOCK_ENTITIES.register("mora_jai_box",
            () -> new BlockEntityType<>(MoraJaiBlockEntity::new,
                    SCBlocks.MORA_JAI_BOX.get()
            ));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<TackleBoxBlockEntity>> TACKLE_BOX = BLOCK_ENTITIES.register("tackle_box",
            () -> new BlockEntityType<>(TackleBoxBlockEntity::new,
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
            ));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<PlaqueBlockEntity>> FISH_PLAQUE = BLOCK_ENTITIES.register("fish_plaque",
            () -> new BlockEntityType<>(PlaqueBlockEntity::new,
                    SCBlocks.OAK_FISH_PLAQUE.get(),
                    SCBlocks.DARK_OAK_FISH_PLAQUE.get(),
                    SCBlocks.CHERRY_FISH_PLAQUE.get(),
                    SCBlocks.ACACIA_FISH_PLAQUE.get(),
                    SCBlocks.BAMBOO_FISH_PLAQUE.get(),
                    SCBlocks.JUNGLE_FISH_PLAQUE.get(),
                    SCBlocks.BIRCH_FISH_PLAQUE.get(),
                    SCBlocks.MANGROVE_FISH_PLAQUE.get(),
                    SCBlocks.SPRUCE_FISH_PLAQUE.get(),
                    SCBlocks.PALE_OAK_FISH_PLAQUE.get(),
                    SCBlocks.POPLAR_FISH_PLAQUE.get()
            ));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<CalendarBlockEntity>> FISH_OF_THE_DAY_CALENDAR = BLOCK_ENTITIES.register("fish_of_the_day_calendar",
            () -> new BlockEntityType<>(CalendarBlockEntity::new,
                    SCBlocks.FISH_OF_THE_DAY_CALENDAR.get()
            ));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<ClamBlockEntity>> CLAM = BLOCK_ENTITIES.register("clam",
            () -> new BlockEntityType<>(ClamBlockEntity::new,
                    SCBlocks.CLAM.get(),
                    SCBlocks.CONCH.get()
            ));

    DeferredHolder<BlockEntityType<?>, BlockEntityType<HatBlockEntity>> HAT = BLOCK_ENTITIES.register("hat",
            () -> new BlockEntityType<>(HatBlockEntity::new,
                    SCBlocks.HATS.getEntries().stream().map(o -> (Block) o.get()).toArray(Block[]::new)
            ));

    static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
