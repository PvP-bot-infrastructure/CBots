package ru.stepan1411.cbots.bot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ru.stepan1411.cbots.Cbots;

/**
 * Looks up the Mojang skin of the account with the same name as the bot.
 * <p>
 * Lookups run on a background executor and never on the server thread. Successful results are
 * cached; failed lookups are retried on the next spawn.
 */
public final class SkinFetcher {

    private static final String PROFILE_URL = "https://api.mojang.com/users/profiles/minecraft/";
    private static final String SESSION_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";
    private static final String TEXTURES = "textures";

    private static final Map<String, Property> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, CompletableFuture<Property>> PENDING = new ConcurrentHashMap<>();

    /** Used for background lookups; never do HTTP on the server thread. */
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(8, runnable -> {
        Thread thread = new Thread(runnable, "cbots-skin-fetcher");
        thread.setDaemon(true);
        return thread;
    });

    private SkinFetcher() {
    }

    /**
     * Returns the skin of the Minecraft account with this name, or {@code null} when the name is
     * not a real account, the server is offline, or the request failed.
     */
    public static Property resolve(String name) {
        String key = key(name);

        Property cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        Property fetched = fetch(name);
        store(key, fetched);
        return fetched;
    }

    /**
     * Returns the cached skin of the Minecraft account with this name, or {@code null} when the
     * name has not been looked up yet. Never performs network I/O, so it is safe on the server
     * thread.
     */
    public static Property resolveCached(String name) {
        return CACHE.get(key(name));
    }

    /**
     * Starts a lookup off the server thread. The returned future completes with the skin or with
     * {@code null} when the name is not a real account or the request failed. The result is cached,
     * so the subsequent synchronous {@link #resolve(String)} is instant.
     */
    public static CompletableFuture<Property> resolveAsync(String name) {
        String key = key(name);

        Property cached = CACHE.get(key);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }

        CompletableFuture<Property> created = new CompletableFuture<>();
        CompletableFuture<Property> existing = PENDING.putIfAbsent(key, created);
        if (existing != null) {
            return existing;
        }
        try {
            EXECUTOR.execute(() -> {
                try {
                    Property fetched = fetch(name);
                    store(key, fetched);
                    created.complete(fetched);
                } catch (Throwable throwable) {
                    created.completeExceptionally(throwable);
                } finally {
                    PENDING.remove(key, created);
                }
            });
        } catch (RuntimeException exception) {
            PENDING.remove(key, created);
            created.completeExceptionally(exception);
        }
        return created;
    }

    /** Resolves several names in parallel without blocking the caller. */
    public static CompletableFuture<Void> prefetchAsync(Collection<String> names) {
        List<CompletableFuture<Property>> lookups = new ArrayList<>();
        for (String name : names) {
            lookups.add(resolveAsync(name));
        }
        return CompletableFuture.allOf(lookups.toArray(new CompletableFuture<?>[0]));
    }

    private static void store(String key, Property skin) {
        if (skin != null) {
            CACHE.put(key, skin);
        }
    }

    private static Property fetch(String name) {
        try {
            String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8);
            JsonObject profile = getJson(PROFILE_URL + encodedName);
            if (profile == null || !profile.has("id")) {
                return null;
            }

            JsonObject session = getJson(SESSION_URL + profile.get("id").getAsString() + "?unsigned=false");
            if (session == null || !session.has("properties")) {
                return null;
            }

            JsonArray properties = session.getAsJsonArray("properties");
            for (JsonElement element : properties) {
                JsonObject property = element.getAsJsonObject();
                if (property.has("name") && TEXTURES.equals(property.get("name").getAsString())) {
                    String value = property.get("value").getAsString();
                    String signature = property.has("signature") ? property.get("signature").getAsString() : null;
                    return new Property(TEXTURES, value, signature);
                }
            }
        } catch (Exception exception) {
            Cbots.LOGGER.warn("Skin lookup failed for {}: {}", name, exception.getMessage());
        }
        return null;
    }

    private static final int MAX_ATTEMPTS = 3;

    private static JsonObject getJson(String url) throws Exception {
        IOException lastError = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            // A fresh connection avoids the JDK client keep-alive hang with Mojang's endpoints.
            connection.setRequestProperty("Connection", "close");
            try {
                int status = connection.getResponseCode();
                if (status == 200) {
                    try (Reader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                        return JsonParser.parseReader(reader).getAsJsonObject();
                    }
                }
                if (status != 429 && status < 500) {
                    // Not found / invalid name: retrying will not help.
                    return null;
                }
                lastError = new IOException("HTTP " + status);
            } catch (IOException exception) {
                lastError = exception;
            } finally {
                connection.disconnect();
            }

            if (attempt < MAX_ATTEMPTS) {
                Thread.sleep(250L * attempt);
            }
        }
        throw lastError != null ? lastError : new IOException("request failed");
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
