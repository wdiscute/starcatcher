package com.wdiscute.starcatcher.event;

import com.wdiscute.libtooltips.Tooltips;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.EmiCompat;
import com.wdiscute.starcatcher.fish.SizeAndWeight;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.messageinabottle.letter.EditableMessage;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCDataComponents;
import com.wdiscute.starcatcher.registry.SCDataMaps;
import com.wdiscute.starcatcher.registry.SCItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Starcatcher.MOD_ID, value = Dist.CLIENT)
public class SCTooltipEvents
{
    static int cachedTimer = 0;
    static ItemStack cachedItem = ItemStack.EMPTY;
    static List<Component> cachedComps = List.of();
    static boolean cachedShift = false;

    @SubscribeEvent
    public static void tooltipEvent(ItemTooltipEvent event)
    {
        List<Component> comp = new ArrayList<>();
        ItemStack stack = event.getItemStack();
        boolean hasShiftDown = event.getFlags().hasShiftDown();

        //cache check
        if (stack == cachedItem && cachedTimer > 0 && hasShiftDown == cachedShift)
        {
            cachedTimer--;
            if (!event.getToolTip().isEmpty())
                event.getToolTip().addAll(1, cachedComps);
            else
                event.getToolTip().addAll(cachedComps);
            return;
        }

        cachedTimer = 100;
        cachedShift = hasShiftDown;
        cachedItem = stack;

        //Netherite Upgrade
        if (SCDataComponents.has(stack, SCDataComponents.NETHERITE_UPGRADE))
        {
            if (SCDataComponents.getOrDefault(stack, SCDataComponents.NETHERITE_UPGRADE, false))
            {
                comp.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.rod.netherite"));
                cachedTimer = 0;
            }
        }

        //tackle box boat color
        //if (SCDataComponents.has(stack, SCDataComponents.TACKLE_BOX_COLOR))
        //{
        //    comp.add(Component.translatable("color.minecraft." + SCDataComponents.get(stack, SCDataComponents.TACKLE_BOX_COLOR).getName()).withStyle(ChatFormatting.GRAY));
        //}

        //signed guide
        if (SCDataComponents.has(stack, SCDataComponents.SIGNED_GUIDE))
        {
            var sign = SCDataComponents.get(stack, SCDataComponents.SIGNED_GUIDE);

            if (hasShiftDown)
                comp.add(Component.translatable("tooltip.starcatcher.starcatcher_guide.signed_shift", sign.owner().toString()).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
            else
                comp.add(Component.translatable("tooltip.starcatcher.starcatcher_guide.signed", sign.signature()).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GRAY)));
        }

