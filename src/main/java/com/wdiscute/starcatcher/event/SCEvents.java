package com.wdiscute.starcatcher.event;

import com.wdiscute.sellingbin.event.SBevents;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.compat.curios.CuriosCompat;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.data.FishRestrictionModifier;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateItemHandler;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxItemHandler;
import com.wdiscute.starcatcher.data.network.tournament.CBFinishedTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.CBTournamentAnnouncementPayload;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.data.TournamentSavedData;
import com.wdiscute.utils.MaybeStack;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.data.network.*;
import com.wdiscute.starcatcher.data.network.tournament.CBActiveTournamentUpdatePayload;
import com.wdiscute.starcatcher.data.network.tournament.CBClearTournamentPayload;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.data.network.tournament.SBRequestFinishedTournamentPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandRemovePlayerPayload;
import com.wdiscute.starcatcher.data.network.tournament.SBStandTournamentNameChangePayload;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.network.chat.Component;
import com.wdiscute.starcatcher.blocks.display.DisplayBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Starcatcher.MOD_ID)
public class SCEvents
{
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
    public static void registerBrewingRecipes(RegisterBrewingRecipesEvent event)
    {
        PotionBrewing.Builder builder = event.getBuilder();

        //angler's might, awkward potion + any legendary fish (needs a component ingredient so only awkward potions work)
        builder.addRecipe(
                DataComponentIngredient.of(false, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD)),
                Ingredient.of(SCTags.LEGENDARY_FISHES),
                PotionContents.createItemStack(Items.POTION, SCPotions.ANGLERS_MIGHT));

