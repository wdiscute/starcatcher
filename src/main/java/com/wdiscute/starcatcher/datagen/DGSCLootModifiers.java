package com.wdiscute.starcatcher.datagen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.utils.Utils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class DGSCLootModifiers extends GlobalLootModifierProvider
{
    public DGSCLootModifiers(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries, Starcatcher.MOD_ID);
    }

    @Override
    protected void start()
    {
        //thank you kaupen my goat 🐐
        this.add("fishing_hat_from_shipwrecks",
                new AddTableLootModifier(Optional.of(Holder.direct(
                        LootTableIdCondition.builder(BuiltInLootTables.SHIPWRECK_MAP.identifier()).build()
                )), 1, DGSCChestLootTableProvider.SHIPWRECK_HATS
                ));

        //angler's hat extra catches (reliquified artifacts)
        this.add("anglers_hat_copies_catch",
                new CopyCatchModifier(Optional.of(Holder.direct(
                        LootTableIdCondition.builder(BuiltInLootTables.FISHING.identifier()).build()
                )), 1, Utils.rl("artifacts", "anglers_hat")
                ));
    }

    public static class CopyCatchModifier extends LootModifier
    {
        public static final MapCodec<CopyCatchModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
                LootModifier.codecStart(inst).and(
                        Identifier.CODEC.fieldOf("tool").forGetter(o -> o.tool)).apply(inst, CopyCatchModifier::new));
        private final Identifier tool;

        public CopyCatchModifier(Optional<Holder<LootItemCondition>> condition, int priority, Identifier tool)
        {
            super(condition, priority);
            this.tool = tool;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext lootContext)
        {
            if (!(lootContext.getOptional(LootContextParams.TOOL) instanceof ItemStack stack)) return generatedLoot;
            if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(tool)) return generatedLoot;

            //not fishing with a starcatcher rod
            if (!(lootContext.getOptional(LootContextParams.THIS_ENTITY) instanceof Player player)) return generatedLoot;
            if (!(lootContext.getLevel().getEntity(SCDataAttachments.get(player, SCDataAttachments.FISHING_BOB).getUuid()) instanceof FishingBobEntity fbe)) return generatedLoot;

            FishProperties fp = fbe.fpToFish;
            if (fp == null) return generatedLoot;

            //no copies of trophies, secrets and extras
            if (!FishApi.isFish(fp)) return new ObjectArrayList<>();
            if (!fp.hasGuideEntry()) return new ObjectArrayList<>();

            //no copies of fished entities
            if (fp.catchInfo().alwaysSpawnEntity()) return new ObjectArrayList<>();
            if (fbe.modifiers.stream().anyMatch(o -> o.forceSpawnEntity(fbe))) return new ObjectArrayList<>();

            float percentile = lootContext.getRandom().nextFloat() * 100;
            return ObjectArrayList.of(FishApi.makeItemStackNonBucket(fbe, fp, percentile, false, player, false));
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec()
        {
            return CODEC;
        }
    }
}