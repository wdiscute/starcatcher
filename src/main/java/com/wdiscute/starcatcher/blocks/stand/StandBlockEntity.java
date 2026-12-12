package com.wdiscute.starcatcher.blocks.stand;

import com.wdiscute.starcatcher.registry.SCBlockEntities;
import com.wdiscute.starcatcher.tournament.StandMenu;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import com.wdiscute.starcatcher.Starcatcher;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.nikdo53.tinymultiblocklib.blockentities.AbstractMultiBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class StandBlockEntity extends AbstractMultiBlockEntity implements MenuProvider
{
    public Tournament tournament;
    private UUID tournamentUUID;

    public StandBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(SCBlockEntities.STAND.get(), pos, blockState);
    }

    public Tournament makeOrGetTournament(Player player)
    {
        if (tournament != null) return tournament;

        Tournament t = TournamentHandler.getActiveTournamentOrNull(getCurrentTournamentUuid());
        if (t != null)
        {
            tournament = t;
            return tournament;
        }
        else
        {
            tournament = Tournament.empty(getCurrentTournamentUuid(), player);
            return tournament;
        }
    }

    public UUID getCurrentTournamentUuid()
    {
        if (this.tournamentUUID == null) setUuid(UUID.randomUUID());
        return this.tournamentUUID;
    }

    public void setUuid(UUID uuid)
    {
        this.tournamentUUID = uuid;
        sync();
    }

    public void sync()
    {
        setChanged();

        if (level instanceof ServerLevel serverLevel)
        {
            serverLevel.sendBlockUpdated(getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player)
    {
        return new StandMenu(i, inventory, this);
    }

    //registry ops, paid entry items can have enchantments which can't be saved without them
    private static void storeTournament(String key, Tournament t, CompoundTag tag, HolderLookup.Provider registries)
    {
        Tournament.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), t)
                .resultOrPartial(Starcatcher.LOGGER::error)
                .ifPresent(o -> tag.put(key, o));
    }

    private static Optional<Tournament> readTournament(String key, CompoundTag tag, HolderLookup.Provider registries)
    {
        if (!tag.contains(key)) return Optional.empty();

        return Tournament.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(key))
                .resultOrPartial(Starcatcher.LOGGER::error);
    }

    //active tournaments aren't saved on the stand, so after a reload the field is empty until someone opens it
    @Nullable
    public Tournament getTournamentOrActive()
    {
        if (tournament != null) return tournament;
        if (tournamentUUID == null) return null;
        return TournamentHandler.getActiveTournamentOrNull(tournamentUUID);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);

        if (!isCenter()) return;

        if (tag.contains("tournament_uuid"))
            tournamentUUID = tag.getUUID("tournament_uuid");

        if (tag.contains("preparing_tournament"))
            tournament = readTournament("preparing_tournament", tag, registries).orElse(null);

    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        if (!isCenter()) return;

        //blockentity needs to save tournament UUID to not forget which one is on this stand
        if (tournamentUUID != null)
            tag.putUUID("tournament_uuid", tournamentUUID);

        //if status is preparing, we need to save the tournament as it's not stored in SavedData yet
        if (tournament != null && tournament.status.equals(Tournament.Status.PREPARING))
            storeTournament("preparing_tournament", tournament, tag, registries);

    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider)
    {
        super.onDataPacket(net, pkt, lookupProvider);

        CompoundTag tag = pkt.getTag();
        if (!isCenter()) return;

        //client needs to receive current tournament and tournament history
        this.tournament = readTournament("current_tournament", tag, lookupProvider).orElse(null);

        if (tournament == null)
            this.tournament = Tournament.empty(UUID.randomUUID(), UUID.randomUUID(), "Unknown Owner");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = super.getUpdateTag(registries);

        if (tournament != null)
            storeTournament("current_tournament", tournament, tag, registries);

        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName()
    {
        return Component.empty();
    }
}
