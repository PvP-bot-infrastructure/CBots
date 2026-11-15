package ru.stepan1411.cbots.bot;

import com.google.common.collect.LinkedHashMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.stats.StatsReporter;

/**
 * Owns every fake player on the server.
 */
public final class BotManager {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Map<String, CbotPlayer> BOTS = new HashMap<>();

    private BotManager() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(BotManager::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            BOTS.clear();
            // The HTTP client owns non-daemon threads; without this the server JVM may not exit.
            SkinFetcher.close();
        });
    }

    public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                                   float yaw, float pitch, String name) {
        MinecraftServer server = level.getServer();

        if (!VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Bot name must be 1-16 characters: letters, digits or underscore.");
        }

        String key = name.toLowerCase(Locale.ROOT);
        if (BOTS.containsKey(key)) {
            throw new IllegalStateException("A bot with that name already exists.");
        }
        if (!isNameAvailable(server, name)) {
            throw new IllegalStateException("That name is already in use.");
        }

        GameProfile profile = UUIDUtil.createOfflineProfile(name);

        // The skin must be present in the first player-info packet: clients cache their skin
        // lookup per player and never refresh it afterwards. The profile from createOfflineProfile
        // has an immutable property map, so a new profile with a mutable one is built instead.
        var skin = SkinFetcher.resolve(name);
        if (skin != null) {
            // PropertyMap copies its argument into an immutable multimap, so all properties have
            // to be present before the profile is created.
            var properties = LinkedHashMultimap.<String, Property>create();
            properties.put("textures", skin);
            profile = new GameProfile(profile.id(), profile.name(), new PropertyMap(properties));
        }

        CbotPlayer bot = new CbotPlayer(server, level, profile);
        bot.absSnapTo(x, y, z, yaw, pitch);

        server.getPlayerList().placeNewPlayer(
                new FakeConnection(),
                bot,
                CommonListenerCookie.createInitial(profile, false)
        );

        // Force a clean survival bot regardless of the server's default game mode.
        bot.setGameMode(GameType.SURVIVAL);
        bot.setPermanentlyInvulnerable(false);
        bot.getAbilities().invulnerable = false;
        bot.getAbilities().flying = false;
        bot.setHealth(bot.getMaxHealth());
        bot.getFoodData().setFoodLevel(20);
        bot.getFoodData().setSaturation(5.0F);
        bot.getInventory().clearContent();
        level.getChunkSource().move(bot);

        BOTS.put(key, bot);
        Cbots.LOGGER.info("Spawned bot {} at ({}, {}, {}) with skin={}", name, x, y, z, skin != null);
        StatsReporter.requestHeartbeat();
        return bot;
    }

    public static CbotPlayer getBot(String name) {
        return BOTS.get(name.toLowerCase(Locale.ROOT));
    }

    public static Collection<CbotPlayer> getBots() {
        return List.copyOf(BOTS.values());
    }

    /**
     * Resolves a bot name or a simple selector:
     * <ul>
     *     <li>{@code @a} — all bots in the source level;</li>
     *     <li>{@code @p} — nearest bot in the source level;</li>
     *     <li>{@code @r} — random bot in the source level.</li>
     * </ul>
     * Named bots can be targeted in any dimension.
     */
    public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePos) {
        String key = selector.toLowerCase(Locale.ROOT);

        if (key.equals("@a")) {
            return botsIn(level);
        }
        if (key.equals("@p")) {
            CbotPlayer best = null;
            double bestDistance = Double.MAX_VALUE;
            for (CbotPlayer bot : BOTS.values()) {
                if (bot.level() != level) {
                    continue;
                }
                double distance = bot.distanceToSqr(sourcePos);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = bot;
                }
            }
            return best == null ? List.of() : List.of(best);
        }
        if (key.equals("@r")) {
            List<CbotPlayer> candidates = botsIn(level);
            if (candidates.isEmpty()) {
                return List.of();
            }
            return List.of(candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())));
        }

        CbotPlayer bot = BOTS.get(key);
        return bot == null ? List.of() : List.of(bot);
    }

    private static List<CbotPlayer> botsIn(ServerLevel level) {
        List<CbotPlayer> result = new ArrayList<>();
        for (CbotPlayer bot : BOTS.values()) {
            if (bot.level() == level) {
                result.add(bot);
            }
        }
        return result;
    }

    public static void remove(CbotPlayer bot) {
        disconnect(bot, "Removed");
    }

    public static boolean remove(String name) {
        CbotPlayer bot = BOTS.get(name.toLowerCase(Locale.ROOT));
        if (bot == null) {
            return false;
        }
        disconnect(bot, "Removed");
        return true;
    }

    private static void tick(MinecraftServer server) {
        if (BOTS.isEmpty()) {
            return;
        }

        for (CbotPlayer bot : List.copyOf(BOTS.values())) {
            if (bot.isBotDead()) {
                if (bot.isRemoved() || bot.decrementDeathTicks() <= 0) {
                    disconnect(bot, "Bot died");
                }
                continue;
            }

            if (bot.isRemoved()) {
                disconnect(bot, "Bot unloaded");
            }
        }
    }

    private static void disconnect(CbotPlayer bot, String reason) {
        BOTS.remove(bot.getBotName().toLowerCase(Locale.ROOT), bot);
        StatsReporter.requestHeartbeat();

        MinecraftServer server = bot.level().getServer();
        if (server.getPlayerList().getPlayer(bot.getUUID()) == null) {
            return;
        }

        ServerGamePacketListenerImpl connection = bot.connection;
        if (connection != null) {
            // Full vanilla disconnect path: broadcast "left the game" and remove from the player list.
            connection.onDisconnect(new DisconnectionDetails(Component.literal(reason)));
        } else {
            server.getPlayerList().remove(bot);
        }
    }

    private static boolean isNameAvailable(MinecraftServer server, String name) {
        if (server.getPlayerList().getPlayerByName(name) != null) {
            return false;
        }

        UUID offlineId = UUIDUtil.createOfflinePlayerUUID(name);
        return server.getPlayerList().getPlayer(offlineId) == null;
    }
}
