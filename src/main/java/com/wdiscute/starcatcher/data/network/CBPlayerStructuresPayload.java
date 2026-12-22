package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.messageinabottle.message.MessageScreen;
import com.wdiscute.starcatcher.registry.fishrestrictions.StructureRestriction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record CBPlayerStructuresPayload(List<ResourceLocation> structures, boolean refreshGuide) implements CustomPacketPayload
{
    public static final Type<CBPlayerStructuresPayload> TYPE = new Type<>(Starcatcher.rl("player_in_structures"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CBPlayerStructuresPayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), CBPlayerStructuresPayload::structures,
            ByteBufCodecs.BOOL, CBPlayerStructuresPayload::refreshGuide,
            CBPlayerStructuresPayload::new
    );

    public static void send(ServerPlayer sp, boolean refreshGuide)
    {
        List<ResourceLocation> structures = new ArrayList<>();
        Registry<Structure> registry = sp.registryAccess().registryOrThrow(Registries.STRUCTURE);

        for (Structure structure : sp.serverLevel().structureManager().getAllStructuresAt(sp.blockPosition()).keySet())
            structures.add(registry.getKey(structure));

        PacketDistributor.sendToPlayer(sp, new CBPlayerStructuresPayload(structures, refreshGuide));
    }

    @Override
    public Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle(IPayloadContext context)
    {
        context.enqueueWork(() ->
        {
            StructureRestriction.playerInStructures = structures;
            if (refreshGuide)
                FishingGuideScreen.onStructuresReceived();
        });
    }
}
