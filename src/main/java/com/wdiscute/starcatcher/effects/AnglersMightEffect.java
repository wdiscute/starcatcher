package com.wdiscute.starcatcher.effects;

import com.wdiscute.libtooltips.Tooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.fml.loading.FMLLoader;

public class AnglersMightEffect extends MobEffect
{
    public AnglersMightEffect()
    {
        super(MobEffectCategory.BENEFICIAL, 0xfff5b342);
    }

    @Override
    public Component getDisplayName()
    {
        if (!FMLLoader.getCurrent().getDist().isClient()) return super.getDisplayName();

        //older anglers gradient
        return Tooltips.resolveTagsToComponent("<scolderangler>" + super.getDisplayName().getString() + "</scolderangler>");
    }
}
