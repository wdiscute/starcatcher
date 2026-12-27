package com.wdiscute.starcatcher.mixin.loot;

import com.wdiscute.starcatcher.fish.RolledLootTables;
import com.wdiscute.starcatcher.fish.Treasure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Mixin(LootContext.class)
public class LootContextMixin implements RolledLootTables
{
    @Shadow
    @Final
    private Set<LootContext.VisitedEntry<?>> visitedElements;

    @Unique
    Set<ResourceLocation> starcatcher$rolled;

    @Unique
    boolean starcatcher$modifying;

    //saves the loot tables rolled by a rarity's treasure, including linked ones
    @Inject(method = "pushVisitedElement", at = @At("HEAD"))
    private void starcatcher$saveLootTable(LootContext.VisitedEntry<?> element, CallbackInfoReturnable<Boolean> cir)
    {
        //skip tables added by loot modifiers
        if (starcatcher$modifying) return;
        if (!(element.value() instanceof LootTable table)) return;

        //start of a rarity's treasure
        if (visitedElements.isEmpty() && Treasure.isRarityLootTable(table.getLootTableId()))
            starcatcher$rolled = new HashSet<>();

        if (starcatcher$rolled != null)
            starcatcher$rolled.add(table.getLootTableId());
    }

    @Override
    public boolean starcatcher$hasRolled(ResourceLocation rl)
    {
        if (starcatcher$rolled == null) return false;
        return starcatcher$rolled.contains(rl);
    }

    @Override
    public void starcatcher$setModifying(boolean modifying)
    {
        starcatcher$modifying = modifying;
    }
}
