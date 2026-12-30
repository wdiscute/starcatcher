package com.wdiscute.starcatcher.fish;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.registry.*;
import com.wdiscute.starcatcher.data.network.CBFishingStartedPayload;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.AbstractMinigameModifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.AbstractCatchModifier;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.starcatcher.registry.items.StarcaughtBucket;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.util.Prediction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class FishApi
{
    /**
     * Runs all the logic, including modifiers, to select which FishProperties to catch.
     * Order: modifiers that force a fish, then non-fish entries (trophies, secrets, extras), then modifiers that force a fish
     * only when no non-fish is available, then a weighted random pick from every available fish (weighted by chance).
     * The Identifier might be MISSINGNO if the FishProperties was created by a modifier, such as player-written Message-in-a-Bottle.
     *
     * @param fbe       the bobber that is reeling in
     * @param player    the player fishing, may be null (only used to show the "no fish" message)
     * @param modifiers the catch modifiers active on this cast
     * @param rod       the rod the bobber was cast with
     * @return the FishProperties and its registry key, or null if nothing can be caught
     */
    public static Pair<FishProperties, Identifier> getFP(FishingBobEntity fbe, Player player, List<AbstractCatchModifier> modifiers, ItemStack rod)
    {
        modifiers.forEach(o -> o.onReelStart(fbe));

        //force select fish from modifiers
        for (AbstractCatchModifier modifier : modifiers)
        {
            Pair<FishProperties, Identifier> force = modifier.forceSelectFish(fbe);
            if (force != null) return force;
        }

        Level level = fbe.level();

        FishProperties fpToFish = null;
        Identifier rlToAwardUponFishingComplete = null;

        //if any non-fish (trophies, secrets, extras) is available, select it
        for (FishProperties fp : FishApi.getNonFishes(level))
        {
            int chance = fp.calculateChance(fbe, level, rod, AbstractFishRestriction.Context.FISHING);

            if (chance > 0)
            {
                fpToFish = fp;
                rlToAwardUponFishingComplete = FishApi.getKey(level, fp);
                break;
            }
        }

        //run force select fish modifiers if no non-fish is available (vanilla bobber, creeper hat)
        if (fpToFish == null)
            for (AbstractCatchModifier modifier : modifiers)
            {
                Pair<FishProperties, Identifier> force = modifier.forceSelectFishIfNoNonFishAvailable(fbe);
                if (force != null) return force;
            }

        //only build the fish pool if no trophy/secret/extra was selected
        if (fpToFish == null)
        {
            List<FishProperties> available = getFishPool(fbe, fbe, rod, modifiers, AbstractFishRestriction.Context.FISHING);

            //if no fish is available, reset player fishing data and award nothing
            if (available.isEmpty())
            {
                if (player != null)
                    player.sendOverlayMessage(Component.translatable("gui.starcatcher.reel_no_fish"));
                return null;
            }

            //get random fish from available pool
            fpToFish = available.get(fbe.getRandom().nextInt(available.size()));
            rlToAwardUponFishingComplete = FishApi.getKey(level, fpToFish);
        }

        return Pair.of(fpToFish, rlToAwardUponFishingComplete);
    }

    /**
     * Builds the pool a random fish is picked from, with one entry per weight, after the modifiers changed it.
     * Only has entries of type FISH.
     *
     * @param fbe    the bobber given to the modifiers
     * @param entity the entity the restrictions are checked for, the bobber when fishing or the player for the tracker
     */
    public static List<FishProperties> getFishPool(FishingBobEntity fbe, Entity entity, ItemStack rod, List<AbstractCatchModifier> modifiers, AbstractFishRestriction.Context context)
    {
        List<FishProperties> pool = new ArrayList<>();

        //add available fish to list
        for (FishProperties fp : getFishes(entity.level()))
        {
            int chance = fp.calculateChance(entity, entity.level(), rod, context);
            for (int i = 0; i < chance; i++) pool.add(fp);
        }

        //trigger modifiers to modify available pool
        for (AbstractCatchModifier acm : modifiers) pool = acm.modifyAvailablePool(fbe, pool);

        return pool;
    }

    /**
     * Pool the player would get by casting the rod they're holding where they're standing, same odds the fish tracker shows.
     *
     * @return one entry per weight, so the chance of a fish is how many times it shows up
     */
    public static List<FishProperties> getFishPool(Player player)
    {
        ItemStack rod = getHeldRod(player);

        //bobber that is never added to the level, for the modifiers that change the pool
        FishingBobEntity fbe = new FishingBobEntity(SCEntities.FISHING_BOB.get(), player.level());
        fbe.player = player;
        fbe.rod = rod;
        fbe.setPos(player.position());

        List<AbstractCatchModifier> modifiers = new ArrayList<>(Modifier.getCatchModifiers(player));
        modifiers.addAll(Modifier.getDefaultCatchModifiers());

        return getFishPool(fbe, player, rod, modifiers, AbstractFishRestriction.Context.TRACKER);
    }

    /**
     * Calculates the chance of catching the specific FP.
     * Each restriction may add, remove or modify from the base chance.
     * If a restriction returns -9999 that is considered an impossible catch and all remaining restriction checks are ignored.
     * None of the parameters should be passed as null as different restrictions might check for data in those parameters.
     *
     * @param entity  the entity fishing, usually the bobber
     * @param context what the chance is being calculated for (fishing, guide entry, radar, tracker or command)
     * @return the weight of the fish in the pool, 0 or less means it can't be caught
     */
    public static int calculateChance(FishProperties fp, Entity entity, Level level, ItemStack rod, AbstractFishRestriction.Context context)
    {
        int chance = fp.baseChance();

        for (var restriction : fp.restrictions())
        {
            int chanceToAdd = restriction.adjustChance(chance, level, fp, entity, rod, context);
            chance += chanceToAdd;
            //if restriction doesn't allow for fish, skip remaining conditions
            if (chanceToAdd == -9999) break;
        }

        return chance;
    }

    /**
     * @return every registered entry, of any type, that can be caught right now by the entity
     * @see #calculateChance
     */
    public static List<FishProperties> getAvailableFPs(Entity entity, ItemStack rod, AbstractFishRestriction.Context context)
    {
        List<FishProperties> available = new ArrayList<>();

        for (FishProperties fp : getAllFPs(entity.level()))
            if (calculateChance(fp, entity, entity.level(), rod, context) > 0)
                available.add(fp);

        return available;
    }

    //callbacks of running minigames, by player uuid
    private static final Map<UUID, Consumer<MinigameResult>> MINIGAME_CALLBACKS = new HashMap<>();

    /**
     * Opens the minigame screen for the player and gives the result to the callback when it ends.
     * Nothing is caught or awarded, it's up to the callback to do something with the result.
     * Normal fishing also goes through here, with {@link #finishFishing} as the callback.
     * The minigame uses the fp's difficulty, sweet spots and textures, the given minigame modifiers,
     * the default minigame modifiers and the player's own minigame modifiers (equipment, curios, effects).
     * There is no treasure, see {@link #startMinigame(ServerPlayer, FishProperties, ItemStack, List, Consumer)} for one with treasure.
     * The tackle skin comes from the item in the player's main hand, see {@link #startMinigame(ServerPlayer, FishProperties, ItemStack, ItemStack, List, Consumer)} to pick the rod.
     * Starting another one for the same player replaces it, and the old callback gets {@link MinigameResult#CANCELED},
     * same as when the player logs out or {@link #cancelMinigame(ServerPlayer)} is called.
     * Should only be called on the server.
     *
     * @param fp        the fish to play the minigame for, doesn't have to be registered
     * @param modifiers extra minigame modifiers for this minigame only
     * @param callback  runs once on the server thread with the result, check {@link MinigameResult#canceled()} first
     */
    public static void startMinigame(ServerPlayer player, FishProperties fp, List<AbstractMinigameModifier> modifiers, Consumer<MinigameResult> callback)
    {
        startMinigame(player, fp, ItemStack.EMPTY, modifiers, callback);
    }

    /**
     * Starts a minigame with a treasure, see {@link #startMinigame(ServerPlayer, FishProperties, List, Consumer)}.
     * The treasure is only shown on the treasure bar, it's never given to the player.
     * Check {@link MinigameResult#completedTreasure()} in the callback and give it yourself.
     * The treasure bar is spawned by minigame modifiers like in normal fishing, so it won't always show up.
     * If treasures are hidden in the config, the player sees an unknown item instead.
     * To use the fp's own treasure, roll one with {@link #getTreasure(ServerPlayer, FishProperties, List)}.
     *
     * @param treasure the treasure shown on the treasure bar, can be empty
     */
    public static void startMinigame(ServerPlayer player, FishProperties fp, ItemStack treasure, List<AbstractMinigameModifier> modifiers, Consumer<MinigameResult> callback)
    {
        startMinigame(player, fp, player.getMainHandItem(), treasure, modifiers, callback);
    }

    /**
     * Starts a minigame with a treasure and a specific rod, see {@link #startMinigame(ServerPlayer, FishProperties, ItemStack, List, Consumer)}.
     * The rod is only used for its tackle skin (minigame visuals and sounds), it isn't damaged or changed.
     * Normal fishing uses this with the rod the bobber was cast with.
     *
     * @param rod the rod to take the tackle skin from, if it's not a rod the default tackle skin is used
     */
    public static void startMinigame(ServerPlayer player, FishProperties fp, ItemStack rod, ItemStack treasure, List<AbstractMinigameModifier> modifiers, Consumer<MinigameResult> callback)
    {
        if (player == null || fp == null || callback == null)
        {
            LogUtils.getLogger().warn("Starcatcher couldn't start a minigame, player, fp or callback is null");
            return;
        }

        //optional ones default to empty
        if (rod == null) rod = ItemStack.EMPTY;
        if (treasure == null) treasure = ItemStack.EMPTY;
        if (modifiers == null) modifiers = List.of();

        //a new minigame replaces the old one, so the old callback gets canceled
        cancelMinigame(player);

        //hide treasure
        MaybeStack treasureToShow = new MaybeStack(treasure);
        if (SCConfig.HIDE_TREASURES.get() && !treasure.isEmpty()) treasureToShow = new MaybeStack(SCItems.UNKNOWN_FISH.toStack());

        MINIGAME_CALLBACKS.put(player.getUUID(), callback);
        PacketDistributor.sendToPlayer(player, new CBFishingStartedPayload(fp, treasureToShow, new MaybeStack(rod), new ArrayList<>(modifiers)));
    }

    /**
     * Checks if the player is in a minigame, from fishing or from {@link #startMinigame(ServerPlayer, FishProperties, List, Consumer)}.
     */
    public static boolean isInMinigame(ServerPlayer player)
    {
        if (player == null) return false;
        return MINIGAME_CALLBACKS.containsKey(player.getUUID());
    }

    /**
     * Ends the player's minigame and gives the result to its callback.
     * Called when the client sends the result, but can also be used to force a result.
     * The minigame screen stays open on the client if it's still open, its result is just ignored.
     * Does nothing if the player isn't in a minigame.
     */
    public static void completeMinigame(ServerPlayer player, MinigameResult result)
    {
        if (player == null) return;
        if (result == null) result = MinigameResult.CANCELED;

        Consumer<MinigameResult> callback = MINIGAME_CALLBACKS.remove(player.getUUID());
        if (callback != null) callback.accept(result);
    }

    /**
     * Cancels the player's minigame, its callback gets {@link MinigameResult#CANCELED}.
     * For fishing this removes the bobber with no penalty.
     * The minigame screen stays open on the client if it's still open, its result is just ignored.
     * Does nothing if the player isn't in a minigame.
     */
    public static void cancelMinigame(ServerPlayer player)
    {
        completeMinigame(player, MinigameResult.CANCELED);
    }

    /**
     * Finishes a fishing attempt with the result of its minigame, then kills the bobber (which also unlinks it from the player).
     * This is the callback the bobber gives to {@link #startMinigame}, and is also called directly when the minigame is skipped.
     * On success: rolls percentile and golden, builds the fished items (or live entity), adds treasure and fires {@link ItemFishedEvent}.
     * If no listener cancels the event: updates the perfect catch streak, awards the advancement criterion, guide entry,
     * tournament score, exp and stats, runs the modifiers' onFishCaught, damages the rod and spawns everything.
     * If a listener cancels it, nothing is awarded, and it counts as a failed minigame for modifiers and the tackle skin.
     * On failure: awards the missed stat, resets the perfect catch streak and consumes the bait.
     * If the result is {@link MinigameResult#canceled()} the bobber is removed with no penalty.
     * Does nothing if the bobber was already removed (e.g. the player walked away or stopped holding the rod).
     *
     * @param fbe    the bobber that started the minigame
     * @param player the player who cast the bobber
     * @param result the result of the minigame, {@link MinigameResult#SKIPPED} if it was skipped
     */
    public static void finishFishing(FishingBobEntity fbe, ServerPlayer player, MinigameResult result)
    {
        //bobber was removed while the minigame was open (player walked away, stopped holding the rod)
        if (fbe == null || fbe.isRemoved()) return;

        //another minigame replaced this one or the player logged out, remove the bobber with no penalty
        if (player == null || result == null || result.canceled())
        {
            fbe.kill((ServerLevel) fbe.level());
            return;
        }

        //nothing was picked to catch, should never happen
        if (fbe.fpToFish == null)
        {
            LogUtils.getLogger().warn("Starcatcher tried to finish fishing with no fish selected! Report this on github or discord");
            fbe.kill((ServerLevel) fbe.level());
            return;
        }

        ServerLevel level = ((ServerLevel) player.level());

        boolean completed = result.completed();
        int time = result.time();
        boolean completedTreasure = result.completedTreasure();
        boolean perfectCatch = result.perfectCatch();
        int hits = result.hits();

        //if won minigame
        if (completed)
        {
            FishProperties fp = fbe.fpToFish;

            //trigger modifiers (kept before percentile/golden as modifiers may set state used by them)
            fbe.modifiers.forEach(m -> m.onSuccessfulMinigameCompletion(fbe, time, completedTreasure, perfectCatch, hits));

            //pick rod percentile
            float percentile = fbe.getRandom().nextFloat() * 100;

            //modify percentile from modifiers
            for (AbstractCatchModifier modifier : fbe.modifiers)
                percentile = modifier.modifyPercentile(fbe, percentile);

            //golden if any modifier wants (base chance is from default modifiers, 1% + 1% for perfect catch
            boolean golden = FishCaughtCounter.canCatchGolden(fp, player) &&
                             fbe.modifiers.stream().anyMatch(o ->
                                     o.shouldBeGolden(fbe, time, completedTreasure, perfectCatch, hits));

            //if any modifier cancels golden, then not golden
            if (fbe.modifiers.stream().anyMatch(o -> o.cancelGolden(fbe))) golden = false;

            //golden fish are always the biggest
            if (golden) percentile = 0;

            //create list of items to fish up
            List<ItemStack> items = new ArrayList<>();

            //create entity to spawn (only added to the level after ItemFishedEvent)
            Entity entityToSpawn = createFishedEntity(fbe, fp, percentile, golden, player, perfectCatch);

            //if not entity then add base item
            if (entityToSpawn == null)
            {
                ItemStack is = makeItemStack(fbe, fbe.rod, fp, percentile, golden, player, perfectCatch);

                if (fbe.modifiers.stream().noneMatch(acm -> acm.shouldSkipAddingBaseItem(fbe, is)))
                    items.add(is);
            }

            //add items to list from modifiers
            for (AbstractCatchModifier acm : fbe.modifiers)
                items.addAll(acm.addToFishedItems(fbe, fp, time, perfectCatch, hits, completedTreasure));

            boolean wonTreasure;
            if (result == MinigameResult.SKIPPED)
            {
                //config chance + modifiers when the minigame was skipped
                double chance = SCConfig.SKIPPED_MINIGAME_TREASURE_CHANCES.get(fp.rarity()) / 100;
                for (AbstractCatchModifier modifier : fbe.modifiers)
                    chance += modifier.skippedMinigameTreasureChance(fbe);
                for (AbstractMinigameModifier modifier : Modifier.getMinigameModifiers(player))
                    chance += modifier.skippedMinigameTreasureChance(fbe);
                wonTreasure = fbe.getRandom().nextFloat() < chance;
            }
            else
            {
                wonTreasure = completedTreasure || fbe.modifiers.stream().anyMatch(acm -> acm.forceAwardTreasure(fbe, time, completedTreasure, perfectCatch, hits));
            }

            //add treasure
            boolean awardTreasure = wonTreasure && fbe.treasure != null && !fbe.treasure.isEmpty();
            if (awardTreasure) items.add(fbe.treasure);

            //mora jai boxes get a puzzle based on the rarity of the fish
            for (ItemStack stack : items)
                if (stack.is(SCItems.MORA_JAI_BOX) && !SCDataComponents.has(stack, SCDataComponents.MORA_JAI))
                    SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.randomForRarity(player, fp.rarity(), fbe.getRandom()));

            //fire ItemFishedEvent for mod compat (e.g. PMMO). Throwaway FishingHook only exists to satisfy the event constructor.
            //the entity's fish is included so listeners see it, but it's not spawned as an item
            List<ItemStack> eventDrops = new ArrayList<>(items);
            if (entityToSpawn instanceof FishEntity fe && !fe.getFish().isEmpty()) eventDrops.add(fe.getFish());

            int rodDamage = 1;
            boolean canceled = false;
            if (!eventDrops.isEmpty())
            {
                FishingHook fakeHook = new FishingHook(player, level, 0, 0);
                fakeHook.setPos(fbe.position());
                ItemFishedEvent event = new ItemFishedEvent(eventDrops, rodDamage, fakeHook);
                NeoForge.EVENT_BUS.post(event);
                canceled = event.isCanceled();
                rodDamage = event.getRodDamage();
                fakeHook.discard();
            }

            //if another mod canceled the catch, award nothing
            if (canceled)
            {
                if (entityToSpawn != null) entityToSpawn.discard();

                //reset perfect catch streak
                SCDataAttachments.set(player, SCDataAttachments.PERFECT_STREAK, 0);

                fbe.modifiers.forEach(o -> o.onFailedMinigame(fbe));
                fbe.tackleSkin.onFailedMinigame(player);
            }
            else
            {
                //update perfect catch streak
                int perfectStreak = perfectCatch ? SCDataAttachments.get(player, SCDataAttachments.PERFECT_STREAK) + 1 : 0;
                //trash keeps the streak
                if (fp.rarity() == Rarity.TRASH)
                    perfectStreak = SCDataAttachments.get(player, SCDataAttachments.PERFECT_STREAK);
                SCDataAttachments.set(player, SCDataAttachments.PERFECT_STREAK, perfectStreak);

                //trigger criterion
                SCCriterionTriggers.FISH.get().trigger(player, fbe.rlToAwardUponFishingComplete == null ? Starcatcher.MISSINGNO : fbe.rlToAwardUponFishingComplete,
                        fp.rarity(), time, perfectCatch, percentile, golden, entityToSpawn != null, perfectStreak);

                //play sound
                fbe.tackleSkin.onSuccessfulMinigame(player);

                //award fish counter entry to guide book
                FishCaughtCounter.awardFishCaughtCounter(fp, fbe.rlToAwardUponFishingComplete,
                        player, time, percentile, perfectCatch, golden, true);

                //trigger modifiers after the catch went through
                for (AbstractCatchModifier modifier : fbe.modifiers)
                    modifier.onFishCaught(fbe, player, fp, fbe.rlToAwardUponFishingComplete, time, percentile, perfectCatch, golden, hits);

                //add score to tournaments
                TournamentHandler.addScore(player.level().getServer(), player.getUUID(), fp, fbe.rlToAwardUponFishingComplete, perfectCatch, percentile, time);

                //award exp
                player.giveExperiencePoints(fp.rarity().getXp());

                //award treasure stat
                if (awardTreasure) player.awardStat(SCStats.STARCAUGHT_TREASURES.get());

                //damage the rod the bobber was cast with
                damageRod(fbe.rod, player, rodDamage);

                //throw everything towards the player
                Vec3 pos = fbe.position().add(0, 1.2f, 0);
                Vec3 direction = getDirectionToPlayer(fbe.position(), player);

                if (entityToSpawn != null)
                {
                    entityToSpawn.setDeltaMovement(direction.multiply(2.5, 2, 2.5).add(0, 0.7, 0));
                    spawnEntity(fp, entityToSpawn, level, pos);
                }

                for (ItemStack stack : items)
                {
                    ItemEntity itemFished = new ItemEntity(level, pos.x, pos.y, pos.z, stack);
                    itemFished.setDeltaMovement(direction.add(0, 0.7, 0));
                    level.addFreshEntity(itemFished);
                }
            }
        }
        else
        {
            //award stat of fish missed, only for fish that aren't trash
            if (isFish(fbe.fpToFish) && !fbe.fpToFish.rarity().equals(Rarity.TRASH))
                player.awardStat(SCStats.STARCAUGHT_FISH_MISSED.get());

            //reset perfect catch streak
            SCDataAttachments.set(player, SCDataAttachments.PERFECT_STREAK, 0);

            //missing vesani, impossible criterion only awarded from here
            if (Starcatcher.rl("vesani").equals(getKey(level, fbe.fpToFish)))
            {
                AdvancementHolder advancement = level.getServer().getAdvancements().get(Starcatcher.rl("miss_vesani"));
                if (advancement != null)
                    player.getAdvancements().award(advancement, "miss_vesani");
            }

            //if fish minigame failed/canceled
            fbe.modifiers.forEach(o -> o.onFailedMinigame(fbe));

            //play sound from tackle skin
            fbe.tackleSkin.onFailedMinigame(player);

            //always consume bait if not bucket (fish don't eat buckets!)
            consumeBait(fbe.rod, player, false);
        }

        //sync stats to player for guide book
        player.getStats().sendStats(player);

        //kill bobber entity, also unlinks it from the player
        fbe.kill((ServerLevel) fbe.level());
    }

    /**
     * Creates the entity fished up instead of the item, and consumes the bait. It isn't added to the level.
     *
     * @return the entity, or null if the catch should be an item
     */
    @Nullable
    private static Entity createFishedEntity(FishingBobEntity fbe, FishProperties fp, float percentile, boolean golden, Player player, boolean perfectCatch)
    {
        if (!canSpawnEntity(fp, golden)) return null;

        boolean shouldSpawnEntity = fp.catchInfo().alwaysSpawnEntity()
                                    || fbe.modifiers.stream().anyMatch(o -> o.forceSpawnEntity(fbe))
                                    || ModList.get().isLoaded("fishingreal");
        if (!shouldSpawnEntity) return null;

        Entity entity = createEntity(fp, fbe.level());

        //entity couldn't be created, fall back to item
        if (entity == null)
        {
            LogUtils.getLogger().warn("Starcatcher couldn't create entity {} for fish {}, dropping item instead",
                    fp.catchInfo().entityToSpawn().getRegisteredName(), fbe.rlToAwardUponFishingComplete);
            return null;
        }

        //set fish item if it's a starcatcher fish entity
        if (entity instanceof FishEntity fe)
            fe.setFish(makeItemStackNonBucket(fbe, fp, percentile, golden, player, perfectCatch));

        //consume bait if not bucket
        consumeBait(fbe.rod, player, false);

        return entity;
    }

    /**
     * Creates the entity of the FishProperties with its entity nbt, same as /summon.
     * It isn't added to the level, use {@link #spawnEntity} for that.
     *
     * @return the entity, or null if it couldn't be created
     */
    @Nullable
    public static Entity createEntity(FishProperties fp, Level level)
    {
        if (fp.catchInfo().entityNbt().isEmpty())
            return fp.catchInfo().entityToSpawn().value().create(level, EntitySpawnReason.TRIGGERED);

        CompoundTag tag = fp.catchInfo().entityNbt().copy();
        tag.putString("id", fp.catchInfo().entityToSpawn().getRegisteredName());
        return EntityType.loadEntityRecursive(tag, level, new EntitySpawnRequest(EntitySpawnReason.TRIGGERED, false), EntityProcessor.NOP);
    }

    /**
     * Adds an entity made with {@link #createEntity} to the level, along with its passengers.
     * If the FishProperties has no entity nbt it also gets its random variant and gear, same as /summon.
     */
    public static void spawnEntity(FishProperties fp, Entity entity, ServerLevel level, Vec3 pos)
    {
        entity.getSelfAndPassengers().forEach(o -> o.setPos(pos));

        //random variant and gear
        if (fp.catchInfo().entityNbt().isEmpty() && entity instanceof Mob mob)
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.EVENT, null);

        level.addFreshEntityWithPassengers(entity);
    }

    /**
     * @return the direction from the position to the player, scaled down by distance, used to throw what was fished up
     */
    public static Vec3 getDirectionToPlayer(Vec3 pos, Player player)
    {
        double x = Math.clamp((player.position().x - pos.x) / 25, -1, 1);
        double y = Math.clamp((player.position().y - pos.y) / 20, -1, 1);
        double z = Math.clamp((player.position().z - pos.z) / 25, -1, 1);
        return new Vec3(x, y, z);
    }

    /**
     * Damages the rod if rod durability is enabled in the config.
     * If the rod breaks, its bobber, bait and hook are given back to the player, or dropped if their inventory is full.
     */
    public static void damageRod(ItemStack rod, Player player, int damage)
    {
        if (!SCConfig.ENABLE_ROD_DURABILITY.get() || damage <= 0 || player == null) return;

        if (rod == null || rod.isEmpty())
        {
            LogUtils.getLogger().warn("Starcatcher couldn't find a rod to decrease durability! Report this on github or discord");
            return;
        }

        ItemStack bobber = getBobber(rod);
        ItemStack bait = getBait(rod);
        ItemStack hook = getHook(rod);

        rod.hurtAndBreak(damage, (ServerLevel) player.level(), player, Utils::nothing);

        //if rod broke, award bobber, bait & hook, dropping them if inventory is full
        if (rod.isEmpty())
        {
            if (!player.addItem(bobber)) player.drop(bobber, false, Prediction.SERVER_ONLY);
            if (!player.addItem(bait)) player.drop(bait, false, Prediction.SERVER_ONLY);
            if (!player.addItem(hook)) player.drop(hook, false, Prediction.SERVER_ONLY);
        }
    }

    /**
     * @return the starcatcher rod the player is holding, main hand first, or an empty stack if there is none
     */
    public static ItemStack getHeldRod(Player player)
    {
        if (player.getMainHandItem().is(SCTags.RODS)) return player.getMainHandItem();
        if (player.getOffhandItem().is(SCTags.RODS)) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /**
     * @return a copy of the bobber on the rod, or an empty stack if there is none
     */
    public static ItemStack getBobber(ItemStack rod)
    {
        return SCDataComponents.getOrDefault(rod, SCDataComponents.BOBBER, MaybeStack.EMPTY).toStack();
    }

    /**
     * @return a copy of the bait on the rod, or an empty stack if there is none
     */
    public static ItemStack getBait(ItemStack rod)
    {
        return SCDataComponents.getOrDefault(rod, SCDataComponents.BAIT, MaybeStack.EMPTY).toStack();
    }

    /**
     * @return a copy of the hook on the rod, or an empty stack if there is none
     */
    public static ItemStack getHook(ItemStack rod)
    {
        return SCDataComponents.getOrDefault(rod, SCDataComponents.HOOK, MaybeStack.EMPTY).toStack();
    }

    /**
     * Consumes one bait from the rod and awards the bait used stat. Does nothing if the rod has no bait.
     *
     * @param consumeBucket if an empty bucket used as bait should be consumed, fish don't eat buckets so this is only for bucketed catches
     */
    public static void consumeBait(ItemStack rod, Player player, boolean consumeBucket)
    {
        if (rod == null || rod.isEmpty() || player == null) return;

        ItemStack bait = getBait(rod);
        if (bait.isEmpty()) return;
        if (bait.is(Tags.Items.BUCKETS_EMPTY) && !consumeBucket) return;

        bait.shrink(1);
        player.awardStat(SCStats.BAIT_USED.get(), 1);
        SCDataComponents.set(rod, SCDataComponents.BAIT, new MaybeStack(bait));
    }


    /**
     * Creates the fished item without bucket logic, running every modifier's modifyBaseItem and
     * storing the size, weight, percentile and rarity on it (if enabled in config and the entry is a fish with a guide entry).
     */
    public static ItemStack makeItemStackNonBucket(FishingBobEntity fbe, FishProperties fp, float percentile, boolean golden, Player player, boolean perfectCatch)
    {
        //normal itemstack
        ItemStack fish = fp.catchInfo().fish().toStack();

        //trigger modifiers to modify baseItem
        for (AbstractCatchModifier modifier : fbe.modifiers)
            fish = modifier.modifyBaseItem(fbe, player, fish, perfectCatch, golden, percentile);

        storeCaughtFishInfo(fish, fp, percentile, golden);
        return fish;
    }

    //stores the size, weight, percentile and rarity on the fish
    public static void storeCaughtFishInfo(ItemStack fish, FishProperties fp, float percentile, boolean golden)
    {
        if (fp.hasGuideEntry() && SCConfig.SAVE_DATA_TO_ITEMS.get() && isFish(fp))
            SCDataComponents.set(fish, SCDataComponents.CAUGHT_FISH_INFO, fp.getCaughtFishInfo(percentile, golden));
    }

    /**
     * Creates the fished item, taking bucketing into account.
     * The fish is bucketed if the bait is an empty bucket, the entry has a bucketed fish and it isn't golden.
     * Consumes one bait (or the bucket, if bucketed). Starcatcher fish are stored inside a starcaught bucket with their caught info,
     * and every modifier's modifyBaseItem gets the bucket.
     */
    public static ItemStack makeItemStack(FishingBobEntity fbe, ItemStack rod, FishProperties fp, float percentile,
                                          boolean golden, Player player, boolean perfectCatch)
    {
        ItemStack bait = getBait(rod);

        //can be bucketed if has bucketed fish in fp, bait has bucket, and is not golden
        boolean canBeBucketed = !fp.catchInfo().bucketedFish().toStack().isEmpty() && bait.is(Tags.Items.BUCKETS_EMPTY) && !golden;

        //consume bait, buckets only if the fish is bucketed
        consumeBait(rod, player, canBeBucketed);

        //normal itemstack
        if (!canBeBucketed)
            return makeItemStackNonBucket(fbe, fp, percentile, golden, player, perfectCatch);

        //non starcatcher bucketed fish
        ItemStack baseFish = fp.catchInfo().fish().toStack();
        if (!baseFish.is(SCTags.BUCKETABLE_FISHES))
        {
            ItemStack bucketedFish = fp.catchInfo().bucketedFish().toStack();
            Entity entity = createEntity(fp, fbe.level());

            //save the random variant to the bucket
            if (entity instanceof Mob mob && entity instanceof Bucketable bucketable && !(entity instanceof FishEntity))
            {
                mob.setPos(fbe.position());

                if (fp.catchInfo().entityNbt().isEmpty() && fbe.level() instanceof ServerLevel sl)
                    EventHooks.finalizeMobSpawn(mob, sl, sl.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.EVENT, null);

                bucketable.saveToBucketTag(bucketedFish);
            }

            return bucketedFish;
        }

        //starcatcher bucketed fish
        ItemStack bucket = StarcaughtBucket.getBucketForStack(baseFish).getDefaultInstance();
        storeCaughtFishInfo(baseFish, fp, percentile, golden);
        SCDataComponents.set(bucket, SCDataComponents.BUCKETED_FISH, new MaybeStack(baseFish));

        //trigger modifiers with the bucket, the fish is inside
        for (AbstractCatchModifier modifier : fbe.modifiers)
            bucket = modifier.modifyBaseItem(fbe, player, bucket, perfectCatch, golden, percentile);

        return bucket;
    }

    /**
     * Rolls the treasure for a FishProperties from its treasure data map, letting modifiers change it.
     *
     * @return the treasure, or an empty stack if the entry isn't registered or has no treasure
     */
    public static ItemStack getTreasure(ServerPlayer player, FishProperties fp, List<AbstractCatchModifier> modifiers)
    {
        Treasure data = getTreasureData(player.level(), fp);

        if (data == null) return ItemStack.EMPTY;

        return data.unpack(player, modifiers);
    }

    /**
     * @return the treasure data map entry of the FishProperties, or null if it isn't registered or has no treasure
     */
    @Nullable
    public static Treasure getTreasureData(Level level, FishProperties fp)
    {
        if (getKey(level, fp) == null) return null;
        return getRegistry(level).wrapAsHolder(fp).getData(SCDataMaps.TREASURE);
    }

    /**
     * @return the catch data an entity (usually the player) has for the FishProperties, or null if it was never caught or isn't registered
     */
    @Nullable
    public static FishCaughtCounter getCaughtCounter(Entity entity, FishProperties fp)
    {
        Identifier rl = getKey(entity.level(), fp);
        if (rl == null) return null;
        return FishingGuideAttachment.get(entity).fishesCaught.get(rl);
    }

    /**
     * @return true if the entry is of type FISH (not a trophy, secret, message or extra)
     */
    public static boolean isFish(FishProperties fp)
    {
        return fp.catchInfo().fishEntryType().equals(CatchInfo.FishEntryType.FISH);
    }

    /**
     * @return true if the entry can be golden and is counted by trophies
     */
    public static boolean countsForTrophies(Level level, FishProperties fp)
    {
        if (fp.catchInfo().alwaysSpawnEntity()) return false;
        if (!fp.hasGuideEntry()) return false;

        return !getRegistry(level).wrapAsHolder(fp).is(SCTags.EXCLUDED_FROM_TROPHIES_FP);
    }

    /**
     * @return the registry key of the FishProperties, or null if it isn't registered (e.g. created by a modifier)
     */
    public static Identifier getKey(Level level, FishProperties fp)
    {
        return getRegistry(level).getKey(fp);
    }

    /**
     * @return every registered entry of type FISH (no trophies, secrets or messages)
     */
    public static List<FishProperties> getFishes(RegistryAccess registryAccess)
    {
        return getFPsOfType(registryAccess, CatchInfo.FishEntryType.FISH);
    }

    /**
     * @see #getFishes(RegistryAccess)
     */
    public static List<FishProperties> getFishes(Level level)
    {
        return getFishes(level.registryAccess());
    }

    /**
     * @return the FishProperties datapack registry
     */
    public static Registry<FishProperties> getRegistry(Level level)
    {
        return getRegistry(level.registryAccess());
    }

    /**
     * @see #getRegistry(Level)
     */
    public static Registry<FishProperties> getRegistry(RegistryAccess registryAccess)
    {
        return registryAccess.lookupOrThrow(Starcatcher.FISH_REGISTRY_KEY);
    }

    /**
     * @return every registered entry of the type
     */
    public static List<FishProperties> getFPsOfType(RegistryAccess registryAccess, CatchInfo.FishEntryType type)
    {
        return getRegistry(registryAccess).stream().filter(o -> o.catchInfo().fishEntryType().equals(type)).toList();
    }

    /**
     * @return true if the entry has an entity that can be spawned instead of the item.
     * Starcatcher entities can only spawn if the fish is bucketable (aka has a model), other entities only if not golden
     */
    public static boolean canSpawnEntity(FishProperties fp, boolean golden)
    {
        Identifier location = fp.catchInfo().entityToSpawn().key().identifier();
        if (location.getNamespace().equals("starcatcher"))
            //if entity is from starcatcher, can only spawn if it's a bucketable fish (aka has a model)
            return fp.catchInfo().fish().toStack().is(SCTags.BUCKETABLE_FISHES);

        //if entity is not from starcatcher, then it can spawn if not golden
        //because the default is starcatcher:fish, meaning if its any other entity, then it can spawn
        return !golden;
    }

    /**
     * @return the first FishProperties whose fish is this item and that can spawn an entity
     */
    public static FishProperties getFPWithEntityFromItem(RegistryAccess registryAccess, ItemStack stack)
    {
        if (stack.isEmpty()) return null;

        boolean golden = Rarity.isGolden(stack);

        return getAllFPs(registryAccess).stream()
                .filter(o -> o.catchInfo().fish().toStack().is(stack.getItem()))
                .filter(o -> canSpawnEntity(o, golden))
                .findFirst()
                .orElse(null);
    }

    /**
     * @return the FishProperties registered with that key, or null if there is none
     */
    public static FishProperties getFP(RegistryAccess registryAccess, Identifier rl)
    {
        return getRegistry(registryAccess).getValue(rl);
    }

    /**
     * @see #getFP(RegistryAccess, Identifier)
     */
    public static FishProperties getFP(Level level, Identifier rl)
    {
        return getFP(level.registryAccess(), rl);
    }

    /**
     * @return every registered entry that isn't of type FISH (trophies, secrets, messages, extras)
     */
    public static List<FishProperties> getNonFishes(RegistryAccess registryAccess)
    {
        return getRegistry(registryAccess).stream().filter(o -> !isFish(o)).toList();
    }

    /**
     * @see #getNonFishes(RegistryAccess)
     */
    public static List<FishProperties> getNonFishes(Level level)
    {
        return getNonFishes(level.registryAccess());
    }

    /**
     * @see #getAllFPs(RegistryAccess)
     */
    public static List<FishProperties> getAllFPs(Level level)
    {
        return getAllFPs(level.registryAccess());
    }

    /**
     * @return every registered entry, of any type
     */
    public static List<FishProperties> getAllFPs(RegistryAccess registryAccess)
    {
        return getRegistry(registryAccess).stream().toList();
    }

    /**
     * @see #getTrophies(RegistryAccess)
     */
    public static List<FishProperties> getTrophies(Level level)
    {
        return getTrophies(level.registryAccess());
    }

    /**
     * @return every registered entry of type TROPHY
     */
    public static List<FishProperties> getTrophies(RegistryAccess registryAccess)
    {
        return getFPsOfType(registryAccess, CatchInfo.FishEntryType.TROPHY);
    }

    /**
     * @see #getMessages(RegistryAccess)
     */
    public static List<FishProperties> getMessages(Level level)
    {
        return getMessages(level.registryAccess());
    }

    /**
     * @return every registered entry of type MESSAGE
     */
    public static List<FishProperties> getMessages(RegistryAccess registryAccess)
    {
        return getFPsOfType(registryAccess, CatchInfo.FishEntryType.MESSAGE);
    }

    /**
     * Gets the modifiers stored directly on the player.
     * These are only the player's own modifiers, not the ones from the rod, its attachments, equipment, curios or effects.
     * Use {@link Modifier#getModifiers(Player)} for every modifier that currently applies to the player.
     *
     * @return an unmodifiable list, use the add/remove methods to change it
     */
    public static List<Modifier> getPlayerModifiers(Player player)
    {
        return List.copyOf(SCDataAttachments.get(player, SCDataAttachments.MODIFIERS));
    }

    /**
     * Adds a modifier to the player. It applies from the next cast onwards, like modifiers on the rod do,
     * and is saved with the player and synced to the client.
     * Player modifiers are kept on death.
     * Should only be called on the server.
     */
    public static void addPlayerModifier(Player player, Modifier modifier)
    {
        List<Modifier> modifiers = new ArrayList<>(SCDataAttachments.get(player, SCDataAttachments.MODIFIERS));
        modifiers.add(modifier);
        SCDataAttachments.set(player, SCDataAttachments.MODIFIERS, modifiers);
    }

    /**
     * Removes every modifier with the given identifier from the player (e.g. starcatcher:ftb_teams_share).
     * Should only be called on the server.
     *
     * @return how many modifiers were removed
     */
    public static int removePlayerModifiers(Player player, Identifier identifier)
    {
        List<Modifier> modifiers = new ArrayList<>(SCDataAttachments.get(player, SCDataAttachments.MODIFIERS));
        int sizeBefore = modifiers.size();
        modifiers.removeIf(o -> o.getIdentifier().equals(identifier));

        int removed = sizeBefore - modifiers.size();
        if (removed > 0) SCDataAttachments.set(player, SCDataAttachments.MODIFIERS, modifiers);
        return removed;
    }

    /**
     * Checks if the player has at least one modifier with the given identifier stored on them.
     */
    public static boolean hasPlayerModifier(Player player, Identifier identifier)
    {
        return SCDataAttachments.get(player, SCDataAttachments.MODIFIERS).stream().anyMatch(o -> o.getIdentifier().equals(identifier));
    }

    /**
     * Removes every modifier stored on the player.
     * Should only be called on the server.
     */
    public static void clearPlayerModifiers(Player player)
    {
        SCDataAttachments.set(player, SCDataAttachments.MODIFIERS, List.of());
    }
}