        //tackle skin data component
        ResourceLocation tackleSkinDC = Starcatcher.TACKLE_SKIN_REGISTRY.getKey(
                SCDataComponents.getOrDefault(stack, SCDataComponents.TACKLE_SKIN, Starcatcher.TACKLE_SKIN_REGISTRY.get(Starcatcher.BASE)));
        if (tackleSkinDC != null && !tackleSkinDC.equals(Starcatcher.BASE))
        {
            String s = I18n.get("tooltip.tackle." + tackleSkinDC.toLanguageKey());
            if (!s.isEmpty())
            {
                comp.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.tackle").withStyle(ChatFormatting.GRAY));
                comp.add(Component.literal(" -").append(Component.literal(s))
                        .withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)));
            }
        }

        //tackle skin data map
        ResourceLocation tackleSkinDM = Starcatcher.TACKLE_SKIN_REGISTRY.getKey(
                SCDataMaps.getOrDefault(stack, SCDataMaps.TACKLE_SKIN, Starcatcher.TACKLE_SKIN_REGISTRY.get(Starcatcher.BASE)));
        if (tackleSkinDM != null && !tackleSkinDM.equals(Starcatcher.BASE))
        {
            String s = I18n.get("tooltip.tackle." + tackleSkinDM.toLanguageKey());
            if (!s.isEmpty())
            {
                comp.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.tackle").withStyle(ChatFormatting.GRAY));
                comp.add(Component.literal(" -").append(Component.literal(s))
                        .withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)));
            }
        }

        //caught fish info
        if (SCDataComponents.has(stack, SCDataComponents.CAUGHT_FISH_INFO))
        {
            SizeAndWeight.Units units = SCConfig.UNIT.get();
            CaughtFishInfo caughtFishInfo = SCDataComponents.get(stack, SCDataComponents.CAUGHT_FISH_INFO);

            if (caughtFishInfo.golden())
            {
                cachedTimer = -1;
                MutableComponent element = Component.empty().append(Tooltips.resolveTagsToComponentFromTranslationKey("gui.guide.rarity.golden")).withStyle(Style.EMPTY.withColor(0x888888));
                if (hasShiftDown)
                    element.append(Component.literal(" (top 0%)").withStyle(Style.EMPTY.withColor(0x707070)));
                comp.add(element);
            }
            else
            {
                String size = units.getSizeAsString(caughtFishInfo.size());
                String weight = units.getWeightAsString(caughtFishInfo.weight());
                String percentile = " (top " + (int) caughtFishInfo.percentile() + "%)";

                MutableComponent element = Component.literal(size + " - " + weight).withStyle(Style.EMPTY.withColor(0x888888));
                if (hasShiftDown)
                    element.append(Component.literal(percentile).withStyle(Style.EMPTY.withColor(0x707070)));
                comp.add(element);
            }
        }

        //message tooltip
        if (SCDataComponents.has(stack, SCDataComponents.MESSAGE) && stack.is(SCItems.MESSAGE))
        {
            Message message = SCDataComponents.get(stack, SCDataComponents.MESSAGE);
            if (!message.senderDisplayName().isEmpty())
            {
                if (hasShiftDown)
                    comp.add(Component.translatable("tooltip.starcatcher.letter", message.sender().toString()).withStyle(ChatFormatting.GRAY));
                else
                    comp.add(Component.translatable("tooltip.starcatcher.letter", Component.translatable(message.senderDisplayName())).withStyle(ChatFormatting.GRAY));
            }
        }

        //letters tooltip
        if (SCDataComponents.has(stack, SCDataComponents.EDITABLE_MESSAGE))
        {
            EditableMessage message = SCDataComponents.get(stack, SCDataComponents.EDITABLE_MESSAGE);
            if (!message.sender().isEmpty())
            {
                comp.add(Component.translatable("tooltip.starcatcher.letter", message.sender()).withStyle(ChatFormatting.GRAY));
            }
        }

        //modifiers
        Player player = Minecraft.getInstance().player;
        List<Modifier> modifiers;

        //if rod, get every modifier not just the itemstack
        if (stack.is(SCTags.RODS) && player != null && (stack == player.getItemInHand(InteractionHand.MAIN_HAND) || stack == player.getItemInHand(InteractionHand.OFF_HAND)))
            modifiers = Modifier.getModifiers(player);
        else
            modifiers = Modifier.getModifiers(stack);

        //potions, splash, lingering and tipped arrows show the modifiers of their effects
        if (stack.has(DataComponents.POTION_CONTENTS))
        {
            modifiers = new ArrayList<>(modifiers);
            for (MobEffectInstance effect : stack.get(DataComponents.POTION_CONTENTS).getAllEffects())
                modifiers.addAll(getEffectModifiers(effect));
        }

        if (!modifiers.isEmpty())
        {
            //add modifiers
            Player entity = event.getEntity();
            if (entity != null)
            {
                //add catch modifiers
                List<Component> modComp = getModifierLines(modifiers, hasShiftDown);

                if (!modComp.isEmpty())
                    //if it's the active rod, add active modifiers, otherwise fishing modifiers
                    if (player != null && stack.is(SCTags.RODS) && (stack == player.getItemInHand(InteractionHand.MAIN_HAND) || stack == player.getItemInHand(InteractionHand.OFF_HAND)))
                    {
                        cachedTimer = -1;
                        comp.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.modifiers.active").withStyle(ChatFormatting.GRAY));
                    }
                    else
                        comp.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.modifiers").withStyle(ChatFormatting.GRAY));

                comp.addAll(modComp);
            }
        }

        cachedComps = comp;
        if (!event.getToolTip().isEmpty())
            event.getToolTip().addAll(1, comp);
        else
            event.getToolTip().addAll(comp);
    }

    @SubscribeEvent
    public static void effectTooltipEvent(GatherEffectScreenTooltipsEvent event)
    {
        List<Modifier> modifiers = getEffectModifiers(event.getEffectInstance());
        if (modifiers.isEmpty()) return;

        event.getTooltip().add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.modifiers.active").withStyle(ChatFormatting.GRAY));
        event.getTooltip().addAll(getModifierLines(modifiers, Screen.hasShiftDown()));
    }

    @SubscribeEvent
    public static void effectHoverEvent(ScreenEvent.Render.Post event)
    {
        if (!(event.getScreen() instanceof EffectRenderingInventoryScreen<?> screen)) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.level == null) return;

        List<MobEffectInstance> effects = mc.player.getActiveEffects().stream().sorted().toList();
        if (effects.isEmpty()) return;

        int mouseX = event.getMouseX();
        int mouseY = event.getMouseY();
        MobEffectInstance hovered = null;

        //emi draws effects above the inventory or on the right
        if (EmiCompat.isLoaded())
        {
            if (EmiCompat.effectsOnTop())
                hovered = EmiCompat.getHoveredTopEffect(screen, effects, mouseX, mouseY);
            else if (EmiCompat.effectsWideOnRight())
                hovered = getHoveredWideEffect(screen, effects, mouseX, mouseY);
        }
        else
            hovered = getHoveredWideEffect(screen, effects, mouseX, mouseY);

        if (hovered == null) return;

        List<Modifier> modifiers = getEffectModifiers(hovered);
        if (modifiers.isEmpty()) return;

        //effect name with level
        MutableComponent name = hovered.getEffect().value().getDisplayName().copy();
        if (hovered.getAmplifier() >= 1 && hovered.getAmplifier() <= 9)
            name.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + (hovered.getAmplifier() + 1)));

        List<Component> list = new ArrayList<>();
        list.add(name);
        list.add(MobEffectUtil.formatDuration(hovered, 1.0F, mc.level.tickRateManager().tickrate()));
        list.add(Tooltips.resolveTagsToComponentFromTranslationKey("tooltip.starcatcher.modifiers.active").withStyle(ChatFormatting.GRAY));
        list.addAll(getModifierLines(modifiers, Screen.hasShiftDown()));

        event.getGuiGraphics().renderTooltip(mc.font, list, Optional.empty(), mouseX, mouseY);
    }

    //wide effects on the right of the inventory, same layout as vanilla
    @Nullable
    private static MobEffectInstance getHoveredWideEffect(EffectRenderingInventoryScreen<?> screen, List<MobEffectInstance> effects, int mouseX, int mouseY)
    {
        int x = screen.getGuiLeft() + screen.getXSize() + 2;

        //compact icons use the neoforge hook instead
        if (screen.width - x < 120) return null;
        if (mouseX < x) return null;
        if (mouseX > x + 120) return null;

        List<MobEffectInstance> shown = effects.stream().filter(ClientHooks::shouldRenderEffect).toList();

        int spacing = 33;
        if (shown.size() > 5)
            spacing = 132 / (shown.size() - 1);

        int y = screen.getGuiTop();
        MobEffectInstance hovered = null;
        for (MobEffectInstance effect : shown)
        {
            if (mouseY >= y && mouseY <= y + spacing)
                hovered = effect;

            y += spacing;
        }

        return hovered;
    }

    private static List<Modifier> getEffectModifiers(MobEffectInstance effect)
    {
        List<Modifier> modifiers = new ArrayList<>();
        List<Modifier> list = effect.getEffect().getData(SCDataMaps.EFFECT_MODIFIERS);

        if (list != null)
            for (int i = 0; i <= effect.getAmplifier(); i++)
                modifiers.addAll(list);

        return modifiers;
    }

    private static List<Component> getModifierLines(List<Modifier> modifiers, boolean shift)
    {
        List<Component> lines = new ArrayList<>();

        modifiers.forEach(o ->
                o.getDescription(shift).forEach(
                        c ->
                        {
                            if (!c.getString().equals("hide") && !c.getString().isEmpty())
                                lines.add(Component.literal(" -").append(c)
                                        .withStyle(Style.EMPTY.withColor(SCColors.TOOLTIP_GRAY)));
                        })
        );

        return lines;
    }
}
