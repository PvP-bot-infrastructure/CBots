package ru.stepan1411.cbots.stats;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import ru.stepan1411.cbots.Cbots;
import ru.stepan1411.cbots.bot.BotManager;
import ru.stepan1411.cbots.bot.CbotPlayer;

/**
 * Sends anonymous heartbeats to the CBots stats backend.
 * <p>
 * Only the following values are sent: an installation-specific random id, server type
 * (dedicated/singleplayer), real player count, bot count, max players and an online flag.
 * The server name, address, player names and any other identifying data are never sent.
 * <p>
 * One scheduler thread sends a heartbeat every 30 seconds (the backend expires entries after
 * 60 seconds). The network request itself is asynchronous, so the server thread only reads the
 * counters and builds a tiny JSON string.
 */
public final class StatsReporter {

    private static final String ENDPOINT = "https://stats.stepan1411.site/api/heartbeat";
    private static final String ID_FILE_NAME = "cbots-stats-id.txt";
    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{8,64}");
    private static final long HEARTBEAT_SECONDS = 30L;

    private static final boolean DISABLED = Boolean.getBoolean("cbots.stats.disabled");

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final AtomicBoolean WARNED = new AtomicBoolean();

    private static ScheduledExecutorService scheduler;
    private static String serverId;

    private StatsReporter() {
    }

    public static void init() {
        if (DISABLED) {
            Cbots.LOGGER.info("Anonymous stats disabled by -Dcbots.stats.disabled=true");
            return;
        }
        ServerLifecycleEvents.SERVER_STARTED.register(StatsReporter::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(StatsReporter::onServerStopping);
    }

    private static void onServerStarted(MinecraftServer server) {
        serverId = loadOrCreateId();
        Cbots.LOGGER.info("Anonymous stats enabled (id {}). Disable with -Dcbots.stats.disabled=true", serverId);

        // The first heartbeat is sent from the server thread right away.
        sendHeartbeat(server, true);

        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "cbots-stats");
            thread.setDaemon(true);
            return thread;
        });
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                server.execute(() -> sendHeartbeat(server, true));
            } catch (RejectedExecutionException ignored) {
                // Server is shutting down.
            }
        }, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
    }

    private static void onServerStopping(MinecraftServer server) {
        ScheduledExecutorService current = scheduler;
        scheduler = null;
        if (current != null) {
            current.shutdownNow();
        }
        if (serverId != null) {
            // Fire one blocking "offline" heartbeat so the site removes the server immediately
            // instead of waiting for the 60 second TTL.
            sendHeartbeat(server, false);
        }
    }

    private static void sendHeartbeat(MinecraftServer server, boolean online) {
        if (serverId == null) {
            return;
        }

        int bots = BotManager.getBots().size();
        int players = 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player instanceof CbotPlayer)) {
                players++;
            }
        }

        String body = "{\"id\":\"" + serverId
                + "\",\"type\":\"" + (server.isDedicatedServer() ? "dedicated" : "singleplayer")
                + "\",\"players\":" + players
                + ",\"bots\":" + bots
                + ",\"maxPlayers\":" + server.getPlayerList().getMaxPlayers()
                + ",\"online\":" + online + "}";

        HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .header("User-Agent", "CBots")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        if (!online) {
            try {
                CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
            } catch (IOException e) {
                debug("Anonymous stats offline heartbeat failed: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return;
        }

        CLIENT.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .thenAccept(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        warn("Anonymous stats returned HTTP " + response.statusCode());
                    }
                })
                .exceptionally(error -> {
                    warn("Anonymous stats heartbeat failed: " + error.getMessage());
                    return null;
                });
    }

    private static String loadOrCreateId() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(ID_FILE_NAME);
        try {
            if (Files.isRegularFile(path)) {
                String existing = Files.readString(path, StandardCharsets.UTF_8).trim();
                if (ID_PATTERN.matcher(existing).matches()) {
                    return existing;
                }
            }

            String created = UUID.randomUUID().toString().replace("-", "");
            Files.createDirectories(path.getParent());
            Files.writeString(path, created, StandardCharsets.UTF_8);
            return created;
        } catch (IOException exception) {
            Cbots.LOGGER.warn("Could not read/write the anonymous stats id: {}", exception.getMessage());
            return UUID.randomUUID().toString().replace("-", "");
        }
    }

    private static void warn(String message) {
        if (WARNED.compareAndSet(false, true)) {
            Cbots.LOGGER.warn(message);
        } else {
            Cbots.LOGGER.debug(message);
        }
    }

    private static void debug(String message) {
        Cbots.LOGGER.debug(message);
    }
}