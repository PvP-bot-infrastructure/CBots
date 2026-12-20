package ru.stepan1411.cbots.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.bot.CbotPlayer;
import ru.stepan1411.cbots.bot.CbotPlayer.ActionMode;
import ru.stepan1411.cbots.bot.CbotPlayer.WalkDirection;
import ru.stepan1411.cbots.settings.CbotsSettings;

public final class CbotCommand {

    /**
     * Selectors are registered as literals instead of a custom argument type. A custom type would
     * have to be known by every client (vanilla clients cannot decode it) and would make Fabric
     * registry sync treat {@code minecraft:command_argument_type} as modded, disconnecting vanilla
     * clients during configuration.
     */
    private static final String[] SELECTORS = {"@a", "@p", "@r"};
    private static final int MAX_SPAWN_COUNT = 1000;

    private static final DynamicCommandExceptionType NO_BOTS = new DynamicCommandExceptionType(
            selector -> Component.literal("No bots matched " + selector + ".")
    );

    private static final SuggestionProvider<CommandSourceStack> BOT_NAMES = (context, builder) -> suggestBotNames(builder);

    private static CompletableFuture<Suggestions> suggestBotNames(SuggestionsBuilder builder) {
        for (CbotPlayer bot : BotManager.getBots()) {
            builder.suggest(bot.getBotName());
        }
        return builder.buildFuture();
    }

