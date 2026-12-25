package com.wdiscute.starcatcher.minigame;

import com.mojang.blaze3d.platform.InputConstants;
import com.wdiscute.starcatcher.*;
import com.wdiscute.starcatcher.data.network.CBFishingStartedPayload;
import com.wdiscute.starcatcher.fish.Difficulty;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.guide.SettingsScreen;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.Nikdo53Modifier;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.data.network.SBFishingCompletedPayload;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractInstancedMinigameModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.utils.ScreenUtils;
import com.wdiscute.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2d;

import java.util.*;

public class FishingMinigameScreen extends Screen implements GuiEventListener
{
    public static final ScreenUtils.Image GOLD_OUTLINE = new ScreenUtils.Image(Starcatcher.rl("textures/gui/minigame/tanks/gold_outline.png"), 96, 112);

    public ScreenUtils.Image tank;
    public ScreenUtils.Image rod;
    public ScreenUtils.Image handle;
    public ScreenUtils.Image buttons;
    public ScreenUtils.Image treasure;
    public ScreenUtils.Image wheels;

    public boolean renderBlur = true;

    public Difficulty difficulty;
    public Rarity rarity;

    public final ItemStack itemBeingFished;
    public final ItemStack treasureIS;

    public final AbstractTackleSkin tackleSkin;

    public final InteractionHand handToSwing;

    public int hp;
    public float penalty;
    public float decay;

    public float kimbeMarkerPos = 0;
    public int kimbeMarkerColor = 0x00000000;

    public int gracePeriod = Integer.MAX_VALUE;

    //true after the first hit input
    public boolean started = false;

    public float handleSpeed;
    public float handleBaseSpeed;

    public int tickCount = 0;
    public float handlePos = 0;
    public int currentRotation = 1;
    public float partial;
    public float hitDelay;

    public float progress = 20;
    public float progressSmooth = 20;

    public boolean perfectCatch = true;
    public int consecutiveHits = 0;

    public boolean treasureActive;
    public int treasureProgress = 0;
    public int treasureProgressSmooth = 0;

    //used to store data that changes at runtime and is independent of each minigame, ie number of hits so far
    public final Map<Identifier, Object> modifierData = new HashMap<>();

    List<HitFakeParticle> hitParticles = new ArrayList<>();
    List<AmbientFakeParticle> ambientParticles = new ArrayList<>();


    // Nikdo53 fields, these are mine don't steal them
    public final int holdingDelay = 6;
    public int holdingTicks = 0;
    protected boolean isHoldingKey = false;
    protected boolean isHoldingMouse = false;

    protected final List<ActiveSweetSpot> activeSweetSpots = new ArrayList<>();
    protected final List<ActiveSweetSpot> spotsToAdd = new ArrayList<>(); // delays the adding process to avoid concurrency exceptions

    //only one result is sent per minigame, closing after a win doesn't send a fail
    public boolean resultSent = false;

    protected final List<AbstractMinigameModifier> modifiers = new ArrayList<>();
    protected final List<AbstractMinigameModifier> modifiersToAdd = new ArrayList<>(); // delays the adding process to avoid concurrency exceptions
    protected final List<AbstractMinigameModifier> modifiersToRemove = new ArrayList<>();

