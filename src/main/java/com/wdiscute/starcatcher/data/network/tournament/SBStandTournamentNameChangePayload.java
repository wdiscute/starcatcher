package com.wdiscute.starcatcher.data.network.tournament;


import com.mojang.authlib.GameProfile;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.tournament.StandMenu;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.UUID;

public record SBStandTournamentNameChangePayload(UUID uuid, String name) implements CustomPacketPayload
{
    public static final Type<SBStandTournamentNameChangePayload> TYPE = new Type<>(Starcatcher.rl("sb_stand_tournament_name"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SBStandTournamentNameChangePayload> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SBStandTournamentNameChangePayload::uuid,
            ByteBufCodecs.STRING_UTF8, SBStandTournamentNameChangePayload::name,
            SBStandTournamentNameChangePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
       context.enqueueWork(() -> {
           if(context.player().containerMenu instanceof StandMenu sm)
           {
               Tournament tournament = sm.sbe.tournament;

               //only the owner can rename, only the tournament the stand is running, same limit as the editbox
               if (!tournament.owner.equals(context.player().getUUID())) return;
               if (!tournament.tournamentUUID.equals(uuid)) return;
               if (tournament.status.isDone()) return;
               if (name.length() > 20) return;
               if (name.isBlank()) return;

               tournament.name = name;
               sm.sbe.sync();

               //name on the overlay
               if (tournament.status == Tournament.Status.ACTIVE)
                   TournamentHandler.sendUpdateToPlayers(context.player().level().getServer(), tournament);
           }
       });
    }

}
