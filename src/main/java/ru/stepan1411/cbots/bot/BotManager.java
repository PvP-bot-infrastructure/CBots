package ru.stepan1411.cbots.bot;

import com.google.common.collect.LinkedHashMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.mixin.PlayerAccessor;
import ru.stepan1411.cbots.settings.CbotsSettings;
import ru.stepan1411.cbots.stats.StatsReporter;

/**
 * Owns every fake player on the server.
 */
public final class BotManager {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Map<String, CbotPlayer> BOTS = new HashMap<>();

    /**
     * Adding hundreds of players in a single tick stalls the server (and can trigger the
     * watchdog), so queued spawns are spread over ticks. The limit is configurable through
     * {@code /cbot settings spawns-per-tick}.
     */
    private static final Deque<Runnable> SPAWN_QUEUE = new ArrayDeque<>();
    private static final Map<CbotPlayer, ServerLevel> WAYPOINT_LEVELS = new IdentityHashMap<>();

    private BotManager() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(BotManager::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            BOTS.clear();
            SPAWN_QUEUE.clear();
            WAYPOINT_LEVELS.clear();
        });
    }

    /**
     * Queues a bot spawn instead of adding it immediately. At most
     * {@code spawnsPerTick} queued bots are placed per server tick, so large groups do not freeze
     * the server.
     */
    public static void enqueueSpawn(ServerLevel level, double x, double y, double z,
                                    float yaw, float pitch, String name,
                                    Consumer<CbotPlayer> onSpawn, Consumer<String> onFailure) {
        SPAWN_QUEUE.addLast(() -> {
            CbotPlayer bot;
            try {
                bot = spawn(level, x, y, z, yaw, pitch, name);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                if (onFailure != null) {
                    onFailure.accept(name + ": " + exception.getMessage());
                }
                return;
            } catch (RuntimeException exception) {
                Cbots.LOGGER.error("Failed to spawn bot {}", name, exception);
                if (onFailure != null) {
                    onFailure.accept(name + ": " + exception);
                }
                return;
            }
            if (onSpawn != null) {
                try {
                    onSpawn.accept(bot);
                } catch (RuntimeException exception) {
                    Cbots.LOGGER.error("Spawn callback failed for {}", name, exception);
                }
            }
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

        // The profile needs a mutable property map so a skin that arrives later can be added
        // without recreating the player. Cached skins are applied immediately; uncached ones are
        // fetched in the background and applied when ready.
        GameProfile baseProfile = UUIDUtil.createOfflineProfile(name);
        boolean loadSkins = CbotsSettings.get().isLoadSkins();
        Property skin = loadSkins ? SkinFetcher.resolveCached(name) : null;
        var properties = LinkedHashMultimap.<String, Property>create();
        if (skin != null) {
            properties.put("textures", skin);
        }
        GameProfile profile = new GameProfile(baseProfile.id(), baseProfile.name(), new PropertyMap(properties));

        CbotPlayer bot = new CbotPlayer(server, level, profile);
        boolean restored;
        try {
            try (ProblemReporter.ScopedCollector collector =
                         new ProblemReporter.ScopedCollector(bot.problemPath(), Cbots.LOGGER)) {
                Optional<ValueInput> saved = server.getPlayerList()
                        .loadPlayerData(new NameAndId(profile.id(), profile.name()))
                        .map(tag -> TagValueInput.create(collector, server.registryAccess(), tag));
                restored = saved.isPresent();
                saved.ifPresent(bot::load);
                if (restored && (bot.getHealth() <= 0.0F || bot.deathTime > 0)) {
                    // A dead bot is saved with Health=0/DeathTime>0; revive it instead of
                    // spawning an entity that immediately dies again and disconnects.
                    bot.setHealth(bot.getMaxHealth());
                    bot.getFoodData().setFoodLevel(20);
                    bot.getFoodData().setSaturation(5.0F);
                    bot.deathTime = 0;
                    bot.hurtTime = 0;
                    bot.hurtDuration = 0;
                    bot.fallDistance = 0.0F;
                }
                bot.absSnapTo(x, y, z, yaw, pitch);

                // Bots have no client of their own. They only transmit waypoints, never receive them,
                // so the waypoint manager stays linear even with hundreds of bots.
                applyWaypoints(bot);

                server.getPlayerList().placeNewPlayer(
                        new FakeConnection(),
                        bot,
                        CommonListenerCookie.createInitial(profile, false)
                );
                saved.ifPresent(valueInput -> {
                    bot.loadAndSpawnEnderPearls(valueInput);
                    bot.loadAndSpawnParentVehicle(valueInput);
                });
            }

            if (!restored) {
                // Force a clean survival bot regardless of the server's default game mode.
                bot.setGameMode(GameType.SURVIVAL);
                bot.setPermanentlyInvulnerable(false);
                bot.getAbilities().invulnerable = false;
                bot.getAbilities().flying = false;
                bot.setHealth(bot.getMaxHealth());
                bot.getFoodData().setFoodLevel(20);
                bot.getFoodData().setSaturation(5.0F);
                bot.getInventory().clearContent();
            }

            BOTS.put(key, bot);
            Cbots.LOGGER.info("Spawned bot {} at ({}, {}, {}) with skin={} restored={}",
                    name, x, y, z, skin != null, restored);
            StatsReporter.requestHeartbeat();

            if (loadSkins && skin == null) {
                loadSkinAsync(bot, name);
            }
            return bot;
        } catch (RuntimeException | Error exception) {
            BOTS.remove(key, bot);
            WAYPOINT_LEVELS.remove(bot);
            if (server.getPlayerList().getPlayer(bot.getUUID()) == bot) {
                try {
                    server.getPlayerList().remove(bot);
                } catch (RuntimeException ignored) {
                    // Best-effort cleanup of a partially spawned bot.
                }
            }
            throw exception;
        }
    }

    /** Loads the skin off the server thread and applies it to the already spawned bot. */
    private static void loadSkinAsync(CbotPlayer bot, String name) {
        MinecraftServer server = bot.level().getServer();
        SkinFetcher.resolveAsync(name).thenAccept(skin -> {
            if (skin == null) {
                return;
            }
            try {
                server.execute(() -> applySkin(bot, skin));
            } catch (RuntimeException ignored) {
                // Server is shutting down.
            }
        });
    }

    private static void applySkin(CbotPlayer bot, Property skin) {
        String key = bot.getBotName().toLowerCase(Locale.ROOT);
        if (BOTS.get(key) != bot) {
            return;
        }

        GameProfile current = bot.getGameProfile();
        var properties = LinkedHashMultimap.<String, Property>create();
        properties.put("textures", skin);
        GameProfile updated = new GameProfile(current.id(), current.name(), new PropertyMap(properties));
        ((PlayerAccessor) (Object) bot).cbots$setGameProfile(updated);

        // Re-sending player info (remove + add) rebuilds the client's tab-list profile. Recreating
        // the entity is also required, because a vanilla client caches the first PlayerInfo on the
        // entity and never refreshes its skin from a tab-list update alone.
        MinecraftServer server = bot.level().getServer();
        var playerList = server.getPlayerList();
        playerList.broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(bot.getUUID())));
        playerList.broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(bot)));
        resendEntity(bot);
    }

    private static void resendEntity(CbotPlayer bot) {
        var chunkSource = bot.level().getChunkSource();

        chunkSource.sendToTrackingPlayers(bot, new ClientboundRemoveEntitiesPacket(bot.getId()));
        chunkSource.sendToTrackingPlayers(bot, new ClientboundAddEntityPacket(
                bot.getId(),
                bot.getUUID(),
                bot.getX(), bot.getY(), bot.getZ(),
                bot.getXRot(), bot.getYRot(),
                bot.getType(),
                0,
                bot.getDeltaMovement(),
                bot.getYHeadRot()
        ));

        List<SynchedEntityData.DataValue<?>> data = bot.getEntityData().getNonDefaultValues();
        if (data != null && !data.isEmpty()) {
            chunkSource.sendToTrackingPlayers(bot, new ClientboundSetEntityDataPacket(bot.getId(), data));
        }

        var attributes = bot.getAttributes().getSyncableAttributes();
        if (!attributes.isEmpty()) {
            chunkSource.sendToTrackingPlayers(bot, new ClientboundUpdateAttributesPacket(bot.getId(), attributes));
        }

        List<Pair<EquipmentSlot, ItemStack>> equipment = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = bot.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipment.add(Pair.of(slot, stack.copy()));
            }
        }
        if (!equipment.isEmpty()) {
            chunkSource.sendToTrackingPlayers(bot, new ClientboundSetEquipmentPacket(bot.getId(), equipment));
        }
    }

    /** Starts loading missing skins for all existing bots, e.g. after enabling the setting. */
    public static void loadMissingSkins() {
        if (!CbotsSettings.get().isLoadSkins()) {
            return;
        }
        for (CbotPlayer bot : BOTS.values()) {
            if (!bot.getGameProfile().properties().containsKey("textures")) {
                loadSkinAsync(bot, bot.getBotName());
            }
        }
    }

    /**
     * Applies the current locator bar setting to every existing bot immediately. Bots always
     * transmit waypoints (when the setting is on) but never receive them; when disabled they are
     * removed from the waypoint manager entirely.
     */
    public static void applyLocatorBarSetting() {
        for (CbotPlayer bot : BOTS.values()) {
            applyWaypoints(bot);
        }
    }

    private static void applyWaypoints(CbotPlayer bot) {
        boolean enabled = CbotsSettings.get().isLocatorBar();
        setWaypointRange(bot, Attributes.WAYPOINT_TRANSMIT_RANGE, enabled);
        // A bot has no client, so it never needs to receive locator-bar waypoints. Keeping
        // receive range at zero removes the bot from the manager's players set, which is what
        // used to make waypoint handling quadratic.
        setWaypointRange(bot, Attributes.WAYPOINT_RECEIVE_RANGE, false);
    }

    private static void setWaypointRange(CbotPlayer bot, Holder<Attribute> attribute, boolean enabled) {
        AttributeInstance instance = bot.getAttribute(attribute);
        if (instance != null) {
            // The attribute registry default is 0; players get their real range from the
            // player attribute supplier (6.0E7), which is what a fake player has to mirror.
            double range = enabled
                    ? DefaultAttributes.getSupplier(EntityTypes.PLAYER).getBaseValue(attribute)
                    : 0.0D;
            instance.setBaseValue(range);
        }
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
        processSpawnQueue();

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

        updateWaypointTracking();
    }

    /**
     * Bots act as waypoint transmitters only: real players see them on the locator bar, but bots
     * are never receivers. This keeps the waypoint manager linear in the number of bots instead of
     * quadratic. Bots are added/removed here explicitly because vanilla only tracks players that
     * receive waypoints.
     */
    private static void updateWaypointTracking() {
        boolean enabled = CbotsSettings.get().isLocatorBar();
        for (CbotPlayer bot : BOTS.values()) {
            ServerLevel currentLevel = bot.level();
            ServerLevel trackedLevel = WAYPOINT_LEVELS.get(bot);
            if (trackedLevel != null && trackedLevel != currentLevel) {
                trackedLevel.getWaypointManager().removePlayer(bot);
                WAYPOINT_LEVELS.remove(bot);
            }

            var manager = currentLevel.getWaypointManager();
            boolean tracked = manager.transmitters().contains(bot);
            if (enabled && !tracked && bot.isTransmittingWaypoint()) {
                manager.trackWaypoint(bot);
                WAYPOINT_LEVELS.put(bot, currentLevel);
            } else if (!enabled && tracked) {
                manager.untrackWaypoint(bot);
                WAYPOINT_LEVELS.remove(bot);
            } else if (tracked) {
                WAYPOINT_LEVELS.put(bot, currentLevel);
            }
        }
    }

    private static void processSpawnQueue() {
        int limit = CbotsSettings.get().getSpawnsPerTick();
        for (int index = 0; index < limit && !SPAWN_QUEUE.isEmpty(); index++) {
            SPAWN_QUEUE.pollFirst().run();
        }
    }

    private static void disconnect(CbotPlayer bot, String reason) {
        String key = bot.getBotName().toLowerCase(Locale.ROOT);
        ServerLevel trackedLevel = WAYPOINT_LEVELS.remove(bot);
        ServerLevel currentLevel = bot.level();
        if (trackedLevel != null && trackedLevel != currentLevel) {
            trackedLevel.getWaypointManager().removePlayer(bot);
        }
        currentLevel.getWaypointManager().removePlayer(bot);
        BOTS.remove(key, bot);
        StatsReporter.requestHeartbeat();

        MinecraftServer server = currentLevel.getServer();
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