    public FishingMinigameScreen(FishProperties fp, ItemStack treasureStack, List<AbstractMinigameModifier> extraModifiers, AbstractTackleSkin tackleSkin)
    {
        super(Component.empty());

        if (ModList.get().isLoaded("scauto")) throw new RuntimeException();

        handToSwing = Minecraft.getInstance().player.getMainHandItem().is(SCTags.RODS) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;

        tank = fp.textures().tank();
        rod = fp.textures().rod();
        handle = fp.textures().handle();
        buttons = fp.textures().buttons();
        treasure = fp.textures().treasure();
        wheels = fp.textures().wheels();

        hitDelay = SCConfig.HIT_DELAY.get().floatValue();

        this.difficulty = fp.dif();
        this.rarity = fp.rarity();

        //set treasure being fished
        this.treasureIS = treasureStack;

        //set item being fished
        if (fp.catchInfo().overrideMinigameWith().isEmpty())
            this.itemBeingFished = fp.catchInfo().fish().toStack();
        else
            this.itemBeingFished = fp.catchInfo().overrideMinigameWith().toStack();

        this.tackleSkin = tackleSkin;

        //tank texture change
        Player player = Minecraft.getInstance().player;

        //difficulty
        this.handleSpeed = (float) (difficulty.speed() * player.getAttributeValue(SCAttributes.HANDLE_ROTATION_SPEED_MULTIPLIER) * SCConfig.HANDLE_SPEED_MULTIPLIER.get());
        this.handleBaseSpeed = (float) (difficulty.speed() * player.getAttributeValue(SCAttributes.HANDLE_ROTATION_SPEED_MULTIPLIER) * SCConfig.HANDLE_SPEED_MULTIPLIER.get());
        this.penalty = (int) (difficulty.penalty() * player.getAttributeValue(SCAttributes.PENALTY_MULTIPLIER) * SCConfig.PENALTY_MULTIPLIER.get());
        this.decay = (float) (difficulty.decay() * player.getAttributeValue(SCAttributes.BASE_DECAY_MULTIPLIER) * SCConfig.DECAY_RATE_MULTIPLIER.get());
        this.hp = (int) (difficulty.hp() * player.getAttributeValue(SCAttributes.REQUIRED_SCORE_MULTIPLIER) * SCConfig.HP_RATE_MULTIPLIER.get());

        //add default modifiers
        Modifier.getDefaultMinigameModifiers().forEach(this::addModifier);

        //add extra modifiers from constructor
        extraModifiers.forEach(this::addModifier);

        //add every modifier from fp json which is registered
        for (Modifier mod : fp.dif().modifiers())
        {
            if (mod instanceof AbstractMinigameModifier amm)
                addModifier(amm);
        }

        //add modifiers in armor/curios/rod
        modifiersToAdd.addAll(Modifier.getMinigameModifiers(player));

        tick();

        //add every sweet spot from fp Json which is registered
        for (Difficulty.SweetSpot ss : fp.dif().sweetSpots())
        {
            var newSweetSpot = new ActiveSweetSpot(this, ss);
            addSweetSpot(newSweetSpot);
        }
    }

    public List<ActiveSweetSpot> getActiveSweetSpots()
    {
        return activeSweetSpots;
    }

    public void addModifier(AbstractMinigameModifier mod)
    {
        this.modifiersToAdd.add(mod);
    }

    //removed on the next tick
    public void removeModifier(AbstractMinigameModifier mod)
    {
        this.modifiersToRemove.add(mod);
    }

    public void addSweetSpot(ActiveSweetSpot ass)
    {
        if (!ass.removed) this.spotsToAdd.add(ass);
    }

