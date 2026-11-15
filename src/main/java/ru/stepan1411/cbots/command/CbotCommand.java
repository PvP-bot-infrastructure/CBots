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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.bot.CbotPlayer;
import ru.stepan1411.cbots.bot.SkinFetcher;
import ru.stepan1411.cbots.bot.CbotPlayer.ActionMode;
import ru.stepan1411.cbots.bot.CbotPlayer.WalkDirection;

public final class CbotCommand {

    /**
     * Selectors are registered as literals instead of a custom argument type. A custom type would
     * have to be known by every client (vanilla clients cannot decode it) and would make Fabric
     * registry sync treat {@code minecraft:command_argument_type} as modded, disconnecting vanilla
     * clients during configuration.
     */
    private static final String[] SELECTORS = {"@a", "@p", "@r"};

    private static final DynamicCommandExceptionType NO_BOTS = new DynamicCommandExceptionType(
            selector -> Component.literal("No bots matched " + selector + ".")
    );

    private static final SuggestionProvider<CommandSourceStack> BOT_NAMES = (context, builder) -> {
        for (CbotPlayer bot : BotManager.getBots()) {
            builder.suggest(bot.getBotName());
        }
        return builder.buildFuture();
    };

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
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 100))
                                                .executes(CbotCommand::spawnMany))))
                        .then(withBotTargets(Commands.literal("remove"),
                                (node, target) -> node.executes(context -> remove(context, target))))
                        .then(withBotTargets(Commands.literal("attack"), (node, target) -> {
                            node.then(Commands.literal("once")
                                    .executes(context -> setAttack(context, target, ActionMode.ONCE, null)));
                            node.then(Commands.literal("interval")
                                    .executes(context -> setAttack(context, target, ActionMode.INTERVAL, 1.0F))
                                    .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.05F, 3600.0F))
                                            .executes(context -> setAttack(context, target, ActionMode.INTERVAL,
                                                    FloatArgumentType.getFloat(context, "seconds")))));
                            node.then(Commands.literal("constantly")
                                    .executes(context -> setAttack(context, target, ActionMode.CONSTANTLY, null)));
                            node.then(Commands.literal("smash")
                                    .executes(context -> smash(context, target)));
                            node.then(Commands.literal("stop")
                                    .executes(context -> setAttack(context, target, ActionMode.STOP, null)));
                        }))
                        .then(withBotTargets(Commands.literal("use"), (node, target) -> {
                            node.then(Commands.literal("once")
                                    .executes(context -> setUse(context, target, ActionMode.ONCE, null)));
                            node.then(Commands.literal("interval")
                                    .executes(context -> setUse(context, target, ActionMode.INTERVAL, 1.0F))
                                    .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.05F, 3600.0F))
                                            .executes(context -> setUse(context, target, ActionMode.INTERVAL,
                                                    FloatArgumentType.getFloat(context, "seconds")))));
                            node.then(Commands.literal("constantly")
                                    .executes(context -> setUse(context, target, ActionMode.CONSTANTLY, null)));
                            node.then(Commands.literal("stop")
                                    .executes(context -> setUse(context, target, ActionMode.STOP, null)));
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
                                                FloatArgumentType.getFloat(context, "yaw"), null))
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
        Vec3 position = source.getPosition();
        Vec2 rotation = source.getRotation();
        MinecraftServer server = source.getServer();

        // The Mojang lookup runs on a background thread. The server thread only adds the bot
        // after the skin is cached, so spawning never freezes the tick loop.
        SkinFetcher.resolveAsync(name).thenRun(() ->
                executeOnServer(server, () -> spawnBot(source, position, rotation, name)));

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
        MinecraftServer server = source.getServer();

        List<String> names = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            names.add(prefix + index);
        }

        source.sendSuccess(() -> Component.literal("Spawning " + count + " bot(s)..."), false);

        // All skins are fetched in parallel in the background, then the whole series is spawned
        // in one server-thread task from the cache.
        SkinFetcher.prefetchAsync(names).thenRun(() ->
                executeOnServer(server, () -> spawnBotSeries(source, position, rotation, names)));

        return count;
    }

    private static void spawnBotSeries(CommandSourceStack source, Vec3 position, Vec2 rotation,
                                       List<String> names) {
        int spawned = 0;
        String firstError = null;

        for (String name : names) {
            try {
                BotManager.spawn(
                        source.getLevel(),
                        position.x, position.y, position.z,
                        rotation.x, rotation.y,
                        name
                );
                spawned++;
            } catch (IllegalArgumentException | IllegalStateException exception) {
                if (firstError == null) {
                    firstError = name + ": " + exception.getMessage();
                }
            } catch (RuntimeException exception) {
                Cbots.LOGGER.error("Failed to spawn bot {}", name, exception);
                if (firstError == null) {
                    firstError = name + ": " + exception;
                }
            }
        }

        int result = spawned;
        if (spawned > 0) {
            source.sendSuccess(() -> Component.literal("Spawned " + result + " of " + names.size()
                    + " bot(s)."), true);
        }
        if (firstError != null) {
            String error = firstError;
            source.sendFailure(Component.literal("Spawn failed for " + error));
        }
    }

    private static void executeOnServer(MinecraftServer server, Runnable task) {
        try {
            server.execute(task);
        } catch (RuntimeException ignored) {
            // The server is shutting down.
        }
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
                                 ActionMode mode, Float seconds) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        float interval = seconds == null ? 0.0F : seconds;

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
                              ActionMode mode, Float seconds) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);
        float interval = seconds == null ? 0.0F : seconds;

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

    private static int rotate(CommandContext<CommandSourceStack> context, BotTarget target, float yaw, Float pitch)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        List<CbotPlayer> bots = target.resolve(context);

        for (CbotPlayer bot : bots) {
            bot.rotate(yaw, pitch == null ? bot.getXRot() : pitch);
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
