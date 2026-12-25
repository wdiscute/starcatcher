package com.wdiscute.starcatcher.registry;

import com.mojang.serialization.MapCodec;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.blocks.aquarium.AquariumRenderer;
import com.wdiscute.starcatcher.blocks.calendar.CalendarBlockRenderer;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockRenderer;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateRenderer;
import com.wdiscute.starcatcher.blocks.fishcrate.FishCrateScreen;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockRenderer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxRenderer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxScreen;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.BoxColorItemProperty;
import com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatRenderer;
import com.wdiscute.starcatcher.bobentity.FishingBobRenderer;
import com.wdiscute.starcatcher.fishentity.FishRenderer;
import com.wdiscute.starcatcher.morajai.MoraJaiRenderer;
import com.wdiscute.starcatcher.morajai.MoraJaiTintSource;
import com.wdiscute.starcatcher.particles.AquariumBubbleParticle;
import com.wdiscute.starcatcher.particles.FishingBitingParticles;
import com.wdiscute.starcatcher.particles.FishingNotificationParticles;
import com.wdiscute.starcatcher.particles.SparkleParticle;
import com.wdiscute.starcatcher.registry.items.IsCastItemProperty;
import com.wdiscute.starcatcher.registry.items.MessageTextureItemProperty;
import com.wdiscute.starcatcher.sky.StarSkyRenderer;
import com.wdiscute.starcatcher.tournament.StandScreen;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;

//client only registries, registered from the client mod constructor
public interface SCClientRegistries
{
    DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Starcatcher.MOD_ID);

    DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Starcatcher.MOD_ID);

    DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS =
            DependentDeferredRegister.createParticleProviders(Starcatcher.MOD_ID);

    DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(Starcatcher.MOD_ID);

    DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTIES =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, Starcatcher.MOD_ID);

    DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT_ITEM_MODEL_PROPERTIES =
            DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Starcatcher.MOD_ID);

    DeferredRegister<MapCodec<? extends ItemTintSource>> ITEM_TINT_SOURCES =
            DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Starcatcher.MOD_ID);

    static void register(IEventBus eventBus)
    {
        //block entity renderers
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.FISH_PLAQUE, PlaqueBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.DISPLAY, DisplayBlockRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.AQUARIUM, AquariumRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.FISH_CRATE, FishCrateRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.MORA_JAI_BOX, MoraJaiRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.TACKLE_BOX, TackleBoxRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(SCBlockEntities.FISH_OF_THE_DAY_CALENDAR, CalendarBlockRenderer::new);

        //entity renderers
        ENTITY_RENDERERS.registerRenderer(SCEntities.FISHING_BOB, FishingBobRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.BROKEN_BOTTLE, ThrownItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.BOTTLED_LETTER, ThrownItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.THROWN_BAIT, ThrownItemRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.BAIT, NoopRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.FISH, FishRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.TACKLE_BOX_BOAT_ENTITY, TackleBoxBoatRenderer::new);
        ENTITY_RENDERERS.registerRenderer(SCEntities.STAR_SKY, StarSkyRenderer::new);

        //particles
        PARTICLE_PROVIDERS.registerSpriteRegistration(SCParticles.VALLEY_NOTIFICATION, FishingNotificationParticles.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(SCParticles.FISHING_BITING, FishingBitingParticles.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(SCParticles.FISHING_BITING_LAVA, FishingBitingParticles.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(SCParticles.AQUARIUM_BUBBLE, AquariumBubbleParticle.Provider::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(SCParticles.SPARKLE, SparkleParticle.Provider::new);

        //screens
        MENU_SCREENS.registerScreen(SCMenuTypes.STAND_MENU, StandScreen::new);
        MENU_SCREENS.registerScreen(SCMenuTypes.TACKLE_BOX, TackleBoxScreen::new);
        MENU_SCREENS.registerScreen(SCMenuTypes.FISH_CRATE, FishCrateScreen::new);

        //item model properties
        CONDITIONAL_ITEM_MODEL_PROPERTIES.register("is_cast", () -> IsCastItemProperty.MAP_CODEC);
        RANGE_SELECT_ITEM_MODEL_PROPERTIES.register("message", () -> MessageTextureItemProperty.MAP_CODEC);
        RANGE_SELECT_ITEM_MODEL_PROPERTIES.register("box_color", () -> BoxColorItemProperty.MAP_CODEC);

        //item colors
        ITEM_TINT_SOURCES.register("mora_jai", () -> MoraJaiTintSource.CODEC);

        BLOCK_ENTITY_RENDERERS.register(eventBus);
        ENTITY_RENDERERS.register(eventBus);
        PARTICLE_PROVIDERS.register(eventBus);
        MENU_SCREENS.register(eventBus);
        CONDITIONAL_ITEM_MODEL_PROPERTIES.register(eventBus);
        RANGE_SELECT_ITEM_MODEL_PROPERTIES.register(eventBus);
        ITEM_TINT_SOURCES.register(eventBus);
    }
}
