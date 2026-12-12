package com.wdiscute.starcatcher;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.locale.Language;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

//neoforge config screen, but ranged doubles with a small range get a slider instead of a text box
public class SCConfigSectionScreen extends ConfigurationScreen.ConfigurationSectionScreen
{
    //bigger ranges keep the text box, offsets go from -10000 to 10000 so a slider would be useless there
    private static final double MAX_SLIDER_RANGE = 100;

    private static final DecimalFormat FORMAT = new DecimalFormat("#.###");

    //same translation keys neoforge uses for section buttons (theirs are private)
    private static final String SECTION = "neoforge.configuration.uitext.section";
    private static final String SECTION_TEXT = "neoforge.configuration.uitext.sectiontext";

    //static so it stays the same when opening other sections or reopening the screen
    private static boolean typeValues = false;

    private final List<Slider> sliders = new ArrayList<>();

    //only show the swap button if this section has a value that could be a slider
    private boolean hasSliderValues = false;

    private record Slider(AbstractWidget widget, Runnable reset)
    {
    }

    public SCConfigSectionScreen(Screen parent, ModConfig.Type type, ModConfig modConfig, Component title)
    {
        super(parent, type, modConfig, title);
    }

    public SCConfigSectionScreen(Context parentContext, Screen parent, Map<String, Object> valueSpecs, String key, Set<? extends UnmodifiableConfig.Entry> entrySet, Component title)
    {
        super(parentContext, parent, valueSpecs, key, entrySet, title);
    }

    //used instead of new ConfigurationScreen(container, parent) so every section uses this screen
    public static Screen create(ModContainer container, Screen parent)
    {
        return new ConfigurationScreen(container, parent, SCConfigSectionScreen::new);
    }

    @Override
    protected @Nullable Element createDoubleValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Double> source, Consumer<Double> target)
    {
        ModConfigSpec.Range<Double> range = spec.getRange();

        //no range or too big of a range, keep the neoforge text box
        if (range == null || range.getMax() - range.getMin() > MAX_SLIDER_RANGE)
            return super.createDoubleValue(key, spec, source, target);

        hasSliderValues = true;

        //swapped to typing values with the footer button
        if (typeValues)
            return super.createDoubleValue(key, spec, source, target);

        double min = range.getMin();
        double max = range.getMax();

        Consumer<Double> setValue = newValue ->
        {
            if (!newValue.equals(source.get()))
            {
                undoManager.add(v ->
                {
                    target.accept(v);
                    onChanged(key);
                }, newValue, v ->
                {
                    target.accept(v);
                    onChanged(key);
                }, source.get());
            }
        };

        OptionInstance<Double> option = new OptionInstance<>(getTranslationKey(key), getTooltip(key, range),
                (caption, value) -> Component.literal(FORMAT.format(value)),
                OptionInstance.UnitDouble.INSTANCE.xmap(o -> round(min + o * (max - min)), o -> (o - min) / (max - min)),
                source.get(),
                setValue::accept);

        //widget is made here instead of by the element so right click can find it
        AbstractWidget widget = option.createButton(options);
        sliders.add(new Slider(widget, () -> setValue.accept((Double) spec.getDefault())));

        return new Element(getTranslationComponent(key), getTooltipComponent(key, null), widget, true);
    }

    @Override
    protected ConfigurationScreen.ConfigurationSectionScreen rebuild()
    {
        //widgets are made again on every rebuild
        sliders.clear();
        hasSliderValues = false;
        return super.rebuild();
    }

    //same as neoforge's, plus a button to swap between sliders and typing values
    @Override
    protected void addFooter()
    {
        if (!hasSliderValues)
        {
            super.addFooter();
            return;
        }

        LinearLayout linearLayout = layout.addToFooter(LinearLayout.horizontal().spacing(8));

        if (undoButton != null) linearLayout.addChild(undoButton);
        if (resetButton != null) linearLayout.addChild(resetButton);

        linearLayout.addChild(Button.builder(getSwapText(), button ->
                {
                    typeValues = !typeValues;
                    button.setMessage(getSwapText());
                    rebuild();
                })
                .tooltip(Tooltip.create(Component.translatable("starcatcher.configuration.swap_slider.tooltip")))
                .width(70)
                .build());

        linearLayout.addChild(doneButton);
    }

    //shows what the button swaps to
    private static Component getSwapText()
    {
        if (typeValues)
            return Component.translatable("starcatcher.configuration.swap_slider.sliders");
        else
            return Component.translatable("starcatcher.configuration.swap_slider.type");
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        //right click resets the slider to default (the list ignores right clicks so its checked here)
        if (event.button() == 3)
        {
            for (Slider slider : sliders)
            {
                if (slider.widget().isMouseOver(event.x(), event.y()))
                {
                    slider.reset().run();
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    rebuild();
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    //same as neoforge's, but opens this screen so sub sections also get sliders
    @Override
    protected @Nullable Element createSection(String key, UnmodifiableConfig subconfig, UnmodifiableConfig subsection)
    {
        if (subconfig.isEmpty()) return null;

        String buttonKey = getTranslationKey(key) + ".button";

        return new Element(Component.translatable(SECTION, getTranslationComponent(key)), getTooltipComponent(key, null),
                Button.builder(Component.translatable(SECTION, Component.translatable(Language.getInstance().has(buttonKey) ? buttonKey : SECTION_TEXT)),
                                button -> minecraft.setScreenAndShow(sectionCache.computeIfAbsent(key,
                                        o -> new SCConfigSectionScreen(context, this, subconfig.valueMap(), key, subsection.entrySet(), Component.translatable(getTranslationKey(key))).rebuild())))
                        .tooltip(Tooltip.create(getTooltipComponent(key, null)))
                        .width(Button.DEFAULT_WIDTH)
                        .build(),
                false);
    }

    //3 decimals so the slider doesnt save values like 1.2345678 (base_chance defaults to 0.005, 2 decimals isnt enough)
    private static double round(double value)
    {
        return Math.round(value * 1000) / 1000d;
    }
}
