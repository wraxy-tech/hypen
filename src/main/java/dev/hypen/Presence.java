package dev.hypen;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import net.minecraft.client.MinecraftClient;

/** Hypen sunucusuyla eşitleme: rozet, 3D kozmetikler, pelerinler ve kozmetik rengi. */
public final class Presence {
    public static final String[] CAPES = {
            "cape", "cape_galaxy", "cape_fire", "cape_emerald", "cape_sakura", "cape_shadow"
    };
    public static final String[] WINGS = {
            "wings", "dragonwings", "butterfly"
    };
    public static final String[] HEAD = {
            "halo", "crown", "horns", "catears"
    };
    public static final String[] TRAILS = {
            "trail", "flametrail", "hearts", "sakura", "frost"
    };
    public static final String[] COSMETICS = {
            "cape", "cape_galaxy", "cape_fire", "cape_emerald", "cape_sakura", "cape_shadow",
            "wings", "dragonwings", "butterfly", "katana",
            "halo", "crown", "horns", "catears", "glasses",
            "orbs", "aura", "scarf",
            "trail", "flametrail", "hearts", "sakura", "frost"
    };

    private static final String[][] EXCLUSIVE_GROUPS = {CAPES, WINGS, HEAD, TRAILS};
    private static final Set<String> CAPE_SET = Set.of(CAPES);
    private static final Set<String> COSMETIC_SET = Set.of(COSMETICS);

    private static final Map<UUID, Set<String>> USERS = new HashMap<>();
    private static final Map<UUID, Integer> COLORS = new HashMap<>();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final Gson GSON = new Gson();

    private static boolean busy;
    private static boolean dirty;
    private static boolean connected;
    private static boolean hadError;

    public static boolean isCosmetic(String id) {
        return COSMETIC_SET.contains(id);
    }

    public static boolean isCape(String id) {
        return CAPE_SET.contains(id);
    }

    /** Aynı slottaki (tek takılabilen) kozmetik grubunu döndürür; bağımsızsa null. */
    public static String[] groupOf(String id) {
        for (String[] group : EXCLUSIVE_GROUPS) {
            for (String item : group) {
                if (item.equals(id)) return group;
            }
        }
        return null;
    }

    /** Kozmetik yuva etiketi (menüde filtre ve rozet için). */
    public static String slotOf(String id) {
        if (CAPE_SET.contains(id)) return "PELERİN";
        return switch (id) {
            case "wings", "dragonwings", "butterfly" -> "KANAT";
            case "halo", "crown", "horns", "catears" -> "KAFA";
            case "glasses" -> "YÜZ";
            case "katana" -> "SIRT";
            case "scarf" -> "BOYUN";
            case "orbs", "aura" -> "AURA";
            case "trail", "flametrail", "hearts", "sakura", "frost" -> "İZ";
            default -> "3D";
        };
    }

    /** Kozmetik açıldığında 3D önizlemenin döneceği ideal açı (null = değiştirme). */
    public static Float previewYawFor(String id) {
        if (CAPE_SET.contains(id) || id.equals("wings") || id.equals("dragonwings")
                || id.equals("butterfly") || id.equals("katana")) return 180f;
        if (id.equals("halo") || id.equals("crown") || id.equals("horns")
                || id.equals("catears") || id.equals("glasses") || id.equals("scarf")) return 18f;
        return null;
    }

    /** Aynı slotta birden fazla kozmetik açıksa (eski kayıtlarda) ilkini bırakıp diğerlerini kapatır. */
    public static void enforceSlots() {
        for (String[] group : EXCLUSIVE_GROUPS) {
            boolean found = false;
            for (String id : group) {
                Module m = Modules.ALL.get(id);
                if (m == null || !m.enabled) continue;
                if (found) m.enabled = false;
                else found = true;
            }
        }
    }

    public static void markDirty() {
        dirty = true;
    }

    public static boolean consumeDirty() {
        if (!dirty) return false;
        dirty = false;
        return true;
    }

    public static int onlineCount() {
        return USERS.size();
    }

    public static boolean isConnected() {
        return connected;
    }

