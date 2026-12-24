package com.wdiscute.starcatcher.sky;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.registry.SCEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Starcatcher.MOD_ID, value = Dist.CLIENT)
public class StarSkyHandler
{
    public static StarSkyEntity entity;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event)
    {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;

        //level changed or left the world, the old entity went with the old level
        if (entity != null && (level == null || entity.level() != level || entity.isRemoved()))
            entity = null;

        if (player == null || level == null) return;

        StarTerrain.tick();

        //stars show while the player holds a has_star_sky item in either hand, the star info only while scoping
        boolean showStars = (!SCConfig.CONSTELLATIONS_REQUIRE_SPYGLASS.get()
                || player.isScoping()
                || player.getMainHandItem().is(SCTags.HAS_STAR_SKY)
                || player.getOffhandItem().is(SCTags.HAS_STAR_SKY))
                && StarSky.hasConstellations(level);

        //spawn
        if (showStars && entity == null)
        {
            entity = new StarSkyEntity(SCEntities.STAR_SKY.get(), level);
            entity.setId(-1436271);
            entity.setPos(player.position());
            level.addEntity(entity);
        }

        if (entity == null) return;

        //fade in and out
        entity.fadeO = entity.fade;
        if (showStars && entity.fade < StarSkyEntity.FADE_TICKS)
            entity.fade++;
        if (!showStars && entity.fade > 0)
            entity.fade--;

        //keep it next to the player so its chunk stays loaded
        entity.setPos(player.position());

        //remove once faded out
        if (!showStars && entity.fade == 0 && entity.fadeO == 0)
        {
            level.removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
            entity = null;
        }
    }
}