        //long angler's might
        builder.addMix(SCPotions.ANGLERS_MIGHT, Items.REDSTONE, SCPotions.LONG_ANGLERS_MIGHT);
    }

    @SubscribeEvent
    public static void lightningStrike(EntityJoinLevelEvent event)
    {
        //lightning striking a display revives the fish inside into an entity
        if (event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof LightningBolt bolt)) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        //same as vanilla's strike position, the block the bolt is standing on
        BlockPos strikePos = BlockPos.containing(bolt.position().x, bolt.position().y - 1.0E-6, bolt.position().z);

        //revive every display up to 3 blocks around the strike
        for (BlockPos pos : BlockPos.betweenClosed(strikePos.offset(-3, -3, -3), strikePos.offset(3, 3, 3)))
            DisplayBlock.reviveFish(level, pos.immutable());
    }

    @SubscribeEvent
    public static void anvilUpdate(AnvilUpdateEvent event)
    {
        //combining two rods in an anvil deletes the hook, bobber and bait of the second one
        if (event.getLeft().is(SCTags.RODS) && event.getRight().is(SCTags.RODS))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void itemFished(ItemFishedEvent event)
    {
        if (!SCConfig.GIVE_ROD.get()) return;
        Player player = event.getHookEntity().getPlayerOwner();
        if (SCDataAttachments.get(player, SCDataAttachments.FISHING_BOB).isEmpty())
        {
            if (!FishingGuideAttachment.getFishedRod(player))
            {
                FishingGuideAttachment.setFishedRod(player, true);

                FishingHook bobber = event.getHookEntity();

                Vec3 vec3 = FishApi.getDirectionToPlayer(bobber.position(), player).add(0, 0.7, 0);

                //fished rod comes with a wood hook, set explicitly so the default iron hook on existing rods doesnt change
                ItemStack rod = SCItems.ROD.toStack();
                SCDataComponents.set(rod, SCDataComponents.HOOK, new MaybeStack(SCItems.WOOD_HOOK.get()));

                ItemEntity rodFished = new ItemEntity(player.level(),
                        bobber.position().x, bobber.position().y + 1.2f, bobber.position().z,
                        rod);

                ItemEntity guideFished = new ItemEntity(player.level(),
                        bobber.position().x, bobber.position().y + 1.2f, bobber.position().z,
                        SCItems.GUIDE.toStack());

                rodFished.setDeltaMovement(vec3);
                guideFished.setDeltaMovement(vec3);

                bobber.level().addFreshEntity(guideFished);
                bobber.level().addFreshEntity(rodFished);
            }
        }
    }

    @SubscribeEvent
    public static void addCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SCBlockEntities.TACKLE_BOX.get(),
                (be, side) -> new TackleBoxItemHandler(be.container, side));

        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, SCEntities.TACKLE_BOX_BOAT_ENTITY.get(),
                (boat, side) -> new TackleBoxItemHandler(boat.container, side));

        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SCBlockEntities.FISH_CRATE.get(), (be, side) -> new FishCrateItemHandler(be));
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event)
    {
        //mora jai box loot for jei and emi
        CBMoraJaiLootPayload payload = new CBMoraJaiLootPayload(MoraJaiLoot.getAll(event.getPlayerList().getServer()));
        event.getRelevantPlayers().forEach(o -> PacketDistributor.sendToPlayer(o, payload));
    }

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent event)
    {
        TournamentSavedData data = TournamentSavedData.get(event.getServer().overworld());
        TournamentHandler.setAll(data.getTournaments());
        TournamentHandler.setUnseenResults(data.getUnseenResults());
        TournamentHandler.setPendingItems(data.getPendingItems());
    }

    @SubscribeEvent
    public static void serverStopping(ServerStoppingEvent event)
    {
        TournamentHandler.save(event.getServer());
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            Stats.CUSTOM.get(SCStats.TICKS_SPENT_FISHING.get(), StatFormatter.TIME);

            //same as vanilla fish buckets
            DispenserBlock.registerBehavior(SCItems.STARCAUGHT_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.COD_BUCKET));
            DispenserBlock.registerBehavior(SCItems.STARCAUGHT_LAVA_BUCKET, DispenserBlock.DISPENSER_REGISTRY.get(Items.COD_BUCKET));

            //thrown like splash potions
            DispenserBlock.registerProjectileBehavior(SCItems.BROKEN_BOTTLE);
            DispenserBlock.registerProjectileBehavior(SCItems.BOTTLED_LETTER);

            //bone meal drops worms on farmland, vanilla behaviour on everything else
            DispenseItemBehavior boneMeal = DispenserBlock.DISPENSER_REGISTRY.get(Items.BONE_MEAL);
            DispenserBlock.registerBehavior(Items.BONE_MEAL, (source, stack) ->
            {
                if (!stack.is(SCTags.HAS_FARMLAND_INTERACTION)) return boneMeal.dispense(source, stack);
                if (!SCConfig.ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS.get()) return boneMeal.dispense(source, stack);

                Direction facing = source.state().getValue(DispenserBlock.FACING);
                if (!BonemealInteractionEntry.dropRandom(source.level(), source.pos().relative(facing))) return boneMeal.dispense(source, stack);

                stack.shrink(1);

                //dispense sound and smoke
                source.level().levelEvent(1000, source.pos(), 0);
                source.level().levelEvent(2000, source.pos(), facing.get3DDataValue());
                return stack;
            });
        });
    }

    @SubscribeEvent
    public static void removeFishFromSpawns(LevelEvent.PotentialSpawns event)
    {
        //leaves vanilla fish spawns untouched when natural spawning is off
        if (SCConfig.ENABLE_NATURAL_SPAWNING.get()) return;
        if (event.getMobCategory() != SCEntities.FISH.get().getCategory()) return;

        for (MobSpawnSettings.SpawnerData data : List.copyOf(event.getSpawnerDataList()))
        {
            if (data.type == SCEntities.FISH.get())
                event.removeSpawnerData(data);
        }
    }

    @SubscribeEvent
    public static void levelTick(ServerTickEvent.Post event)
    {
        TournamentHandler.tick(event);
        FishOfTheDay.tick(event.getServer());
    }

    @SubscribeEvent
    public static void syncStructuresForLayers(PlayerTickEvent.Post event)
    {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;

        List<ItemStack> stacks = new ArrayList<>(sp.getInventory().armor);
        stacks.add(sp.getMainHandItem());
        stacks.add(sp.getOffhandItem());
        if (CuriosCompat.isLoaded())
            stacks.addAll(CuriosCompat.getItems(sp));

        //radar or tracker showing
        if (stacks.stream().anyMatch(o -> o.is(SCTags.HAS_RADAR_LAYER) || o.is(SCTags.HAS_TRACKER_LAYER)))
            CBPlayerStructuresPayload.send(sp, false);
    }

    @SubscribeEvent
    public static void awardHatInCurioSlot(PlayerTickEvent.Post event)
    {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;
        if (!CuriosCompat.isLoaded()) return;

        if (CuriosCompat.getItems(sp).stream().anyMatch(o -> o.is(SCTags.HATS)))
        {
            AdvancementHolder advancement = sp.server.getAdvancements().get(Starcatcher.rl("wear_hat"));
            if (advancement != null)
                sp.getAdvancements().award(advancement, "wear_hat");
        }
    }

    @SubscribeEvent
    public static void addCommand(RegisterCommandsEvent event)
    {
        SCCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer sp)
        {
            //cancel standalone minigame so its callback isn't left waiting
            FishApi.cancelMinigame(sp);

            //final scores for the leaderboard
            LeaderboardSavedData.update(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event)
    {
        //tournament refunds and prizes from while dead
        if (event.getEntity() instanceof ServerPlayer sp)
            TournamentHandler.givePendingItems(sp);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event)
    {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer sp)
        {
            //send stats for guide book
            sp.getStats().sendStats(sp);

            //tournament
            var tournament = TournamentHandler.getTournamentForPlayer(sp);
            if (tournament != null)
                TournamentHandler.sendActiveTournamentUpdateToClient(sp, tournament);
            else
                TournamentHandler.clearTournamentToClient(sp);

            //results of tournaments that ended while offline
            TournamentHandler.sendUnseenResults(sp);

            //refunds and prizes from while offline
            TournamentHandler.givePendingItems(sp);

            //fish of the day for guide
            FishOfTheDay.syncToPlayer(sp);

            //scores for the leaderboard
            LeaderboardSavedData.update(sp);

            //guide
            if (SCConfig.GIVE_GUIDE.get() && !FishingGuideAttachment.getReceivedGuide(player))
            {
                //drops if the inventory is full
                sp.getInventory().placeItemBackInInventory(new ItemStack(SCItems.GUIDE.get()));
                FishingGuideAttachment.setReceivedGuide(player, true);
            }
        }
    }


    @SubscribeEvent
    public static void addRegistry(NewRegistryEvent event)
    {
        event.register(Starcatcher.SWEETSPOT_BEHAVIOUR_REGISTRY);
        event.register(Starcatcher.TACKLE_SKIN_REGISTRY);
        event.register(Starcatcher.FISH_RESTRICTIONS_REGISTRY);
        event.register(Starcatcher.AQUARIUM_INTERACTION);
    }

    @SubscribeEvent
    public static void addDatapackRegistry(DataPackRegistryEvent.NewRegistry event)
    {
        event.dataPackRegistry(
                Starcatcher.FISH_REGISTRY_KEY, FishProperties.CODEC, FishProperties.CODEC,
                builder -> builder.maxId(512));
    }

    @SubscribeEvent
    public static void linkFishesToRegistry(TagsUpdatedEvent event)
    {
        event.getRegistryAccess().registry(Starcatcher.FISH_REGISTRY_KEY)
                .ifPresent(registry -> registry.forEach(o -> FishRestrictionModifier.REGISTRIES.put(o, registry)));
    }

    @SubscribeEvent
    public static void dropWormsWhenBonemealing(PlayerInteractEvent.RightClickBlock event)
    {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        if (!stack.is(SCTags.HAS_FARMLAND_INTERACTION)) return;
        if (!SCConfig.ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS.get()) return;

        //spectator and adventure mode
        if (!player.mayBuild()) return;

        //crop or any other block above
        if (!event.getLevel().getBlockState(event.getPos().above()).isAir()) return;

        if (!BonemealInteractionEntry.dropRandom(event.getLevel(), event.getPos())) return;

        stack.consume(1, player);

        //stops the offhand from being used too
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void modifyDefaultAttributes(EntityAttributeModificationEvent event)
    {
        SCAttributes.REGISTRY.getEntries().forEach(o -> event.add(EntityType.PLAYER, o, 1.0));
    }

    @SubscribeEvent
    public static void entityAttributes(EntityAttributeCreationEvent event)
    {
        event.put(SCEntities.FISH.get(), FishEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event)
    {
        //water or lava, only when natural spawning is enabled
        event.register(
                SCEntities.FISH.get(),
                (level, bp, type) -> level.getFluidState(bp).is(FluidTags.WATER) || level.getFluidState(bp).is(FluidTags.LAVA),
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, bp, random) -> SCConfig.ENABLE_NATURAL_SPAWNING.get(),
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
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
        final PayloadRegistrar registrar = event.registrar("1");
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

        registrar.playToClient(
                CBFinishedTournamentPayload.TYPE,
                CBFinishedTournamentPayload.STREAM_CODEC,
                CBFinishedTournamentPayload::handle
        );

        registrar.playToClient(
                CBTournamentAnnouncementPayload.TYPE,
                CBTournamentAnnouncementPayload.STREAM_CODEC,
                CBTournamentAnnouncementPayload::handle
        );

        registrar.playToServer(
                SBTrackFishPayload.TYPE,
                SBTrackFishPayload.STREAM_CODEC,
                SBTrackFishPayload::handle
        );

        registrar.playToClient(
                CBFishOfTheDayPayload.TYPE,
                CBFishOfTheDayPayload.STREAM_CODEC,
                CBFishOfTheDayPayload::handle
        );

        registrar.playToServer(
                SBSpeedReaderPayload.TYPE,
                SBSpeedReaderPayload.STREAM_CODEC,
                SBSpeedReaderPayload::handle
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
}
