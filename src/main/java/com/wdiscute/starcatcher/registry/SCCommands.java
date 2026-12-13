package com.wdiscute.starcatcher.registry;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.wdiscute.starcatcher.SCConfig;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.blocks.display.DisplayBlockEntity;
import com.wdiscute.starcatcher.blocks.plaque.PlaqueBlockEntity;
import com.wdiscute.starcatcher.data.MessagesSavedData;
import com.wdiscute.starcatcher.fish.FishApi;
import com.wdiscute.starcatcher.fish.Rarity;
import com.wdiscute.starcatcher.data.CaughtFishInfo;
import com.wdiscute.starcatcher.data.FishCaughtCounter;
import com.wdiscute.starcatcher.data.attachments.FishingGuideAttachment;
import com.wdiscute.starcatcher.fish.FishProperties;
import com.wdiscute.starcatcher.fishentity.FishEntity;
import com.wdiscute.starcatcher.messageinabottle.message.Message;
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
import net.minecraft.core.UUIDUtil;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.command.EnumArgument;
import net.nikdo53.neobackports.io.networking.PacketDistributorNeo;
import net.nikdo53.neobackports.registry.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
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

    DynamicCommandExceptionType ERROR_FISH_ENTRY_INVALID = new DynamicCommandExceptionType(
            o -> Component.translatable("commands.starcatcher.fish_entry_not_found", o)
    );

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

                //starcatcher simulate_fish starcatcher:aurora
                .then(Commands.literal("simulate_fish")
                        .executes(c ->
                                startMinigame(
                                        c.getSource().getPlayerOrException()
                                )
                        )
                )


                //starcatcher simulate_fish starcatcher:aurora
                .then(Commands.literal("simulate_fish")
                        .then(Commands.argument("fish_entry", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c ->
                                        startMinigameFromFP(
                                                c.getSource().getPlayerOrException(),
                                                ResourceArgument.getResource(c, "fish_entry", Starcatcher.FISH_REGISTRY_KEY).unwrap().left().get()
                                        )
                                )
                        )
                )


                //starcatcher set_data 100 100 50 epic
                .then(Commands.literal("set_data")
                        .then(Commands.argument("size", FloatArgumentType.floatArg())
                                .then(Commands.argument("weight", FloatArgumentType.floatArg())
                                        .then(Commands.argument("percentile", IntegerArgumentType.integer(0, 100))
                                                .then(Commands.argument("rarity", EnumArgument.enumArgument(Rarity.class))
                                                        .executes(c ->
                                                                setDataOnStack(
                                                                        c.getSource().getPlayerOrException(),
                                                                        FloatArgumentType.getFloat(c, "size"),
                                                                        FloatArgumentType.getFloat(c, "weight"),
                                                                        IntegerArgumentType.getInteger(c, "percentile"),
                                                                        Rarity.valueOf(c.getArgument("rarity", Rarity.class).toString())
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )

                //starcatcher add_tackle_skin starcatcher:ignore_daytime_and_weather_restrictions
                .then(Commands.literal("set_tackle_skin")
                        .then(Commands.argument("tackle_skin", ResourceArgument.resource(context, Starcatcher.TACKLE_SKIN))
                                .executes(c ->
                                        setTackleSkin(
                                                c.getSource().getPlayerOrException(),
                                                ResourceArgument.getResource(c, "tackle_skin", Starcatcher.TACKLE_SKIN).unwrap().left().get()
                                        )
                                )
                        )
                )

                //starcatcher award_fish ...
                .then(Commands.literal("award_fish")
                        .executes(c -> awardAllFish(c.getSource().getPlayerOrException()))
                        // -> /starcatcher award_fish all
                        .then(Commands.literal("_all")
                                // -> /starcatcher award_fish all
                                .executes(c -> awardAllFish(c.getSource().getPlayerOrException()))
                                // -> /starcatcher award_fish all 0 0 0
                                .then(Commands.argument("ticks", IntegerArgumentType.integer())
                                        .then(Commands.argument("percentile", FloatArgumentType.floatArg())
                                                .then(Commands.argument("golden", BoolArgumentType.bool())
                                                        .executes(c -> awardAllFish(
                                                                        c.getSource().getPlayerOrException(),
                                                                        IntegerArgumentType.getInteger(c, "ticks"),
                                                                        FloatArgumentType.getFloat(c, "percentile"),
                                                                        BoolArgumentType.getBool(c, "golden")
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )

                        // -> /starcatcher award_fish random
                        .then(Commands.literal("_random")
                                // -> /starcatcher award_fish all
                                .executes(c -> awardRandomFish(c.getSource().getPlayerOrException()))

                                .then(Commands.argument("ticks", IntegerArgumentType.integer())
                                        .then(Commands.argument("percentile", FloatArgumentType.floatArg())
                                                .then(Commands.argument("golden", BoolArgumentType.bool())
                                                        .executes(c -> awardRandomFish(
                                                                        c.getSource().getPlayerOrException(),
                                                                        IntegerArgumentType.getInteger(c, "ticks"),
                                                                        FloatArgumentType.getFloat(c, "percentile"),
                                                                        BoolArgumentType.getBool(c, "golden")
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )

                        // -> starcatcher award_fish starcatcher:aurora
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> awardFish(
                                        c.getSource().getPlayerOrException(),
                                        ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY).unwrap().left().get(),
                                        0, 0, false
                                ))
                                // -> /starcatcher award_fish 123, 123, 132, 0, false
                                .then(Commands.argument("ticks", IntegerArgumentType.integer())
                                        .then(Commands.argument("percentile", FloatArgumentType.floatArg())
                                                .then(Commands.argument("golden", BoolArgumentType.bool())
                                                        .executes(c -> awardFish(
                                                                        c.getSource().getPlayerOrException(),
                                                                        ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY).key(),
                                                                        IntegerArgumentType.getInteger(c, "ticks"),
                                                                        FloatArgumentType.getFloat(c, "percentile"),
                                                                        BoolArgumentType.getBool(c, "golden")
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )

                //starcatcher revoke_fish ...
                .then(Commands.literal("revoke_fish")
                        // -> /starcatcher revoke_fish
                        .executes(c -> revokeAllFish(c.getSource().getPlayerOrException()))
                        // -> /starcatcher revoke_fish all
                        .then(Commands.literal("all").executes(c -> revokeAllFish(c.getSource().getPlayerOrException())))
                        // -> starcatcher revoke_fish starcatcher:aurora
                        .then(Commands.argument("fish", ResourceArgument.resource(context, Starcatcher.FISH_REGISTRY_KEY))
                                .executes(c -> revokeFish(
                                        c.getSource().getPlayerOrException(),
                                        ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY).key()
                                ))
                        )
                )

                //starcatcher spawn_entities
                .then(Commands.literal("spawn_entities")
                        .executes(c ->
                                spawnAllEntities(
                                        c.getSource().getPlayerOrException()
                                )
                        )
                )

                //starcatcher place_all_fish_plaques
                .then(Commands.literal("place_all_fish_plaques")
                        .executes(c ->
                                placeFishPlaques(
                                        c.getSource().getPlayerOrException()
                                )
                        )
                )

                //starcatcher sky position
                .then(Commands.literal("sky")
                        .then(Commands.literal("position")
                                .executes(c ->
                                        skyPosition(
                                                c.getSource().getPlayerOrException()
                                        )
                                )
                        )
                )

                //starcatcher tournament ..., debug for playtesting active tournaments
                .then(Commands.literal("tournament")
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
                                                                ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY).key(),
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
                                                                                        ResourceArgument.getResource(c, "fish", Starcatcher.FISH_REGISTRY_KEY).key(),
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

                        //starcatcher tournament end, finishes the tournament you're in now, with results like it ended normally
                        .then(Commands.literal("end")
                                .executes(c -> endTournament(c.getSource().getPlayerOrException()))
                        )

                        //starcatcher tournament add_player Alex, adds a fake offline player to your tournament
                        .then(Commands.literal("add_player")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .executes(c ->
                                                addTournamentPlayer(
                                                        c.getSource().getPlayerOrException(),
                                                        StringArgumentType.getString(c, "name")
                                                )
                                        )
                                )
                        )
                )

                //starcatcher place_all_fish_display
                .then(Commands.literal("place_all_fish_display")
                        .executes(c ->
                                placeFishDisplay(
                                        c.getSource().getPlayerOrException()
                                )
                        )
                )

                //starcatcher get_all_player_letters
                .then(Commands.literal("get_all_player_letters_available")
                        .executes(c ->
                                getPlayerLetters(
                                        c.getSource().getPlayerOrException()
                                )
                        )
                )
                //starcatcher config ..., edits the server config without touching the file
                .then(Commands.literal("config")
                        //starcatcher config
                        .executes(c -> listConfigs(c.getSource()))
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
                        )
                )
        );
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
        }
        catch (NumberFormatException ignored)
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

    private static int simulateTournamentCatch(CommandSourceStack source, String name, ResourceKey<FishProperties> fish, float percentile, int ticks, boolean perfect) throws CommandSyntaxException
    {
        Optional<FishProperties> optional = source.getServer().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getOptional(fish);
        if (optional.isEmpty()) throw ERROR_FISH_ENTRY_INVALID.create(fish.location());

        //uuid of the first match, the name is the same in every tournament
        UUID uuid = null;
        for (Tournament.PlayerScore ps : getTournamentsWithPlayer(name).get(0).playerScores)
            if (ps.name.equalsIgnoreCase(name)) uuid = ps.uuid;

        TournamentHandler.addScore(source.getServer(), uuid, optional.get(), fish.location(), perfect, percentile, ticks);
        source.sendSuccess(() -> Component.translatable("commands.starcatcher.tournament.caught", name, fish.location().toString()), true);
        return 1;
    }

    private static int endTournament(ServerPlayer player) throws CommandSyntaxException
    {
        Tournament t = TournamentHandler.getTournamentForPlayer(player);
        if (t == null) throw ERROR_NO_TOURNAMENT.create(null);

        TournamentHandler.finishTournaments(player.level().getServer(), List.of(t));

        player.sendSystemMessage(Component.translatable("commands.starcatcher.tournament.ended", t.name));
        return 1;
    }

    private static int addTournamentPlayer(ServerPlayer player, String name) throws CommandSyntaxException
    {
        Tournament t = TournamentHandler.getTournamentForPlayer(player);
        if (t == null) throw ERROR_NO_TOURNAMENT.create(null);

        //same uuid an offline mode server would give that name, copied since the list can be immutable after loading
        List<Tournament.PlayerScore> playerScores = new ArrayList<>(t.playerScores);
        playerScores.add(new Tournament.PlayerScore(UUIDUtil.createOfflinePlayerUUID(name), name, 0));
        t.playerScores = playerScores;

        if (TournamentHandler.scoresChanged(player.getServer(), t))
            TournamentHandler.finishTournaments(player.getServer(), List.of(t));

        player.sendSystemMessage(Component.translatable("commands.starcatcher.tournament.player_added", name, t.name));
        return 1;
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

    private static int placeFishDisplay(ServerPlayer player)
    {
        var list = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList();

        player.sendSystemMessage(Component.literal("Placed " + list.size() + " displays"));
        Level level = player.level();
        BlockPos pos = player.blockPosition();

        for (int i = 0; i < list.size(); i++)
        {
            ItemStack stackTiny = list.get(i).value().getDefaultInstance();
            SCDataComponents.set(stackTiny, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.TINY);
            level.setBlockAndUpdate(pos.offset(i * 2, 0, 0), SCBlocks.DISPLAY.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 0, 0)) instanceof DisplayBlockEntity be)
                be.setItem(stackTiny);

            ItemStack stack = list.get(i).value().getDefaultInstance();
            level.setBlockAndUpdate(pos.offset(i * 2, 0, 2), SCBlocks.DISPLAY.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 0, 2)) instanceof DisplayBlockEntity be)
                be.setItem(stack);

            ItemStack stackHuge = list.get(i).value().getDefaultInstance();
            SCDataComponents.set(stackHuge, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.HUGE);
            level.setBlockAndUpdate(pos.offset(i * 2, 0, 4), SCBlocks.DISPLAY.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 0, 4)) instanceof DisplayBlockEntity be)
                be.setItem(stackHuge);

        }

        return 0;
    }

    private static int placeFishPlaques(ServerPlayer player)
    {
        var list = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList();

        player.sendSystemMessage(Component.literal("Placed " + list.size() + " fish plaques"));
        Level level = player.level();
        BlockPos pos = player.blockPosition();

        for (int i = 0; i < list.size(); i++)
        {
            ItemStack stackTiny = list.get(i).value().getDefaultInstance();
            SCDataComponents.set(stackTiny, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.TINY);
            level.setBlockAndUpdate(pos.offset(i * 2, 0, 0), SCBlocks.OAK_FISH_PLAQUE.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 0, 0)) instanceof PlaqueBlockEntity be)
                be.item = new MaybeStack(stackTiny);

            ItemStack stack = list.get(i).value().getDefaultInstance();
            level.setBlockAndUpdate(pos.offset(i * 2, 1, 0), SCBlocks.OAK_FISH_PLAQUE.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 1, 0)) instanceof PlaqueBlockEntity be)
                be.item = new MaybeStack(stack);

            ItemStack stackHuge = list.get(i).value().getDefaultInstance();
            SCDataComponents.set(stackHuge, SCDataComponents.CAUGHT_FISH_INFO, CaughtFishInfo.HUGE);
            level.setBlockAndUpdate(pos.offset(i * 2, 2, 0), SCBlocks.OAK_FISH_PLAQUE.get().defaultBlockState());
            if (level.getBlockEntity(pos.offset(i * 2, 2, 0)) instanceof PlaqueBlockEntity be)
                be.item = new MaybeStack(stackHuge);

        }

        return 0;
    }

    private static int spawnAllEntities(ServerPlayer player)
    {
        var list = SCItems.BUCKETABLE_FISHES_REGISTRY.getEntries().stream().toList();

        player.sendSystemMessage(Component.literal("Summoned " + list.size() + " fish"));

        int side = (int) Math.ceil(Math.sqrt(list.size()));

        for (int y = 0; y < side; y++)
        {
            for (int x = 0; x < side; x++)
            {
                int index = y * side + x;

                if (index < list.size())
                {
                    FishEntity fishEntity = SCEntities.FISH.get().create(player.level());
                    fishEntity.setFish(list.get(index).get().getDefaultInstance());
                    fishEntity.moveTo(player.position().add(new Vec3(x * 1.5f, 0, y * 1.5f)));
                    fishEntity.setNoAi(true);
                    player.level().addFreshEntity(fishEntity);
                }
            }
        }

        return 0;
    }

    private static int revokeAllFish(ServerPlayer player)
    {
        FishingGuideAttachment.getFishesCaught(player).clear();
        FishingGuideAttachment.sync(player);
        return 0;
    }

    private static int revokeFish(ServerPlayer player, ResourceKey<FishProperties> fish)
    {
        FishingGuideAttachment.getFishesCaught(player).remove(fish.location());
        FishingGuideAttachment.sync(player);
        return 0;
    }

    private static int awardAllFish(ServerPlayer player, int ticks, float percentile, boolean golden)
    {
        for (FishProperties fp : player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY))
            FishCaughtCounter.awardFishCaughtCounter(fp, null, player, ticks, percentile,
                    false, golden, false);

        return 0;
    }

    private static int awardAllFish(ServerPlayer player)
    {
        for (FishProperties fp : player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY))
            FishCaughtCounter.awardFishCaughtCounter(fp, null, player, 0, 0,
                    false, false, false);

        return 0;
    }

    private static int awardRandomFish(ServerPlayer player)
    {
        awardRandomFish(player, 0, 0, false);
        return 0;
    }

    private static int awardRandomFish(ServerPlayer player, int ticks, float percentile, boolean golden)
    {
        List<FishProperties> list = player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).stream().toList();

        if (list.isEmpty()) return 0;

        FishProperties fp = list.get(Utils.r.nextInt(list.size()));

        FishCaughtCounter.awardFishCaughtCounter(fp, null, player,
                ticks, percentile, false, golden, true);
        return 0;
    }

    private static int awardFish(ServerPlayer player, ResourceKey<FishProperties> fish, int ticks, float percentile, boolean golden) throws CommandSyntaxException
    {
        Optional<FishProperties> optional = player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getOptional(fish);
        if (optional.isPresent())
            FishCaughtCounter.awardFishCaughtCounter(optional.get(), null, player, ticks, percentile, false, golden, true);
        else
            throw ERROR_FISH_ENTRY_INVALID.create(fish);
        return 0;
    }

    private static int setTackleSkin(ServerPlayer player, ResourceKey<AbstractTackleSkin> tackleSkin) throws CommandSyntaxException
    {
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(SCTags.RODS)) throw ERROR_ROD.create(null);

        SCDataComponents.set(stack, SCDataComponents.TACKLE_SKIN, tackleSkin.location());

        return 1;
    }

    private static int startMinigame(ServerPlayer player) throws CommandSyntaxException
    {
        if (!player.getMainHandItem().is(SCTags.RODS)) throw ERROR_ROD.create(null);

        List<FishProperties> available = new ArrayList<>();
        for (FishProperties fp : player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY))
        {
            if (fp.calculateChance(player, player.level(), player.getMainHandItem(), AbstractFishRestriction.Context.COMMAND) > 0)
                available.add(fp);
        }

        if (!available.isEmpty())
        {
            FishProperties fpToFish = available.get(Utils.r.nextInt(available.size()));
            //practice minigame, the result is ignored
            FishApi.startMinigame(player, fpToFish, List.of(), o -> {});
        }
        else
        {
            throw NOTHING_THERE.create(available);
        }
        return 1;
    }

    private static int startMinigameFromFP(ServerPlayer player, ResourceKey<FishProperties> fish) throws CommandSyntaxException
    {
        if (!player.getMainHandItem().is(SCTags.RODS)) throw ERROR_ROD.create(null);

        Optional<FishProperties> optional = player.level().registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY).getOptional(fish);

        if (optional.isPresent())
        {
            //practice minigame, the result is ignored
            ItemStack treasure = FishApi.getTreasure(player, optional.get(), List.of());
            FishApi.startMinigame(player, optional.get(), treasure, List.of(), o -> {});
            return 1;
        }
        else
        {
            throw ERROR_FISH_ENTRY_INVALID.create(fish.location());
        }
    }

    private static int setDataOnStack(ServerPlayer player, float size, float weight, int percentile, Rarity rarity) throws CommandSyntaxException
    {
        ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        ItemStack stack;

        if (mainHand.isEmpty() && offHand.isEmpty())
            throw ERROR_EMPTY.create(null);

        if (mainHand.isEmpty())
            stack = offHand;
        else
            stack = mainHand;

        SCDataComponents.set(stack, SCDataComponents.CAUGHT_FISH_INFO, new CaughtFishInfo(size, weight, percentile, rarity));

        return 1;
    }
}
