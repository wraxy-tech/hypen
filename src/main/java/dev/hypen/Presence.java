package dev.hypen;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import net.minecraft.client.MinecraftClient;

/** Hypen sunucusuyla eşitleme: rozet ve kozmetik. Her şey oyun iş parçacığında tutulur. */
public final class Presence {
    public static final String[] COSMETICS = {"cape", "wings", "halo", "trail", "flametrail", "hearts"};
    private static final Map<UUID, Set<String>> USERS = new HashMap<>();
    private static boolean busy;
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private static UUID self() {
        return MinecraftClient.getInstance().getSession().getUuidOrNull();
    }

    public static boolean has(UUID id) {
        return Modules.on("badge") && (USERS.containsKey(id) || id.equals(self()));
    }

    /** Bu oyuncu bu kozmetiği takıyor mu? Kendin için kendi ayarın geçerli. */
    public static boolean wears(UUID id, String cosmetic) {
        if (id.equals(self())) return Modules.on(cosmetic);
        return USERS.getOrDefault(id, Set.of()).contains(cosmetic);
    }

    public static void sync(MinecraftClient c) {
        if (busy || Config.serverUrl.isBlank() || self() == null) return;
        List<String> seen = c.getNetworkHandler() == null ? List.of() : c.getNetworkHandler().getPlayerList().stream()
                .map(e -> e.getProfile().id().toString()).limit(500).toList();
        List<String> worn = Arrays.stream(COSMETICS).filter(Modules::on).toList();
        String body = new Gson().toJson(Map.of("uuid", self().toString(), "name", c.getSession().getUsername(),
                "token", Config.token, "cosmetics", worn, "seen", seen));
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(Config.serverUrl))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            busy = true;
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).whenComplete((res, error) -> c.execute(() -> {
                busy = false;
                if (error == null && res.statusCode() == 200)
                    receive(JsonParser.parseString(res.body()).getAsJsonObject());
            }));
        } catch (IllegalArgumentException e) {
            System.err.println("[Hypen] serverUrl hatalı: " + e.getMessage());
        }
    }

    private static void receive(JsonObject o) {
        USERS.clear();
        for (var entry : o.getAsJsonObject("users").entrySet()) {
            Set<String> worn = new HashSet<>();
            entry.getValue().getAsJsonArray().forEach(x -> worn.add(x.getAsString()));
            USERS.put(UUID.fromString(entry.getKey()), worn);
        }
    }
}
