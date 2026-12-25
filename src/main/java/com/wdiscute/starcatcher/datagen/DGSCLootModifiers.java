package com.wdiscute.starcatcher.datagen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.registry.SCDataAttachments;
import com.wdiscute.utils.Utils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.common.loot.LootTableIdCondition;

public class DGSCLootModifiers extends GlobalLootModifierProvider
{
    public DGSCLootModifiers(PackOutput output)
    {
        super(output, Starcatcher.MOD_ID);
    }

    @Override
    protected void start()
    {
        //thank you kaupen my goat
        this.add("fishing_hat_from_shipwrecks",
                new AddTableModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(BuiltInLootTables.SHIPWRECK_MAP).build()
                }, DGSCChestLootTableProvider.SHIPWRECK_HATS
                ));

        //angler's hat extra catches (reliquified artifacts)
        this.add("anglers_hat_copies_catch",
                new CopyCatchModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(BuiltInLootTables.FISHING).build()
                }, Utils.rl("artifacts", "anglers_hat")
                ));
    }

    public static class AddTableModifier extends LootModifier
    {
        public static final Codec<AddTableModifier> CODEC = RecordCodecBuilder.create(inst ->
                LootModifier.codecStart(inst).and(
                        ResourceLocation.CODEC.fieldOf("table").forGetter(o -> o.table)).apply(inst, AddTableModifier::new));
        private final ResourceLocation table;

        public AddTableModifier(LootItemCondition[] conditionsIn, ResourceLocation table)
        {
            super(conditionsIn);
            this.table = table;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext lootContext)
        {
            //roll the table without loot modifiers
            lootContext.getResolver().getLootTable(table).getRandomItemsRaw(lootContext, LootTable.createStackSplitter(lootContext.getLevel(), generatedLoot::add));
            return generatedLoot;
        }

        @Override
        public Codec<? extends IGlobalLootModifier> codec()
        {
            return CODEC;
        }
    }

    public static class CopyCatchModifier extends LootModifier
    {
        public static final Codec<CopyCatchModifier> CODEC = RecordCodecBuilder.create(inst ->
                LootModifier.codecStart(inst).and(
                        ResourceLocation.CODEC.fieldOf("tool").forGetter(o -> o.tool)).apply(inst, CopyCatchModifier::new));
        private final ResourceLocation tool;

        public CopyCatchModifier(LootItemCondition[] conditionsIn, ResourceLocation tool)
        {
            super(conditionsIn);
            this.tool = tool;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext lootContext)
        {
            ItemStack stack = lootContext.getParamOrNull(LootContextParams.TOOL);
            if (stack == null) return generatedLoot;
            if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(tool)) return generatedLoot;

            //not fishing with a starcatcher rod
            if (!(lootContext.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player player)) return generatedLoot;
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
        public Codec<? extends IGlobalLootModifier> codec()
        {
            return CODEC;
        }
    }

}
