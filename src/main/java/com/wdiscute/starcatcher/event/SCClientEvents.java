package com.wdiscute.starcatcher.event;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.aquarium.models.AquariumGroundModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineLargeModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineMediumModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.NavalMineSmallModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.PatricksHouseModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.SpongebobsHouseModel;
import com.wdiscute.starcatcher.blocks.aquarium.models.SquidwardsHouseModel;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateRenderer;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateScreen;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockRenderer;
import com.wdiscute.starcatcher.blocks.calendar.CalendarBlockRenderer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockItem;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxRenderer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxTooltipRenderer;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatModel;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatRenderer;
import com.wdiscute.starcatcher.bobentity.FishingBobRenderer;
import com.wdiscute.starcatcher.bobentity.tackles.*;
import com.wdiscute.starcatcher.bobentity.tackles.bobbers.*;
import com.wdiscute.starcatcher.bobentity.tackles.hooks.*;
import com.wdiscute.starcatcher.compat.PunchyCompat;
import com.wdiscute.starcatcher.configdisplay.BobberDisplay;
import com.wdiscute.starcatcher.configdisplay.CaughtFishDisplay;
import com.wdiscute.starcatcher.configdisplay.DifficultyDisplay;
import com.wdiscute.starcatcher.configdisplay.GuideDisplay;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.fishentity.HeldFishLayer;
import com.wdiscute.starcatcher.fishentity.SCArmPoses;
import com.wdiscute.starcatcher.fishentity.fishmodels.*;
import com.wdiscute.starcatcher.guide.NotificationLayer;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.locators.FishRadarLayer;
import com.wdiscute.starcatcher.locators.FishTrackerLayer;
import com.wdiscute.starcatcher.minigame.KonamiDetector;
import com.wdiscute.starcatcher.blocks.aquarium.AquariumRenderer;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockRenderer;
import com.wdiscute.starcatcher.blocks.display.DisplayBookModel;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxScreen;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.morajai.MoraJaiRenderer;
import com.wdiscute.starcatcher.particles.SparkleParticle;
import com.wdiscute.starcatcher.registry.items.BucketTooltipRenderer;
import com.wdiscute.starcatcher.registry.items.RodSlotTooltipRenderer;
import com.wdiscute.starcatcher.registry.items.StarcaughtBucket;
import com.wdiscute.starcatcher.particles.AquariumBubbleParticle;
import com.wdiscute.starcatcher.particles.FishingBitingParticles;
import com.wdiscute.starcatcher.particles.FishingNotificationParticles;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.compat.CreateCompat;
import com.wdiscute.starcatcher.compat.TreasureTooltipRenderer;
import com.wdiscute.starcatcher.compat.curios.CuriosEvents;
import com.wdiscute.starcatcher.registry.items.StarcatcherFishingRodItem;
import com.wdiscute.starcatcher.shaders.BakedModelRemapper;
import com.wdiscute.starcatcher.shaders.GoldRenderer;
import com.wdiscute.starcatcher.sky.StarInfoLayer;
import com.wdiscute.starcatcher.sky.StarSkyRenderer;
import com.wdiscute.starcatcher.tournament.StandScreen;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import com.wdiscute.utils.ConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.nikdo53.neobackports.event.RegisterMenuScreensEvent;
import net.nikdo53.neobackports.registry.DeferredHolder;

import java.util.Map;

