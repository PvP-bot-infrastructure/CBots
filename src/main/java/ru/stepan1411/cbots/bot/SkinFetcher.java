package ru.stepan1411.cbots.bot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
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
 * The skin has to be known <em>before</em> the player-info packet is sent: the client builds its
 * skin lookup once, when it first sees the player, and later profile changes cannot refresh it.
 * That is why {@link #resolve(String)} is synchronous. Results (including failures) are cached,
 * so only the first spawn of a name performs the HTTP requests.
 */
public final class SkinFetcher {

    private static final String PROFILE_URL = "https://api.mojang.com/users/profiles/minecraft/";
    private static final String SESSION_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";
    private static final String TEXTURES = "textures";

    /** A failed lookup is not retried for five minutes, so offline servers do not lag on spawn. */
    private static final long FAILURE_CACHE_MILLIS = 5L * 60L * 1000L;

    /**
     * Created lazily and closed on server shutdown. Leaving a client alive would keep its
     * non-daemon threads running and prevent the server JVM from exiting.
     */
    private static HttpClient client;

    private static synchronized HttpClient client() {
        if (client == null) {
            client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();
        }
        return client;
    }

    /** Releases the HTTP client's threads. A later lookup creates a fresh client. */
    public static synchronized void close() {
        HttpClient current = client;
        client = null;
        if (current != null) {
            current.shutdownNow();
        }
    }

    private static final Map<String, Property> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILURES = new ConcurrentHashMap<>();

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
        if (isRecentlyFailed(key)) {
            return null;
        }

        Property fetched = fetch(name);
        store(key, fetched);
        return fetched;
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
        if (isRecentlyFailed(key)) {
            return CompletableFuture.completedFuture(null);
        }

        return CompletableFuture.supplyAsync(() -> {
            Property fetched = fetch(name);
            store(key, fetched);
            return fetched;
        }, EXECUTOR);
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
            FAILURES.remove(key);
        } else {
            FAILURES.put(key, System.currentTimeMillis());
        }
    }

    private static boolean isRecentlyFailed(String key) {
        Long failedAt = FAILURES.get(key);
        return failedAt != null && System.currentTimeMillis() - failedAt < FAILURE_CACHE_MILLIS;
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

    private static JsonObject getJson(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(2))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            return null;
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
