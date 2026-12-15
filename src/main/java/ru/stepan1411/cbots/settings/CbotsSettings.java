package ru.stepan1411.cbots.settings;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

    private static final String FILE_NAME = "cbots-settings.json";
    private static volatile CbotsSettings instance;
    private static volatile MinecraftServer activeServer;

    private boolean locatorBar;
    private boolean loadSkins = true;
    private int spawnsPerTick = DEFAULT_SPAWNS_PER_TICK;
    private double massSpawnOffset = DEFAULT_MASS_SPAWN_OFFSET;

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
        Cbots.LOGGER.info("CBots settings loaded from {}: locatorBar={}, loadSkins={}, "
                        + "spawnsPerTick={}, massSpawnOffset={}",
                path(server), settings.locatorBar, settings.loadSkins,
                settings.spawnsPerTick, settings.massSpawnOffset);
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

    private static double validOffset(double value) {
        return Double.isFinite(value) && value >= 0.0D ? value : DEFAULT_MASS_SPAWN_OFFSET;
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
            if (json.has("spawnsPerTick")) {
                settings.spawnsPerTick = Math.max(1, json.get("spawnsPerTick").getAsInt());
            }
            if (json.has("massSpawnOffset")) {
                settings.massSpawnOffset = validOffset(json.get("massSpawnOffset").getAsDouble());
            }
        } catch (Exception exception) {
            Cbots.LOGGER.warn("Failed to read CBots settings from {}; using defaults: {}",
                    path, exception.getMessage());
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
        json.addProperty("spawnsPerTick", spawnsPerTick);
        json.addProperty("massSpawnOffset", massSpawnOffset);

        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write(json.toString());
                writer.write(System.lineSeparator());
            }
        } catch (IOException exception) {
            Cbots.LOGGER.warn("Failed to save CBots settings to {}: {}", path, exception.getMessage());
        }
    }
}
