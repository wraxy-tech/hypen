package dev.hypen;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hypen.json");
    public static String serverUrl = "";

    public static void load() {
        // Varsayılan açıklar
        for (String id : new String[]{"fps", "cps", "coords", "keys", "armor", "potions", "zoom", "badge", "background"})
            Modules.ALL.get(id).enabled = true;
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            JsonObject o = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (o.has("serverUrl")) serverUrl = o.get("serverUrl").getAsString();
            JsonObject mods = o.getAsJsonObject("modules");
            for (Module m : Modules.ALL.values()) {
                if (!mods.has(m.id)) continue;
                JsonObject j = mods.getAsJsonObject(m.id);
                m.enabled = j.get("on").getAsBoolean();
                m.x = j.get("x").getAsInt();
                m.y = j.get("y").getAsInt();
            }
        } catch (Exception e) {
            System.err.println("[Hypen] Ayar okunamadı: " + e);
        }
    }

    public static void save() {
        JsonObject o = new JsonObject(), mods = new JsonObject();
        o.addProperty("serverUrl", serverUrl);
        for (Module m : Modules.ALL.values()) {
            JsonObject j = new JsonObject();
            j.addProperty("on", m.enabled);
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