    public int getRandomFreePosition(int sizeOfTheSweetspotToPlace)
    {
        int posBeingChecked = Utils.r.nextInt(360);

        //find the closest available pos
        for (int i = 0; i < 180; i++)
        {

            //check left and right
            for (int j = 1; j > -2; j -= 2)
            {

                int checkPos = clampPos(posBeingChecked + (i * j));

                if (activeSweetSpots.stream().noneMatch(s -> doDegreesOverlapWithLeeway(checkPos, s.pos, (s.thickness + sizeOfTheSweetspotToPlace) / 2)
                ))
                {
                    return checkPos;
                }
            }
        }
        return Utils.r.nextInt(360);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float frameDelta)
    {
        if (renderBlur)
            super.extractBackground(g, mouseX, mouseY, frameDelta);

        //progress between the last tick and the next, 0 to 1 (frameDelta is ticks since the last frame)
        //porting: 1.20.1 is minecraft.getFrameTime(), 26.x is minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true)
        final float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        Matrix3x2fStack poseStack = g.pose();
        partial = partialTick;

        poseStack.pushMatrix();
        poseStack.translate(width >> 1, height >> 1);

        poseStack.translate((float) SCConfig.MINIGAME_X_OFFSET.get(), (float) SCConfig.MINIGAME_Y_OFFSET.get());

        poseStack.scale(((float) SCConfig.MINIGAME_RENDER_SCALE.getAsDouble()), ((float) SCConfig.MINIGAME_RENDER_SCALE.getAsDouble()));

        poseStack.translate(-width >> 1, -height >> 1);

        //render modifiers background
        modifiers.forEach(modifier -> modifier.renderBackground(this, g, partialTick, width, height));

        if (treasureActive) renderTreasure(g);

        int centerX = width / 2;
        int centerY = height / 2;

        //bounds for the settings screen outline
        SettingsScreen.MINIGAME.setBounds(g, centerX - 150, centerY - 58, 182, 114);

        boolean shouldDarken = modifiers.stream().anyMatch(o -> o.shouldDarkenWheel(this));

        //render tank background
        tank.render(g, centerX - 44 - 106, centerY - 58);

        //render golden border if legendary fish
        if (rarity.equals(Rarity.LEGENDARY))
            GOLD_OUTLINE.render(g, width / 2 - 150, height / 2 - 58);

        //render wheel background
        if (shouldDarken)
            ScreenUtils.setColorF(1, 0.5f, 0.5f, 0.5f);
        wheels.render(g, centerX - 32, centerY - 32, 0, 0, 64, 64);

        //render spacebar
        boolean bigBar = font.width(SCKeymappings.MINIGAME_HIT.getKey().getDisplayName().getString()) > 18;

        int yOffset = (isHoldingKey ? 16 : 0) + (bigBar ? 0 : 32);
        buttons.render(g, centerX - 24, centerY + 40 + (modifiers.stream().anyMatch(Nikdo53Modifier.class::isInstance) ? 10 : 0),
                0, yOffset,
                48, 16);

        //render spacebar keybind name
        ScreenUtils.centeredText(g, font, SCKeymappings.MINIGAME_HIT.getKey().getDisplayName(),
                centerX, centerY + 42 + (modifiers.stream().anyMatch(Nikdo53Modifier.class::isInstance) ? 10 : 0) + (isHoldingKey ? 2 : 0),
                SCColors.MINIGAME_KEY_TEXT, false);

        //render all sweet spots
        activeSweetSpots.forEach(ass -> renderSweetSpot(ass, g, partialTick, poseStack));

        //render wheel second layer
        if (shouldDarken)
            ScreenUtils.setColorF(1, 0.5f, 0.5f, 0.5f);
        wheels.render(g, centerX - 32, centerY - 32, 64, 0, 64, 64);

        //render handle
        renderHandle(g, poseStack, partialTick);

        //render kimbe marker
        renderKimbeMarker(g);

        //silver thing on top
        wheels.render(g, centerX - 16, centerY - 16, 128, 16, 32, 32);

        boolean flip = modifiers.stream().anyMatch(o -> o.flipRodAndProgressDisplay(this));

        //fishing rod
        rod.render(g, centerX - 118, centerY - 116 + (flip ? 130 : 0),
                16, 0, 96, 112);

        progressSmooth += ((progress - progressSmooth) / 6) * frameDelta;

        float yoffset = progressSmooth == 0 ? 0 : (progressSmooth / (float) hp * 77);

        //fishing line
        if (flip)
        {
            rod.render(g, centerX - 6 - 102, centerY - 46 + (int) yoffset,
                    0, yoffset,
                    16, (int) (112 - yoffset - 15));
        }
        else
            rod.render(g, centerX - 6 - 102, centerY - 56 - 24,
                    0, yoffset - 4,
                    16, (int) (112 - yoffset + 5));

        //item being fished
        poseStack.pushMatrix();
        if (flip)
            poseStack.translate(0, -yoffset * -1 - 77);
        else
            poseStack.translate(0, -yoffset);

        ScreenUtils.item(g, itemBeingFished, centerX - 8 - 100, centerY - 8 + 35);
        poseStack.popMatrix();

        //render sweet spots foreground
        activeSweetSpots.forEach(ass -> ass.behaviour.renderForeground(g, partialTick, width, height, this, ass));

        //render ambient particles
        ambientParticles.forEach(o -> o.render(g, partialTick, width, height));

        //render modifiers foreground
        modifiers.forEach(modifier -> modifier.renderForeground(this, g, partialTick, width, height));

        //render particles
        hitParticles.forEach(p -> p.render(g, width, height));

        poseStack.popMatrix();

        //render modifiers screen overlay
        modifiers.forEach(modifier -> modifier.renderScreenOverlay(this, g, partialTick, width, height));

        if (SCConfig.DEBUG_MINIGAME.get())
        {
            int yOffsetMod = 10;
            ScreenUtils.text(g, font,
                    "minigame modifiers: " + modifiers.size(), 10, yOffsetMod, SCColors.YELLOW);

            for (AbstractMinigameModifier modifier : modifiers)
            {
                yOffsetMod = yOffsetMod + 10;
                ScreenUtils.text(g, font,
                        modifier.toString(), 10, yOffsetMod, SCColors.WHITE);
            }

            int yOffsetASS = 10;
            ScreenUtils.text(g, font,
                    "active sweet-spots: " + activeSweetSpots.size(), width / 2 + 90, yOffsetASS, SCColors.YELLOW);

            for (ActiveSweetSpot ass : activeSweetSpots)
            {
                yOffsetASS += 10;
                ScreenUtils.text(g, font,
                        "texture: " + (
                                ass.texture.id().getPath().contains("/")
                                        ? ass.texture.id().getPath().substring(ass.texture.id().getPath().lastIndexOf('/') + 1)
                                        : ass.texture.id().getPath()
                        ), width / 2 + 90, yOffsetASS, SCColors.WHITE);
                yOffsetASS += 10;
                ScreenUtils.text(g, font,
                        "rew: " + ass.reward + " / van: " + ass.vanishingRate + " / mov: " + ass.movingRate + " / pos: " + ass.pos, width / 2 + 90, yOffsetASS, SCColors.WHITE);
                yOffsetASS += 10;
                ScreenUtils.text(g, font,
                        "col: " + ass.particleColor + " / thick:" + ass.thickness + " / alpha: " + ass.alpha, width / 2 + 90, yOffsetASS, SCColors.WHITE);
                yOffsetASS += 10;
                ScreenUtils.text(g, font,
                        "behaviour: " + (
                                ass.behaviour.toString().contains(".")
                                        ? ass.behaviour.toString().substring(ass.behaviour.toString().lastIndexOf('.') + 1)
                                        : ass.behaviour.toString()
                        ), width / 2 + 90, yOffsetASS, SCColors.WHITE);
                yOffsetASS += 10;
            }

            //fish
            ScreenUtils.text(g, font,
                    "fish: ", width / 2 - 100, height / 2 + 80, SCColors.YELLOW);
            ScreenUtils.text(g, font,
                    "item: " + itemBeingFished, width / 2 - 100, height / 2 + 90, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "progress: " + progress + "/" + hp, width / 2 - 100, height / 2 + 100, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "rarity: " + rarity, width / 2 - 100, height / 2 + 110, SCColors.WHITE);

            //treasure
            ScreenUtils.text(g, font,
                    "treasure: " + (treasureActive ? "active" : "not active"), width / 2 - 100, height / 2 + 130, SCColors.YELLOW);
            ScreenUtils.text(g, font,
                    "item: " + treasureIS.toString(), width / 2 - 100, height / 2 + 140, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "progress: " + treasureProgress + "/100", width / 2 - 100, height / 2 + 150, SCColors.WHITE);

            ScreenUtils.text(g, font,
                    "fp: ", 10, height - 100, SCColors.YELLOW);
            ScreenUtils.text(g, font,
                    "penalty: " + penalty, 10, height - 90, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "handle speed: " + handleSpeed, 10, height - 80, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "handle pos: " + handlePos, 10, height - 70, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "decay: " + decay, 10, height - 60, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "perfect catch: " + perfectCatch, 10, height - 50, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "cons. hits: " + consecutiveHits, 10, height - 40, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "particles: " + hitParticles.size(), 10, height - 30, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "grace: " + gracePeriod, 10, height - 20, SCColors.WHITE);
            ScreenUtils.text(g, font,
                    "tick: " + tickCount, 10, height - 10, SCColors.WHITE);
        }
    }

