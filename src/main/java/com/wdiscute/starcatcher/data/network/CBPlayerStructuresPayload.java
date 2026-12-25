package com.wdiscute.starcatcher.data.network;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.guide.FishingGuideScreen;
import com.wdiscute.starcatcher.registry.fishrestrictions.StructureRestriction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.nikdo53.neobackports.io.StreamCodec;
import net.nikdo53.neobackports.io.networking.CustomPacketPayload;
import net.nikdo53.neobackports.io.networking.IPayloadContext;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.nikdo53.neobackports.io.utils.ByteBufCodecs;

import java.util.ArrayList;
import java.util.List;

public record CBPlayerStructuresPayload(List<ResourceLocation> structures, boolean refreshGuide) implements CustomPacketPayload
{
    public static final Type<CBPlayerStructuresPayload> TYPE = new Type<>(Starcatcher.rl("player_in_structures"), CBPlayerStructuresPayload.class);

    public static final StreamCodec<CBPlayerStructuresPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.RESOURCE_LOCATION.apply(ByteBufCodecs.list()), CBPlayerStructuresPayload::structures,
            ByteBufCodecs.BOOL, CBPlayerStructuresPayload::refreshGuide,
            CBPlayerStructuresPayload::new
    );

    public static void send(ServerPlayer sp, boolean refreshGuide)
    {
        List<ResourceLocation> structures = new ArrayList<>();
        Registry<Structure> registry = sp.level().registryAccess().registryOrThrow(Registries.STRUCTURE);

        for (Structure structure : sp.serverLevel().structureManager().getAllStructuresAt(sp.blockPosition()).keySet())
            structures.add(registry.getKey(structure));

        PacketDistributorNeo.sendToPlayer(sp, new CBPlayerStructuresPayload(structures, refreshGuide));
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
