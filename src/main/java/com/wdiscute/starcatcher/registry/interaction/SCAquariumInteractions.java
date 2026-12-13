package com.wdiscute.starcatcher.registry.interaction;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.nikdo53.neobackports.registry.DeferredHolder;
import net.nikdo53.neobackports.registry.DeferredRegisterTyped;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public interface SCAquariumInteractions
{
    DeferredRegisterTyped<AbstractInteraction> REGISTRY =
            DeferredRegisterTyped.create(Starcatcher.AQUARIUM_INTERACTION_KEY, Starcatcher.MOD_ID);

    DeferredHolder<AbstractInteraction, AbstractInteraction> SIMPLE = register("simple", SimpleInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> FACING = register("facing", FacingInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> LILY_PAD = register("lily_pad", LilyPadInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> CORAL_FAN = register("coral_fan", CoralFanInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> KELP = register("kelp", KelpInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> SEAGRASS = register("seagrass", SeagrassInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> SEA_PICKLE = register("sea_pickle", SeaPickleInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> BONE_MEAL = register("bone_meal", BoneMealInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> PATRICKS_HOUSE = register("patricks_house", () -> new ModelDecorationInteraction(Blocks.DRIPSTONE_BLOCK));
    DeferredHolder<AbstractInteraction, AbstractInteraction> SPONGEBOBS_HOUSE = register("spongebobs_house", () -> new ModelDecorationInteraction(Blocks.SPONGE));
    DeferredHolder<AbstractInteraction, AbstractInteraction> SQUIDWARDS_HOUSE = register("squidwards_house", () -> new ModelDecorationInteraction(Blocks.STONE));
    DeferredHolder<AbstractInteraction, AbstractInteraction> SUNKEN_CHEST = register("sunken_chest", SunkenChestInteraction::new);
    DeferredHolder<AbstractInteraction, AbstractInteraction> NAVAL_MINE = register("naval_mine", NavalMineInteraction::new);

    //boats
    Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> BOATS = registerBoats();

    //tackle box boats
    Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> TACKLE_BOX_BOATS = registerTackleBoxBoats();

    static Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> registerTackleBoxBoats()
    {
        Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> boats = new EnumMap<>(Boat.Type.class);
        for (Boat.Type type : Boat.Type.values())
        {
            //skip modded boat types (e.g. nomansland:maple)
            if (type.getName().contains(":")) continue;
            boats.put(type, register(type.getName() + "_tackle_box_boat", () -> new TackleBoxBoatInteraction(type)));
        }
        return boats;
    }

    static Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> registerBoats()
    {
        Map<Boat.Type, DeferredHolder<AbstractInteraction, AbstractInteraction>> boats = new EnumMap<>(Boat.Type.class);
        for (Boat.Type type : Boat.Type.values())
        {
            //skip modded boat types (e.g. nomansland:maple)
            if (type.getName().contains(":")) continue;
            boats.put(type, register(type.getName() + "_boat", () -> new BoatInteraction(type)));
        }
        return boats;
    }

    static DeferredHolder<AbstractInteraction, AbstractInteraction> register(String name, Supplier<AbstractInteraction> sup)
    {
        return REGISTRY.register(name, sup);
    }

    static void register(IEventBus eventBus)
    {
        REGISTRY.register(eventBus);
    }
}