    public void renderSweetSpot(ActiveSweetSpot ass, GuiGraphicsExtractor guiGraphics, float partialTick, Matrix3x2fStack poseStack)
    {
        float centerX = (float) width / 2;
        float centerY = (float) height / 2;

        poseStack.pushMatrix();

        poseStack.translate(centerX, centerY);

        poseStack.rotate((float) Math.toRadians(ass.pos + (partialTick * ass.movingRate) * ass.currentRotation));

        boolean isDisabled = modifiers.stream().anyMatch(mod -> mod.disableSweetSpotRendering(this, ass));
        if (!isDisabled)
            ass.behaviour.render(guiGraphics, poseStack, partialTick, this, ass);

        modifiers.forEach(mod -> mod.renderOnSweetSpot(this, guiGraphics, poseStack, ass, partialTick));

        poseStack.popMatrix();
    }

    public void renderTreasure(GuiGraphicsExtractor g)
    {
        int centerX = width / 2;
        int centerY = height / 2;


        int barSize = Math.min(64, (64 * treasureProgressSmooth) / 100);

        //treasure bar
        treasure.render(g, centerX - 16 - 155, centerY - 48 + 70 - barSize,
                64, 70 - barSize,
                32, barSize + 6);

        //treasure bar outline + chest at bottom
        treasure.render(g, centerX - 16 - 155, centerY - 48,
                32, 0,
                32, 96);

        //outline when treasure complete
        if (treasureProgress > 99)
            treasure.render(g, centerX - 16 - 155, centerY - 48,
                    0, 0,
                    32, 96);

        //render treasure on top of bar
        ScreenUtils.item(g, treasureIS,
                centerX - 163,
                centerY - barSize + 16);

    }