    public static int statusColor() {
        if (Config.serverUrl.isBlank()) return 0xFF7A7A90;
        if (connected) return 0xFF4ADE80;
        if (hadError) return 0xFFF87171;
        return 0xFFFDE047;
    }

    public static String statusText() {
        if (Config.serverUrl.isBlank()) return "Sunucu yok (yalnızca sen)";
        if (connected) return "Bağlı (" + USERS.size() + " Hypen oyuncusu)";
        if (hadError) return "Bağlanamadı (serverUrl)";
        return "Bağlanıyor...";
    }

    private static UUID self() {
        return MinecraftClient.getInstance().getSession().getUuidOrNull();
    }

    public static boolean has(UUID id) {
        return Modules.on("badge") && (USERS.containsKey(id) || id.equals(self()));
    }

    /** Bu oyuncu bu kozmetiği takıyor mu? Kendin için kendi ayarın geçerli. */
    public static boolean wears(UUID id, String cosmetic) {
        if (id == null) return false;
        if (id.equals(self())) return Modules.on(cosmetic);
        return USERS.getOrDefault(id, Set.of()).contains(cosmetic);
    }

    /** Oyuncunun aktif pelerin dokusu (yoksa null). */
    public static String capeStyle(UUID id) {
        for (String cape : CAPES) {
            if (wears(id, cape)) return cape;
        }
        return null;
    }

    /** Oyuncunun 3D kozmetik rengi (RGB, alfa hariç). Kendin için Theme.accent(). */
    public static int color(UUID id) {
        if (id != null && id.equals(self())) return Theme.accent() & 0xFFFFFF;
        return COLORS.getOrDefault(id, Theme.accent()) & 0xFFFFFF;
    }

    public static void sync(MinecraftClient c) {
        if (busy || Config.serverUrl.isBlank() || self() == null) return;
        List<String> seen = c.getNetworkHandler() == null ? List.of() : c.getNetworkHandler().getPlayerList().stream()
                .map(e -> e.getProfile().id().toString()).limit(500).toList();
        List<String> worn = Arrays.stream(COSMETICS).filter(Modules::on).toList();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("uuid", self().toString());
        payload.put("name", c.getSession().getUsername());
        payload.put("token", Config.token);
        payload.put("cosmetics", worn);
        payload.put("color", Theme.accent() & 0xFFFFFF);
        payload.put("seen", seen);
        String body = GSON.toJson(payload);
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(Config.serverUrl))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            busy = true;
            HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).whenComplete((res, error) -> c.execute(() -> {
                busy = false;
                if (error == null && res.statusCode() == 200) {
                    try {
                        JsonElement parsed = JsonParser.parseString(res.body());
                        if (parsed.isJsonObject() && parsed.getAsJsonObject().has("users")) {
                            receive(parsed.getAsJsonObject());
                            connected = true;
                            hadError = false;
                            return;
                        }
                    } catch (Exception ignored) {
                    }
                }
                connected = false;
                hadError = true;
            }));
        } catch (IllegalArgumentException e) {
            connected = false;
            hadError = true;
            System.err.println("[Hypen] serverUrl hatalı: " + e.getMessage());
        }
    }

    private static void receive(JsonObject o) {
        USERS.clear();
        COLORS.clear();
        JsonObject users = o.getAsJsonObject("users");
        if (users == null) return;
        for (var entry : users.entrySet()) {
            try {
                UUID uuid = UUID.fromString(entry.getKey());
                Set<String> worn = new HashSet<>();
                JsonElement val = entry.getValue();
                if (val.isJsonArray()) {
                    val.getAsJsonArray().forEach(x -> worn.add(x.getAsString()));
                } else if (val.isJsonObject()) {
                    JsonObject obj = val.getAsJsonObject();
                    if (obj.has("cosmetics") && obj.get("cosmetics").isJsonArray()) {
                        obj.getAsJsonArray("cosmetics").forEach(x -> worn.add(x.getAsString()));
                    }
                    if (obj.has("color") && !obj.get("color").isJsonNull()) {
                        COLORS.put(uuid, obj.get("color").getAsInt() & 0xFFFFFF);
                    }
                }
                USERS.put(uuid, worn);
            } catch (Exception ignored) {
            }
        }
    }
}
