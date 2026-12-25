package com.wdiscute.starcatcher.tooltips;

import com.wdiscute.libtooltips.Tooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.nikdo53.neobackports.utils.FastColorNeo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SCShine
{
    public static MutableComponent process(String text, ItemStack stack, Entity entity)
    {
        //resolve tags inside the text
        return shine(Tooltips.resolveTagsToComponent(text, stack, entity));
    }

    public static MutableComponent shine(Component text)
    {
        List<MutableComponent> chars = Tooltips.flattenToChars(text);

        MutableComponent component = Component.empty();

        double time = System.currentTimeMillis() / 1000.0;

        //glint moves 20 letters per second, then waits 2.5 seconds
        double glint = time % (chars.size() / 20.0 + 2.5) * 20 - 3;

        for (int i = 0; i < chars.size(); i++)
        {
            MutableComponent c = chars.get(i);

            //glint is 3 letters wide to each side
            float strength = (float) (1 - Math.abs(i - glint) / 3);

            if (strength > 0)
            {
                int color = 0xff777777;
                if (c.getStyle().getColor() != null)
                    color = FastColorNeo.ARGB32.opaque(c.getStyle().getColor().getValue());

                c.setStyle(c.getStyle().withColor(FastColorNeo.ARGB32.lerp(strength, color, 0xffffffff)));
            }

            component.append(c);
        }

        return component;
    }
}
