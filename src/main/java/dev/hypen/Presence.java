package dev.hypen;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;

/** Aynı client'ı kullananları küçük bir sunucu üzerinden bulur. */
public final class Presence {
    private static final Set<UUID> USERS = ConcurrentHashMap.newKeySet();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public static boolean has(UUID id) {
        if (!Modules.on("badge")) return false;
        MinecraftClient c = MinecraftClient.getInstance();
        return USERS.contains(id) || (c.player != null && c.player.getUuid().equals(id));
    }

    public static void sync(MinecraftClient c) {
        if (!Modules.on("badge") || Config.serverUrl.isBlank() || c.getNetworkHandler() == null) return;
        List<String> seen = c.getNetworkHandler().getPlayerList().stream()
                .map(e -> e.getProfile().id().toString()).limit(500).toList();
        String body = new Gson().toJson(Map.of("uuid", c.player.getUuid().toString(), "seen", seen));
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(Config.serverUrl))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
                if (res.statusCode() != 200) return;
                Set<UUID> found = new HashSet<>();
                JsonParser.parseString(res.body()).getAsJsonArray().forEach(x -> found.add(UUID.fromString(x.getAsString())));
                USERS.retainAll(found);
                USERS.addAll(found);
            }).exceptionally(e -> null);
        } catch (IllegalArgumentException e) {
            System.err.println("[Hypen] serverUrl hatalı: " + e.getMessage());
        }
    }
}
