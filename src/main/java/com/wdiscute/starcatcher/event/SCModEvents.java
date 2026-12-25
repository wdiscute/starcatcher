package com.wdiscute.starcatcher.event;

import com.wdiscute.sellingbin.event.SBevents;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.data.network.*;
import com.wdiscute.starcatcher.data.network.tournament.CBActiveTournamentUpdatePayload;
import com.wdiscute.starcatcher.data.network.tournament.CBClearTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBTournamentAnnouncementPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBFinishedTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBRequestFinishedTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandRemovePlayerPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandTournamentNameChangePayload;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.messageinabottle.BrokenBottleEntity;
import com.wdiscute.starcatcher.messageinabottle.letter.BottledLetterEntity;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.trigger.FishCaughtTrigger;
import com.wdiscute.starcatcher.trigger.TournamentFinishedTrigger;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DataPackRegistryEvent;
import net.minecraftforge.registries.NewRegistryEvent;
import net.nikdo53.neobackports.event.RegisterDataMapTypesEvent;
import net.nikdo53.neobackports.event.RegisterPayloadHandlersEvent;
import net.nikdo53.neobackports.io.networking.PayloadRegistrar;
import net.nikdo53.neobackports.registry.ForgeRegistryHelper;

import java.util.List;

@Mod.EventBusSubscriber(modid = Starcatcher.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SCModEvents
{
    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get(), StatFormatter.TIME);
            SCCriterionTriggers.FISH = CriteriaTriggers.register(new FishCaughtTrigger());
            SCCriterionTriggers.TOURNAMENT = CriteriaTriggers.register(new TournamentFinishedTrigger());

            //angler's might, awkward potion + any legendary fish (strict nbt ingredient so only awkward potions work)
            BrewingRecipeRegistry.addRecipe(
                    StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD)),
                    Ingredient.of(SCTags.LEGENDARY_FISHES),
                    PotionUtils.setPotion(new ItemStack(Items.POTION), SCPotions.ANGLERS_MIGHT.get()));

            //long angler's might, every potion type since forge has no generic potion mix
            for (Item item : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION))
                BrewingRecipeRegistry.addRecipe(
                        StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(item), SCPotions.ANGLERS_MIGHT.get())),
                        Ingredient.of(Items.REDSTONE),
                        PotionUtils.setPotion(new ItemStack(item), SCPotions.LONG_ANGLERS_MIGHT.get()));

            //same as vanilla fish buckets
            DispenserBlock.registerBehavior(SCItems.STARCAUGHT_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.COD_BUCKET));
            DispenserBlock.registerBehavior(SCItems.STARCAUGHT_LAVA_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.COD_BUCKET));

            //thrown like splash potions
            DispenserBlock.registerBehavior(SCItems.BROKEN_BOTTLE, new AbstractProjectileDispenseBehavior()
            {
                @Override
                protected Projectile getProjectile(Level level, Position pos, ItemStack stack)
                {
                    BrokenBottleEntity bottleEntity = new BrokenBottleEntity(level, pos.x(), pos.y(), pos.z());
                    bottleEntity.setItem(stack);
                    return bottleEntity;
                }
            });
            DispenserBlock.registerBehavior(SCItems.BOTTLED_LETTER, new AbstractProjectileDispenseBehavior()
            {
                @Override
                protected Projectile getProjectile(Level level, Position pos, ItemStack stack)
                {
                    BottledLetterEntity bottleEntity = new BottledLetterEntity(level, pos.x(), pos.y(), pos.z());
                    bottleEntity.setItem(stack);
                    return bottleEntity;
                }
            });

            //bone meal drops worms on farmland, vanilla behaviour on everything else
            DispenseItemBehavior boneMeal = DispenserBlock.DISPENSER_REGISTRY.get(Items.BONE_MEAL);
            DispenserBlock.registerBehavior(Items.BONE_MEAL, (source, stack) ->
            {
                if (!stack.is(SCTags.HAS_FARMLAND_INTERACTION)) return boneMeal.dispense(source, stack);
                if (!SCConfig.ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS.get()) return boneMeal.dispense(source, stack);

                Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
                if (!BonemealInteractionEntry.dropRandom(source.getLevel(), source.getPos().relative(facing))) return boneMeal.dispense(source, stack);

                stack.shrink(1);

                //dispense sound and smoke
                source.getLevel().levelEvent(1000, source.getPos(), 0);
                source.getLevel().levelEvent(2000, source.getPos(), facing.get3DDataValue());
                return stack;
            });
        });
    }

    @SubscribeEvent
    public static void addPackFinders(AddPackFindersEvent event)
    {
        PackSource packSource = new SBevents.DefaultPackSource()
        {
            @Override
            public boolean shouldAddAutomatically()
            {
                return true;
            }
        };

        //create
        event.addPackFinders(
                Starcatcher.rl("compat/create"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Create Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //tide
        event.addPackFinders(
                Starcatcher.rl("compat/tide"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Tide Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //nether depths upgrade
        event.addPackFinders(
                Starcatcher.rl("compat/netherdepthsupgrade"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Nether Depths Upgrade Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //aquaculture
        event.addPackFinders(
                Starcatcher.rl("compat/aquaculture"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Aquaculture Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //unusual fish
        event.addPackFinders(
                Starcatcher.rl("compat/unusualfishmod"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Unusual Fish Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //fish of thieves
        event.addPackFinders(
                Starcatcher.rl("compat/fishofthieves"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Fish of Thieves Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //upgrade aquatic
        event.addPackFinders(
                Starcatcher.rl("compat/upgrade_aquatic"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Upgrade Aquatic Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //spawn
        event.addPackFinders(
                Starcatcher.rl("compat/spawn"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Spawn Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //critters and companions
        event.addPackFinders(
                Starcatcher.rl("compat/crittersandcompanions"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Critters and Companions Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //environmental
        event.addPackFinders(
                Starcatcher.rl("compat/environmental"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Environmental Compat"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        //vanilla backport, on top so it overrides pale pinfish to the pale garden
        if (ModList.get().isLoaded("vanillabackport"))
            event.addPackFinders(
                    Starcatcher.rl("compat/vanillabackport"),
                    PackType.SERVER_DATA,
                    Component.literal("Starcatcher - Vanilla Backport Compat"),
                    packSource,
                    false,
                    Pack.Position.TOP
            );


        //
        //                 ,--. ,--. ,--.                      ,--.    ,--.
        //  ,---.   ,---.  |  | |  | `--' ,--,--,   ,---.      |  |-.  `--' ,--,--,
        // (  .-'  | .-. : |  | |  | ,--. |      \ | .-. |     | .-. ' ,--. |      \
        // .-'  `) \   --. |  | |  | |  | |  ||  | ' '-' '     | `-' | |  | |  ||  |
        // `----'   `----' `--' `--' `--' `--''--' .`-  /       `---'  `--' `--''--'
        //                                         `---'

        event.addPackFinders(
                Starcatcher.rl("compat/selling_bin_emeralds"),
                PackType.SERVER_DATA,
                Component.literal("Starcatcher - Emeralds"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );

        event.addPackFinders(
                Starcatcher.rl("compat/selling_bin_fishes"),
                PackType.SERVER_DATA,
                Component.literal("Selling Bin - Fishes"),
                packSource,
                false,
                Pack.Position.BOTTOM
        );
    }

    @SubscribeEvent
    public static void addRegistry(NewRegistryEvent event)
    {
        ForgeRegistryHelper.getInstance(Starcatcher.SWEETSPOT_BEHAVIOUR)
                .create(event, reg -> Starcatcher.SWEETSPOT_BEHAVIOUR_REGISTRY = reg);

        ForgeRegistryHelper.getInstance(Starcatcher.TACKLE_SKIN)
                .create(event, reg -> Starcatcher.TACKLE_SKIN_REGISTRY = reg);

        ForgeRegistryHelper.getInstance(Starcatcher.FISH_RESTRICTIONS)
                .create(event, reg -> Starcatcher.FISH_RESTRICTIONS_REGISTRY = reg);

        ForgeRegistryHelper.getInstance(Starcatcher.AQUARIUM_INTERACTION_KEY)
                .create(event, reg -> Starcatcher.AQUARIUM_INTERACTION = reg, b -> b.setDefaultKey(Starcatcher.rl("simple")));
    }

    @SubscribeEvent
    public static void addDatapackRegistry(DataPackRegistryEvent.NewRegistry event)
    {
        event.dataPackRegistry(
                Starcatcher.FISH_REGISTRY_KEY, FishProperties.CODEC, FishProperties.CODEC);
    }

    @SubscribeEvent
    public static void registerDataMaps(RegisterDataMapTypesEvent event)
    {
        event.register(SCDataMaps.AQUARIUM_DECORATION);
        event.register(SCDataMaps.AQUARIUM_GROUND);
        event.register(SCDataMaps.TACKLE_SKIN);
        event.register(SCDataMaps.TREASURE);
        event.register(SCDataMaps.STAR);
        event.register(SCDataMaps.MESSAGE_BACKGROUND);

        event.register(SCDataMaps.ITEM_MODIFIERS);
        event.register(SCDataMaps.ENCHANTMENT_MODIFIERS);
        event.register(SCDataMaps.EFFECT_MODIFIERS);
    }

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event)
    {
        final PayloadRegistrar registrar = event.registrar("1", Starcatcher.MOD_ID);
        registrar.playToClient(
                CBFishingStartedPayload.TYPE,
                CBFishingStartedPayload.STREAM_CODEC,
                CBFishingStartedPayload::handle
        );

        registrar.playToClient(
                CBMoraJaiLootPayload.TYPE,
                CBMoraJaiLootPayload.STREAM_CODEC,
                CBMoraJaiLootPayload::handle
        );

        registrar.playToClient(
                CBEnableDebugPayload.TYPE,
                CBEnableDebugPayload.STREAM_CODEC,
                CBEnableDebugPayload::handle
        );

        registrar.playToServer(
                SBFishingCompletedPayload.TYPE,
                SBFishingCompletedPayload.STREAM_CODEC,
                SBFishingCompletedPayload::handle
        );

        registrar.playToClient(
                CBFishCaughtNotifsPayload.TYPE,
                CBFishCaughtNotifsPayload.STREAM_CODEC,
                CBFishCaughtNotifsPayload::handle
        );

        registrar.playToServer(
                SBFPsSeenPayload.TYPE,
                SBFPsSeenPayload.STREAM_CODEC,
                SBFPsSeenPayload::handle
        );

        registrar.playToServer(
                SBStandTournamentNameChangePayload.TYPE,
                SBStandTournamentNameChangePayload.STREAM_CODEC,
                SBStandTournamentNameChangePayload::handle
        );

        registrar.playToServer(
                SBStandRemovePlayerPayload.TYPE,
                SBStandRemovePlayerPayload.STREAM_CODEC,
                SBStandRemovePlayerPayload::handle
        );

        registrar.playToServer(
                SBRequestFinishedTournamentPayload.TYPE,
                SBRequestFinishedTournamentPayload.STREAM_CODEC,
                SBRequestFinishedTournamentPayload::handle
        );

        registrar.playToClient(
                CBActiveTournamentUpdatePayload.TYPE,
                CBActiveTournamentUpdatePayload.STREAM_CODEC,
                CBActiveTournamentUpdatePayload::handle
        );

        registrar.playToClient(
                CBClearTournamentPayload.TYPE,
                CBClearTournamentPayload.STREAM_CODEC,
                CBClearTournamentPayload::handle
        );

        registrar.playToServer(
                SignGuidePayload.TYPE,
                SignGuidePayload.STREAM_CODEC,
                SignGuidePayload::handle
        );

        registrar.playToServer(
                SBSpeedReaderPayload.TYPE,
                SBSpeedReaderPayload.STREAM_CODEC,
                SBSpeedReaderPayload::handle
        );

        registrar.playToClient(
                CBFishOfTheDayPayload.TYPE,
                CBFishOfTheDayPayload.STREAM_CODEC,
                CBFishOfTheDayPayload::handle
        );

        registrar.playToClient(
                CBTournamentAnnouncementPayload.TYPE,
                CBTournamentAnnouncementPayload.STREAM_CODEC,
                CBTournamentAnnouncementPayload::handle
        );

        registrar.playToClient(
                CBFinishedTournamentPayload.TYPE,
                CBFinishedTournamentPayload.STREAM_CODEC,
                CBFinishedTournamentPayload::handle
        );

        registrar.playToServer(
                SBTrackFishPayload.TYPE,
                SBTrackFishPayload.STREAM_CODEC,
                SBTrackFishPayload::handle
        );

        registrar.playToServer(
                SBSetEditableMessagePayload.TYPE,
                SBSetEditableMessagePayload.STREAM_CODEC,
                SBSetEditableMessagePayload::handle
        );

        registrar.playToClient(
                CBOpenEditableMessagePayload.TYPE,
                CBOpenEditableMessagePayload.STREAM_CODEC,
                CBOpenEditableMessagePayload::handle
        );

        registrar.playToClient(
                CBOpenMessagePayload.TYPE,
                CBOpenMessagePayload.STREAM_CODEC,
                CBOpenMessagePayload::handle
        );

        registrar.playToClient(
                CBPlayerStructuresPayload.TYPE,
                CBPlayerStructuresPayload.STREAM_CODEC,
                CBPlayerStructuresPayload::handle
        );

        registrar.playToServer(
                SBGuideOpenedPayload.TYPE,
                SBGuideOpenedPayload.STREAM_CODEC,
                SBGuideOpenedPayload::handle
        );

        registrar.playToClient(
                CBLeaderboardPayload.TYPE,
                CBLeaderboardPayload.STREAM_CODEC,
                CBLeaderboardPayload::handle
        );

        registrar.playToClient(
                CBFishCrateContentsPayload.TYPE,
                CBFishCrateContentsPayload.STREAM_CODEC,
                CBFishCrateContentsPayload::handle
        );

        registrar.playToClient(
                CBFishCrateChangePayload.TYPE,
                CBFishCrateChangePayload.STREAM_CODEC,
                CBFishCrateChangePayload::handle
        );

        registrar.playToServer(
                SBFishCrateClickPayload.TYPE,
                SBFishCrateClickPayload.STREAM_CODEC,
                SBFishCrateClickPayload::handle
        );
    }

    @SubscribeEvent
    public static void modifyDefaultAttributes(EntityAttributeModificationEvent event)
    {
        SCAttributes.REGISTRY.getEntries().forEach(o -> event.add(EntityType.PLAYER, o.value(), 1.0));
    }

    @SubscribeEvent
    public static void entityAttributes(EntityAttributeCreationEvent event)
    {
        event.put(SCEntities.FISH.get(), FishEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event)
    {
        //water or lava, only when natural spawning is enabled
        event.register(
                SCEntities.FISH.get(),
                SpawnPlacements.Type.create("STARCATCHER_FISH", (level, bp, type) -> level.getFluidState(bp).is(FluidTags.WATER) || level.getFluidState(bp).is(FluidTags.LAVA)),
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, bp, random) -> SCConfig.ENABLE_NATURAL_SPAWNING.get(),
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }
}
