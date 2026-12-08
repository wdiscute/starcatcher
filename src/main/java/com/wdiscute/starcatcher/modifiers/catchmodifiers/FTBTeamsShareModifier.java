package com.wdiscute.starcatcher.modifiers.catchmodifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.modifiers.Modifier;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

//ftb teams classes must only be used inside method bodies (never in fields or method signatures)
//so this class can still load when ftb teams is not installed
public class FTBTeamsShareModifier extends AbstractCatchModifier
{
    public static final MapCodec<FTBTeamsShareModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, FTBTeamsShareModifier::new));

    @Override
    public ResourceLocation getIdentifier()
    {
        return Starcatcher.rl("ftb_teams_share");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    public FTBTeamsShareModifier(String translationOverride)
    {
        super(translationOverride);
    }

    @Override
    public boolean isEnabled()
    {
        return ModList.get().isLoaded("ftbteams");
    }

    //unlocks the entry for every online teammate, doesn't share stats, time, size or weight
    @Override
    public void onFishCaught(FishingBobEntity fbe, ServerPlayer player, FishProperties fp, @Nullable ResourceLocation rl,
                             int time, float percentile, boolean perfectCatch, boolean golden)
    {
        //checked here so the config can be changed without a reload
        if (!SCConfig.ENABLE_FTB_TEAM_SHARING.get()) return;

        //if rl is null, get it from fp from registry
        ResourceLocation loc = rl == null ? player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getKeyOrNull(fp) : rl;
        if (loc == null) return;

        if (!FTBTeamsAPI.api().isManagerLoaded()) return;

        Optional<Team> team = FTBTeamsAPI.api().getManager().getTeamForPlayer(player);
        if (team.isEmpty()) return;

        for (ServerPlayer member : team.get().getOnlineMembers())
        {
            //skip the player who caught it
            if (member.getUUID().equals(player.getUUID())) continue;

            FishCaughtCounter.unlockFishCaughtCounter(fp, loc, member);
        }
    }

    @Override
    public String toString()
    {
        return "[FTBTeamsShareModifier@" + Integer.toHexString(hashCode()) + "]";
    }
}
