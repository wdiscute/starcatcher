package com.wdiscute.starcatcher.event;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.display.DisplayBlock;
import com.wdiscute.starcatcher.compat.curios.CuriosCompat;
import com.wdiscute.starcatcher.data.FishRestrictionModifier;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.data.TournamentSavedData;
import com.wdiscute.utils.MaybeStack;
import net.minecraft.advancements.Advancement;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.data.network.*;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Starcatcher.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SCEvents
{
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
    public static void onDatapackSync(OnDatapackSyncEvent event)
    {
        //mora jai box loot for jei and emi
        CBMoraJaiLootPayload payload = new CBMoraJaiLootPayload(MoraJaiLoot.getAll(event.getPlayerList().getServer()));
        event.getPlayers().forEach(o -> PacketDistributorNeo.sendToPlayer(o, payload));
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
    public static void levelTick(TickEvent.ServerTickEvent event)
    {
        if (!event.phase.equals(TickEvent.Phase.END)) return;


        TournamentHandler.tick(event);
        FishOfTheDay.tick(event.getServer());
    }

    @SubscribeEvent
    public static void syncStructuresForLayers(TickEvent.PlayerTickEvent event)
    {
        if (!event.phase.equals(TickEvent.Phase.END)) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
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
    public static void awardHatInCurioSlot(TickEvent.PlayerTickEvent event)
    {
        if (!event.phase.equals(TickEvent.Phase.END)) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;
        if (!CuriosCompat.isLoaded()) return;

        if (CuriosCompat.getItems(sp).stream().anyMatch(o -> o.is(SCTags.HATS)))
        {
            Advancement advancement = sp.server.getAdvancements().getAdvancement(Starcatcher.rl("wear_hat"));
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
}
