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

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final Map<String, Property> CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILURES = new ConcurrentHashMap<>();

    /** Used by {@link #prefetch(Collection)} so a large batch does not do its HTTP calls serially. */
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
     * Resolves several names in parallel. Used before spawning a numbered series so the whole
     * batch waits for roughly one lookup instead of one lookup per bot.
     */
    public static void prefetch(Collection<String> names) {
        List<CompletableFuture<Void>> lookups = new ArrayList<>();

        for (String name : names) {
            String key = key(name);
            if (CACHE.containsKey(key) || isRecentlyFailed(key)) {
                continue;
            }
            lookups.add(CompletableFuture.runAsync(() -> store(key, fetch(name)), EXECUTOR));
        }

        if (!lookups.isEmpty()) {
            CompletableFuture.allOf(lookups.toArray(new CompletableFuture<?>[0])).join();
        }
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

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            return null;
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
