package dev.hypen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hypen.json");
    public static String serverUrl = "";
    /** Sunucuda bu hesabın sana ait olduğunu gösteren gizli anahtar. */
    public static String token = java.util.UUID.randomUUID().toString();

    public static void load() {
        // Varsayılan açıklar
        for (String id : new String[]{"fps", "cps", "coords", "keys", "armor", "potions", "zoom", "badge", "background",
                "animzoom", "animchat", "animtab", "animmenu", "animswitch", "watermark", "buttons", "customtitle", "customesc"})
            Modules.ALL.get(id).enabled = true;
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        boolean save = false;
        try {
            JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (o.has("serverUrl")) serverUrl = o.get("serverUrl").getAsString();
            if (o.has("token")) token = o.get("token").getAsString();
            else save = true;
            Theme.accent = index(o, "accent", Theme.accent, Theme.ACCENT_NAMES.length);
            Theme.scale = index(o, "scale", Theme.scale, Theme.SCALES.length);
            Theme.bg = index(o, "bg", Theme.bg, Theme.BG_ALPHAS.length);
            Theme.zoom = index(o, "zoom", Theme.zoom, Theme.ZOOMS.length);
            Theme.crosshair = index(o, "crosshair", Theme.crosshair, Theme.CROSSHAIRS.length);
            Theme.health = index(o, "health", Theme.health, Theme.HEALTHS.length);
            for (int i = 0; i < Waypoint.IDS.length; i++) {
                if (!o.has(Waypoint.IDS[i])) continue;
                JsonObject p = o.getAsJsonObject(Waypoint.IDS[i]);
                Waypoint.POS[i] = new int[]{p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("z").getAsInt()};
                Waypoint.WORLDS[i] = p.get("world").getAsString();
            }
            JsonObject mods = o.getAsJsonObject("modules");
            for (Module m : Modules.ALL.values()) {
                if (!mods.has(m.id)) continue;
                JsonObject j = mods.getAsJsonObject(m.id);
                m.enabled = j.get("on").getAsBoolean();
                if (j.has("key")) m.key = j.get("key").getAsInt();
                if (j.has("color")) {
                    m.color = index(j, "color", 0, Theme.COLOR_NAMES.length);
                    m.size = index(j, "size", 2, Theme.SIZES.length);
                    m.bg = j.get("bg").getAsBoolean();
                    m.icon = j.get("icon").getAsBoolean();
                    m.label = j.get("label").getAsBoolean();
                }
                if (o.has("layout")) {
                    m.x = j.get("x").getAsInt();
                    m.y = j.get("y").getAsInt();
                }
            }
            // Yeni anahtar hemen yazılsın ki sonraki açılışta aynı kalsın
            if (save) save();
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar okunamadı: " + e);
        }
    }

    private static int index(JsonObject o, String key, int fallback, int size) {
        return o.has(key) ? Math.floorMod(o.get(key).getAsInt(), size) : fallback;
    }

    public static void save() {
        JsonObject o = new JsonObject(), mods = new JsonObject();
        o.addProperty("serverUrl", serverUrl);
        o.addProperty("token", token);
        o.addProperty("layout", 2);
        o.addProperty("accent", Theme.accent);
        o.addProperty("scale", Theme.scale);
        o.addProperty("bg", Theme.bg);
        o.addProperty("zoom", Theme.zoom);
        o.addProperty("crosshair", Theme.crosshair);
        o.addProperty("health", Theme.health);
        for (int i = 0; i < Waypoint.IDS.length; i++) {
            JsonObject point = new JsonObject();
            point.addProperty("x", Waypoint.POS[i][0]);
            point.addProperty("y", Waypoint.POS[i][1]);
            point.addProperty("z", Waypoint.POS[i][2]);
            point.addProperty("world", Waypoint.WORLDS[i]);
            o.add(Waypoint.IDS[i], point);
        }
        for (Module m : Modules.ALL.values()) {
            JsonObject j = new JsonObject();
            j.addProperty("on", m.enabled);
            j.addProperty("color", m.color);
            j.addProperty("key", m.key);
            j.addProperty("size", m.size);
            j.addProperty("bg", m.bg);
            j.addProperty("icon", m.icon);
            j.addProperty("label", m.label);
            j.addProperty("x", m.x);
            j.addProperty("y", m.y);
            mods.add(m.id, j);
        }
        o.add("modules", mods);
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar kaydedilemedi: " + e);
        }
    }
}