    public void renderKimbeMarker(GuiGraphicsExtractor g)
    {
        Matrix3x2fStack poseStack = g.pose();
        poseStack.pushMatrix();

        float centerX = (float) width / 2;
        float centerY = (float) height / 2;

        poseStack.translate(centerX, centerY);
        poseStack.rotate((float) Math.toRadians(kimbeMarkerPos));
        poseStack.translate(-centerX, -centerY);

        ScreenUtils.outline(g, (int) centerX, (int) centerY - 34, 2, 34, kimbeMarkerColor);

        poseStack.popMatrix();
    }

    public void renderHandle(GuiGraphicsExtractor guiGraphics, Matrix3x2fStack poseStack, float partialTickDONOTUSE)
    {
        poseStack.pushMatrix();

        float centerX = (float) width / 2;
        float centerY = (float) height / 2;

        poseStack.translate(centerX, centerY);

        float v = handlePos + ((handleSpeed * partial) * currentRotation);
        poseStack.rotate((float) Math.toRadians(v));

        poseStack.translate(0, -16);

        boolean isDisabled = modifiers.stream().anyMatch(o -> o.disableHandleRendering(this));
        if (!isDisabled)
            handle.render(guiGraphics, -16, -32);

        poseStack.translate(0, 16);

        modifiers.forEach(mod -> mod.renderOnHandle(this, guiGraphics, poseStack, partialTickDONOTUSE));

        poseStack.popMatrix();
    }

