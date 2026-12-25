package com.wdiscute.starcatcher.compat.emi;

import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.JemiMoraJaiInfo;
import com.wdiscute.starcatcher.morajai.MoraJaiLoot;
import com.wdiscute.starcatcher.registry.SCBlocks;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StarcatcherEmiMoraJaiRecipe implements EmiRecipe
{
    private final MoraJaiLoot loot;
    private final EmiStack box = EmiStack.of(SCBlocks.MORA_JAI_BOX.get());
    private final List<EmiStack> outputs = new ArrayList<>();

    public StarcatcherEmiMoraJaiRecipe(MoraJaiLoot loot)
    {
        this.loot = loot;

        for (MoraJaiLoot.Pool pool : loot.pools())
            for (MoraJaiLoot.Entry entry : pool.entries())
                outputs.add(EmiStack.of(entry.stack().toStack(), entry.maxCount()));
    }

    @Override
    public EmiRecipeCategory getCategory()
    {
        return StarcatcherEmiPlugin.MORA_JAI_CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId()
    {
        return Starcatcher.rl("/mora_jai_box/" + JemiMoraJaiInfo.getKey(loot));
    }

    @Override
    public List<EmiIngredient> getInputs()
    {
        return List.of(box);
    }

    @Override
    public List<EmiStack> getOutputs()
    {
        return outputs;
    }

    @Override
    public boolean supportsRecipeTree()
    {
        return false;
    }

    @Override
    public int getDisplayWidth()
    {
        return 162;
    }

    @Override
    public int getDisplayHeight()
    {
        return JemiMoraJaiInfo.getHeight(loot);
    }

    @Override
    public void addWidgets(WidgetHolder widgets)
    {
        widgets.addSlot(box, 0, 0);

        //items
        int index = 0;
        for (int i = 0; i < loot.pools().size(); i++)
        {
            List<MoraJaiLoot.Entry> entries = loot.pools().get(i).entries();
            int y = JemiMoraJaiInfo.getPoolY(loot, i) + 10;

            for (int j = 0; j < entries.size(); j++)
            {
                SlotWidget slot = widgets.addSlot(outputs.get(index), j % 9 * 18, y + j / 9 * 24).recipeContext(this);
                JemiMoraJaiInfo.getTooltip(entries.get(j)).forEach(slot::appendTooltip);
                index++;
            }
        }

        //difficulty, rolls and chances
        widgets.addDrawable(0, 0, 0, 0, (g, mouseX, mouseY, delta) -> JemiMoraJaiInfo.drawText(g, loot));
    }
}
