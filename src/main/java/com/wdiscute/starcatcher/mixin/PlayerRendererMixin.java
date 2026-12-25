package com.wdiscute.starcatcher.mixin;

import com.wdiscute.starcatcher.StarcatcherClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin
{
    @Inject(method = "getArmPose", at = @At("RETURN"), cancellable = true)
    private static void starcatcher$holdVanillaFish(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir)
    {
        if (cir.getReturnValue() != HumanoidModel.ArmPose.ITEM) return;

        //vanilla fish
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.COD) && !stack.is(Items.SALMON) && !stack.is(Items.PUFFERFISH) && !stack.is(Items.TROPICAL_FISH)) return;

        HumanoidModel.ArmPose pose = StarcatcherClient.HOLD_ABOVE_HEAD.getArmPose(player, hand, stack);
        if (pose != null)
            cir.setReturnValue(pose);
    }
}
