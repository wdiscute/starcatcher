package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public interface SCSounds
{
    DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Starcatcher.MOD_ID);


    Supplier<SoundEvent> KING_HEHEHA = registerSoundEvent("king_heheha");
    Supplier<SoundEvent> KING_CRY = registerSoundEvent("king_cry");
    Supplier<SoundEvent> KING_GRR = registerSoundEvent("king_grr");

    Supplier<SoundEvent> VALLEY_BITING = registerSoundEvent("valley_biting");
    Supplier<SoundEvent> VALLEY_CAST = registerSoundEvent("valley_cast");
    Supplier<SoundEvent> VALLEY_FAILED = registerSoundEvent("valley_failed");
    Supplier<SoundEvent> VALLEY_MISSED = registerSoundEvent("valley_missed");
    Supplier<SoundEvent> VALLEY_BOOP = registerSoundEvent("valley_boop");
    Supplier<SoundEvent> VALLEY_REEL = registerSoundEvent("valley_reel");
    Supplier<SoundEvent> VALLEY_MINIGAME_STARTS = registerSoundEvent("valley_minigame_starts");

    Supplier<SoundEvent> SURVIVOR_BITING = registerSoundEvent("survivor_biting");
    Supplier<SoundEvent> SURVIVOR_MINIGAME_STARTS = registerSoundEvent("survivor_minigame_starts");

    //tackle box
    Supplier<SoundEvent> TACKLE_BOX_OPEN = registerSoundEvent("tackle_box_open");
    Supplier<SoundEvent> TACKLE_BOX_OPEN_BARREL = registerSoundEvent("tackle_box_open_barrel");
    Supplier<SoundEvent> TACKLE_BOX_OPEN_CHAIN = registerSoundEvent("tackle_box_open_chain");
    Supplier<SoundEvent> TACKLE_BOX_CLOSE = registerSoundEvent("tackle_box_close");
    Supplier<SoundEvent> TACKLE_BOX_CLOSE_CHAIN = registerSoundEvent("tackle_box_close_chain");
    Supplier<SoundEvent> TACKLE_BOX_CLOSE_SNOW = registerSoundEvent("tackle_box_close_snow");

    //minigame
    Supplier<SoundEvent> MINIGAME_MISS = registerSoundEvent("minigame_miss");
    Supplier<SoundEvent> MINIGAME_SWEET_SPOT_HIT = registerSoundEvent("minigame_sweet_spot_hit");
    Supplier<SoundEvent> MINIGAME_TREASURE_HIT = registerSoundEvent("minigame_treasure_hit");
    Supplier<SoundEvent> MINIGAME_TNT_HIT = registerSoundEvent("minigame_tnt_hit");
    Supplier<SoundEvent> MINIGAME_CLOUD_HIT = registerSoundEvent("minigame_cloud_hit");
    Supplier<SoundEvent> MINIGAME_CLOUD_MISS = registerSoundEvent("minigame_cloud_miss");
    Supplier<SoundEvent> MINIGAME_DRIPSTONE_MISS = registerSoundEvent("minigame_dripstone_miss");
    Supplier<SoundEvent> MINIGAME_DRIPSTONE_FALL = registerSoundEvent("minigame_dripstone_fall");
    Supplier<SoundEvent> MINIGAME_LEAF_HIT = registerSoundEvent("minigame_leaf_hit");
    Supplier<SoundEvent> MINIGAME_LEAF_APPEAR = registerSoundEvent("minigame_leaf_appear");
    Supplier<SoundEvent> MINIGAME_MUSHROOM_HIT = registerSoundEvent("minigame_mushroom_hit");
    Supplier<SoundEvent> MINIGAME_BOUNCE_BACK = registerSoundEvent("minigame_bounce_back");
    Supplier<SoundEvent> MINIGAME_MISS_FORGIVEN = registerSoundEvent("minigame_miss_forgiven");
    Supplier<SoundEvent> MINIGAME_HANDLE_BURN = registerSoundEvent("minigame_handle_burn");
    Supplier<SoundEvent> MINIGAME_HANDLE_BURN_SHOOT = registerSoundEvent("minigame_handle_burn_shoot");
    Supplier<SoundEvent> MINIGAME_HANDLE_BURN_EXTINGUISH = registerSoundEvent("minigame_handle_burn_extinguish");
    Supplier<SoundEvent> MINIGAME_HANDLE_FREEZE = registerSoundEvent("minigame_handle_freeze");
    Supplier<SoundEvent> MINIGAME_HANDLE_FREEZE_SNOW = registerSoundEvent("minigame_handle_freeze_snow");
    Supplier<SoundEvent> MINIGAME_HANDLE_LAYER = registerSoundEvent("minigame_handle_layer");
    Supplier<SoundEvent> MINIGAME_DARKNESS = registerSoundEvent("minigame_darkness");
    Supplier<SoundEvent> MINIGAME_TELEPORT = registerSoundEvent("minigame_teleport");
    Supplier<SoundEvent> MINIGAME_TELEPORT_MISS = registerSoundEvent("minigame_teleport_miss");

    //tackle skins
    Supplier<SoundEvent> TACKLE_SKIN_CATCH = registerSoundEvent("tackle_skin_catch");
    Supplier<SoundEvent> TACKLE_SKIN_FAIL = registerSoundEvent("tackle_skin_fail");

    Supplier<SoundEvent> FROG_TACKLE_CROAK = registerSoundEvent("frog_tackle_croak");
    Supplier<SoundEvent> FROG_TACKLE_FAIL = registerSoundEvent("frog_tackle_fail");

    Supplier<SoundEvent> PEARL_TACKLE_CAST = registerSoundEvent("pearl_tackle_cast");
    Supplier<SoundEvent> PEARL_TACKLE_CATCH = registerSoundEvent("pearl_tackle_catch");

    //guide & ui, ui_ ones have no subtitle
    Supplier<SoundEvent> PAGE_TURN = registerSoundEvent("page_turn");
    Supplier<SoundEvent> UI_CLICK = registerSoundEvent("ui_click");
    Supplier<SoundEvent> UI_GLASS_LAYER = registerSoundEvent("ui_glass_layer");
    Supplier<SoundEvent> UI_AMETHYST_LAYER = registerSoundEvent("ui_amethyst_layer");
    Supplier<SoundEvent> GUIDE_TRACK_FISH = registerSoundEvent("guide_track_fish");
    Supplier<SoundEvent> GUIDE_COMPASS = registerSoundEvent("guide_compass");
    Supplier<SoundEvent> STAND_MEDAL = registerSoundEvent("stand_medal");
    Supplier<SoundEvent> GOLDEN_FISH_CAUGHT = registerSoundEvent("golden_fish_caught");

    //message in a bottle
    Supplier<SoundEvent> BOTTLE_THROW = registerSoundEvent("bottle_throw");
    Supplier<SoundEvent> BOTTLE_THROW_WHOOSH = registerSoundEvent("bottle_throw_whoosh");
    Supplier<SoundEvent> BOTTLE_SHATTER = registerSoundEvent("bottle_shatter");
    Supplier<SoundEvent> BOTTLE_OPEN = registerSoundEvent("bottle_open");

    //conch horn
    Supplier<SoundEvent> CONCH_HORN = registerSoundEvent("conch_horn");

    //pearl block
    DeferredHolder<SoundEvent, SoundEvent> PEARL_BREAK = registerSoundEvent("pearl_break");
    DeferredHolder<SoundEvent, SoundEvent> PEARL_STEP = registerSoundEvent("pearl_step");
    DeferredHolder<SoundEvent, SoundEvent> PEARL_PLACE = registerSoundEvent("pearl_place");
    DeferredHolder<SoundEvent, SoundEvent> PEARL_HIT = registerSoundEvent("pearl_hit");
    DeferredHolder<SoundEvent, SoundEvent> PEARL_FALL = registerSoundEvent("pearl_fall");
    ResourceKey<BlockSoundSet> PEARL = ResourceKey.create(Registries.BLOCK_SOUND_SET, Starcatcher.rl("pearl"));

    private static DeferredHolder<SoundEvent, SoundEvent> registerSoundEvent(String name) {
        Identifier id = Starcatcher.rl(name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }

}
