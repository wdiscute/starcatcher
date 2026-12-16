package com.wdiscute.starcatcher.mixin;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(FishingRodItem.class)
public class FishingRodItemMixin implements Tooltips.ItemTooltip
{
    @Inject(at = @At("HEAD"), method = "use", cancellable = true)
    private void starcatcher$vanillaRodUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir)
    {
        ItemStack stack = player.getItemInHand(hand);

        //only the vanilla rod, not other mods rods extending it
        if (!stack.is(Items.FISHING_ROD)) return;
        if (!SCConfig.DISABLE_VANILLA_ROD.get()) return;

        //let a bobber that was already out be reeled in
        if (player.fishing != null) return;

        //message only from server so it isnt sent twice
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("gui.starcatcher.vanilla_rod_disabled"), true);

        cir.setReturnValue(InteractionResultHolder.fail(stack));
    }

    @Override
    public List<String> getAlwaysTooltips(ItemStack stack)
    {
        //only the vanilla rod, not other mods rods extending it
        if (!stack.is(Items.FISHING_ROD)) return List.of();
        if (!SCConfig.DISABLE_VANILLA_ROD.get()) return List.of();

        return List.of("tooltip.minecraft.fishing_rod.disabled.0",
                "tooltip.minecraft.fishing_rod.disabled.1",
                "tooltip.minecraft.fishing_rod.disabled.2");
    }

    @Override
    public List<String> getShiftTooltips(ItemStack stack)
    {
        return List.of();
    }
}
