package dev.hypen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hypen.json");
    public static String serverUrl = "";
    /** Sunucuda bu hesabın sana ait olduğunu gösteren gizli anahtar. */
    public static String token = java.util.UUID.randomUUID().toString();

    private static final String[] DEFAULT_ENABLED = {
            "fps", "cps", "coords", "keys", "armor", "potions", "zoom", "badge", "background",
            "animzoom", "animchat", "animtab", "animmenu", "animswitch", "watermark", "buttons", "customtitle", "customesc"
    };

    public static void load() {
        for (String id : DEFAULT_ENABLED) {
            Module mod = Modules.ALL.get(id);
            if (mod != null) {
                mod.enabled = true;
            } else {
                System.err.println("[Hypen] Varsayilan acik modul bulunamadi: " + id);
            }
        }
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        boolean save = false;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(FILE));
            if (!parsed.isJsonObject()) {
                save();
                return;
            }
            JsonObject o = parsed.getAsJsonObject();
            if (hasNonNull(o, "serverUrl")) serverUrl = o.get("serverUrl").getAsString();
            if (hasNonNull(o, "token")) token = o.get("token").getAsString();
            else save = true;
            Theme.accent = index(o, "accent", Theme.accent, Theme.ACCENT_NAMES.length);
            Theme.scale = index(o, "scale", Theme.scale, Theme.SCALES.length);
            Theme.bg = index(o, "bg", Theme.bg, Theme.BG_ALPHAS.length);
            Theme.zoom = index(o, "zoom", Theme.zoom, Theme.ZOOMS.length);
            Theme.crosshair = index(o, "crosshair", Theme.crosshair, Theme.CROSSHAIRS.length);
            Theme.health = index(o, "health", Theme.health, Theme.HEALTHS.length);
            if (hasNonNull(o, "classicTitle")) HypenTitleScreen.classic = o.get("classicTitle").getAsBoolean();
            if (hasNonNull(o, "originalPause")) HypenPauseScreen.original = o.get("originalPause").getAsBoolean();
            for (int i = 0; i < Waypoint.IDS.length; i++) {
                String wpId = Waypoint.IDS[i];
                if (!hasNonNull(o, wpId) || !o.get(wpId).isJsonObject()) continue;
                JsonObject p = o.getAsJsonObject(wpId);
                if (hasNonNull(p, "x") && hasNonNull(p, "y") && hasNonNull(p, "z")) {
                    Waypoint.POS[i] = new int[]{p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("z").getAsInt()};
                }
                if (hasNonNull(p, "world")) {
                    Waypoint.WORLDS[i] = p.get("world").getAsString();
                }
            }
            if (hasNonNull(o, "modules") && o.get("modules").isJsonObject()) {
                JsonObject mods = o.getAsJsonObject("modules");
                boolean hasLayout = hasNonNull(o, "layout");
                for (Module m : Modules.ALL.values()) {
                    if (!hasNonNull(mods, m.id) || !mods.get(m.id).isJsonObject()) continue;
                    JsonObject j = mods.getAsJsonObject(m.id);
                    if (hasNonNull(j, "on")) m.enabled = j.get("on").getAsBoolean();
                    if (hasNonNull(j, "key")) m.key = j.get("key").getAsInt();
                    if (hasNonNull(j, "color")) {
                        m.color = index(j, "color", 0, Theme.COLOR_NAMES.length);
                        m.size = index(j, "size", 2, Theme.SIZES.length);
                        if (hasNonNull(j, "bg")) m.bg = j.get("bg").getAsBoolean();
                        if (hasNonNull(j, "icon")) m.icon = j.get("icon").getAsBoolean();
                        if (hasNonNull(j, "label")) m.label = j.get("label").getAsBoolean();
                    }
                    if (hasLayout && hasNonNull(j, "x") && hasNonNull(j, "y")) {
                        m.x = j.get("x").getAsInt();
                        m.y = j.get("y").getAsInt();
                    }
                }
            }
            Presence.enforceSlots();
            if (hasNonNull(o, "originalPause")) {
                Module esc = Modules.ALL.get("customesc");
                if (esc != null) esc.enabled = !HypenPauseScreen.original;
            } else {
                HypenPauseScreen.original = !Modules.on("customesc");
            }
            if (save) save();
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar okunamadı: " + e);
        }
    }

    private static boolean hasNonNull(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull();
    }

    private static int index(JsonObject o, String key, int fallback, int size) {
        return hasNonNull(o, key) ? Math.floorMod(o.get(key).getAsInt(), size) : fallback;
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
        o.addProperty("classicTitle", HypenTitleScreen.classic);
        o.addProperty("originalPause", HypenPauseScreen.original);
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
