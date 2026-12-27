package com.wdiscute.starcatcher.mixin;

import com.wdiscute.starcatcher.event.SCTooltipEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.jeed.common.ScreenExtensionsHandler", remap = false)
public class JeedTooltipMixin
{
    //adds the modifiers to jeed's effect tooltip
    @ModifyVariable(method = "renderEffectTooltip", at = @At("STORE"), ordinal = 0, require = 0, remap = false)
    private static List<Component> starcatcher$addModifiers(List<Component> list, MobEffectInstance effect)
    {
        List<Component> newList = new ArrayList<>(list);
        newList.addAll(SCTooltipEvents.getEffectModifierLines(effect));
        return newList;
    }
}
