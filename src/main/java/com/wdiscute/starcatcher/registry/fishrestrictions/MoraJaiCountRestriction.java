package com.wdiscute.starcatcher.registry.fishrestrictions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCStats;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.nikdo53.neobackports.registry.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MoraJaiCountRestriction extends AbstractFishRestriction
{
    private final int count;

    public static final MapCodec<MoraJaiCountRestriction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("count").forGetter(o -> o.count),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, MoraJaiCountRestriction::new));

    public MoraJaiCountRestriction(int count, String translationOverride)
    {
        super(translationOverride);
        this.count = count;
    }

    @Override
    public MapCodec<? extends AbstractFishRestriction> codec()
    {
        return CODEC;
    }

    @Override
    public DeferredHolder<AbstractFishRestriction, AbstractFishRestriction> getRegistryHolder()
    {
        return SCFishRestrictions.MORA_JAI_COUNT;
    }

    @Override
    public int adjustChance(int currentChance, Level level, FishProperties fp, @NotNull Entity entity, ItemStack rod, Context context)
    {
        Player player = RarityCountRestriction.getPlayer(entity);

        //no player to check the boxes of
        if (player == null) return -9999;

        if (getBoxesSolved(player) >= count)
            return 0;
        else
            return -9999;
    }

    private static int getBoxesSolved(Player player)
    {
        if (player instanceof ServerPlayer sp)
            return sp.getStats().getValue(Stats.CUSTOM.get(SCStats.MORA_JAI_BOXES_OPENED.get()));

        //stats synced to client
        if (player.level().isClientSide)
            return Minecraft.getInstance().player.getStats().getValue(Stats.CUSTOM.get(SCStats.MORA_JAI_BOXES_OPENED.get()));

        return 0;
    }

    @Override
    public List<Component> getIndexHover(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return List.of(getNonOverriddenDescription(level, fp, player, context)
                .withStyle(Style.EMPTY.withColor(getColor(level, fp, player, context))));
    }

    //2/5 Mora Jai Boxes solved
    @Override
    public MutableComponent getNonOverriddenDescription(Level level, FishProperties fp, @NotNull Player player, Context context)
    {
        return Component.translatable("gui.guide.mora_jai_count", getBoxesSolved(player), count);
    }
}
