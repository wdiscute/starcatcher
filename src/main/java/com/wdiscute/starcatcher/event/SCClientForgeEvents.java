package com.wdiscute.starcatcher.event;

import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.minigame.KonamiDetector;
import com.wdiscute.starcatcher.registry.SCKeymappings;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.starcatcher.sky.StarInfoLayer;
import com.wdiscute.starcatcher.tournament.TournamentLayer;
import com.wdiscute.utils.ConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = Starcatcher.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SCClientForgeEvents {
    @SubscribeEvent
    public static void keyPressed(InputEvent.Key event)
    {
        if (event.getAction() == 1)
            KonamiDetector.keyPressed(event.getKey());
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (!event.phase.equals(TickEvent.Phase.END)) return;

        if (SCKeymappings.EXPAND_TOURNAMENT.consumeClick() && TournamentLayer.tournament != null)
            TournamentLayer.expandedType = TournamentLayer.expandedType.next();

        if (SCKeymappings.OPEN_GUIDE.consumeClick() && SCConfig.ALLOW_GUIDE_KEYBIND.get())
            Minecraft.getInstance().setScreen(new FishingGuideScreen(BlockPos.ZERO, null));

        //open the guide on the star being looked at through the spyglass
        if (SCKeymappings.OPEN_STAR_IN_GUIDE.consumeClick() && StarInfoLayer.isShowing())
            FishingGuideScreen.tryOpenOnEntry(StarInfoLayer.fp);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event)
    {
        event.getDispatcher().register(Commands.literal("starcatcher")
                .then(Commands.literal("config")
                        //starcatcher config
                        .executes(c -> openConfigScreen())
                        //starcatcher config open
                        .then(Commands.literal("open")
                                .executes(c -> openConfigScreen())
                        )
                )
        );
    }

    private static int openConfigScreen()
    {
        //opens after the chat closes
        Minecraft.getInstance().tell(() -> Minecraft.getInstance().setScreen(new ConfigScreen(null, Starcatcher.MOD_ID, SCColors.CONFIG_ACCENT)));
        return 1;
    }

    @SubscribeEvent
    public static void onConfigScreenInit(ScreenEvent.Init.Pre event)
    {
        if (!(event.getScreen() instanceof ConfigScreen cs)) return;
        if (!cs.modId.equals(Starcatcher.MOD_ID)) return;
        if (!cs.groups.isEmpty()) return;

        //ui moving & scale starts collapsed
        cs.build();
        for (ConfigScreen.Group group : cs.groups)
            if (group.name.equals(Component.translatable("starcatcher.configuration.ui_settings")))
                group.collapsed = true;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event)
    {
        //leaderboard of the world being left
        FishingGuideScreen.leaderboards = Map.of();
    }

    //villager sounds are sent by the server, each client can turn them off
    @SubscribeEvent
    public static void playSound(PlaySoundEvent event)
    {
        if (event.getSound() == null) return;

        ResourceLocation rl = event.getSound().getLocation();
        boolean villagerSound = rl.equals(SCSounds.TACKLE_SKIN_CATCH.get().getLocation()) || rl.equals(SCSounds.TACKLE_SKIN_FAIL.get().getLocation());
        if (villagerSound && !SCConfig.ENABLE_VILLAGER_SOUNDS.get())
            event.setSound(null);
    }
}
