package dev.hypen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hypen.json");
    private static final String[] DEFAULT_ENABLED = {
            "fps", "cps", "coords", "keys", "armor", "potions", "zoom", "badge",
            "background", "animzoom", "animchat", "animtab", "animmenu", "animswitch",
            "watermark", "buttons"
    };
    public static String serverUrl = "";

    public static void load() {
        for (String id : DEFAULT_ENABLED) {
            Module m = Modules.ALL.get(id);
            if (m != null) {
                m.enabled = true;
            } else {
                System.err.println("[Hypen] Varsayilan modul bulunamadi: " + id);
            }
        }

        if (!Files.exists(FILE)) {
            save();
            return;
        }

        try {
            String raw = Files.readString(FILE);
            JsonElement rootElement = JsonParser.parseString(raw);
            if (rootElement == null || !rootElement.isJsonObject()) {
                System.err.println("[Hypen] Gecersiz JSON kok nesnesi.");
                return;
            }
            JsonObject o = rootElement.getAsJsonObject();

            if (hasString(o, "serverUrl")) {
                serverUrl = o.get("serverUrl").getAsString();
            }

            Theme.accent = index(o, "accent", Theme.accent, Theme.ACCENT_NAMES.length);
            Theme.scale = index(o, "scale", Theme.scale, Theme.SCALES.length);
            Theme.bg = index(o, "bg", Theme.bg, Theme.BG_ALPHAS.length);
            Theme.zoom = index(o, "zoom", Theme.zoom, Theme.ZOOMS.length);
            Theme.crosshair = index(o, "crosshair", Theme.crosshair, Theme.CROSSHAIRS.length);
            Theme.health = index(o, "health", Theme.health, Theme.HEALTHS.length);

            if (hasBoolean(o, "espWalls")) {
                Esp.walls = o.get("espWalls").getAsBoolean();
            }

            if (hasObject(o, "waypoint")) {
                JsonObject p = o.getAsJsonObject("waypoint");
                if (hasInt(p, "x")) Waypoint.x = p.get("x").getAsInt();
                if (hasInt(p, "y")) Waypoint.y = p.get("y").getAsInt();
                if (hasInt(p, "z")) Waypoint.z = p.get("z").getAsInt();
                if (hasString(p, "world")) Waypoint.world = p.get("world").getAsString();
            }

            if (hasObject(o, "modules")) {
                JsonObject mods = o.getAsJsonObject("modules");
                for (Module m : Modules.ALL.values()) {
                    if (m == null || m.id == null || !hasObject(mods, m.id)) {
                        continue;
                    }
                    JsonObject j = mods.getAsJsonObject(m.id);

                    if (hasBoolean(j, "on")) {
                        m.enabled = j.get("on").getAsBoolean();
                    }
                    if (hasInt(j, "key")) {
                        m.key = j.get("key").getAsInt();
                    }
                    if (hasInt(j, "color")) {
                        m.color = index(j, "color", 0, Theme.COLOR_NAMES.length);
                    }
                    if (hasInt(j, "size")) {
                        m.size = index(j, "size", 2, Theme.SIZES.length);
                    }
                    if (hasBoolean(j, "bg")) {
                        m.bg = j.get("bg").getAsBoolean();
                    }
                    if (hasBoolean(j, "icon")) {
                        m.icon = j.get("icon").getAsBoolean();
                    }
                    if (hasBoolean(j, "label")) {
                        m.label = j.get("label").getAsBoolean();
                    }
                    if (hasInt(j, "x")) {
                        m.x = j.get("x").getAsInt();
                    }
                    if (hasInt(j, "y")) {
                        m.y = j.get("y").getAsInt();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar okunamadi: " + e);
        }
    }

    private static int index(JsonObject o, String key, int fallback, int size) {
        if (size <= 0 || !hasInt(o, key)) {
            return fallback;
        }
        return Math.floorMod(o.get(key).getAsInt(), size);
    }

    private static boolean hasObject(JsonObject o, String key) {
        return o != null && o.has(key) && o.get(key) != null && o.get(key).isJsonObject();
    }

    private static boolean hasString(JsonObject o, String key) {
        if (o == null || !o.has(key) || o.get(key) == null || !o.get(key).isJsonPrimitive()) {
            return false;
        }
        return o.get(key).getAsJsonPrimitive().isString();
    }

    private static boolean hasInt(JsonObject o, String key) {
        if (o == null || !o.has(key) || o.get(key) == null || !o.get(key).isJsonPrimitive()) {
            return false;
        }
        return o.get(key).getAsJsonPrimitive().isNumber();
    }

    private static boolean hasBoolean(JsonObject o, String key) {
        if (o == null || !o.has(key) || o.get(key) == null || !o.get(key).isJsonPrimitive()) {
            return false;
        }
        return o.get(key).getAsJsonPrimitive().isBoolean();
    }

    public static void save() {
        JsonObject o = new JsonObject();
        JsonObject mods = new JsonObject();

        o.addProperty("serverUrl", serverUrl != null ? serverUrl : "");
        o.addProperty("layout", 2);
        o.addProperty("accent", Theme.accent);
        o.addProperty("scale", Theme.scale);
        o.addProperty("bg", Theme.bg);
        o.addProperty("zoom", Theme.zoom);
        o.addProperty("crosshair", Theme.crosshair);
        o.addProperty("health", Theme.health);

        JsonObject point = new JsonObject();
        point.addProperty("x", Waypoint.x);
        point.addProperty("y", Waypoint.y);
        point.addProperty("z", Waypoint.z);
        point.addProperty("world", Waypoint.world != null ? Waypoint.world : "");
        o.add("waypoint", point);

        o.addProperty("espWalls", Esp.walls);

        for (Module m : Modules.ALL.values()) {
            if (m == null || m.id == null) {
                continue;
            }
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
            Path parent = FILE.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar kaydedilemedi: " + e);
        }
    }
}
