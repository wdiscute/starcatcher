package com.wdiscute.starcatcher.mixin;

import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.data.BonemealInteractionEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.GrowPlantDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrowPlantDispenseBehavior.class)
public abstract class DispenserWormBehaviourMixin
{

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void dropWorms(BlockSource source, ItemStack stack, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir)
    {
        if (!stack.is(SCTags.HAS_FARMLAND_INTERACTION)) return;
        if (!SCConfig.ENABLE_BONE_MEAL_ON_FARMLAND_FOR_WORMS.get()) return;

        BlockPos bp = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        if (!BonemealInteractionEntry.dropRandom(source.level(), bp)) return;

        stack.shrink(1);
        cir.setReturnValue(DispenseBehavior.DispenseResult.success(stack));
    }
}
