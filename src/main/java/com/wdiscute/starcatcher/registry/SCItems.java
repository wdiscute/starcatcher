package com.wdiscute.starcatcher.registry;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity;
import com.wdiscute.starcatcher.blocks.clam.ConchItem;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatItem;
import com.wdiscute.starcatcher.compat.CreateCompat;
import com.wdiscute.starcatcher.guide.FishingGuideItem;
import com.wdiscute.starcatcher.messageinabottle.letter.BottledLetterItem;
import com.wdiscute.starcatcher.messageinabottle.letter.LetterItem;
import com.wdiscute.starcatcher.messageinabottle.message.MessageInABottleItem;
import com.wdiscute.starcatcher.messageinabottle.message.MessageItem;
import com.wdiscute.starcatcher.morajai.MoraJaiItem;
import com.wdiscute.starcatcher.registry.items.*;
import com.wdiscute.starcatcher.messageinabottle.*;
import com.wdiscute.utils.item.BasicItem;
import com.wdiscute.utils.item.FireResistantBasicItem;
import com.wdiscute.utils.item.SingleStackBasicItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface SCItems
{
    static void registerExtraItems()
    {
        CreateCompat.register();
    }

    DeferredRegister.Items ITEMS = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items NON_BUCKETABLE_FISH_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items BUCKETABLE_FISHES_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items NON_FISH_FISH_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items TEMPLATES_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items RODS_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items HOOKS_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items BOBBERS_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);
    DeferredRegister.Items TACKLE_BOX_BOAT_REGISTRY = DeferredRegister.createItems(Starcatcher.MOD_ID);

    DeferredItem<Item> MISSINGNO = ITEMS.registerItem("missingno", BasicItem::new);
    DeferredItem<Item> UNKNOWN_FISH = ITEMS.registerItem("unknown_fish", BasicItem::new);

    DeferredItem<Item> GUIDE = ITEMS.registerItem("starcatcher_guide", FishingGuideItem::new);

    DeferredItem<Item> FISH_RADAR = ITEMS.registerItem("fish_radar", SingleStackBasicItem::new);

    DeferredItem<Item> SETTINGS = ITEMS.registerItem("settings", BasicItem::new);
    DeferredItem<Item> TREASURE = ITEMS.registerItem("treasure", BasicItem::new);
    DeferredItem<Item> MORA_JAI_BOX = ITEMS.registerItem("mora_jai_box", MoraJaiItem::new);

    //tackle box boats
    DeferredItem<Item> OAK_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("oak_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.OAK_BOAT), TackleBoxBoatEntity.Type.OAK));
    DeferredItem<Item> SPRUCE_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("spruce_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.SPRUCE_BOAT), TackleBoxBoatEntity.Type.SPRUCE));
    DeferredItem<Item> BIRCH_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("birch_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.BIRCH_BOAT), TackleBoxBoatEntity.Type.BIRCH));
    DeferredItem<Item> JUNGLE_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("jungle_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.JUNGLE_BOAT), TackleBoxBoatEntity.Type.JUNGLE));
    DeferredItem<Item> ACACIA_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("acacia_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.ACACIA_BOAT), TackleBoxBoatEntity.Type.ACACIA));
    DeferredItem<Item> CHERRY_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("cherry_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.CHERRY_BOAT), TackleBoxBoatEntity.Type.CHERRY));
    DeferredItem<Item> DARK_OAK_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("dark_oak_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.DARK_OAK_BOAT), TackleBoxBoatEntity.Type.DARK_OAK));
    DeferredItem<Item> MANGROVE_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("mangrove_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.MANGROVE_BOAT), TackleBoxBoatEntity.Type.MANGROVE));
    DeferredItem<Item> BAMBOO_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("bamboo_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.BAMBOO_RAFT), TackleBoxBoatEntity.Type.BAMBOO));
    DeferredItem<Item> PALE_OAK_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("pale_oak_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.PALE_OAK_BOAT), TackleBoxBoatEntity.Type.PALE_OAK));
    DeferredItem<Item> POPLAR_TACKLE_BOX_BOAT = TACKLE_BOX_BOAT_REGISTRY.registerItem("poplar_tackle_box_boat", (p) -> new TackleBoxBoatItem(p.craftRemainder(Items.POPLAR_BOAT), TackleBoxBoatEntity.Type.POPLAR));

    //hooks
    DeferredItem<Item> HOOK = HOOKS_REGISTRY.registerItem("hook", SingleStackBasicItem::new);
    DeferredItem<Item> AMETHYST_HOOK = HOOKS_REGISTRY.registerItem("amethyst_hook", SingleStackBasicItem::new);
    DeferredItem<Item> SHINY_HOOK = HOOKS_REGISTRY.registerItem("shiny_hook", SingleStackBasicItem::new);
    DeferredItem<Item> GOLD_HOOK = HOOKS_REGISTRY.registerItem("gold_hook", SingleStackBasicItem::new);
    DeferredItem<Item> MOSSY_HOOK = HOOKS_REGISTRY.registerItem("mossy_hook", SingleStackBasicItem::new);
    DeferredItem<Item> STONE_HOOK = HOOKS_REGISTRY.registerItem("stone_hook", SingleStackBasicItem::new);
    DeferredItem<Item> SPLIT_HOOK = HOOKS_REGISTRY.registerItem("split_hook", SingleStackBasicItem::new);
    DeferredItem<Item> HEAVY_HOOK = HOOKS_REGISTRY.registerItem("heavy_hook", SingleStackBasicItem::new);
    DeferredItem<Item> VANILLA_HOOK = HOOKS_REGISTRY.registerItem("vanilla_hook", SingleStackBasicItem::new);
    DeferredItem<Item> COPPER_HOOK = HOOKS_REGISTRY.registerItem("copper_hook", SingleStackBasicItem::new);
    DeferredItem<Item> EXPOSED_COPPER_HOOK = HOOKS_REGISTRY.registerItem("exposed_copper_hook", SingleStackBasicItem::new);
    DeferredItem<Item> WEATHERED_COPPER_HOOK = HOOKS_REGISTRY.registerItem("weathered_copper_hook", SingleStackBasicItem::new);
    DeferredItem<Item> OXIDISED_COPPER_HOOK = HOOKS_REGISTRY.registerItem("oxidised_copper_hook", SingleStackBasicItem::new);
    DeferredItem<Item> ECHOING_HOOK = HOOKS_REGISTRY.registerItem("echoing_hook", SingleStackBasicItem::new);
    DeferredItem<Item> FROZEN_HOOK = HOOKS_REGISTRY.registerItem("frozen_hook", SingleStackBasicItem::new);
    DeferredItem<Item> RUSTY_HOOK = HOOKS_REGISTRY.registerItem("rusty_hook", SingleStackBasicItem::new);
    DeferredItem<Item> WOOD_HOOK = HOOKS_REGISTRY.registerItem("wood_hook", SingleStackBasicItem::new);

    //bobbers
    DeferredItem<Item> BOBBER = BOBBERS_REGISTRY.registerItem("bobber", SingleStackBasicItem::new);
    DeferredItem<Item> STEADY_BOBBER = BOBBERS_REGISTRY.registerItem("steady_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> CLEAR_BOBBER = BOBBERS_REGISTRY.registerItem("clear_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> DRIPSTONE_BOBBER = BOBBERS_REGISTRY.registerItem("dripstone_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> VANILLA_BOBBER = BOBBERS_REGISTRY.registerItem("vanilla_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> LEAF_BOBBER = BOBBERS_REGISTRY.registerItem("leaf_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> SLIMEY_BOBBER = BOBBERS_REGISTRY.registerItem("slimey_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> GLOWING_BOBBER = BOBBERS_REGISTRY.registerItem("glowing_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> GOLDEN_BOBBER = BOBBERS_REGISTRY.registerItem("golden_bobber", SingleStackBasicItem::new);
    DeferredItem<Item> CLOUD_BOBBER = BOBBERS_REGISTRY.registerItem("cloud_bobber", SingleStackBasicItem::new);

    //baits
    DeferredItem<Item> WORM = ITEMS.registerItem("worm", (p) -> new BasicItem(p.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    DeferredItem<Item> ALMIGHTY_WORM = ITEMS.registerItem("almighty_worm", (p) -> new BasicItem(p.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    DeferredItem<Item> SEEKING_WORM = ITEMS.registerItem("seeking_worm", (p) -> new BasicItem(p.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));

    DeferredItem<Item> GUNPOWDER_BAIT = ITEMS.registerItem("gunpowder_bait", BasicItem::new);
    DeferredItem<Item> CHERRY_BAIT = ITEMS.registerItem("cherry_bait", BasicItem::new);
    DeferredItem<Item> LUSH_BAIT = ITEMS.registerItem("lush_bait", BasicItem::new);
    DeferredItem<Item> SCULK_BAIT = ITEMS.registerItem("sculk_bait", BasicItem::new);
    DeferredItem<Item> DRIPSTONE_BAIT = ITEMS.registerItem("dripstone_bait", BasicItem::new);
    DeferredItem<Item> MURKWATER_BAIT = ITEMS.registerItem("murkwater_bait", BasicItem::new);
    DeferredItem<Item> LEGENDARY_BAIT = ITEMS.registerItem("legendary_bait", BasicItem::new);
    DeferredItem<Item> METEOROLOGICAL_BAIT = ITEMS.registerItem("meteorological_bait", BasicItem::new);
    DeferredItem<Item> TARGETED_BAIT = ITEMS.registerItem("targeted_bait", TargetedBaitItem::new);


    //tackle templates
    DeferredItem<Item> PEARL_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("pearl_smithing_template", BasicItem::new);
    DeferredItem<Item> KIMBE_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("kimbe_smithing_template", BasicItem::new);
    DeferredItem<Item> COLORFUL_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("colorful_smithing_template", BasicItem::new);
    DeferredItem<Item> CLEAR_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("clear_smithing_template", BasicItem::new);
    DeferredItem<Item> FROG_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("frog_smithing_template", BasicItem::new);
    DeferredItem<Item> KING_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("king_smithing_template", BasicItem::new);
    DeferredItem<Item> VALLEY_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("valley_smithing_template", BasicItem::new);
    DeferredItem<Item> SURVIVOR_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("survivor_smithing_template", BasicItem::new);

    //skin templates
    DeferredItem<Item> NATURALIST_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("naturalist_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> ICEBORN_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("iceborn_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> MAGMAFORGED_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("magmaforged_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> SLIMED_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("slimed_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> SHARKTOOTH_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("sharktooth_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> AZURE_CRYSTAL_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("azure_crystal_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> BAMBOO_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("bamboo_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> OBSIDIAN_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("obsidian_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> BONER_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("boner_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> SKY_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("sky_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> LUSH_GLOWBERRY_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("lush_glowberry_skin_smithing_template", BasicItem::new);
    DeferredItem<Item> HUMBLE_SKIN_SMITHING_TEMPLATE = TEMPLATES_REGISTRY.registerItem("humble_skin_smithing_template", BasicItem::new);


    //rods
    DeferredItem<Item> ROD = RODS_REGISTRY.registerItem("starcatcher_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> NATURALIST_ROD = RODS_REGISTRY.registerItem("naturalist_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> ICEBORN_ROD = RODS_REGISTRY.registerItem("iceborn_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> MAGMAFORGED_ROD = RODS_REGISTRY.registerItem("magmaforged_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> SLIMED_ROD = RODS_REGISTRY.registerItem("slimed_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> SHARKTOOTH_ROD = RODS_REGISTRY.registerItem("sharktooth_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> AZURE_CRYSTAL_ROD = RODS_REGISTRY.registerItem("azure_crystal_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> BAMBOO_ROD = RODS_REGISTRY.registerItem("bamboo_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> OBSIDIAN_ROD = RODS_REGISTRY.registerItem("obsidian_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> BONER_ROD = RODS_REGISTRY.registerItem("boner_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> SKY_ROD = RODS_REGISTRY.registerItem("sky_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> LUSH_GLOWBERRY_ROD = RODS_REGISTRY.registerItem("lush_glowberry_rod", StarcatcherFishingRodItem::new);
    DeferredItem<Item> HUMBLE_ROD = RODS_REGISTRY.registerItem("humble_rod", StarcatcherFishingRodItem::new);

    //secrets
    DeferredItem<Item> LETTER = ITEMS.registerItem("letter", LetterItem::new);
    DeferredItem<Item> BOTTLED_LETTER = ITEMS.registerItem("bottled_letter", (p) -> new BottledLetterItem(p.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)));

    DeferredItem<Item> MESSAGE_IN_A_BOTTLE = ITEMS.registerItem("message_in_a_bottle", MessageInABottleItem::new);
    DeferredItem<Item> MESSAGE = ITEMS.registerItem("message", MessageItem::new);

    DeferredItem<Item> BROKEN_BOTTLE = ITEMS.registerItem("broken_bottle", (p) -> new BrokenBottleItem(p.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE)));


    DeferredItem<Item> FISH_BONES = ITEMS.registerItem("fish_bones", BasicItem::new);
    DeferredItem<Item> CONCH = ITEMS.registerItem("conch", (p) -> new ConchItem(SCBlocks.CONCH.get(), p));
    DeferredItem<Item> PEARL = ITEMS.registerItem("pearl", (p) -> new BlockItem(SCBlocks.PEARL_BLOCK.get(), p));

    //
    //  ,---. ,--.         ,--.
    // /  .-' `--'  ,---.  |  ,---.   ,---.   ,---.
    // |  `-, ,--. (  .-'  |  .-.  | | .-. : (  .-'
    // |  .-' |  | .-'  `) |  | |  | \   --. .-'  `)
    // `--'   `--' `----'  `--' `--'  `----' `----'
    //

    //lake
    DeferredItem<Item> BOOT = ITEMS.registerItem("boot", BasicItem::new);

    DeferredItem<Item> OBIDONTIEE = registerBucketFish("obidontiee"); //kimbe
    DeferredItem<Item> DRIFTFIN = registerBucketFish("driftfin");
    DeferredItem<Item> RAINFIN = registerBucketFish("rainfin");
    DeferredItem<Item> ROCKGILL = registerBucketFish("rockgill");
    DeferredItem<Item> PEAKDWELLER = registerBucketFish("peakdweller");

    DeferredItem<Item> SILVERVEIL_PERCH = registerBucketFish("silverveil_perch");
    DeferredItem<Item> ELDERSCALE = registerBucketFish("elderscale");
    DeferredItem<Item> SUNNY_STURGEON = registerBucketFish("sunny_sturgeon");

    DeferredItem<Item> TWILIGHT_KOI = registerBucketFish("twilight_koi");
    DeferredItem<Item> RIPPLE_CATFISH = registerBucketFish("ripple_catfish");
    DeferredItem<Item> SUN_SEEKING_CARP = registerBucketFish("sun_seeking_carp");

    DeferredItem<Item> THUNDER_BASS = registerBucketFish("thunder_bass");
    DeferredItem<Item> LIGHTNING_BASS = registerBucketFish("lightning_bass");

    //cold lake
    DeferredItem<Item> FROSTJAW_TROUT = registerBucketFish("frostjaw_trout");

    DeferredItem<Item> CRYSTALBACK_TROUT = registerBucketFish("crystalback_trout");

    DeferredItem<Item> WINTERY_PIKE = registerBucketFish("wintery_pike");

    DeferredItem<Item> BLUE_ICE_PIKE = registerBucketFish("blue_ice_pike");

    DeferredItem<Item> AURORA = registerBucketFish("aurora");

    //warm lake (desert/badlands etc)
    DeferredItem<Item> SANDTAIL = registerBucketFish("sandtail");
    DeferredItem<Item> SCORCHFISH = registerBucketFish("scorchfish");

    DeferredItem<Item> MIRAGE_CARP = registerBucketFish("mirage_carp");

    DeferredItem<Item> AGAVE_BREAM = registerBucketFish("agave_bream"); //mangosteeen

    DeferredItem<Item> CACTIFISH = registerBucketFish("cactifish");

    DeferredItem<Item> OASIS_STURGEON = registerBucketFish("oasis_sturgeon");

    //swamp
    DeferredItem<Item> MOSSY_BOOT = ITEMS.registerItem("mossy_boot", MossyBootItem::new);

    DeferredItem<Item> SLUDGE_CATFISH = registerBucketFish("sludge_catfish");

    DeferredItem<Item> LILY_SNAPPER = registerBucketFish("lily_snapper");

    DeferredItem<Item> SAGE_CATFISH = registerBucketFish("sage_catfish");

    //darkoak_forest
    DeferredItem<Item> PALE_CARP = registerBucketFish("pale_carp");
    DeferredItem<Item> PALE_PINFISH = registerBucketFish("pale_pinfish");
    DeferredItem<Item> PINFISH = registerBucketFish("pinfish");


    //cherry grove
    DeferredItem<Item> BLOSSOMFISH = registerBucketFish("blossomfish");
    DeferredItem<Item> PETALDRIFT_CARP = registerBucketFish("petaldrift_carp");
    DeferredItem<Item> PINK_KOI = registerBucketFish("pink_koi");
    DeferredItem<Item> MORGANITE = registerBucketFish("morganite");
    DeferredItem<Item> ROSE_SIAMESE_FISH = registerBucketFish("rose_siamese_fish");
    DeferredItem<Item> VESANI = registerBucketFish("vesani"); //vesani (my sister)

    //flower forest
    DeferredItem<Item> PETAL_BASS = registerBucketFish("petal_bass");

    //sunflower field
    DeferredItem<Item> SUNFLOWER_CARP = registerBucketFish("sunflower_carp");

    //clouds
    DeferredItem<Item> CLOUDFIN = registerBucketFish("cloudfin"); //wd

    //icy mountain
    DeferredItem<Item> CRYSTALBACK_STURGEON = registerBucketFish("crystalback_sturgeon");
    DeferredItem<Item> ICETOOTH_STURGEON = registerBucketFish("icetooth_sturgeon");
    DeferredItem<Item> BOREAL = registerBucketFish("boreal");
    DeferredItem<Item> CRYSTALBACK_BOREAL = registerBucketFish("crystalback_boreal");

    //rivers
    DeferredItem<Item> SILVERFIN_PIKE = registerBucketFish("silverfin_pike");
    DeferredItem<Item> CARPENJOE = registerBucketFish("carpenjoe");
    DeferredItem<Item> WILLOW_BREAM = registerBucketFish("willow_bream");
    DeferredItem<Item> DRIFTING_BREAM = registerBucketFish("drifting_bream");
    DeferredItem<Item> DOWNFALL_BREAM = registerBucketFish("downfall_bream");
    DeferredItem<Item> HOLLOWBELLY_DARTER = registerBucketFish("hollowbelly_darter");
    DeferredItem<Item> MISTBACK_CHUB = registerBucketFish("mistback_chub");
    DeferredItem<Item> BLUEGIGI = registerBucketFish("bluegigi");
    DeferredItem<Item> DRIED_SEAWEED = ITEMS.registerItem("dried_seaweed", BasicItem::new);

    //icy river
    DeferredItem<Item> FROSTGILL_CHUB = registerBucketFish("frostgill_chub");
    DeferredItem<Item> CRYSTALBACK_MINNOW = registerBucketFish("crystalback_minnow");
    DeferredItem<Item> MOTHFISH = registerBucketFish("mothfish"); //UrMoth on discord
    DeferredItem<Item> AZURE_CRYSTALBACK_MINNOW = registerBucketFish("azure_crystalback_minnow");
    DeferredItem<Item> BLUE_CRYSTAL_FIN = registerBucketFish("blue_crystal_fin");

    //ocean
    DeferredItem<Item> BLUE_HERRING = registerBucketFish("blue_herring");
    DeferredItem<Item> IRONJAW_HERRING = registerBucketFish("ironjaw_herring");
    DeferredItem<Item> DEEPJAW_HERRING = registerBucketFish("deepjaw_herring");
    DeferredItem<Item> DUSKTAIL_SNAPPER = registerBucketFish("dusktail_snapper");
    DeferredItem<Item> JOEL = registerBucketFish("joel");
    DeferredItem<Item> REDSCALED_TUNA = registerBucketFish("redscaled_tuna");
    DeferredItem<Item> BIGEYE_TUNA = registerBucketFish("bigeye_tuna");
    DeferredItem<Item> SEA_BASS = registerBucketFish("sea_bass");

    //icy ocean
    DeferredItem<Item> GLIMMERGILL = registerBucketFish("glimmergill");
    DeferredItem<Item> CRYOSPINE = registerBucketFish("cryospine");
    DeferredItem<Item> LILAC_MINNOW = registerBucketFish("lilac_minnow");
    DeferredItem<Item> FROSTBIT_JELLY = registerNonFishFish("frostbit_jelly");
    DeferredItem<Item> KING_OF_THE_FROST = registerNonFishFish("king_of_the_frost");
    DeferredItem<Item> OCULI = ITEMS.registerItem("oculi", BasicItem::new);

    //mushroom islands
    DeferredItem<Item> SHROOMFISH = registerBucketFish("shroomfish");
    DeferredItem<Item> SPOREFISH = registerBucketFish("sporefish");
    DeferredItem<Item> PURE_STRAIN = registerBucketFish("pure_strain");

    //underground
    DeferredItem<Item> GOLD_FAN = registerBucketFish("gold_fan");
    DeferredItem<Item> GEODE_EEL = registerNonFishFish("geode_eel");

    //caves
    DeferredItem<Item> WHITEVEIL = registerBucketFish("whiteveil");
    DeferredItem<Item> BLACK_EEL = registerNonFishFish("black_eel");
    DeferredItem<Item> AMETHYSTBACK = registerBucketFish("amethystback");
    DeferredItem<Item> STONEFISH = registerBucketFish("stonefish");

    //dripstone caves
    DeferredItem<Item> FOSSILIZED_ANGELFISH = registerBucketFish("fossilized_angelfish");
    DeferredItem<Item> DRIPFIN = registerBucketFish("dripfin");
    DeferredItem<Item> YELLOWSTONE_FISH = registerBucketFish("yellowstone_fish");

    //lush caves
    DeferredItem<Item> LUSH_PIKE = registerBucketFish("lush_pike");
    DeferredItem<Item> VIVID_MOSS = registerBucketFish("vivid_moss");
    DeferredItem<Item> THE_QUARRISH = registerBucketFish("the_quarrish"); // quaris on twitch
    DeferredItem<Item> SHADOWFIN = registerBucketFish("shadowfin"); //grimmshadow_blades
    DeferredItem<Item> MOSSFIN = registerBucketFish("mossfin"); //nya

    //bamboo
    DeferredItem<Item> LIVID_BAMBOO = registerBucketFish("livid_bamboo");

    //deepslate
    DeferredItem<Item> GHOSTLY_PIKE = registerBucketFish("ghostly_pike");
    DeferredItem<Item> AQUAMARINE_PIKE = registerBucketFish("aquamarine_pike");
    DeferredItem<Item> GARNET_MACKEREL = registerBucketFish("garnet_mackerel");
    DeferredItem<Item> BRIGHT_AMETHYST_SNAPPER = registerBucketFish("bright_amethyst_snapper");
    DeferredItem<Item> DARK_AMETHYST_SNAPPER = registerBucketFish("dark_amethyst_snapper");
    DeferredItem<Item> DEEPSLATEFISH = registerBucketFish("deepslatefish");

    //deep dark
    DeferredItem<Item> SCULKFISH = registerBucketFish("sculkfish");
    DeferredItem<Item> WARD = registerBucketFish("ward");
    DeferredItem<Item> GLOWING_DARK = registerBucketFish("glowing_dark");

    //overworld surface lava
    DeferredItem<Item> SUNEATER = registerLavaBucketFish("suneater");
    DeferredItem<Item> PYROTROUT = registerLavaBucketFish("pyrotrout");
    DeferredItem<Item> OBSIDIAN_EEL = registerNonFishFish("obsidian_eel", true);

    //overworld underground lava
    DeferredItem<Item> MOLTEN_SHRIMP = registerNonFishFish("molten_shrimp", true);
    DeferredItem<Item> OBSIDIAN_CRAB = registerNonFishFish("obsidian_crab", true);

    //overworld deepslate lava
    DeferredItem<Item> SCORCHED_BLOODSUCKER = registerNonFishFish("scorched_bloodsucker", true);
    DeferredItem<Item> MOLTEN_DEEPSLATE_CRAB = registerNonFishFish("molten_deepslate_crab", true);

    //nether
    DeferredItem<Item> EMBERGILL = registerLavaBucketFish("embergill");
    DeferredItem<Item> SCALDING_PIKE = registerLavaBucketFish("scalding_pike");
    DeferredItem<Item> CINDER_SQUID = registerNonFishFish("cinder_squid", true);
    DeferredItem<Item> LAVA_CRAB = registerNonFishFish("lava_crab", true);
    DeferredItem<Item> MAGMA_FISH = registerLavaBucketFish("magma_fish");
    DeferredItem<Item> GLOWSTONE_SEEKER = registerLavaBucketFish("glowstone_seeker");
    DeferredItem<Item> GLOWSTONE_PUFFERFISH = registerLavaBucketFish("glowstone_pufferfish");
    DeferredItem<Item> WILLISH = registerLavaBucketFish("willish"); //will scammer on twitch

    DeferredItem<Item> CERBERAY = registerLavaBucketFish("cerberay"); //nikdo53 <3

    DeferredItem<Item> LAVA_CRAB_CLAW = ITEMS.registerItem("lava_crab_claw", FireResistantBasicItem::new);

    //the end
    DeferredItem<Item> CHARFISH = registerBucketFish("charfish"); //char-something on twitch
    DeferredItem<Item> CHORUS_CRAB = registerNonFishFish("chorus_crab");
    DeferredItem<Item> END_GLOW = registerBucketFish("end_glow");
    DeferredItem<Item> DREAMLINER = registerBucketFish("dreamliner"); //_void_pointer on discord
    DeferredItem<Item> VOIDBITER = registerBucketFish("voidbiter");
    DeferredItem<Item> PURPLE_CARP = registerBucketFish("purple_carp");
    DeferredItem<Item> VOIDFIN = registerBucketFish("voidfin");
    DeferredItem<Item> SPACEJELLY = registerNonFishFish("spacejelly");
    DeferredItem<Item> CHORUS_MINNOW = registerBucketFish("chorus_minnow");
    DeferredItem<Item> NEBULA_SQUID = registerNonFishFish("nebula_squid");


    //bucket
    DeferredItem<Item> STARCAUGHT_BUCKET = ITEMS.registerItem("starcaught_bucket", (p) -> new StarcaughtBucket(p.dispensed(DispenseBehaviorIds.FILLED_BUCKET), Fluids.WATER));
    DeferredItem<Item> STARCAUGHT_LAVA_BUCKET = ITEMS.registerItem("starcaught_lava_bucket", (p) -> new StarcaughtBucket(p.fireResistant().dispensed(DispenseBehaviorIds.FILLED_BUCKET), Fluids.LAVA));

    DeferredItem<Item> STARCAUGHT_FISH = ITEMS.registerItem("starcaught_fish", (p) -> new Item(p.usingConvertsTo(SCItems.FISH_BONES.get()).food(SCFoodProperties.BASIC_RAW_FISH)));
    DeferredItem<Item> COOKED_STARCAUGHT_FISH = ITEMS.registerItem("cooked_starcaught_fish", (p) -> new Item(p.usingConvertsTo(SCItems.FISH_BONES.get()).food(SCFoodProperties.BASIC_COOKED_FISH)));

    static DeferredItem<Item> registerNonFishFish(String name)
    {
        return registerNonFishFish(name, false);
    }

    static DeferredItem<Item> registerNonFishFish(String name, boolean fireResistant)
    {
        if (fireResistant)
            return NON_FISH_FISH_REGISTRY.registerItem(name, FireResistantBasicItem::new);
        else
            return NON_FISH_FISH_REGISTRY.registerItem(name, BasicItem::new);
    }

    static DeferredItem<Item> registerBucketFish(String name)
    {
        return BUCKETABLE_FISHES_REGISTRY.registerItem(name, (p) -> new FishItem(p.food(SCFoodProperties.BASIC_RAW_FISH)));
    }

    static DeferredItem<Item> registerLavaBucketFish(String name)
    {
        return BUCKETABLE_FISHES_REGISTRY.registerItem(name, (p) -> new FireResistantFishItem(p.food(SCFoodProperties.BASIC_RAW_FISH)));
    }

    static DeferredItem<Item> registerNonBucketFish(String name)
    {
        return registerNonBucketFish(name, false);
    }

    static DeferredItem<Item> registerNonBucketFish(String name, boolean fireResistant)
    {
        if (fireResistant)
            return NON_BUCKETABLE_FISH_REGISTRY.registerItem(name, (p) -> new FishItem(p.fireResistant()));
        else
            return NON_BUCKETABLE_FISH_REGISTRY.registerItem(name, FishItem::new);
    }

    static void register(IEventBus modEventBus)
    {
        ITEMS.register(modEventBus);
        NON_BUCKETABLE_FISH_REGISTRY.register(modEventBus);
        BUCKETABLE_FISHES_REGISTRY.register(modEventBus);
        NON_FISH_FISH_REGISTRY.register(modEventBus);
        TEMPLATES_REGISTRY.register(modEventBus);
        BOBBERS_REGISTRY.register(modEventBus);
        HOOKS_REGISTRY.register(modEventBus);
        RODS_REGISTRY.register(modEventBus);
        TACKLE_BOX_BOAT_REGISTRY.register(modEventBus);
    }
}