@Mod.EventBusSubscriber(modid = Starcatcher.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SCClientEvents
{

    @SubscribeEvent
    public static void onAssetReload(RegisterClientReloadListenersEvent event)
    {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager ->
        {
            GoldRenderer.INSTANCE.close();
            BakedModelRemapper.REMAPPED_MODELS.clear();
        });
    }

    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(SCBlockEntities.FISH_PLAQUE.get(), PlaqueBlockRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.DISPLAY.get(), DisplayBlockRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.AQUARIUM.get(), AquariumRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.FISH_CRATE.get(), FishCrateRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.MORA_JAI_BOX.get(), MoraJaiRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.TACKLE_BOX.get(), TackleBoxRenderer::new);
        event.registerBlockEntityRenderer(SCBlockEntities.FISH_OF_THE_DAY_CALENDAR.get(), CalendarBlockRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(SCEntities.FISHING_BOB.get(), FishingBobRenderer::new);
        event.registerEntityRenderer(SCEntities.BROKEN_BOTTLE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SCEntities.BOTTLED_LETTER.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SCEntities.THROWN_BAIT.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(SCEntities.BAIT.get(), NoopRenderer::new);
        event.registerEntityRenderer(SCEntities.FISH.get(), FishRenderer::new);
        event.registerEntityRenderer(SCEntities.TACKLE_BOX_BOAT_ENTITY.get(), TackleBoxBoatRenderer::new);
        event.registerEntityRenderer(SCEntities.STAR_SKY.get(), StarSkyRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(SCItemProperties::addCustomItemProperties);

        if (ModList.get().isLoaded("curios"))
            CuriosEvents.registerRenderers();

        if (PunchyCompat.isLoaded())
            event.enqueueWork(PunchyCompat::register);

        //config screen previews
        event.enqueueWork(() ->
        {
            new GuideDisplay();
            new CaughtFishDisplay();
            new BobberDisplay();
            new DifficultyDisplay();
        });
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiOverlaysEvent event)
    {
        event.registerAboveAll("tracked_fish", new FishTrackerLayer());
        event.registerAboveAll("fish_radar", new FishRadarLayer());
        event.registerAboveAll("tournament", new TournamentLayer());
        event.registerAboveAll("notifications", new NotificationLayer());
        event.registerAboveAll("star_info", new StarInfoLayer());
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event)
    {
        event.registerSpriteSet(SCParticles.VALLEY_NOTIFICATION.get(), FishingNotificationParticles.Provider::new);
        event.registerSpriteSet(SCParticles.FISHING_BITING.get(), FishingBitingParticles.Provider::new);
        event.registerSpriteSet(SCParticles.FISHING_BITING_LAVA.get(), FishingBitingParticles.Provider::new);
        event.registerSpriteSet(SCParticles.AQUARIUM_BUBBLE.get(), AquariumBubbleParticle.Provider::new);
        event.registerSpriteSet(SCParticles.SPARKLE.get(), SparkleParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event)
    {
        event.register(MoraJaiRenderer.LID);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event)
    {
        event.register((stack, index) -> SCDataComponents.getOrDefault(stack, SCDataComponents.MORA_JAI, MoraJai.EXAMPLE).getTint(index), SCItems.MORA_JAI_BOX.get());
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event)
    {
        event.register(SCMenuTypes.STAND_MENU.get(), StandScreen::new);
        event.register(SCMenuTypes.TACKLE_BOX.get(), TackleBoxScreen::new);
        event.register(SCMenuTypes.FISH_CRATE.get(), FishCrateScreen::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event)
    {
        //tackle skins
        event.registerLayerDefinition(BaseModel.LAYER_LOCATION, BaseModel::createBodyLayer);
        event.registerLayerDefinition(FrogModel.LAYER_LOCATION, FrogModel::createBodyLayer);
        event.registerLayerDefinition(KimbeModel.LAYER_LOCATION, KimbeModel::createBodyLayer);
        event.registerLayerDefinition(KingModel.LAYER_LOCATION, KingModel::createBodyLayer);
        event.registerLayerDefinition(TackleBoxBoatModel.LAYER_LOCATION, TackleBoxBoatModel::createBodyLayer);

        //bobbers
        event.registerLayerDefinition(BobberModel.LAYER_LOCATION, BobberModel::createBodyLayer);
        event.registerLayerDefinition(LeafBobberModel.LAYER_LOCATION, LeafBobberModel::createBodyLayer);

        //hooks
        event.registerLayerDefinition(HookModel.LAYER_LOCATION, HookModel::createBodyLayer);

        //book model
        event.registerLayerDefinition(DisplayBookModel.LAYER_LOCATION, DisplayBookModel::createBodyLayer);

        //aquarium ground
        event.registerLayerDefinition(AquariumGroundModel.LAYER_LOCATION, AquariumGroundModel::createBodyLayer);

        //aquarium custom decorations
        event.registerLayerDefinition(PatricksHouseModel.LAYER_LOCATION, PatricksHouseModel::createBodyLayer);
        event.registerLayerDefinition(SpongebobsHouseModel.LAYER_LOCATION, SpongebobsHouseModel::createBodyLayer);
        event.registerLayerDefinition(SquidwardsHouseModel.LAYER_LOCATION, SquidwardsHouseModel::createBodyLayer);
        event.registerLayerDefinition(NavalMineSmallModel.LAYER_LOCATION, NavalMineSmallModel::createBodyLayer);
        event.registerLayerDefinition(NavalMineMediumModel.LAYER_LOCATION, NavalMineMediumModel::createBodyLayer);
        event.registerLayerDefinition(NavalMineLargeModel.LAYER_LOCATION, NavalMineLargeModel::createBodyLayer);

        //fishes
        event.registerLayerDefinition(AgaveBream.LAYER_LOCATION, AgaveBream::createBodyLayer);
        event.registerLayerDefinition(BigeyeTuna.LAYER_LOCATION, BigeyeTuna::createBodyLayer);
        event.registerLayerDefinition(Boreal.LAYER_LOCATION, Boreal::createBodyLayer);
        event.registerLayerDefinition(CactiFish.LAYER_LOCATION, CactiFish::createBodyLayer);
        event.registerLayerDefinition(Charfish.LAYER_LOCATION, Charfish::createBodyLayer);
        event.registerLayerDefinition(CrystalbackBoreal.LAYER_LOCATION, CrystalbackBoreal::createBodyLayer);
        event.registerLayerDefinition(CrystalbackMinnow.LAYER_LOCATION, CrystalbackMinnow::createBodyLayer);
        event.registerLayerDefinition(DeepjawHerring.LAYER_LOCATION, DeepjawHerring::createBodyLayer);
        event.registerLayerDefinition(DownfallBream.LAYER_LOCATION, DownfallBream::createBodyLayer);
        event.registerLayerDefinition(Driftfin.LAYER_LOCATION, Driftfin::createBodyLayer);
        event.registerLayerDefinition(DriftingBream.LAYER_LOCATION, DriftingBream::createBodyLayer);
        event.registerLayerDefinition(DusktailSnapper.LAYER_LOCATION, DusktailSnapper::createBodyLayer);
        event.registerLayerDefinition(LilySnapper.LAYER_LOCATION, LilySnapper::createBodyLayer);
        event.registerLayerDefinition(PinkKoi.LAYER_LOCATION, PinkKoi::createBodyLayer);
        event.registerLayerDefinition(SilverveilPerch.LAYER_LOCATION, SilverveilPerch::createBodyLayer);
        event.registerLayerDefinition(SludgeCatfish.LAYER_LOCATION, SludgeCatfish::createBodyLayer);
        event.registerLayerDefinition(Whiteveil.LAYER_LOCATION, Whiteveil::createBodyLayer);
        event.registerLayerDefinition(WinteryPike.LAYER_LOCATION, WinteryPike::createBodyLayer);
        event.registerLayerDefinition(CrystalbackTrout.LAYER_LOCATION, CrystalbackTrout::createBodyLayer);
        event.registerLayerDefinition(Embergill.LAYER_LOCATION, Embergill::createBodyLayer);
        event.registerLayerDefinition(FrostgillChub.LAYER_LOCATION, FrostgillChub::createBodyLayer);
        event.registerLayerDefinition(FrostjawTrout.LAYER_LOCATION, FrostjawTrout::createBodyLayer);
        event.registerLayerDefinition(HollowbellyDarter.LAYER_LOCATION, HollowbellyDarter::createBodyLayer);
        event.registerLayerDefinition(IcetoothSturgeon.LAYER_LOCATION, IcetoothSturgeon::createBodyLayer);
        event.registerLayerDefinition(MistbackChub.LAYER_LOCATION, MistbackChub::createBodyLayer);
        event.registerLayerDefinition(BlueCrystalFin.LAYER_LOCATION, BlueCrystalFin::createBodyLayer);
        event.registerLayerDefinition(Carpenjoe.LAYER_LOCATION, Carpenjoe::createBodyLayer);
        event.registerLayerDefinition(Elderscale.LAYER_LOCATION, Elderscale::createBodyLayer);
        event.registerLayerDefinition(GhostlyPike.LAYER_LOCATION, GhostlyPike::createBodyLayer);
        event.registerLayerDefinition(IronjarHerring.LAYER_LOCATION, IronjarHerring::createBodyLayer);
        event.registerLayerDefinition(MirageCarp.LAYER_LOCATION, MirageCarp::createBodyLayer);
        event.registerLayerDefinition(PetaldriftCarp.LAYER_LOCATION, PetaldriftCarp::createBodyLayer);
        event.registerLayerDefinition(BlueHerring.LAYER_LOCATION, BlueHerring::createBodyLayer);
        event.registerLayerDefinition(LightningBass.LAYER_LOCATION, LightningBass::createBodyLayer);
        event.registerLayerDefinition(LushPike.LAYER_LOCATION, LushPike::createBodyLayer);
        event.registerLayerDefinition(MagmaFish.LAYER_LOCATION, MagmaFish::createBodyLayer);
        event.registerLayerDefinition(Morganite.LAYER_LOCATION, Morganite::createBodyLayer);
        event.registerLayerDefinition(PalePinfish.LAYER_LOCATION, PalePinfish::createBodyLayer);
        event.registerLayerDefinition(Pinfish.LAYER_LOCATION, Pinfish::createBodyLayer);
        event.registerLayerDefinition(Pyrotrout.LAYER_LOCATION, Pyrotrout::createBodyLayer);
        event.registerLayerDefinition(Sculkfish.LAYER_LOCATION, Sculkfish::createBodyLayer);
        event.registerLayerDefinition(SilverfinPike.LAYER_LOCATION, SilverfinPike::createBodyLayer);
        event.registerLayerDefinition(VividMoss.LAYER_LOCATION, VividMoss::createBodyLayer);
        event.registerLayerDefinition(Willish.LAYER_LOCATION, Willish::createBodyLayer);
        event.registerLayerDefinition(YellowstoneFish.LAYER_LOCATION, YellowstoneFish::createBodyLayer);
        event.registerLayerDefinition(Voidbiter.LAYER_LOCATION, Voidbiter::createBodyLayer);
        event.registerLayerDefinition(Obidontiee.LAYER_LOCATION, Obidontiee::createBodyLayer);
        event.registerLayerDefinition(RedscaledTuna.LAYER_LOCATION, RedscaledTuna::createBodyLayer);
        event.registerLayerDefinition(SunSeekingCarp.LAYER_LOCATION, SunSeekingCarp::createBodyLayer);
        event.registerLayerDefinition(Suneater.LAYER_LOCATION, Suneater::createBodyLayer);
        event.registerLayerDefinition(SunnySturgeon.LAYER_LOCATION, SunnySturgeon::createBodyLayer);
        event.registerLayerDefinition(TheQuarrish.LAYER_LOCATION, TheQuarrish::createBodyLayer);
        event.registerLayerDefinition(ThunderBass.LAYER_LOCATION, ThunderBass::createBodyLayer);
        event.registerLayerDefinition(TwilightKoi.LAYER_LOCATION, TwilightKoi::createBodyLayer);
        event.registerLayerDefinition(WillowBream.LAYER_LOCATION, WillowBream::createBodyLayer);
        event.registerLayerDefinition(Cerberay.LAYER_LOCATION, Cerberay::createBodyLayer);
        event.registerLayerDefinition(Amethystback.LAYER_LOCATION, Amethystback::createBodyLayer);
        event.registerLayerDefinition(AquamarinePike.LAYER_LOCATION, AquamarinePike::createBodyLayer);
        event.registerLayerDefinition(Blossomfish.LAYER_LOCATION, Blossomfish::createBodyLayer);
        event.registerLayerDefinition(BlueIcePike.LAYER_LOCATION, BlueIcePike::createBodyLayer);
        event.registerLayerDefinition(Bluegigi.LAYER_LOCATION, Bluegigi::createBodyLayer);
        event.registerLayerDefinition(ChorusMinnow.LAYER_LOCATION, ChorusMinnow::createBodyLayer);
        event.registerLayerDefinition(Cryospine.LAYER_LOCATION, Cryospine::createBodyLayer);
        event.registerLayerDefinition(CrystalbackSturgeon.LAYER_LOCATION, CrystalbackSturgeon::createBodyLayer);
        event.registerLayerDefinition(DarkAmethystSnapper.LAYER_LOCATION, DarkAmethystSnapper::createBodyLayer);
        event.registerLayerDefinition(Dreamliner.LAYER_LOCATION, Dreamliner::createBodyLayer);
        event.registerLayerDefinition(Dripfin.LAYER_LOCATION, Dripfin::createBodyLayer);
        event.registerLayerDefinition(EndGlow.LAYER_LOCATION, EndGlow::createBodyLayer);
        event.registerLayerDefinition(FossilizedAngelfish.LAYER_LOCATION, FossilizedAngelfish::createBodyLayer);
        event.registerLayerDefinition(GarnetMackerel.LAYER_LOCATION, GarnetMackerel::createBodyLayer);
        event.registerLayerDefinition(Glimmergill.LAYER_LOCATION, Glimmergill::createBodyLayer);
        event.registerLayerDefinition(GlowingDark.LAYER_LOCATION, GlowingDark::createBodyLayer);
        event.registerLayerDefinition(GlowstonePufferfish.LAYER_LOCATION, GlowstonePufferfish::createBodyLayer);
        event.registerLayerDefinition(GlowstoneSeeker.LAYER_LOCATION, GlowstoneSeeker::createBodyLayer);
        event.registerLayerDefinition(GoldFan.LAYER_LOCATION, GoldFan::createBodyLayer);
        event.registerLayerDefinition(LilacMinnow.LAYER_LOCATION, LilacMinnow::createBodyLayer);
        event.registerLayerDefinition(LividBamboo.LAYER_LOCATION, LividBamboo::createBodyLayer);
        event.registerLayerDefinition(Mossfin.LAYER_LOCATION, Mossfin::createBodyLayer);
        event.registerLayerDefinition(Mothfish.LAYER_LOCATION, Mothfish::createBodyLayer);
        event.registerLayerDefinition(PaleCarp.LAYER_LOCATION, PaleCarp::createBodyLayer);
        event.registerLayerDefinition(Peakdweller.LAYER_LOCATION, Peakdweller::createBodyLayer);
        event.registerLayerDefinition(PetalBass.LAYER_LOCATION, PetalBass::createBodyLayer);
        event.registerLayerDefinition(PurpleCarp.LAYER_LOCATION, PurpleCarp::createBodyLayer);
        event.registerLayerDefinition(Rainfin.LAYER_LOCATION, Rainfin::createBodyLayer);
        event.registerLayerDefinition(Shadowfin.LAYER_LOCATION, Shadowfin::createBodyLayer);

        //10/oct update
        event.registerLayerDefinition(Aurora.LAYER_LOCATION, Aurora::createBodyLayer);
        event.registerLayerDefinition(AzureCrystalbackMinnow.LAYER_LOCATION, AzureCrystalbackMinnow::createBodyLayer);
        event.registerLayerDefinition(Cloudfin.LAYER_LOCATION, Cloudfin::createBodyLayer);
        event.registerLayerDefinition(Deepslatefish.LAYER_LOCATION, Deepslatefish::createBodyLayer);
        event.registerLayerDefinition(Joel.LAYER_LOCATION, Joel::createBodyLayer);
        event.registerLayerDefinition(OasisSturgeon.LAYER_LOCATION, OasisSturgeon::createBodyLayer);
        event.registerLayerDefinition(Rockgill.LAYER_LOCATION, Rockgill::createBodyLayer);
        event.registerLayerDefinition(RoseSiameseFish.LAYER_LOCATION, RoseSiameseFish::createBodyLayer);
        event.registerLayerDefinition(SageCatfish.LAYER_LOCATION, SageCatfish::createBodyLayer);
        event.registerLayerDefinition(Sandtail.LAYER_LOCATION, Sandtail::createBodyLayer);
        event.registerLayerDefinition(ScaldingPike.LAYER_LOCATION, ScaldingPike::createBodyLayer);
        event.registerLayerDefinition(Scorchfish.LAYER_LOCATION, Scorchfish::createBodyLayer);
        event.registerLayerDefinition(SeaBass.LAYER_LOCATION, SeaBass::createBodyLayer);
        event.registerLayerDefinition(Shroomfish.LAYER_LOCATION, Shroomfish::createBodyLayer);
        event.registerLayerDefinition(Sporefish.LAYER_LOCATION, Sporefish::createBodyLayer);
        event.registerLayerDefinition(Stonefish.LAYER_LOCATION, Stonefish::createBodyLayer);
        event.registerLayerDefinition(SunflowerCarp.LAYER_LOCATION, SunflowerCarp::createBodyLayer);
        event.registerLayerDefinition(Vesani.LAYER_LOCATION, Vesani::createBodyLayer);
        event.registerLayerDefinition(Voidfin.LAYER_LOCATION, Voidfin::createBodyLayer);
        event.registerLayerDefinition(Ward.LAYER_LOCATION, Ward::createBodyLayer);
        event.registerLayerDefinition(RippleCatfish.LAYER_LOCATION, RippleCatfish::createBodyLayer);
        event.registerLayerDefinition(PureStrain.LAYER_LOCATION, PureStrain::createBodyLayer);

        //crabs, eels, shrimps, squids and jellies
        event.registerLayerDefinition(GeodeEel.LAYER_LOCATION, GeodeEel::createBodyLayer);
        event.registerLayerDefinition(BlackEel.LAYER_LOCATION, BlackEel::createBodyLayer);
        event.registerLayerDefinition(ObsidianEel.LAYER_LOCATION, ObsidianEel::createBodyLayer);
        event.registerLayerDefinition(MoltenShrimp.LAYER_LOCATION, MoltenShrimp::createBodyLayer);
        event.registerLayerDefinition(ObsidianCrab.LAYER_LOCATION, ObsidianCrab::createBodyLayer);
        event.registerLayerDefinition(ScorchedBloodsucker.LAYER_LOCATION, ScorchedBloodsucker::createBodyLayer);
        event.registerLayerDefinition(MoltenDeepslateCrab.LAYER_LOCATION, MoltenDeepslateCrab::createBodyLayer);
        event.registerLayerDefinition(CinderSquid.LAYER_LOCATION, CinderSquid::createBodyLayer);
        event.registerLayerDefinition(LavaCrab.LAYER_LOCATION, LavaCrab::createBodyLayer);
        event.registerLayerDefinition(ChorusCrab.LAYER_LOCATION, ChorusCrab::createBodyLayer);
        event.registerLayerDefinition(Spacejelly.LAYER_LOCATION, Spacejelly::createBodyLayer);
        event.registerLayerDefinition(NebulaSquid.LAYER_LOCATION, NebulaSquid::createBodyLayer);
        event.registerLayerDefinition(FrostbitJelly.LAYER_LOCATION, FrostbitJelly::createBodyLayer);
        event.registerLayerDefinition(KingOfTheFrost.LAYER_LOCATION, KingOfTheFrost::createBodyLayer);

        //create compat
        event.registerLayerDefinition(Coggill.LAYER_LOCATION, Coggill::createBodyLayer);
        event.registerLayerDefinition(MechanicalBrassSnail.LAYER_LOCATION, MechanicalBrassSnail::createBodyLayer);
        event.registerLayerDefinition(MechanicalSnail.LAYER_LOCATION, MechanicalSnail::createBodyLayer);
        event.registerLayerDefinition(Phillipsfish.LAYER_LOCATION, Phillipsfish::createBodyLayer);
        event.registerLayerDefinition(Valve.LAYER_LOCATION, Valve::createBodyLayer);
        event.registerLayerDefinition(Pipehead.LAYER_LOCATION, Pipehead::createBodyLayer);
        event.registerLayerDefinition(Cogtopus.LAYER_LOCATION, Cogtopus::createBodyLayer);
        event.registerLayerDefinition(EelDynamo.LAYER_LOCATION, EelDynamo::createBodyLayer);
        event.registerLayerDefinition(DrivePike.LAYER_LOCATION, DrivePike::createBodyLayer);
        event.registerLayerDefinition(Brassgill.LAYER_LOCATION, Brassgill::createBodyLayer);
        event.registerLayerDefinition(MekaAgaveBream.LAYER_LOCATION, MekaAgaveBream::createBodyLayer);
        event.registerLayerDefinition(BrightAmethystSnapper.LAYER_LOCATION, BrightAmethystSnapper::createBodyLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event)
    {
        for (String skin : event.getSkins())
        {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer)
            {
                renderer.addLayer(
                        new HeldFishLayer(renderer, event.getEntityModels())
                );
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event)
    {
        event.register(SCKeymappings.MINIGAME_HIT);
        event.register(SCKeymappings.EXPAND_TOURNAMENT);
        event.register(SCKeymappings.OPEN_GUIDE);
        event.register(SCKeymappings.OPEN_STAR_IN_GUIDE);
    }

    @SubscribeEvent
    public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event)
    {
        event.register(StarcaughtBucket.BucketTooltip.class, BucketTooltipRenderer::new);
        event.register(StarcatcherFishingRodItem.RodSlotTooltip.class, RodSlotTooltipRenderer::new);
        event.register(TackleBoxBlockItem.TackleBoxTooltip.class, TackleBoxTooltipRenderer::new);
        event.register(TreasureTooltipRenderer.TreasureTooltip.class, TreasureTooltipRenderer::new);
    }
}
