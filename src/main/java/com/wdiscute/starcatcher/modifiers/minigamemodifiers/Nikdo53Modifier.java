package com.wdiscute.starcatcher.modifiers.minigamemodifiers;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wdiscute.starcatcher.SCColors;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.registry.SCSounds;
import com.wdiscute.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;

public class Nikdo53Modifier extends AbstractMinigameModifier
{
    public static final ScreenUtils.Image HANDLE_SMALL = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/nikdo53_handle_1.png"), 128, 128);
    public static final ScreenUtils.Image HANDLE_LARGE = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/modifiers/nikdo53_handle_2.png"), 128, 128);
    public static final Identifier WHEEL = Starcatcher.rl("textures/gui/minigame/modifiers/nikdo53_wheel.png");

    //modifier data keys
    public static final Identifier HANDLE_LAYER = Starcatcher.rl("multi_layer_handle");
    public static final Identifier HOLDING_LEFT = Starcatcher.rl("multi_layer_left");
    public static final Identifier HOLDING_RIGHT = Starcatcher.rl("multi_layer_right");

    public int maxHandleLayer;

    public static final MapCodec<Nikdo53Modifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("max_layers").forGetter(mod -> mod.maxHandleLayer),
                    Codec.STRING.optionalFieldOf("translation_override", "").forGetter(o -> o.translationOverride)
            ).apply(instance, Nikdo53Modifier::new));

    public Nikdo53Modifier(int extra_layers, String translationOverride)
    {
        super(translationOverride);
        this.maxHandleLayer = extra_layers;
    }

    @Override
    public void onAdd(FishingMinigameScreen instance)
    {
        super.onAdd(instance);
        instance.modifierData.put(getIdentifier(), Math.max(getMaxLayer(instance), maxHandleLayer));
    }

    //only one at a time, keeps the most layers
    @Override
    public boolean onModifierAdded(FishingMinigameScreen instance, AbstractMinigameModifier mod)
    {
        if (!(mod instanceof Nikdo53Modifier nm)) return false;

        instance.modifierData.put(getIdentifier(), Math.max(getMaxLayer(instance), nm.maxHandleLayer));
        return true;
    }

    private int getMaxLayer(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(getIdentifier(), 0);
    }

    private static int getHandleLayer(FishingMinigameScreen instance)
    {
        return (int) instance.modifierData.getOrDefault(HANDLE_LAYER, 0);
    }

    private void moveHandle(FishingMinigameScreen instance, int layers)
    {
        instance.modifierData.put(HANDLE_LAYER, Math.clamp(getHandleLayer(instance) + layers, 0, getMaxLayer(instance)));
    }

    @Override
    public boolean canHitSpot(FishingMinigameScreen fishingMinigameScreen, ActiveSweetSpot ass)
    {
        return getSpotLayer(ass) == getHandleLayer(fishingMinigameScreen);
    }

    @Override
    public boolean onHit(FishingMinigameScreen instance, ActiveSweetSpot ass)
    {
        instance.kimbeMarkerColor = SCColors.GREEN;
        instance.kimbeMarkerPos = instance.getHandlePosPrecise();

        putSpotLayer(ass, getRandomLayer(instance));
        return super.onHit(instance, ass);
    }

    @Override
    public void onKeyReleased(FishingMinigameScreen instance, KeyEvent event)
    {
        if (event.key() == InputConstants.KEY_LEFT)
            instance.modifierData.put(HOLDING_LEFT, false);

        if (event.key() == InputConstants.KEY_RIGHT)
            instance.modifierData.put(HOLDING_RIGHT, false);
    }

    private static Options getOptions()
    {
        return Minecraft.getInstance().options;
    }

    @Override
    public void mouseScrolled(FishingMinigameScreen instance, double mouseX, double mouseY, double scrollX, double scrollY)
    {
        if (scrollY < 0)
        {
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_LAYER.get(), 0.6f, 1f);
            moveHandle(instance, -1);
        }

        if (scrollY > 0)
        {
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_LAYER.get(), 0.6f, 1f);
            moveHandle(instance, 1);
        }

        super.mouseScrolled(instance, mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onKeyPress(FishingMinigameScreen instance, KeyEvent event)
    {
        if (event.key() == InputConstants.KEY_LEFT)
        {
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_LAYER.get(), 0.6f, 1f);
            moveHandle(instance, -1);
            instance.modifierData.put(HOLDING_LEFT, true);
        }

        if (event.key() == InputConstants.KEY_RIGHT)
        {
            Minecraft.getInstance().player.playSound(SCSounds.MINIGAME_HANDLE_LAYER.get(), 0.6f, 1f);
            moveHandle(instance, 1);
            instance.modifierData.put(HOLDING_RIGHT, true);
        }
    }

    @Override
    public void tick(FishingMinigameScreen instance)
    {
        instance.getModifiers().forEach(o ->
        {
            if (o instanceof KimbeMarkerModifier)
                instance.removeModifier(o);
        });

        //decrease kimbe markers alpha
        int color = instance.kimbeMarkerColor;

        int alpha = (color >>> 24) & 0xff;


        alpha = Math.max(0, alpha - 20);

        color = (color & 0x00ffffff) | (alpha << 24);

        instance.kimbeMarkerColor = color;
    }

    @Override
    public ActiveSweetSpot onSpotAdded(FishingMinigameScreen instance, ActiveSweetSpot spot)
    {
        int layer = getRandomLayer(instance);
        putSpotLayer(spot, layer);
        return super.onSpotAdded(instance, spot);
    }

    private int getRandomLayer(FishingMinigameScreen instance)
    {
        return Minecraft.getInstance().level.getRandom().nextIntBetweenInclusive(0, getMaxLayer(instance));
    }

    @Override
    public void renderOnHandle(FishingMinigameScreen instance, GuiGraphicsExtractor g, Matrix3x2fStack poseStack, float partialTick)
    {
        if (getHandleLayer(instance) == 0)
            HANDLE_SMALL.render(g, -64, -64);
        else
            HANDLE_LARGE.render(g, -64, -64);
    }

    @Override
    public void renderOnSweetSpot(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, Matrix3x2fStack poseStack, ActiveSweetSpot ass, float partialTick)
    {
        if (ass.behaviour == null) return;

        poseStack.pushMatrix();

        int layer = getSpotLayer(ass);

        poseStack.translate(0, -9 * layer);

        // Dim when not in use
        if (getHandleLayer(instance) != layer)
            ScreenUtils.setColorF(1, 0.3f, 0.3f, 0.3f);

        ass.behaviour.render(guiGraphics, poseStack, partialTick, instance, ass);

        poseStack.popMatrix();
    }

    @Override
    public boolean shouldDarkenWheel(FishingMinigameScreen instance)
    {
        return getHandleLayer(instance) != 0;
    }

    @Override
    public void renderBackground(FishingMinigameScreen instance, GuiGraphicsExtractor guiGraphics, float partialTick, int width, int height)
    {
        super.renderBackground(instance, guiGraphics, partialTick, width, height);
        Matrix3x2fStack poseStack = guiGraphics.pose();
        poseStack.pushMatrix();

        // kapiten reference!1!1!1!1!!
        poseStack.translate(width >> 1, height >> 1);

        for (int i = getMaxLayer(instance); i > 0; i--)
        {
            // Dim when not in use
            if (getHandleLayer(instance) != i)
                ScreenUtils.setColorF(1, 0.5f, 0.5f, 0.5f);

            float increase = (i - 1) * 0.22f + 1;

            ScreenUtils.Image image = new ScreenUtils.Image(WHEEL, (int) (96 * increase), (int) (96 * increase));
            image.render(guiGraphics, (int) (-48 * increase), (int) (-48 * increase));

        }
        poseStack.popMatrix();
    }

    @Override
    public void onMiss(FishingMinigameScreen instance)
    {
        instance.kimbeMarkerColor = 0xffff6767;
        instance.kimbeMarkerPos = instance.getHandlePosPrecise();

        super.onMiss(instance);
    }

    @Override
    public void renderForeground(FishingMinigameScreen instance, GuiGraphicsExtractor g, float partialTick, int width, int height)
    {
        Matrix3x2fStack poseStack = g.pose();
        poseStack.pushMatrix();

        float centerX = (float) width / 2;
        float centerY = (float) height / 2;

        poseStack.translate(centerX, centerY);
        poseStack.rotate((float) Math.toRadians(instance.kimbeMarkerPos));
        poseStack.translate(-centerX, -centerY);

        int markerLength = 34 + getMaxLayer(instance) * 7;
        ScreenUtils.outline(g, (int) centerX, (int) centerY - markerLength, 2, markerLength, instance.kimbeMarkerColor);

        poseStack.pushMatrix();

        //render A
        instance.buttons.render(g, width / 2 - 50, height / 2 + 50,
                48, (boolean) instance.modifierData.getOrDefault(HOLDING_LEFT, false) ? 16 : 0, 32, 16);

        //render D
        instance.buttons.render(g, width / 2 + 18, height / 2 + 50,
                80, (boolean) instance.modifierData.getOrDefault(HOLDING_RIGHT, false) ? 16 : 0, 32, 16);
    }

    @Override
    public boolean disableHandleRendering(FishingMinigameScreen instance)
    {
        return true;
    }

    @Override
    public boolean disableSweetSpotRendering(FishingMinigameScreen instance, ActiveSweetSpot spot)
    {
        return true;
    }

    private static int getSpotLayer(ActiveSweetSpot spot)
    {
        return (int) spot.extraData.getOrDefault(53, 0);
    }

    private static void putSpotLayer(ActiveSweetSpot spot, int layer)
    {
        spot.extraData.put(53, layer);
    }

    @Override
    public Identifier getIdentifier()
    {
        return Starcatcher.rl("multi_layer");
    }

    @Override
    public MapCodec<? extends Modifier> getCodec()
    {
        return CODEC;
    }

    @Override
    public String toString()
    {
        return "[Nikdo53Modifier@" + Integer.toHexString(hashCode()) + "] (maxHandleLayer: " + maxHandleLayer + ")";
    }
}
