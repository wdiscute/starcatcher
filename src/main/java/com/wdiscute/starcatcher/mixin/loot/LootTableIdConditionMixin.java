package com.wdiscute.starcatcher.mixin.loot;

import com.wdiscute.starcatcher.fish.RolledLootTables;
import com.wdiscute.starcatcher.fish.Treasure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LootTableIdCondition.class, remap = false)
public class LootTableIdConditionMixin
{
    @Shadow
    @Final
    private ResourceLocation targetLootTableId;

    //loot tables linked in a rarity's treasure also count
    @Inject(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("RETURN"), cancellable = true)
    private void starcatcher$matchLinkedLootTables(LootContext context, CallbackInfoReturnable<Boolean> cir)
    {
        if (cir.getReturnValue()) return;
        if (!(context instanceof RolledLootTables rolled)) return;
        if (!rolled.starcatcher$hasRolled(targetLootTableId)) return;
        if (!Treasure.isRarityLootTable(context.getQueriedLootTableId())) return;

        cir.setReturnValue(true);
    }
}