    @FunctionalInterface
    private interface BotTarget {
        List<CbotPlayer> resolve(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface BotSubtree {
        void build(ArgumentBuilder<CommandSourceStack, ?> node, BotTarget target);
    }

    private CbotCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext,
                                Commands.CommandSelection selection) {
        dispatcher.register(
                Commands.literal("cbot")
                        .requires(Commands.<CommandSourceStack>hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("spawn")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(CbotCommand::spawn)
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, MAX_SPAWN_COUNT))
                                                .executes(CbotCommand::spawnMany))))
                        .then(Commands.literal("mass-spawn")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, MAX_SPAWN_COUNT))
                                                .executes(CbotCommand::massSpawn))))
                        .then(Commands.literal("settings")
                                .executes(CbotCommand::settings)
                                .then(Commands.literal("locator-bar")
                                        .executes(context -> showSetting(context, "locator-bar",
                                                String.valueOf(CbotsSettings.get().isLocatorBar())))
                                        .then(Commands.argument("value", StringArgumentType.word())
                                                .executes(CbotCommand::setLocatorBar)))
                                .then(Commands.literal("load-skins")
                                        .executes(context -> showSetting(context, "load-skins",
                                                String.valueOf(CbotsSettings.get().isLoadSkins())))
                                        .then(Commands.argument("value", StringArgumentType.word())
                                                .executes(CbotCommand::setLoadSkins)))
                                .then(Commands.literal("bot-collision")
                                        .executes(context -> showSetting(context, "bot-collision",
                                                String.valueOf(CbotsSettings.get().isBotCollision())))
                                        .then(Commands.argument("value", StringArgumentType.word())
                                                .executes(CbotCommand::setBotCollision)))
                                .then(Commands.literal("spawns-per-tick")
                                        .executes(context -> showSetting(context, "spawns-per-tick",
                                                String.valueOf(CbotsSettings.get().getSpawnsPerTick())))
                                        .then(Commands.argument("value", IntegerArgumentType.integer(1))
                                                .executes(CbotCommand::setSpawnsPerTick)))
                                .then(Commands.literal("mass-spawn-offset")
                                        .executes(context -> showSetting(context, "mass-spawn-offset",
                                                String.valueOf(CbotsSettings.get().getMassSpawnOffset())))
                                        .then(Commands.argument("value",
                                                        FloatArgumentType.floatArg(0.0F, (float) CbotsSettings.MAX_MASS_SPAWN_OFFSET))
                                                .executes(CbotCommand::setMassSpawnOffset)))
                                .then(Commands.literal("use-release-ticks")
                                        .executes(context -> showSetting(context, "use-release-ticks",
                                                String.valueOf(CbotsSettings.get().getUseReleaseTicks())))
                                        .then(Commands.argument("value",
                                                        IntegerArgumentType.integer(0, CbotsSettings.MAX_USE_RELEASE_TICKS))
                                                .executes(CbotCommand::setUseReleaseTicks))))
                        .then(withBotTargets(Commands.literal("remove"),
                                (node, target) -> node.executes(context -> remove(context, target))))
                        .then(withBotTargets(Commands.literal("attack"), (node, target) -> {
                            node.then(Commands.literal("once")
                                    .executes(context -> setAttack(context, target, ActionMode.ONCE, -1.0F)));
                            node.then(Commands.literal("interval")
                                    .executes(context -> setAttack(context, target, ActionMode.INTERVAL, 1.0F))
                                    .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.05F, 3600.0F))
                                            .executes(context -> setAttack(context, target, ActionMode.INTERVAL,
                                                    FloatArgumentType.getFloat(context, "seconds")))));
                            node.then(Commands.literal("constantly")
                                    .executes(context -> setAttack(context, target, ActionMode.CONSTANTLY, -1.0F)));
                            node.then(Commands.literal("smash")
                                    .executes(context -> smash(context, target)));
                            node.then(Commands.literal("stop")
                                    .executes(context -> setAttack(context, target, ActionMode.STOP, -1.0F)));
                        }))
                        .then(withBotTargets(Commands.literal("use"), (node, target) -> {
                            node.then(Commands.literal("once")
                                    .executes(context -> setUse(context, target, ActionMode.ONCE, -1.0F)));
                            node.then(Commands.literal("interval")
                                    .executes(context -> setUse(context, target, ActionMode.INTERVAL, 1.0F))
                                    .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.05F, 3600.0F))
                                            .executes(context -> setUse(context, target, ActionMode.INTERVAL,
                                                    FloatArgumentType.getFloat(context, "seconds")))));
                            node.then(Commands.literal("constantly")
                                    .executes(context -> setUse(context, target, ActionMode.CONSTANTLY, -1.0F)));
                            node.then(Commands.literal("stop")
                                    .executes(context -> setUse(context, target, ActionMode.STOP, -1.0F)));
                        }))
                        .then(withBotTargets(Commands.literal("walk"), (node, target) -> {
                            node.then(walkDirection("forward", WalkDirection.FORWARD, target));
                            node.then(walkDirection("backward", WalkDirection.BACKWARD, target));
                            node.then(walkDirection("left", WalkDirection.LEFT, target));
                            node.then(walkDirection("right", WalkDirection.RIGHT, target));
                            node.then(Commands.literal("sprint")
                                    .then(Commands.argument("value", StringArgumentType.word())
                                            .executes(context -> sprint(context, target))));
                            node.then(Commands.literal("stop")
                                    .executes(context -> walkStop(context, target)));
                        }))
                        .then(withBotTargets(Commands.literal("jump"),
                                (node, target) -> node.executes(context -> jump(context, target))))
                        .then(withBotTargets(Commands.literal("info"),
                                (node, target) -> node.executes(context -> info(context, target))))
                        .then(withBotTargets(Commands.literal("rotate"), (node, target) ->
                                node.then(Commands.argument("yaw", FloatArgumentType.floatArg(-180.0F, 180.0F))
                                        .executes(context -> rotate(context, target,
                                                FloatArgumentType.getFloat(context, "yaw"), Float.NaN))
                                        .then(Commands.argument("pitch", FloatArgumentType.floatArg(-90.0F, 90.0F))
                                                .executes(context -> rotate(context, target,
                                                        FloatArgumentType.getFloat(context, "yaw"),
                                                        FloatArgumentType.getFloat(context, "pitch")))))))
                        .then(withBotTargets(Commands.literal("slot"), (node, target) ->
                                node.then(Commands.argument("slot", IntegerArgumentType.integer(0, 8))
                                        .executes(context -> slot(context, target)))))
                        .then(withBotTargets(Commands.literal("drop"), (node, target) -> {
                            node.executes(context -> drop(context, target, false));
                            node.then(Commands.literal("all")
                                    .executes(context -> drop(context, target, true)));
                        }))
        );
    }

    /**
     * Adds the four ways of addressing bots to {@code parent}: the literals {@code @a}, {@code @p},
     * {@code @r} and a plain {@code <bot>} name argument.
     */
    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T withBotTargets(
            T parent, BotSubtree subtree) {
        for (String selector : SELECTORS) {
            LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal(selector);
            subtree.build(node, selectorTarget(selector));
            parent.then(node);
        }

        var named = Commands.argument("bot", StringArgumentType.word()).suggests(BOT_NAMES);
        subtree.build(named, CbotCommand::resolveNamed);
        parent.then(named);
        return parent;
    }

    private static BotTarget selectorTarget(String selector) {
        return context -> {
            CommandSourceStack source = context.getSource();
            List<CbotPlayer> bots = BotManager.resolve(selector, source.getLevel(), source.getPosition());
            if (bots.isEmpty()) {
                throw NO_BOTS.create(selector);
            }
            return bots;
        };
    }

    private static List<CbotPlayer> resolveNamed(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "bot");
        List<CbotPlayer> bots = BotManager.resolve(name, source.getLevel(), source.getPosition());
        if (bots.isEmpty()) {
            throw NO_BOTS.create(name);
        }
        return bots;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> walkDirection(
            String name, WalkDirection direction, BotTarget target) {
        return Commands.literal(name)
                .executes(context -> walk(context, target, direction, null))
                .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 72000))
                        .executes(context -> walk(context, target, direction,
                                IntegerArgumentType.getInteger(context, "ticks"))));
    }

    private static int spawn(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "name");
        spawnBot(source, source.getPosition(), source.getRotation(), name);
        return 1;
    }

    private static void spawnBot(CommandSourceStack source, Vec3 position, Vec2 rotation, String name) {
        try {
            CbotPlayer bot = BotManager.spawn(
                    source.getLevel(),
                    position.x, position.y, position.z,
                    rotation.x, rotation.y,
                    name
            );
            source.sendSuccess(() -> Component.literal("Spawned bot " + bot.getBotName() + "."), true);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
        } catch (RuntimeException exception) {
            Cbots.LOGGER.error("Failed to spawn bot {}", name, exception);
            source.sendFailure(Component.literal("Failed to spawn bot: " + exception));
        }
    }

    /**
     * Spawns a numbered series: {@code /cbot spawn bot_ 10} creates {@code bot_1} ... {@code bot_10}.
     * A name that already exists (or is too long) is reported, but does not stop the rest of the
     * series from spawning.
     */
    private static int spawnMany(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String prefix = StringArgumentType.getString(context, "name");
        int count = IntegerArgumentType.getInteger(context, "count");
        Vec3 position = source.getPosition();
        Vec2 rotation = source.getRotation();

        List<String> names = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            names.add(prefix + index);
        }

        source.sendSuccess(() -> Component.literal("Spawning " + count + " bot(s)..."), false);

        // Series spawns use the configured random offset as well, so a large group does not
        // end up as one stacked pile.
        List<Vec3> positions = spreadPositions(position, count);

        // Every skin lookup starts now, but the series does not wait for the slowest one: each bot
        // is spawned as soon as its own skin is ready. Cached names (and offline lookups that
        // already failed) spawn immediately, in the same tick.
        spawnBotSeries(source, positions, rotation, names);

        return count;
    }

    /**
     * Same as {@link #spawnMany}, but every bot gets a random horizontal offset of up to the
     * configured {@code mass-spawn-offset} so a large group does not spawn on exactly the same spot.
     */
    private static int massSpawn(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String prefix = StringArgumentType.getString(context, "name");
        int count = IntegerArgumentType.getInteger(context, "count");
        Vec3 origin = source.getPosition();
        Vec2 rotation = source.getRotation();

        List<String> names = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            names.add(prefix + index);
        }

        List<Vec3> positions = spreadPositions(origin, count);

        source.sendSuccess(() -> Component.literal("Mass-spawning " + count + " bot(s) with offset "
                + CbotsSettings.get().getMassSpawnOffset() + "..."), false);

        spawnBotSeries(source, positions, rotation, names);

        return count;
    }

    private static List<Vec3> spreadPositions(Vec3 origin, int count) {
        double offset = CbotsSettings.get().getMassSpawnOffset();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<Vec3> positions = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            positions.add(origin.add(
                    (random.nextDouble() * 2.0 - 1.0) * offset,
                    0.0,
                    (random.nextDouble() * 2.0 - 1.0) * offset
            ));
        }
        return positions;
    }

    /**
     * Queues the series for spawning; each bot gets its skin asynchronously after it appears.
     * The queue spreads the group over several ticks so the server stays responsive.
     */
    private static void spawnBotSeries(CommandSourceStack source, List<Vec3> positions, Vec2 rotation,
                                       List<String> names) {
        int total = names.size();
        AtomicInteger spawned = new AtomicInteger();
        AtomicInteger finished = new AtomicInteger();
        AtomicReference<String> firstError = new AtomicReference<>();

        for (int index = 0; index < total; index++) {
            String name = names.get(index);
            Vec3 position = positions.get(index);

            BotManager.enqueueSpawn(
                    source.getLevel(),
                    position.x, position.y, position.z,
                    rotation.x, rotation.y,
                    name,
                    bot -> {
                        spawned.incrementAndGet();
                        reportSeries(total, spawned, finished, firstError, source);
                    },
                    error -> {
                        firstError.compareAndSet(null, error);
                        reportSeries(total, spawned, finished, firstError, source);
                    }
            );
        }
    }

    private static void reportSeries(int total, AtomicInteger spawned, AtomicInteger finished,
                                     AtomicReference<String> firstError, CommandSourceStack source) {
        if (finished.incrementAndGet() != total) {
            return;
        }

        int result = spawned.get();
        if (result > 0) {
            source.sendSuccess(() -> Component.literal("Spawned " + result
                    + " of " + total + " bot(s)."), true);
        }
        String error = firstError.get();
        if (error != null) {
            source.sendFailure(Component.literal("Spawn failed for " + error));
        }
    }

    private static int settings(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        CbotsSettings settings = CbotsSettings.get();
        source.sendSuccess(() -> Component.literal("CBots settings:"), false);
        source.sendSuccess(() -> Component.literal("  locator-bar = "
                + settings.isLocatorBar()), false);
        source.sendSuccess(() -> Component.literal("  load-skins = "
                + settings.isLoadSkins()), false);
        source.sendSuccess(() -> Component.literal("  bot-collision = "
                + settings.isBotCollision()), false);
        source.sendSuccess(() -> Component.literal("  spawns-per-tick = "
                + settings.getSpawnsPerTick()), false);
        source.sendSuccess(() -> Component.literal("  mass-spawn-offset = "
                + settings.getMassSpawnOffset()), false);
        source.sendSuccess(() -> Component.literal("  use-release-ticks = "
                + settings.getUseReleaseTicks()), false);
        return 1;
    }

    private static int showSetting(CommandContext<CommandSourceStack> context, String name, String value) {
        context.getSource().sendSuccess(() -> Component.literal(name + " = " + value), false);
        return 1;
    }

    private static int setLocatorBar(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Boolean value = parseBoolean(StringArgumentType.getString(context, "value"));
        if (value == null) {
            source.sendFailure(Component.literal("Value must be true/on or false/off."));
            return 0;
        }

        CbotsSettings.get().setLocatorBar(value);
        BotManager.applyLocatorBarSetting();
        source.sendSuccess(() -> Component.literal("locator-bar = " + value), true);
        return 1;
    }

    private static int setLoadSkins(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Boolean value = parseBoolean(StringArgumentType.getString(context, "value"));
        if (value == null) {
            source.sendFailure(Component.literal("Value must be true/on or false/off."));
            return 0;
        }

        CbotsSettings.get().setLoadSkins(value);
        if (value) {
            BotManager.loadMissingSkins();
        }
        source.sendSuccess(() -> Component.literal("load-skins = " + value), true);
        return 1;
    }

    private static int setBotCollision(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Boolean value = parseBoolean(StringArgumentType.getString(context, "value"));
        if (value == null) {
            source.sendFailure(Component.literal("Value must be true/on or false/off."));
            return 0;
        }

        CbotsSettings.get().setBotCollision(value);
        source.sendSuccess(() -> Component.literal("bot-collision = " + value), true);
        return 1;
    }

    private static int setSpawnsPerTick(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int value = IntegerArgumentType.getInteger(context, "value");
        CbotsSettings.get().setSpawnsPerTick(value);
        source.sendSuccess(() -> Component.literal("spawns-per-tick = "
                + CbotsSettings.get().getSpawnsPerTick()), true);
        return 1;
    }

    private static int setMassSpawnOffset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        float value = FloatArgumentType.getFloat(context, "value");
        CbotsSettings.get().setMassSpawnOffset(value);
        source.sendSuccess(() -> Component.literal("mass-spawn-offset = "
                + CbotsSettings.get().getMassSpawnOffset()), true);
        return 1;
    }

    private static int setUseReleaseTicks(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int value = IntegerArgumentType.getInteger(context, "value");
        CbotsSettings.get().setUseReleaseTicks(value);
        source.sendSuccess(() -> Component.literal("use-release-ticks = "
                + CbotsSettings.get().getUseReleaseTicks()), true);
        return 1;
    }

    private static Boolean parseBoolean(String raw) {
        if (raw.equalsIgnoreCase("true") || raw.equalsIgnoreCase("on")) {
            return Boolean.TRUE;
        }
        if (raw.equalsIgnoreCase("false") || raw.equalsIgnoreCase("off")) {
            return Boolean.FALSE;
        }
        return null;
    }

    private static int remove(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            BotManager.remove(bot);
        }

        source.sendSuccess(() -> Component.literal("Removed " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int setAttack(CommandContext<CommandSourceStack> context, BotTarget target,
                                 ActionMode mode, float seconds) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        float interval = seconds < 0.0F ? 0.0F : seconds;

        for (CbotPlayer bot : bots) {
            bot.setAttackMode(mode, interval);
        }

        source.sendSuccess(() -> Component.literal("Applied attack mode "
                + mode.name().toLowerCase(Locale.ROOT) + " to " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int smash(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        int successes = 0;

        for (CbotPlayer bot : bots) {
            if (bot.trySmashAttack()) {
                successes++;
            }
        }

        if (successes == 0) {
            source.sendFailure(Component.literal("Smash failed: hold a mace, wait for its charge, and look at a target in range."));
            return 0;
        }

        int finalSuccesses = successes;
        source.sendSuccess(() -> Component.literal(finalSuccesses + " bot(s) performed a mace smash."), true);
        return successes;
    }

    private static int setUse(CommandContext<CommandSourceStack> context, BotTarget target,
                              ActionMode mode, float seconds) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        float interval = seconds < 0.0F ? 0.0F : seconds;

        for (CbotPlayer bot : bots) {
            bot.setUseMode(mode, interval);
        }

        source.sendSuccess(() -> Component.literal("Applied use mode "
                + mode.name().toLowerCase(Locale.ROOT) + " to " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int walk(CommandContext<CommandSourceStack> context, BotTarget target,
                            WalkDirection direction, Integer ticks) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        int duration = ticks == null ? -1 : ticks;

        for (CbotPlayer bot : bots) {
            bot.walk(direction, duration);
        }

        source.sendSuccess(() -> Component.literal("Bot(s) walking "
                + direction.name().toLowerCase(Locale.ROOT)
                + (ticks == null ? " until stopped." : " for " + ticks + " ticks.")
                + " (" + bots.size() + ")"), true);
        return bots.size();
    }

    private static int sprint(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        String raw = StringArgumentType.getString(context, "value");

        boolean enabled;
        if (raw.equalsIgnoreCase("true") || raw.equalsIgnoreCase("on")) {
            enabled = true;
        } else if (raw.equalsIgnoreCase("false") || raw.equalsIgnoreCase("off")) {
            enabled = false;
        } else {
            source.sendFailure(Component.literal("Sprint value must be true/on or false/off."));
            return 0;
        }

        for (CbotPlayer bot : bots) {
            bot.setSprint(enabled);
        }

        source.sendSuccess(() -> Component.literal("Sprint " + (enabled ? "enabled" : "disabled")
                + " for " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int walkStop(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            bot.stopWalking();
        }

        source.sendSuccess(() -> Component.literal("Stopped walking " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int jump(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            bot.jump();
        }

        source.sendSuccess(() -> Component.literal(bots.size() + " bot(s) jumped."), true);
        return bots.size();
    }

    private static int info(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            CbotPlayer current = bot;
            source.sendSuccess(() -> Component.literal(
                    "Bot " + current.getBotName()
                            + " using=" + current.isUsingItem()
                            + " useItem=" + current.getUseItem()
                            + " remaining=" + current.getUseItemRemainingTicks()
                            + " sprinting=" + current.isSprinting()
                            + " speed=" + current.getKnownSpeed()
                            + " motion=" + current.getDeltaMovement()
                            + " onGround=" + current.onGround()
                            + " fall=" + current.fallDistance
            ), false);
        }

        return bots.size();
    }

    private static int rotate(CommandContext<CommandSourceStack> context, BotTarget target, float yaw, float pitch)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            bot.rotate(yaw, Float.isNaN(pitch) ? bot.getXRot() : pitch);
        }

        source.sendSuccess(() -> Component.literal("Rotated " + bots.size() + " bot(s) to yaw " + yaw + "."), true);
        return bots.size();
    }

    private static int slot(CommandContext<CommandSourceStack> context, BotTarget target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        int slot = IntegerArgumentType.getInteger(context, "slot");

        for (CbotPlayer bot : bots) {
            bot.selectSlot(slot);
        }

        source.sendSuccess(() -> Component.literal("Selected hotbar slot " + slot
                + " for " + bots.size() + " bot(s)."), true);
        return bots.size();
    }

    private static int drop(CommandContext<CommandSourceStack> context, BotTarget target, boolean wholeStack)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            bot.dropItem(wholeStack);
        }

        source.sendSuccess(() -> Component.literal("Made " + bots.size() + " bot(s) drop "
                + (wholeStack ? "their whole stack." : "one item.")), true);
        return bots.size();
    }
}

