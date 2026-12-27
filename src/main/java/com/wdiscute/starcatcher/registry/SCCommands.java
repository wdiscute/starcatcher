package com.wdiscute.starcatcher.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.mojang.serialization.DataResult;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockEntity;
import com.wdiscute.starcatcher.compat.curios.CuriosCompat;
import com.wdiscute.starcatcher.data.LeaderboardSavedData;
import com.wdiscute.starcatcher.data.MessagesSavedData;
import com.wdiscute.starcatcher.data.network.CBEnableDebugPayload;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.FishOfTheDay;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
import com.wdiscute.starcatcher.modifiers.Modifier;
import com.wdiscute.starcatcher.modifiers.catchmodifiers.SkipMinigameModifier;
import com.wdiscute.starcatcher.modifiers.minigamemodifiers.NeverLoseModifier;
import com.wdiscute.starcatcher.morajai.MoraJai;
import com.wdiscute.starcatcher.registry.fishrestrictions.AbstractFishRestriction;
import com.wdiscute.starcatcher.registry.tackleskin.AbstractTackleSkin;
import com.wdiscute.starcatcher.sky.StarSky;
import com.wdiscute.starcatcher.tournament.Tournament;
import com.wdiscute.starcatcher.tournament.TournamentHandler;
import com.wdiscute.utils.MaybeStack;
import com.wdiscute.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.command.EnumArgument;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.nikdo53.neobackports.registry.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public interface SCCommands
{
    DynamicCommandExceptionType ERROR_ROD = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.rod_not_found", o)
    );

    DynamicCommandExceptionType NOTHING_THERE = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.nothing_there")
    );

    DynamicCommandExceptionType ERROR_EMPTY = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.item_empty", o)
    );

    DynamicCommandExceptionType ERROR_TOURNAMENT_PLAYER = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.tournament.player_not_found", o)
    );

    DynamicCommandExceptionType ERROR_NO_TOURNAMENT = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.tournament.no_tournament")
    );

    //names of everyone in an active tournament, logged in or not
    SuggestionProvider<CommandSourceStack> TOURNAMENT_PLAYERS = (c, builder) ->
    {
        List<String> names = new ArrayList<>();
        for (Tournament t : TournamentHandler.getActiveTournaments())
            for (Tournament.PlayerScore ps : t.playerScores)
                if (!names.contains(ps.name)) names.add(ps.name);

        return SharedSuggestionProvider.suggest(names, builder);
    };

    DynamicCommandExceptionType ERROR_TOURNAMENT = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.tournament.not_found", o)
    );

    DynamicCommandExceptionType ERROR_TOURNAMENT_DUPLICATE = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.tournament.duplicate", o)
    );

    //names of the active tournaments, in quotes if needed
    SuggestionProvider<CommandSourceStack> TOURNAMENTS = (c, builder) ->
            SharedSuggestionProvider.suggest(TournamentHandler.getActiveTournaments().stream()
                    .map(o -> StringArgumentType.escapeIfRequired(o.name)), builder);

    DynamicCommandExceptionType ERROR_NO_ITEM = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.give.no_item", o)
    );

    DynamicCommandExceptionType ERROR_NO_SPACE = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.debug.showcase.no_space", o)
    );

    DynamicCommandExceptionType ERROR_LEADERBOARD_PLAYER = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.leaderboard.player_not_found", o)
    );

    SuggestionProvider<CommandSourceStack> LEADERBOARD_PLAYERS = (c, builder) ->
            SharedSuggestionProvider.suggest(LeaderboardSavedData.get(c.getSource().getServer()).getNames(), builder);

    SuggestionProvider<CommandSourceStack> REMOVED_LEADERBOARD_PLAYERS = (c, builder) ->
            SharedSuggestionProvider.suggest(LeaderboardSavedData.get(c.getSource().getServer()).getRemovedNames(), builder);

    DynamicCommandExceptionType ERROR_MODIFIER = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.modifier.invalid", o)
    );

    DynamicCommandExceptionType ERROR_NO_MODIFIER = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.modifier.not_found", o)
    );

    SuggestionProvider<CommandSourceStack> MODIFIERS = (c, builder) ->
            SharedSuggestionProvider.suggestResource(Modifier.MODIFIERS.keySet(), builder);

    //fish picked by an award command
    interface FishGetter
    {
        List<FishProperties> get(CommandContext<CommandSourceStack> c) throws CommandSyntaxException;
    }

    DynamicCommandExceptionType ERROR_CONFIG_KEY = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.config.unknown_key", o)
    );

    Dynamic3CommandExceptionType ERROR_CONFIG_VALUE = new Dynamic3CommandExceptionType(
            (value, key, expected) -> Component.translatable("commands.starcatcher.config.invalid_value", value, key, expected)
    );

    SuggestionProvider<CommandSourceStack> CONFIG_KEYS = (c, builder) ->
            SharedSuggestionProvider.suggest(getServerConfigs().keySet(), builder);

    //true/false, enum names, or the current and default value for numbers
    SuggestionProvider<CommandSourceStack> CONFIG_VALUES = (c, builder) ->
    {
        ForgeConfigSpec.ConfigValue<?> value = getServerConfigs().get(StringArgumentType.getString(c, "key"));
        if (value == null) return builder.buildFuture();

        Object def = value.getDefault();
        List<String> suggestions = new ArrayList<>();

        if (def instanceof Boolean)
        {
            suggestions.add("true");
            suggestions.add("false");
        }
        else if (def instanceof Enum<?> e)
        {
            for (Enum<?> constant : e.getDeclaringClass().getEnumConstants())
                suggestions.add(constant.name().toLowerCase(Locale.ROOT));
        }
        else
        {
            suggestions.add(configToString(value.get()));
            if (!suggestions.contains(configToString(def))) suggestions.add(configToString(def));
        }

        return SharedSuggestionProvider.suggest(suggestions, builder);
    };

    static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        dispatcher.register(Commands.literal("starcatcher")
                .requires(sourceStack -> sourceStack.hasPermission(2))
                .then(guideCommand(context))
                .then(giveCommand(context))
                .then(fishOfTheDayCommand(context))
                .then(leaderboardCommand())
                .then(modifierCommand())
                .then(minigameCommand(context))
                .then(tournamentCommand(context))
                .then(configCommand())
                .then(debugCommand(context))
        );
    }

    //starcatcher guide ..., the fish players have caught
    private static LiteralArgumentBuilder<CommandSourceStack> guideCommand(CommandBuildContext context)
    {
        return Commands.literal("guide")
                .then(Commands.literal("award")
                        .then(Commands.argument("players", EntityArgument.players())
                                //starcatcher guide award @s all
                                .then(withCatchArguments(Commands.literal("all"), c -> FishApi.getAllFPs(c.getSource().getLevel())))
                                //starcatcher guide award @s random
                                .then(withCatchArguments(Commands.literal("random"), c -> getRandomFish(c.getSource())))
                                //starcatcher guide award @s starcatcher:aurora 50 100 true false
                                .then(withCatchArguments(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY)), c -> List.of(getFishArgument(c).value())))
                        )
                )
                .then(Commands.literal("revoke")
                        .then(Commands.argument("players", EntityArgument.players())
                                //starcatcher guide revoke @s all
                                .then(Commands.literal("all")
                                        .executes(c -> revokeAllFish(c.getSource(), EntityArgument.getPlayers(c, "players")))
                                )
                                //starcatcher guide revoke @s starcatcher:aurora
                                .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                        .executes(c -> revokeFish(c.getSource(), EntityArgument.getPlayers(c, "players"), getFishArgument(c)))
                                )
                        )
                );
    }

    //adds percentile, ticks, perfect and golden after the fish
    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T withCatchArguments(T builder, FishGetter fishes)
    {
        return builder
                .executes(c ->
                        awardFish(
                                c.getSource(),
                                EntityArgument.getPlayers(c, "players"),
                                fishes.get(c),
                                50, 100, false, false
                        )
                )
                .then(Commands.argument("percentile", FloatArgumentType.floatArg(0, 100))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                .then(Commands.argument("perfect", BoolArgumentType.bool())
                                        .then(Commands.argument("golden", BoolArgumentType.bool())
                                                .executes(c ->
                                                        awardFish(
                                                                c.getSource(),
                                                                EntityArgument.getPlayers(c, "players"),
                                                                fishes.get(c),
                                                                FloatArgumentType.getFloat(c, "percentile"),
                                                                IntegerArgumentType.getInteger(c, "ticks"),
                                                                BoolArgumentType.getBool(c, "perfect"),
                                                                BoolArgumentType.getBool(c, "golden")
                                                        )
                                                )
                                        )
                                )
                        )
                );
    }

    //starcatcher give @s starcatcher:aurora true
    private static LiteralArgumentBuilder<CommandSourceStack> giveCommand(CommandBuildContext context)
    {
        return Commands.literal("give")
                .then(Commands.argument("players", EntityArgument.players())
                        //starcatcher give @s mora_jai_box easy
                        .then(Commands.literal("mora_jai_box")
                                .then(Commands.literal("easy")
                                        .executes(c -> giveMoraJai(c.getSource(), EntityArgument.getPlayers(c, "players"), SCDataEntries.MORA_JAI_EASY.get()))
                                )
                                .then(Commands.literal("medium")
                                        .executes(c -> giveMoraJai(c.getSource(), EntityArgument.getPlayers(c, "players"), SCDataEntries.MORA_JAI_MEDIUM.get()))
                                )
                                .then(Commands.literal("hard")
                                        .executes(c -> giveMoraJai(c.getSource(), EntityArgument.getPlayers(c, "players"), SCDataEntries.MORA_JAI_HARD.get()))
                                )
                        )
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> giveFish(c.getSource(), EntityArgument.getPlayers(c, "players"), getFishArgument(c).value(), false))
                                .then(Commands.argument("golden", BoolArgumentType.bool())
                                        .executes(c ->
                                                giveFish(
                                                        c.getSource(),
                                                        EntityArgument.getPlayers(c, "players"),
                                                        getFishArgument(c).value(),
                                                        BoolArgumentType.getBool(c, "golden")
                                                )
                                        )
                                )
                        )
                );
    }

    //starcatcher fish_of_the_day
    private static LiteralArgumentBuilder<CommandSourceStack> fishOfTheDayCommand(CommandBuildContext context)
    {
        return Commands.literal("fish_of_the_day")
                .executes(c -> showFishOfTheDay(c.getSource()))
                //starcatcher fish_of_the_day set starcatcher:aurora, lasts until the next moonrise
                .then(Commands.literal("set")
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> setFishOfTheDay(c.getSource(), getFishArgument(c)))
                        )
                )
                //starcatcher fish_of_the_day reroll
                .then(Commands.literal("reroll")
                        .executes(c -> rerollFishOfTheDay(c.getSource()))
                );
    }

    //starcatcher leaderboard ...
    private static LiteralArgumentBuilder<CommandSourceStack> leaderboardCommand()
    {
        return Commands.literal("leaderboard")
                //starcatcher leaderboard remove Steve, hides them until restored
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", StringArgumentType.string())
                                .suggests(LEADERBOARD_PLAYERS)
                                .executes(c -> removeFromLeaderboard(c.getSource(), StringArgumentType.getString(c, "player")))
                        )
                )
                //starcatcher leaderboard restore Steve
                .then(Commands.literal("restore")
                        .then(Commands.argument("player", StringArgumentType.string())
                                .suggests(REMOVED_LEADERBOARD_PLAYERS)
                                .executes(c -> restoreToLeaderboard(c.getSource(), StringArgumentType.getString(c, "player")))
                        )
                );
    }

    //starcatcher modifier ..., modifiers stored on the player
    private static LiteralArgumentBuilder<CommandSourceStack> modifierCommand()
    {
        return Commands.literal("modifier")
                //starcatcher modifier add @a starcatcher:extra_golden_chance {weight:0.5}
                .then(Commands.literal("add")
                        .then(Commands.argument("players", EntityArgument.players())
                                .then(Commands.argument("modifier", ResourceLocationArgument.id())
                                        .suggests(MODIFIERS)
                                        .executes(c ->
                                                addModifier(
                                                        c.getSource(),
                                                        EntityArgument.getPlayers(c, "players"),
                                                        ResourceLocationArgument.getId(c, "modifier"),
                                                        new CompoundTag()
                                                )
                                        )
                                        .then(Commands.argument("options", CompoundTagArgument.compoundTag())
                                                .executes(c ->
                                                        addModifier(
                                                                c.getSource(),
                                                                EntityArgument.getPlayers(c, "players"),
                                                                ResourceLocationArgument.getId(c, "modifier"),
                                                                CompoundTagArgument.getCompoundTag(c, "options")
                                                        )
                                                )
                                        )
                                )
                        )
                )
                //starcatcher modifier remove @a starcatcher:extra_golden_chance
                .then(Commands.literal("remove")
                        .then(Commands.argument("players", EntityArgument.players())
                                .then(Commands.argument("modifier", ResourceLocationArgument.id())
                                        .suggests(MODIFIERS)
                                        .executes(c ->
                                                removeModifier(
                                                        c.getSource(),
                                                        EntityArgument.getPlayers(c, "players"),
                                                        ResourceLocationArgument.getId(c, "modifier")
                                                )
                                        )
                                )
                        )
                )
                //starcatcher modifier clear @a
                .then(Commands.literal("clear")
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(c -> clearModifiers(c.getSource(), EntityArgument.getPlayers(c, "players")))
                        )
                );
    }

    //starcatcher minigame ..., turns the minigame on or off for some players
    private static LiteralArgumentBuilder<CommandSourceStack> minigameCommand(CommandBuildContext context)
    {
        return Commands.literal("minigame")
                //starcatcher minigame playtest starcatcher:aurora, random available fish if there's no fish
                .then(Commands.literal("playtest")
                        .executes(c -> startMinigame(c.getSource().getPlayerOrException(), false))
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> startMinigameFromFP(c.getSource().getPlayerOrException(), getFishArgument(c).value(), false))
                        )
                )
                //starcatcher minigame disable Steve
                .then(Commands.literal("disable")
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(c -> disableMinigame(c.getSource(), EntityArgument.getPlayers(c, "players")))
                        )
                )
                //starcatcher minigame enable Steve
                .then(Commands.literal("enable")
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(c -> enableMinigame(c.getSource(), EntityArgument.getPlayers(c, "players")))
                        )
                )
                .then(Commands.literal("never_lose")
                        //starcatcher minigame never_lose add Steve
                        .then(Commands.literal("add")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .executes(c -> addNeverLose(c.getSource(), EntityArgument.getPlayers(c, "players")))
                                )
                        )
                        //starcatcher minigame never_lose remove Steve
                        .then(Commands.literal("remove")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .executes(c -> removeModifier(c.getSource(), EntityArgument.getPlayers(c, "players"), Starcatcher.rl("never_lose")))
                                )
                        )
                );
    }

    //starcatcher tournament ..., only for active tournaments
    private static LiteralArgumentBuilder<CommandSourceStack> tournamentCommand(CommandBuildContext context)
    {
        return Commands.literal("tournament")
                //starcatcher tournament list
                .then(Commands.literal("list")
                        .executes(c -> listTournaments(c.getSource()))
                )

                //starcatcher tournament score Steve add 5
                .then(Commands.literal("score")
                        .then(Commands.argument("player", StringArgumentType.string())
                                .suggests(TOURNAMENT_PLAYERS)
                                .then(Commands.literal("add")
                                        .then(Commands.argument("amount", FloatArgumentType.floatArg())
                                                .executes(c ->
                                                        changeTournamentScore(
                                                                c.getSource(),
                                                                StringArgumentType.getString(c, "player"),
                                                                FloatArgumentType.getFloat(c, "amount"),
                                                                false
                                                        )
                                                )
                                        )
                                )
                                .then(Commands.literal("set")
                                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0))
                                                .executes(c ->
                                                        changeTournamentScore(
                                                                c.getSource(),
                                                                StringArgumentType.getString(c, "player"),
                                                                FloatArgumentType.getFloat(c, "amount"),
                                                                true
                                                        )
                                                )
                                        )
                                )
                        )
                )

                //starcatcher tournament catch Steve starcatcher:aurora 20 100 true, scored by the tournament's own scoring rules
                .then(Commands.literal("catch")
                        .then(Commands.argument("player", StringArgumentType.string())
                                .suggests(TOURNAMENT_PLAYERS)
                                .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                        .executes(c ->
                                                simulateTournamentCatch(
                                                        c.getSource(),
                                                        StringArgumentType.getString(c, "player"),
                                                        getFishArgument(c),
                                                        50, 100, false
                                                )
                                        )
                                        .then(Commands.argument("percentile", FloatArgumentType.floatArg(0, 100))
                                                .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                                        .then(Commands.argument("perfect", BoolArgumentType.bool())
                                                                .executes(c ->
                                                                        simulateTournamentCatch(
                                                                                c.getSource(),
                                                                                StringArgumentType.getString(c, "player"),
                                                                                getFishArgument(c),
                                                                                FloatArgumentType.getFloat(c, "percentile"),
                                                                                IntegerArgumentType.getInteger(c, "ticks"),
                                                                                BoolArgumentType.getBool(c, "perfect")
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )

                //starcatcher tournament end "Unnamed Tournament", with results like it ended normally, the one you're in if there's no name
                .then(Commands.literal("end")
                        .executes(c -> endTournament(c.getSource(), getOwnTournament(c.getSource())))
                        .then(Commands.argument("tournament", StringArgumentType.string())
                                .suggests(TOURNAMENTS)
                                .executes(c -> endTournament(c.getSource(), getTournament(StringArgumentType.getString(c, "tournament"))))
                        )
                )

                //starcatcher tournament cancel "Unnamed Tournament", refunds everyone, the one you're in if there's no name
                .then(Commands.literal("cancel")
                        .executes(c -> cancelTournament(c.getSource(), getOwnTournament(c.getSource())))
                        .then(Commands.argument("tournament", StringArgumentType.string())
                                .suggests(TOURNAMENTS)
                                .executes(c -> cancelTournament(c.getSource(), getTournament(StringArgumentType.getString(c, "tournament"))))
                        )
                )

                //starcatcher tournament add_player Alex, adds a fake offline player to your tournament
                .then(Commands.literal("add_player")
                        .then(Commands.argument("name", StringArgumentType.string())
                                .executes(c ->
                                        addTournamentPlayer(
                                                c.getSource(),
                                                StringArgumentType.getString(c, "name")
                                        )
                                )
                        )
                )

                //starcatcher tournament remove_player Alex, refunds their entry
                .then(Commands.literal("remove_player")
                        .then(Commands.argument("player", StringArgumentType.string())
                                .suggests(TOURNAMENT_PLAYERS)
                                .executes(c -> removeTournamentPlayer(c.getSource(), StringArgumentType.getString(c, "player")))
                        )
                );
    }

    //starcatcher config ..., edits the server config without touching the file
    private static LiteralArgumentBuilder<CommandSourceStack> configCommand()
    {
        return Commands.literal("config")
                //starcatcher config
                .executes(c -> listConfigs(c.getSource()))
                //starcatcher config list
                .then(Commands.literal("list")
                        .executes(c -> listConfigs(c.getSource()))
                )
                //starcatcher config give_guide
                .then(Commands.argument("key", StringArgumentType.word())
                        .suggests(CONFIG_KEYS)
                        .executes(c ->
                                showConfig(
                                        c.getSource(),
                                        StringArgumentType.getString(c, "key")
                                )
                        )
                        //starcatcher config give_guide reset
                        .then(Commands.literal("reset")
                                .executes(c ->
                                        resetConfig(
                                                c.getSource(),
                                                StringArgumentType.getString(c, "key")
                                        )
                                )
                        )
                        //starcatcher config give_guide false
                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                .suggests(CONFIG_VALUES)
                                .executes(c ->
                                        setConfig(
                                                c.getSource(),
                                                StringArgumentType.getString(c, "key"),
                                                StringArgumentType.getString(c, "value")
                                        )
                                )
                        )
                );
    }

    //starcatcher debug ...
    private static LiteralArgumentBuilder<CommandSourceStack> debugCommand(CommandBuildContext context)
    {
        return Commands.literal("debug")
                //starcatcher debug why starcatcher:aurora, checks every restriction where you're standing
                .then(Commands.literal("why")
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> showRestrictions(c.getSource(), getFishArgument(c)))
                        )
                )

                //starcatcher debug pool, everything you can catch where you're standing
                .then(Commands.literal("pool")
                        .executes(c -> showPool(c.getSource()))
                )

                //starcatcher debug modifiers Steve
                .then(Commands.literal("modifiers")
                        .executes(c -> listModifiers(c.getSource(), c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> listModifiers(c.getSource(), EntityArgument.getPlayer(c, "player")))
                        )
                )

                //starcatcher debug minigame starcatcher:aurora, random available fish if there's no fish
                .then(Commands.literal("minigame")
                        .executes(c -> startMinigame(c.getSource().getPlayerOrException(), true))
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> startMinigameFromFP(c.getSource().getPlayerOrException(), getFishArgument(c).value(), true))
                        )
                )

                .then(Commands.literal("item")
                        //starcatcher debug item catch_data 100 100 50 epic
                        .then(Commands.literal("catch_data")
                                .then(Commands.argument("size", FloatArgumentType.floatArg())
                                        .then(Commands.argument("weight", FloatArgumentType.floatArg())
                                                .then(Commands.argument("percentile", IntegerArgumentType.integer(0, 100))
                                                        .then(Commands.argument("rarity", EnumArgument.enumArgument(Rarity.class))
                                                                .executes(c ->
                                                                        setDataOnStack(
                                                                                c.getSource(),
                                                                                FloatArgumentType.getFloat(c, "size"),
                                                                                FloatArgumentType.getFloat(c, "weight"),
                                                                                IntegerArgumentType.getInteger(c, "percentile"),
                                                                                c.getArgument("rarity", Rarity.class)
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                        //starcatcher debug item tackle_skin starcatcher:frog
                        .then(Commands.literal("tackle_skin")
                                .then(Commands.argument("tackle_skin", ResourceArgument.resource(context, Starcatcher.TACKLE_SKIN))
                                        .executes(c ->
                                                setTackleSkin(
                                                        c.getSource(),
                                                        ResourceArgument.getResource(c, "tackle_skin", Starcatcher.TACKLE_SKIN)
                                                )
                                        )
                                )
                        )
                )

                //starcatcher debug give_messages
                .then(Commands.literal("give_messages")
                        .executes(c -> giveAllMessages(c.getSource()))
                )

                //starcatcher debug get_all_player_letters_available
                .then(Commands.literal("get_all_player_letters_available")
                        .executes(c -> getPlayerLetters(c.getSource().getPlayerOrException()))
                )

                //starcatcher debug give_hats
                .then(Commands.literal("give_hats")
                        .executes(c -> giveAllItems(c.getSource(), SCTags.HATS))
                )

                //starcatcher debug give_bobbers
                .then(Commands.literal("give_bobbers")
                        .executes(c -> giveAllItems(c.getSource(), SCTags.BOBBERS))
                )

                //starcatcher debug give_hooks
                .then(Commands.literal("give_hooks")
                        .executes(c -> giveAllItems(c.getSource(), SCTags.HOOKS))
                )

                //starcatcher debug star_position
                .then(Commands.literal("star_position")
                        .executes(c -> skyPosition(c.getSource().getPlayerOrException()))
                )

                //starcatcher debug showcase ..., every fish in a grid
                .then(Commands.literal("showcase")
                        .then(Commands.literal("displays")
                                .executes(c -> placeShowcase(c.getSource(), false))
                        )
                        .then(Commands.literal("plaques")
                                .executes(c -> placeShowcase(c.getSource(), true))
                        )
                        .then(Commands.literal("entities")
                                .executes(c -> spawnAllEntities(c.getSource(), false))
                                .then(Commands.argument("alive", BoolArgumentType.bool())
                                        .executes(c -> spawnAllEntities(c.getSource(), BoolArgumentType.getBool(c, "alive")))
                                )
                        )
                        .then(Commands.literal("hats")
                                .executes(c -> spawnArmorStands(c.getSource(), SCTags.HATS, EquipmentSlot.HEAD))
                        )
                        .then(Commands.literal("rods")
                                .executes(c -> spawnArmorStands(c.getSource(), SCTags.RODS, EquipmentSlot.MAINHAND))
                        )
                );
    }

    private static Holder.Reference<FishProperties> getFishArgument(CommandContext<CommandSourceStack> c) throws CommandSyntaxException
    {
        return ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY);
    }

    private static List<FishProperties> getRandomFish(CommandSourceStack source)
    {
        List<FishProperties> list = FishApi.getAllFPs(source.getLevel());
        return List.of(list.get(Utils.r.nextInt(list.size())));
    }

    //name of the player, or how many
    private static Component getPlayersText(Collection<ServerPlayer> players)
    {
        if (players.size() == 1) return players.iterator().next().getDisplayName();
        return Component.translatable("commands.starcatcher.players", players.size());
    }

    //name of the fish, or how many
    private static Component getFishesText(List<FishProperties> fishes)
    {
        if (fishes.size() == 1) return fishes.get(0).getDisplayName();
        return Component.translatable("commands.starcatcher.fishes", fishes.size());
    }

    private static int getPlayerLetters(ServerPlayer player)
    {
        ItemStack stack = SCBlocks.TACKLE_BOX.asItem().getDefaultInstance();

        List<MaybeStack> list = new ArrayList<>();

        for (Message message : MessagesSavedData.get(player.serverLevel()).getMessages())
        {
            ItemStack bottle = SCItems.MESSAGE_IN_A_BOTTLE.toStack();
            bottle.set(SCDataComponents.MESSAGE, message);
            list.add(new MaybeStack(bottle));
        }

        stack.set(SCDataComponents.TACKLE_BOX_ITEMS,
                List.of(new Utils.Duo<>(4, new MaybeStack(SCItems.AURORA.asItem()))));

        stack.set(SCDataComponents.TACKLE_BOX_FISHES.get(), list);
        player.addItem(stack);
        return 0;
    }


    //every server config value by its dotted path
    static Map<String, ForgeConfigSpec.ConfigValue<?>> getServerConfigs()
    {
        Map<String, ForgeConfigSpec.ConfigValue<?>> map = new TreeMap<>();
        collectConfigs(SCConfig.SPEC_SERVER.getValues(), map);
        return map;
    }

    private static void collectConfigs(UnmodifiableConfig config, Map<String, ForgeConfigSpec.ConfigValue<?>> map)
    {
        for (Object o : config.valueMap().values())
        {
            if (o instanceof ForgeConfigSpec.ConfigValue<?> value)
                map.put(String.join(".", value.getPath()), value);
            else if (o instanceof UnmodifiableConfig inner)
                collectConfigs(inner, map);
        }
    }

    //forge 47 has no ConfigValue#getSpec, the value spec is looked up in the config spec by its path
    private static ForgeConfigSpec.ValueSpec getConfigSpec(ForgeConfigSpec.ConfigValue<?> value)
    {
        return SCConfig.SPEC_SERVER.getSpec().get(value.getPath());
    }

    private static ForgeConfigSpec.ConfigValue<?> getServerConfig(String key) throws CommandSyntaxException
    {
        ForgeConfigSpec.ConfigValue<?> value = getServerConfigs().get(key);
        if (value == null) throw ERROR_CONFIG_KEY.create(key);
        return value;
    }

    //what the value can be, shown on errors and hover
    private static String getConfigExpected(ForgeConfigSpec.ConfigValue<?> value)
    {
        Object def = value.getDefault();

        if (def instanceof Boolean) return "true, false";

        if (def instanceof Enum<?> e)
            return String.join(", ", Arrays.stream(e.getDeclaringClass().getEnumConstants()).map(o -> o.name().toLowerCase(Locale.ROOT)).toList());

        ForgeConfigSpec.Range<?> range = getConfigSpec(value).getRange();
        if (range != null) return range.getMin() + " ~ " + range.getMax();

        return def.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    }

    //null if the input can't be turned into the config's type
    @Nullable
    private static Object parseConfigValue(ForgeConfigSpec.ConfigValue<?> value, String input)
    {
        Object def = value.getDefault();

        try
        {
            if (def instanceof Boolean)
            {
                if (input.equalsIgnoreCase("true")) return true;
                if (input.equalsIgnoreCase("false")) return false;
                return null;
            }
            if (def instanceof Integer) return Integer.parseInt(input);
            if (def instanceof Long) return Long.parseLong(input);
            if (def instanceof Double) return Double.parseDouble(input);
            if (def instanceof Enum<?> e)
            {
                for (Enum<?> constant : e.getDeclaringClass().getEnumConstants())
                    if (constant.name().equalsIgnoreCase(input)) return constant;
                return null;
            }
            if (def instanceof String) return input;
        } catch (NumberFormatException ignored)
        {
        }

        return null;
    }

    private static String configToString(Object o)
    {
        if (o instanceof Enum<?> e) return e.name().toLowerCase(Locale.ROOT);
        return String.valueOf(o);
    }

    private static int listConfigs(CommandSourceStack source)
    {
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.config.list").withStyle(ChatFormatting.GOLD), false);

        getServerConfigs().forEach((key, value) ->
        {
            //click to fill in the command, hover for the description
            MutableComponent hover = Component.literal(key).withStyle(ChatFormatting.YELLOW);
            Component tooltip = getConfigTooltip(value);
            if (tooltip != null)
                hover.append("\n").append(tooltip.copy().withStyle(ChatFormatting.GRAY));
            hover.append(Component.literal("\n" + getConfigExpected(value)).withStyle(ChatFormatting.DARK_GRAY));

            boolean isDefault = value.get().equals(value.getDefault());
            Component line = Component.literal(" " + key + " = ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(configToString(value.get())).withStyle(isDefault ? ChatFormatting.WHITE : ChatFormatting.AQUA))
                    .withStyle(Style.EMPTY
                            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/starcatcher config " + key + " "))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));

            source.sendSuccess(() -> line, false);
        });

        return 1;
    }

    private static int showConfig(CommandSourceStack source, String key) throws CommandSyntaxException
    {
        ForgeConfigSpec.ConfigValue<?> value = getServerConfig(key);

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.config.info",
                key, configToString(value.get()), configToString(value.getDefault()), getConfigExpected(value)), false);

        Component tooltip = getConfigTooltip(value);
        if (tooltip != null)
            source.sendSuccess(() -> tooltip.copy().withStyle(ChatFormatting.GRAY), false);

        return 1;
    }

    //translated on the client from the ".tooltip" lang key, the file comment is the fallback (e.g. server console)
    @Nullable
    private static Component getConfigTooltip(ForgeConfigSpec.ConfigValue<?> value)
    {
        String comment = getConfigSpec(value).getComment();
        String translation = getConfigSpec(value).getTranslationKey();

        if (translation != null) return Component.translatableWithFallback(translation + ".tooltip", comment);
        if (comment != null && !comment.isBlank()) return Component.literal(comment);
        return null;
    }

    private static int resetConfig(CommandSourceStack source, String key) throws CommandSyntaxException
    {
        ForgeConfigSpec.ConfigValue<?> value = getServerConfig(key);
        applyConfig(source, key, value, value.getDefault());
        return 1;
    }

    private static int setConfig(CommandSourceStack source, String key, String input) throws CommandSyntaxException
    {
        ForgeConfigSpec.ConfigValue<?> value = getServerConfig(key);
        Object parsed = parseConfigValue(value, input.trim());

        if (parsed == null || !getConfigSpec(value).test(parsed))
            throw ERROR_CONFIG_VALUE.create(input, key, getConfigExpected(value));

        applyConfig(source, key, value, parsed);
        return 1;
    }

    @SuppressWarnings("unchecked")
    private static void applyConfig(CommandSourceStack source, String key, ForgeConfigSpec.ConfigValue<?> value, Object newValue)
    {
        //set + save writes the file, the next login syncs it to clients
        ((ForgeConfigSpec.ConfigValue<Object>) value).set(newValue);
        value.save();

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.config.set", key, configToString(newValue)), true);
    }

    //every active tournament with a player of that name, logged in or not
    private static List<Tournament> getTournamentsWithPlayer(String name) throws CommandSyntaxException
    {
        List<Tournament> tournaments = new ArrayList<>();
        for (Tournament t : TournamentHandler.getActiveTournaments())
            for (Tournament.PlayerScore ps : t.playerScores)
                if (ps.name.equalsIgnoreCase(name)) tournaments.add(t);

        if (tournaments.isEmpty()) throw ERROR_TOURNAMENT_PLAYER.create(name);
        return tournaments;
    }

    private static int changeTournamentScore(CommandSourceStack source, String name, float amount, boolean set) throws CommandSyntaxException
    {
        MinecraftServer server = source.getServer();
        List<Tournament> reachedTarget = new ArrayList<>();

        for (Tournament t : getTournamentsWithPlayer(name))
        {
            for (Tournament.PlayerScore ps : t.playerScores)
            {
                if (!ps.name.equalsIgnoreCase(name)) continue;

                if (set)
                    ps.score = amount;
                else
                    ps.score = Math.max(0, ps.score + amount);
            }

            //same path as a catch so the +x and place arrows show up
            if (TournamentHandler.scoresChanged(server, t))
                reachedTarget.add(t);
        }

        TournamentHandler.finishTournaments(server, reachedTarget);
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.score_changed", name), true);
        return 1;
    }

    private static int simulateTournamentCatch(CommandSourceStack source, String name, Holder.Reference<FishProperties> fish, float percentile, int ticks, boolean perfect) throws CommandSyntaxException
    {
        //uuid of the first match, the name is the same in every tournament
        UUID uuid = null;
        for (Tournament.PlayerScore ps : getTournamentsWithPlayer(name).get(0).playerScores)
            if (ps.name.equalsIgnoreCase(name)) uuid = ps.uuid;

        TournamentHandler.addScore(source.getServer(), uuid, fish.value(), fish.key().location(), perfect, percentile, ticks);
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.caught", name, fish.value().getDisplayName()), true);
        return 1;
    }

    //by name, or by id when more than one has the same name
    private static Tournament getTournament(String nameOrId) throws CommandSyntaxException
    {
        List<Tournament> tournaments = TournamentHandler.getActiveTournaments().stream()
                .filter(o -> o.name.equalsIgnoreCase(nameOrId) || o.tournamentUUID.toString().equals(nameOrId)).toList();

        if (tournaments.isEmpty()) throw ERROR_TOURNAMENT.create(nameOrId);
        if (tournaments.size() > 1) throw ERROR_TOURNAMENT_DUPLICATE.create(nameOrId);
        return tournaments.get(0);
    }

    private static Tournament getOwnTournament(CommandSourceStack source) throws CommandSyntaxException
    {
        Tournament t = TournamentHandler.getTournamentForPlayer(source.getPlayerOrException());
        if (t == null) throw ERROR_NO_TOURNAMENT.create(null);
        return t;
    }

    private static int listTournaments(CommandSourceStack source)
    {
        List<Tournament> tournaments = TournamentHandler.getActiveTournaments();

        if (tournaments.isEmpty())
            source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.list.empty"), false);

        for (Tournament t : tournaments)
        {
            //hover for the scores, click to copy the id
            MutableComponent hover = Component.translatable("commands.starcatcher.tournament.list.hover").withStyle(ChatFormatting.GRAY);
            for (Tournament.PlayerScore ps : t.playerScores)
                hover.append("\n" + ps.name + " - " + Starcatcher.FORMAT.format(ps.score));

            Component line = Component.translatable("commands.starcatcher.tournament.list.entry", t.name, t.ownerName, t.playerScores.size())
                    .withStyle(Style.EMPTY
                            .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, t.tournamentUUID.toString()))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));

            source.sendSuccess(() -> line, false);
        }

        return tournaments.size();
    }

    private static int endTournament(CommandSourceStack source, Tournament t)
    {
        TournamentHandler.finishTournaments(source.getServer(), List.of(t));
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.ended", t.name), true);
        return 1;
    }

    private static int cancelTournament(CommandSourceStack source, Tournament t)
    {
        TournamentHandler.cancelTournament(source.getLevel(), t);
        TournamentHandler.syncOpenedStands(source.getServer());
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.canceled", t.name), true);
        return 1;
    }

    private static int removeTournamentPlayer(CommandSourceStack source, String name) throws CommandSyntaxException
    {
        MinecraftServer server = source.getServer();

        for (Tournament t : getTournamentsWithPlayer(name))
        {
            for (Tournament.PlayerScore ps : t.playerScores)
            {
                if (!ps.name.equalsIgnoreCase(name)) continue;

                TournamentHandler.removeSignedPlayer(server, t, ps);
                TournamentHandler.clearTournamentToClient(server.getPlayerList().getPlayer(ps.uuid));
            }

            //nobody left
            if (t.playerScores.isEmpty())
                cancelTournament(source, t);
            else
                TournamentHandler.scoresChanged(server, t);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.player_removed", name), true);
        return 1;
    }

    private static int addTournamentPlayer(CommandSourceStack source, String name) throws CommandSyntaxException
    {
        Tournament t = getOwnTournament(source);

        //same uuid an offline mode server would give that name, copied since the list can be immutable after loading
        List<Tournament.PlayerScore> playerScores = new ArrayList<>(t.playerScores);
        playerScores.add(new Tournament.PlayerScore(UUIDUtil.createOfflinePlayerUUID(name), name, 0));
        t.playerScores = playerScores;

        if (TournamentHandler.scoresChanged(source.getServer(), t))
            TournamentHandler.finishTournaments(source.getServer(), List.of(t));

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.player_added", name, t.name), true);
        return 1;
    }

    private static int showFishOfTheDay(CommandSourceStack source)
    {
        source.sendSuccess(() -> getFishOfTheDayMessage(source), false);
        return 1;
    }

    private static int setFishOfTheDay(CommandSourceStack source, Holder.Reference<FishProperties> fish)
    {
        FishOfTheDay.set(source.getLevel(), fish.key().location());
        source.sendSuccess(() -> getFishOfTheDayMessage(source), true);
        return 1;
    }

    private static int rerollFishOfTheDay(CommandSourceStack source)
    {
        FishOfTheDay.reroll(source.getLevel(), FishOfTheDay.getNight(source.getLevel()));
        source.sendSuccess(() -> getFishOfTheDayMessage(source), true);
        return 1;
    }

    private static Component getFishOfTheDayMessage(CommandSourceStack source)
    {
        FishProperties fp = FishOfTheDay.getFP(source.getLevel());
        if (fp == null) return Component.translatable("commands.starcatcher.fish_of_the_day.none");
        return Component.translatable("commands.starcatcher.fish_of_the_day.current", fp.getDisplayName());
    }

    private static int skyPosition(ServerPlayer player)
    {
        Level level = player.level();
        Vec2 pos = StarSky.fromWorld(player.getViewVector(1), level.getTimeOfDay(1));

        //click to copy
        String json = String.format(Locale.ROOT, "\"angle\": %.1f, \"height\": %.1f", pos.x, pos.y);
        Component text = Component.literal(json + " (moon phase " + level.getMoonPhase() + ")")
                .withStyle(Style.EMPTY
                        .withColor(ChatFormatting.AQUA)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, json))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.copy.click"))));

        player.sendSystemMessage(text);
        return 1;
    }

    //tiny, average and huge of every fish, on displays or plaques
    private static int placeShowcase(CommandSourceStack source, boolean plaques) throws CommandSyntaxException
    {
        List<DeferredHolder<Item, Item>> list = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList();
        List<CaughtFishInfo> sizes = List.of(CaughtFishInfo.TINY, CaughtFishInfo.AVERAGE, CaughtFishInfo.HUGE);

        Level level = source.getLevel();
        BlockPos pos = source.getPlayerOrException().blockPosition();
        int side = (int) Math.ceil(Math.sqrt(list.size()));

        //check for space before placing anything
        for (int i = 0; i < list.size(); i++)
            for (int size = 0; size < 3; size++)
            {
                BlockPos bp = getShowcasePos(pos, i, side, size, plaques);
                if (!level.getBlockState(bp).canBeReplaced()) throw ERROR_NO_SPACE.create(bp.toShortString());
            }

        for (int i = 0; i < list.size(); i++)
            for (int size = 0; size < 3; size++)
            {
                BlockPos bp = getShowcasePos(pos, i, side, size, plaques);
                ItemStack stack = list.get(i).value().getDefaultInstance();
                SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, sizes.get(size));

                if (plaques)
                    level.setBlockAndUpdate(bp, SCBlocks.OAK_FISH_PLAQUE.get().defaultBlockState());
                else
                    level.setBlockAndUpdate(bp, SCBlocks.DISPLAY.get().defaultBlockState());

                if (level.getBlockEntity(bp) instanceof PlaqueBlockEntity be)
                    be.item = new MaybeStack(stack);
                if (level.getBlockEntity(bp) instanceof DisplayBlockEntity be)
                    be.setItem(stack);
            }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.showcase.placed", list.size()), true);
        return list.size();
    }

    //plaques stack the sizes up, displays put them side by side
    private static BlockPos getShowcasePos(BlockPos pos, int index, int side, int size, boolean plaques)
    {
        int x = index % side * 2;
        int row = index / side;

        if (plaques) return pos.offset(x, size, row * 3);
        return pos.offset(x, 0, row * 6 + size * 2);
    }

    private static int spawnAllEntities(CommandSourceStack source, boolean alive) throws CommandSyntaxException
    {
        List<DeferredHolder<Item, Item>> list = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList();
        ServerPlayer player = source.getPlayerOrException();
        int side = (int) Math.ceil(Math.sqrt(list.size()));

        for (int i = 0; i < list.size(); i++)
        {
            FishEntity fishEntity = SCEntities.FISH.get().create(player.level());
            fishEntity.setFish(list.get(i).get().getDefaultInstance());
            fishEntity.moveTo(player.position().add(new Vec3(i % side * 1.5f, 0, i / side * 1.5f)));
            if (!alive)
                fishEntity.setNoAi(true);
            player.level().addFreshEntity(fishEntity);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.showcase.summoned", list.size()), true);
        return list.size();
    }

    //every item in the tag on its own armor stand
    private static int spawnArmorStands(CommandSourceStack source, TagKey<Item> tag, EquipmentSlot slot) throws CommandSyntaxException
    {
        List<ItemStack> list = new ArrayList<>();
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag))
            list.add(new ItemStack(holder));

        ServerPlayer player = source.getPlayerOrException();
        int side = (int) Math.ceil(Math.sqrt(list.size()));

        for (int i = 0; i < list.size(); i++)
        {
            ArmorStand armorStand = EntityType.ARMOR_STAND.create(player.level());
            Vec3 pos = player.position().add(new Vec3(i % side * 1f, 0, i / side * 1f));
            //facing north
            armorStand.moveTo(pos.x, pos.y, pos.z, 180, 0);
            armorStand.setShowArms(true);
            armorStand.setItemSlot(slot, list.get(i));
            player.level().addFreshEntity(armorStand);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.showcase.armor_stands", list.size()), true);
        return list.size();
    }

    private static int giveAllMessages(CommandSourceStack source) throws CommandSyntaxException
    {
        List<FishProperties> list = FishApi.getMessages(source.getLevel());

        for (FishProperties fp : list)
        {
            ItemStack stack = new ItemStack(SCItems.MESSAGE.get());
            SCDataComponents.set(stack, SCDataComponents.MESSAGE, SCDataComponents.getOrDefault(fp.catchInfo().fish().toStack(), SCDataComponents.MESSAGE, Message.DEFAULT));
            ItemHandlerHelper.giveItemToPlayer(source.getPlayerOrException(), stack);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.gave_messages", list.size()), true);
        return list.size();
    }

    //gives one of every item in the tag
    private static int giveAllItems(CommandSourceStack source, TagKey<Item> tag) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayerOrException();
        List<ItemStack> list = new ArrayList<>();

        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag))
            list.add(new ItemStack(holder));

        for (ItemStack stack : list)
            ItemHandlerHelper.giveItemToPlayer(player, stack);

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.gave_items", list.size()), true);
        return list.size();
    }

    private static int awardFish(CommandSourceStack source, Collection<ServerPlayer> players, List<FishProperties> fishes, float percentile, int ticks, boolean perfect, boolean golden)
    {
        players.forEach(o -> FishingGuideAttachment.setCheated(o, true));

        for (ServerPlayer player : players)
        {
            //only a single fish shows the notification
            if (fishes.size() == 1)
                FishCaughtCounter.awardFishCaughtCounter(fishes.get(0), null, player, ticks, percentile, perfect, golden, true);
            else
                FishCaughtCounter.awardFishesCaughtCounter(fishes, player, ticks, percentile, perfect, golden);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.guide.awarded", getFishesText(fishes), getPlayersText(players)), true);
        return players.size();
    }

    private static int revokeAllFish(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        for (ServerPlayer player : players)
        {
            FishingGuideAttachment.getFishesCaught(player).clear();
            FishingGuideAttachment.sync(player);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.guide.revoked_all", getPlayersText(players)), true);
        return players.size();
    }

    private static int revokeFish(CommandSourceStack source, Collection<ServerPlayer> players, Holder.Reference<FishProperties> fish)
    {
        for (ServerPlayer player : players)
        {
            FishingGuideAttachment.getFishesCaught(player).remove(fish.key().location());
            FishingGuideAttachment.sync(player);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.guide.revoked", fish.value().getDisplayName(), getPlayersText(players)), true);
        return players.size();
    }

    //random size like a normal catch, golden is always the biggest
    private static int giveFish(CommandSourceStack source, Collection<ServerPlayer> players, FishProperties fp, boolean golden) throws CommandSyntaxException
    {
        if (fp.catchInfo().fish().toStack().isEmpty()) throw ERROR_NO_ITEM.create(fp.getDisplayName());

        for (ServerPlayer player : players)
        {
            float percentile = Utils.r.nextFloat() * 100;
            if (golden) percentile = 0;

            ItemStack stack = fp.catchInfo().fish().toStack();
            FishApi.storeCaughtFishInfo(stack, fp, percentile, golden);
            ItemHandlerHelper.giveItemToPlayer(player, stack);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.give.given", fp.getDisplayName(), getPlayersText(players)), true);
        return players.size();
    }

    private static int giveMoraJai(CommandSourceStack source, Collection<ServerPlayer> players, List<MoraJai> puzzles)
    {
        for (ServerPlayer player : players)
        {
            ItemStack stack = SCItems.MORA_JAI_BOX.toStack();
            SCDataComponents.set(stack, SCDataComponents.MORA_JAI, MoraJai.random(puzzles, player.getRandom()));
            ItemHandlerHelper.giveItemToPlayer(player, stack);
        }

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.give.given", SCItems.MORA_JAI_BOX.toStack().getHoverName(), getPlayersText(players)), true);
        return players.size();
    }

    private static int removeFromLeaderboard(CommandSourceStack source, String name) throws CommandSyntaxException
    {
        if (!LeaderboardSavedData.get(source.getServer()).remove(name)) throw ERROR_LEADERBOARD_PLAYER.create(name);

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.leaderboard.removed", name), true);
        return 1;
    }

    private static int restoreToLeaderboard(CommandSourceStack source, String name) throws CommandSyntaxException
    {
        if (!LeaderboardSavedData.get(source.getServer()).restore(name)) throw ERROR_LEADERBOARD_PLAYER.create(name);

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.leaderboard.restored", name), true);
        return 1;
    }

    private static int addModifier(CommandSourceStack source, Collection<ServerPlayer> players, ResourceLocation id, CompoundTag options) throws CommandSyntaxException
    {
        CompoundTag tag = options.copy();
        tag.putString("type", id.toString());

        DataResult<Modifier> result = Modifier.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, source.registryAccess()), tag);
        if (result.error().isPresent()) throw ERROR_MODIFIER.create(result.error().get().message());

        players.forEach(o -> FishingGuideAttachment.setCheated(o, true));

        for (ServerPlayer player : players)
            FishApi.addPlayerModifier(player, result.result().get());

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.modifier.added", id.toString(), getPlayersText(players)), true);
        return players.size();
    }

    private static int removeModifier(CommandSourceStack source, Collection<ServerPlayer> players, ResourceLocation id) throws CommandSyntaxException
    {
        int removed = 0;
        for (ServerPlayer player : players)
            removed += FishApi.removePlayerModifiers(player, id);

        if (removed == 0) throw ERROR_NO_MODIFIER.create(id.toString());

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.modifier.removed", id.toString(), getPlayersText(players)), true);
        return removed;
    }

    private static int clearModifiers(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        for (ServerPlayer player : players)
            FishApi.clearPlayerModifiers(player);

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.modifier.cleared", getPlayersText(players)), true);
        return players.size();
    }

    private static int disableMinigame(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        players.forEach(o -> FishingGuideAttachment.setCheated(o, true));

        for (ServerPlayer player : players)
            if (!FishApi.hasPlayerModifier(player, Starcatcher.rl("skip_minigame")))
                FishApi.addPlayerModifier(player, new SkipMinigameModifier(""));

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.minigame.disabled", getPlayersText(players)), true);
        return players.size();
    }

    private static int enableMinigame(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        for (ServerPlayer player : players)
            FishApi.removePlayerModifiers(player, Starcatcher.rl("skip_minigame"));

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.minigame.enabled", getPlayersText(players)), true);
        return players.size();
    }

    private static int addNeverLose(CommandSourceStack source, Collection<ServerPlayer> players)
    {
        players.forEach(o -> FishingGuideAttachment.setCheated(o, true));

        for (ServerPlayer player : players)
            if (!FishApi.hasPlayerModifier(player, Starcatcher.rl("never_lose")))
                FishApi.addPlayerModifier(player, new NeverLoseModifier(""));

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.modifier.added", "starcatcher:never_lose", getPlayersText(players)), true);
        return players.size();
    }

    //every restriction of the fish and how it changes the weight, same checks as the fish tracker
    private static int showRestrictions(CommandSourceStack source, Holder.Reference<FishProperties> fish) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayerOrException();
        Level level = player.level();
        FishProperties fp = fish.value();
        ItemStack rod = FishApi.getHeldRod(player);
        AbstractFishRestriction.Context context = AbstractFishRestriction.Context.TRACKER;

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.why.title", fp.getDisplayName(), fp.baseChance()).withStyle(ChatFormatting.GOLD), false);

        int chance = fp.baseChance();
        for (AbstractFishRestriction restriction : fp.restrictions())
        {
            int change = restriction.adjustChance(chance, level, fp, player, rod, context);
            String text = " ✔ ";
            ChatFormatting color = ChatFormatting.GREEN;

            if (change == -9999)
            {
                text = " ✖ ";
                color = ChatFormatting.RED;
            }
            else
            {
                chance += change;
                if (change < 0)
                    color = ChatFormatting.YELLOW;
            }

            MutableComponent description = restriction.getNonOverriddenDescription(level, fp, player, context);
            if (!restriction.translationOverride.isEmpty() && !restriction.translationOverride.equals("hide"))
                description = Component.translatable(restriction.translationOverride);

            MutableComponent line = Component.literal(text).append(restriction.getDescriptionPrefix()).append(description).withStyle(color);

            //weight added or removed
            if (change != -9999 && change != 0)
                line.append(String.format(Locale.ROOT, " (%+d)", change));

            //restriction id and the full list
            MutableComponent hover = Component.literal(restriction.getRegistryHolderOrThrow().getId().toString()).withStyle(ChatFormatting.DARK_GRAY);
            for (Component component : restriction.getHover(level, fp, player, context))
                hover.append("\n").append(component);

            line.withStyle(o -> o.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
            source.sendSuccess(() -> line, false);
        }

        int total = Math.max(0, FishApi.calculateChance(fp, player, level, rod, context));
        if (total > 0)
            source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.why.available", total).withStyle(ChatFormatting.GREEN), false);
        else
            source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.why.unavailable").withStyle(ChatFormatting.RED), false);

        return total;
    }

    //chance of every fish where the player is standing, same as the fish tracker
    private static int showPool(CommandSourceStack source) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack rod = FishApi.getHeldRod(player);

        //trophies, secrets and extras are picked before any fish
        List<FishProperties> nonFishes = FishApi.getNonFishes(player.level()).stream()
                .filter(o -> o.calculateChance(player, player.level(), rod, AbstractFishRestriction.Context.TRACKER) > 0).toList();

        //weight of each fish
        List<FishProperties> pool = FishApi.getFishPool(player);
        Map<FishProperties, Integer> weights = new HashMap<>();
        for (FishProperties fp : pool)
            weights.merge(fp, 1, Integer::sum);

        if (nonFishes.isEmpty() && pool.isEmpty()) throw NOTHING_THERE.create(null);

        if (!nonFishes.isEmpty())
            source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.pool.first").withStyle(ChatFormatting.GOLD), false);

        for (FishProperties fp : nonFishes)
            source.sendSuccess(() -> getPoolLine(player, fp, ""), false);

        if (!pool.isEmpty())
            source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.pool.fishes", weights.size()).withStyle(ChatFormatting.GOLD), false);

        //most likely first
        weights.entrySet().stream().sorted(Map.Entry.<FishProperties, Integer>comparingByValue().reversed()).forEach(o ->
        {
            String chance = Starcatcher.FORMAT.format(o.getValue() * 100f / pool.size()) + "% (" + o.getValue() + "/" + pool.size() + ") ";
            source.sendSuccess(() -> getPoolLine(player, o.getKey(), chance), false);
        });

        return weights.size() + nonFishes.size();
    }

    //click to fill in the why command
    private static Component getPoolLine(ServerPlayer player, FishProperties fp, String chance)
    {
        return Component.literal(" " + chance).withStyle(ChatFormatting.GRAY)
                .append(fp.getDisplayName().copy().withStyle(ChatFormatting.WHITE))
                .withStyle(o -> o.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/starcatcher debug why " + FishApi.getKey(player.level(), fp))));
    }

    private static int listModifiers(CommandSourceStack source, ServerPlayer player)
    {
        //rod and what's attached to it, listed separately
        ItemStack rod = FishApi.getHeldRod(player);
        if (!rod.isEmpty())
        {
            ItemStack onlyRod = rod.copy();
            SCDataComponents.remove(onlyRod, SCDataComponents.BOBBER);
            SCDataComponents.remove(onlyRod, SCDataComponents.BAIT);
            SCDataComponents.remove(onlyRod, SCDataComponents.HOOK);

            sendModifiers(source, onlyRod.getHoverName(), Modifier.getModifiers(onlyRod));
            sendModifiers(source, FishApi.getHook(rod).getHoverName(), Modifier.getModifiers(FishApi.getHook(rod)));
            sendModifiers(source, FishApi.getBobber(rod).getHoverName(), Modifier.getModifiers(FishApi.getBobber(rod)));
            sendModifiers(source, FishApi.getBait(rod).getHoverName(), Modifier.getModifiers(FishApi.getBait(rod)));
        }

        //armor
        for (ItemStack stack : player.getInventory().armor)
            sendModifiers(source, stack.getHoverName(), Modifier.getModifiers(stack));

        //curios
        if (ModList.get().isLoaded("curios"))
            for (ItemStack stack : CuriosCompat.getItems(player))
                sendModifiers(source, stack.getHoverName(), Modifier.getModifiers(stack));

        //potion effects
        for (MobEffectInstance effect : player.getActiveEffects())
        {
            List<Modifier> modifiers = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.getEffect()).getData(SCDataMaps.EFFECT_MODIFIERS);
            if (modifiers == null) continue;

            sendModifiers(source, Component.translatable("commands.starcatcher.debug.modifiers.effect", effect.getEffect().getDisplayName(), effect.getAmplifier() + 1), modifiers);
        }

        //modifier command
        sendModifiers(source, Component.translatable("commands.starcatcher.debug.modifiers.player"), FishApi.getPlayerModifiers(player));

        //everyone has these
        List<Modifier> defaults = new ArrayList<>(Modifier.getDefaultCatchModifiers());
        defaults.addAll(Modifier.getDefaultMinigameModifiers());
        sendModifiers(source, Component.translatable("commands.starcatcher.debug.modifiers.default"), defaults);

        return 1;
    }

    //where they come from, followed by one line each
    private static void sendModifiers(CommandSourceStack source, Component name, List<Modifier> modifiers)
    {
        List<Modifier> enabled = modifiers.stream().filter(Modifier::isEnabled).toList();
        if (enabled.isEmpty()) return;

        source.sendSuccess(() -> name.copy().withStyle(ChatFormatting.GOLD), false);

        for (Modifier modifier : enabled)
        {
            //hover for the options, click to copy them
            Tag tag = Modifier.encode(modifier);
            String options = String.valueOf(tag);
            Component line = Component.literal(" " + modifier.getIdentifier())
                    .withStyle(Style.EMPTY
                            .withColor(ChatFormatting.GRAY)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, options))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(options))));

            source.sendSuccess(() -> line, false);
        }
    }

    private static int setTackleSkin(CommandSourceStack source, Holder.Reference<AbstractTackleSkin> tackleSkin) throws CommandSyntaxException
    {
        ItemStack stack = source.getPlayerOrException().getMainHandItem();
        if (!stack.is(SCTags.RODS)) throw ERROR_ROD.create(null);

        SCDataComponents.set(stack, SCDataComponents.TACKLE_SKIN, tackleSkin.key().location());

        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.item.tackle_skin", tackleSkin.key().location().toString(), stack.getDisplayName()), true);
        return 1;
    }

    private static int startMinigame(ServerPlayer player, boolean debug) throws CommandSyntaxException
    {
        if (!player.getMainHandItem().is(SCTags.RODS)) throw ERROR_ROD.create(null);

        List<FishProperties> available = FishApi.getAvailableFPs(player, player.getMainHandItem(), AbstractFishRestriction.Context.COMMAND);
        if (available.isEmpty()) throw NOTHING_THERE.create(null);

        return startMinigameFromFP(player, available.get(Utils.r.nextInt(available.size())), debug);
    }

    //practice minigame, the result is ignored
    private static int startMinigameFromFP(ServerPlayer player, FishProperties fp, boolean debug) throws CommandSyntaxException
    {
        if (!player.getMainHandItem().is(SCTags.RODS)) throw ERROR_ROD.create(null);

        //turn on the debug config
        if (debug)
            PacketDistributorNeo.sendToPlayer(player, CBEnableDebugPayload.INSTANCE);

        ItemStack treasure = FishApi.getTreasure(player, fp, List.of());
        FishApi.startMinigame(player, fp, treasure, List.of(), o ->
        {
        });
        return 1;
    }

    private static int setDataOnStack(CommandSourceStack source, float size, float weight, int percentile, Rarity rarity) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty()) stack = player.getOffhandItem();
        if (stack.isEmpty()) throw ERROR_EMPTY.create(null);

        SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, new CaughtFishInfo(size, weight, percentile, rarity));

        Component name = stack.getDisplayName();
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.debug.item.catch_data", name), true);
        return 1;
    }
}