    @Override
    public boolean keyReleased(KeyEvent event)
    {
        if (event.key() == SCKeymappings.MINIGAME_HIT.getKey().getValue())
        {
            isHoldingKey = false;
            holdingTicks = 0;
        }

        modifiers.forEach(mod -> mod.onKeyReleased(this, event.key(), event.scancode(), event.modifiers()));

        return super.keyReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
    {
        modifiers.forEach(o -> o.mouseScrolled(this, mouseX, mouseY, scrollX, scrollY));
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        isHoldingMouse = false;
        holdingTicks = 0;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        inputPressed();
        isHoldingMouse = true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        //closes when pressing E unless keybind is set to E
        InputConstants.Key mouseKey = InputConstants.getKey(event);
        if (this.minecraft.options.keyInventory.isActiveAndMatches(mouseKey) && !SCKeymappings.MINIGAME_HIT.getKey().equals(mouseKey))
        {
            //play failed sound
            tackleSkin.onFailedMinigame(Minecraft.getInstance().player);
            this.onClose();
            return true;
        }

        //hit input
        if (SCKeymappings.MINIGAME_HIT.isActiveAndMatches(mouseKey))
        {
            if (!isHoldingKey) inputPressed();

            isHoldingKey = true;
        }

        this.modifiers.forEach(mod -> mod.onKeyPress(this, event.key(), event.scancode(), event.modifiers()));

        return super.keyPressed(event);
    }

    public void inputPressed()
    {
        started = true;
        if (gracePeriod > 0) gracePeriod = 0;

        Minecraft.getInstance().player.swing(handToSwing, true);

        boolean hitSomething = false;

        Vec3 pos = Minecraft.getInstance().player.position();
        ClientLevel level = Minecraft.getInstance().level;

        kimbeMarkerPos = getHandlePosPrecise();


        for (ActiveSweetSpot ass : activeSweetSpots.reversed())
        {
            //if can hit spot
            if (ass.canHit && doDegreesOverlapWithLeeway(getHandlePosPrecise(), ass.pos, getHitbox(ass) / 2)
                && modifiers.stream().allMatch(o -> o.canHitSpot(this, ass)))
            {
                //trigger modifiers on-hit, skip this spot if any returns true
                if (modifiers.stream().anyMatch(o -> o.onHit(this, ass))) continue;

                //add the spot's own modifiers, unless already active
                for (AbstractMinigameModifier mod : ass.modifiers)
                    if (!modifiers.contains(mod)) addModifier(mod);

                consecutiveHits++;
                hitSomething = true;

                //trigger sweet-spot behaviour on hit
                ass.behaviour.onHit(this, ass);
                break;
            }
        }


        //miss, unless any modifier forgives it
        if (!hitSomething && modifiers.stream().noneMatch(o -> o.forgiveMiss(this)))
        {
            this.modifiers.forEach(o -> o.onMiss(this));

            perfectCatch = false;
            consecutiveHits = 0;

            if (SCConfig.ENABLE_MISS_SOUND.get() && modifiers.stream().noneMatch(o -> o.skipMissSound(this)))
                level.playLocalSound(pos.x, pos.y, pos.z, SCSounds.MINIGAME_MISS.get(), SoundSource.BLOCKS, 1, 1, false);

            activeSweetSpots.forEach(ass -> ass.behaviour.onMiss(this, ass));

            progress -= penalty;
        }
    }

    //size of the spot's hitbox in degrees
    public int getHitbox(ActiveSweetSpot ass)
    {
        int size = ass.thickness;

        for (AbstractMinigameModifier mod : modifiers)
            size = mod.modifyHitbox(this, ass, size);

        return size;
    }

    //gives the progress of the spot that was hit
    public void addReward(ActiveSweetSpot ass)
    {
        float reward = ass.reward;

        if (reward > 0)
            for (AbstractMinigameModifier mod : modifiers)
                reward = mod.modifyReward(this, ass, reward);

        progress += reward;
    }

    public float getHandlePosPrecise()
    {
        float handlePosPrecise = (handlePos + ((handleSpeed * partial) * currentRotation));

        handlePosPrecise += hitDelay * handleSpeed * currentRotation;
        return handlePosPrecise;
    }

    public static boolean doDegreesOverlapWithLeeway(float degrees1, float degrees2, int leeway)
    {
        //shortest way around the wheel
        float distance = Math.abs(degrees2 - degrees1) % 360;
        if (distance > 180) distance = 360 - distance;
        return distance < leeway;
    }

    public boolean shouldPlayHitSound()
    {
        return SCConfig.ENABLE_HIT_SOUNDS.get() && modifiers.stream().noneMatch(o -> o.skipHitSound(this));
    }

    @Override
    public void tick()
    {
        if (isHoldingInput())
        { //mimics the keyboard behavior
            holdingTicks++;
            if (holdingTicks > holdingDelay) inputPressed();
        }

        //tick modifiers
        modifiers.forEach(o -> o.tick(this));
        //tick behaviour
        activeSweetSpots.forEach(ass -> ass.behaviour.tick(this, ass));

        //remove activeSweetSpots marked for removal
        activeSweetSpots.removeIf(ass ->
        {
            if (ass.removed) ass.behaviour.onRemove(this, ass);
            return ass.removed;
        });

        //remove modifiers marked for removal
        for (AbstractMinigameModifier mod : modifiers)
            if (mod instanceof AbstractInstancedMinigameModifier aimm && aimm.removed) removeModifier(mod);

        for (AbstractMinigameModifier mod : modifiersToRemove)
            if (modifiers.remove(mod)) mod.onRemove(this);
        modifiersToRemove.clear();

        //add queued modifiers, unless an active one takes it in
        List<AbstractMinigameModifier> queued = new ArrayList<>(modifiersToAdd);
        List<AbstractMinigameModifier> added = new ArrayList<>();
        modifiersToAdd.clear();
        for (AbstractMinigameModifier mod : queued)
        {
            if (modifiers.stream().noneMatch(o -> o.onModifierAdded(this, mod)))
            {
                modifiers.add(mod);
                added.add(mod);
            }
        }
        added.forEach(o -> o.onAdd(this));

        //add queued sweetspots
        activeSweetSpots.addAll(spotsToAdd);
        //trigger onAdd of SweetSpotBehaviour
        spotsToAdd.forEach(o -> o.behaviour.onAdd(this, o));
        //trigger onSpotAdded of modifiers
        spotsToAdd.forEach(s -> modifiers.forEach(m -> m.onSpotAdded(this, s)));
        spotsToAdd.clear();

        //move handle
        handlePos += handleSpeed * currentRotation;

        if (handlePos > 360) handlePos -= 360;
        if (handlePos < 0) handlePos += 360;

        gracePeriod--;

        tickCount++;

        treasureProgressSmooth += (int) Math.signum(treasureProgress - treasureProgressSmooth);

        if (tickCount % 5 == 0 && gracePeriod < 0)
        {
            progress -= decay;
        }

        if (!isSettingsScreen())
        {

            if (progressSmooth < 0 && modifiers.stream().noneMatch(o -> o.preventLosingMinigame(this)))
            {
                tackleSkin.onFailedMinigame(Minecraft.getInstance().player);
                this.onClose();
            }

            if (progressSmooth > hp)
            {
                //if completed treasure minigame, or is a perfect catch with the mossy hook
                boolean awardTreasure = treasureProgress >= 100 || modifiers.stream().anyMatch(o -> o.forceAwardTreasure(this));

                tackleSkin.onSuccessfulMinigame(Minecraft.getInstance().player);

                sendResult(new SBFishingCompletedPayload(true, tickCount, awardTreasure, perfectCatch, consecutiveHits));
                this.onClose();
            }
        }

        hitParticles.removeIf(HitFakeParticle::tick);
        ambientParticles.removeIf(AmbientFakeParticle::tick);
    }

    @Override
    public void onClose()
    {
        modifiers.forEach(o -> o.onRemove(this));

        sendResult(new SBFishingCompletedPayload(false, tickCount, false, false, consecutiveHits));
        this.minecraft.gui.popScreenLayer();
    }

    //another screen replaced the minigame, counts as a fail
    @Override
    public void removed()
    {
        super.removed();

        if (isSettingsScreen()) return;

        //disconnected
        if (minecraft.getConnection() == null) return;
        if (!minecraft.getConnection().getConnection().isConnected()) return;

        sendResult(new SBFishingCompletedPayload(false, tickCount, false, false, consecutiveHits));
    }

    protected void sendResult(SBFishingCompletedPayload payload)
    {
        if (resultSent) return;
        resultSent = true;
        ClientPacketDistributor.sendToServer(payload);
    }

    public void addParticles(float posInDegrees, int count, int color)
    {
        int xPos = (int) (30 * Math.cos(Math.toRadians(posInDegrees - 90)));
        int yPos = (int) (30 * Math.sin(Math.toRadians(posInDegrees - 90)));

        for (int i = 0; i < count; i++)
        {
            hitParticles.add(
                    new HitFakeParticle(xPos, yPos,
                            new Vector2d(Utils.r.nextFloat() * 2 - 1, Utils.r.nextFloat() * 2 - 1),
                            color
                    ));
        }
    }

    public void addAmbientParticle(AmbientFakeParticle particle)
    {
        ambientParticles.add(particle);
    }

    public boolean isHoldingInput()
    {
        return isHoldingMouse || isHoldingKey;
    }

    public boolean isSettingsScreen()
    {
        return false;
    }

    public static int clampPos(int pos)
    {
        pos %= 360;
        if (pos < 0)
        {
            pos += 360;
        }
        return pos;
    }

    public List<AbstractMinigameModifier> getModifiers()
    {
        return modifiers;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    public static void fromPayload(CBFishingStartedPayload data, IPayloadContext context)
    {
        //get tackle skin from the rod the minigame was started with, backup of default from registry
        AbstractTackleSkin tackleSkin = SCDataComponents.getOrDefault(data.rod().toStack(), SCDataComponents.TACKLE_SKIN, Starcatcher.TACKLE_SKIN_REGISTRY.getValue(SCDataEntries.DEFAULT_TACKLE_SKIN.get()));

        //only minigame modifiers do anything in the minigame screen
        List<AbstractMinigameModifier> extraModifiers = data.modifiers().stream()
                .filter(o -> o instanceof AbstractMinigameModifier)
                .map(o -> (AbstractMinigameModifier) o)
                .toList();

        //the old minigame was already canceled by the server
        if (Minecraft.getInstance().gui.screen() instanceof FishingMinigameScreen fms)
            fms.resultSent = true;

        //start minigame
        Minecraft.getInstance().setScreenAndShow(new FishingMinigameScreen(data.fp(), data.treasure().toStack(), extraModifiers, tackleSkin));
    }
}
