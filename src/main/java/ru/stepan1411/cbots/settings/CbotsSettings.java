package ru.stepan1411.cbots.settings;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import ru.stepan1411.cbots.Cbots;

/**
 * Persistent mod settings, stored per world in {@code <world>/cbots-settings.json}.
 * <p>
 * The file is created with defaults on first start of a world. Values are changed with
 * {@code /cbot settings} and written back immediately, so every world keeps its own settings.
 */
public final class CbotsSettings {

    public static final int DEFAULT_SPAWNS_PER_TICK = 10;
    public static final double DEFAULT_MASS_SPAWN_OFFSET = 0.1D;
    public static final double MAX_MASS_SPAWN_OFFSET = 10.0D;
    public static final int DEFAULT_USE_RELEASE_TICKS = 60;
    public static final int MAX_USE_RELEASE_TICKS = 72000;

    private static final String FILE_NAME = "cbots-settings.json";
    private static volatile CbotsSettings instance;
    private static volatile MinecraftServer activeServer;

    private boolean locatorBar;
    private boolean loadSkins = true;
    private boolean botCollision = true;
    private int spawnsPerTick = DEFAULT_SPAWNS_PER_TICK;
    private double massSpawnOffset = DEFAULT_MASS_SPAWN_OFFSET;
    private int useReleaseTicks = DEFAULT_USE_RELEASE_TICKS;

    private CbotsSettings() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(CbotsSettings::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> onServerStopped());
    }

    private static void onServerStarted(MinecraftServer server) {
        activeServer = server;
        CbotsSettings settings = load(path(server));
        instance = settings;
        Cbots.LOGGER.info("CBots settings loaded from {}: locatorBar={}, loadSkins={}, botCollision={}, "
                        + "spawnsPerTick={}, massSpawnOffset={}, useReleaseTicks={}",
                path(server), settings.locatorBar, settings.loadSkins, settings.botCollision,
                settings.spawnsPerTick, settings.massSpawnOffset, settings.useReleaseTicks);
    }

    private static void onServerStopped() {
        instance = null;
        activeServer = null;
    }

    public static CbotsSettings get() {
        CbotsSettings current = instance;
        if (current != null) {
            return current;
        }
        synchronized (CbotsSettings.class) {
            if (instance == null) {
                instance = new CbotsSettings();
            }
            return instance;
        }
    }

    public boolean isLocatorBar() {
        return locatorBar;
    }

    public void setLocatorBar(boolean locatorBar) {
        this.locatorBar = locatorBar;
        save();
    }

    public boolean isLoadSkins() {
        return loadSkins;
    }

    public void setLoadSkins(boolean loadSkins) {
        this.loadSkins = loadSkins;
        save();
    }

    public boolean isBotCollision() {
        return botCollision;
    }

    public void setBotCollision(boolean botCollision) {
        this.botCollision = botCollision;
        save();
    }

    public int getSpawnsPerTick() {
        return spawnsPerTick;
    }

    public void setSpawnsPerTick(int spawnsPerTick) {
        this.spawnsPerTick = Math.max(1, spawnsPerTick);
        save();
    }

    public double getMassSpawnOffset() {
        return massSpawnOffset;
    }

    public void setMassSpawnOffset(double massSpawnOffset) {
        this.massSpawnOffset = validOffset(massSpawnOffset);
        save();
    }

    public int getUseReleaseTicks() {
        return useReleaseTicks;
    }

    public void setUseReleaseTicks(int useReleaseTicks) {
        this.useReleaseTicks = clampUseReleaseTicks(useReleaseTicks);
        save();
    }

    private static double validOffset(double value) {
        return Double.isFinite(value) && value >= 0.0D
                ? Math.min(value, MAX_MASS_SPAWN_OFFSET)
                : DEFAULT_MASS_SPAWN_OFFSET;
    }

    private static int clampUseReleaseTicks(int value) {
        return Math.max(0, Math.min(value, MAX_USE_RELEASE_TICKS));
    }

    private static Path path(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);
    }

    private static Path path() {
        MinecraftServer server = activeServer;
        return server == null ? null : path(server);
    }

    private static CbotsSettings load(Path path) {
        CbotsSettings settings = new CbotsSettings();
        if (!Files.exists(path)) {
            settings.save();
            return settings;
        }

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("locatorBar")) {
                settings.locatorBar = json.get("locatorBar").getAsBoolean();
            }
            if (json.has("loadSkins")) {
                settings.loadSkins = json.get("loadSkins").getAsBoolean();
            }
            if (json.has("botCollision")) {
                settings.botCollision = json.get("botCollision").getAsBoolean();
            }
            if (json.has("spawnsPerTick")) {
                settings.spawnsPerTick = Math.max(1, json.get("spawnsPerTick").getAsInt());
            }
            if (json.has("massSpawnOffset")) {
                settings.massSpawnOffset = validOffset(json.get("massSpawnOffset").getAsDouble());
            }
            if (json.has("useReleaseTicks")) {
                settings.useReleaseTicks = clampUseReleaseTicks(json.get("useReleaseTicks").getAsInt());
            }
        } catch (Exception exception) {
            Cbots.LOGGER.warn("Failed to read CBots settings from {}; using defaults: {}",
                    path, exception.getMessage());
            settings.save();
        }

        return settings;
    }

    private synchronized void save() {
        Path path = path();
        if (path == null) {
            return;
        }

        JsonObject json = new JsonObject();
        json.addProperty("locatorBar", locatorBar);
        json.addProperty("loadSkins", loadSkins);
        json.addProperty("botCollision", botCollision);
        json.addProperty("spawnsPerTick", spawnsPerTick);
        json.addProperty("massSpawnOffset", massSpawnOffset);
        json.addProperty("useReleaseTicks", useReleaseTicks);

        Path temp = null;
        try {
            Files.createDirectories(path.getParent());
            temp = Files.createTempFile(path.getParent(), FILE_NAME, ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(json.toString());
                writer.write(System.lineSeparator());
            }
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            temp = null;
        } catch (IOException exception) {
            Cbots.LOGGER.warn("Failed to save CBots settings to {}: {}", path, exception.getMessage());
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                    // Best-effort cleanup of the temporary settings file.
                }
            }
        }
    }
}
