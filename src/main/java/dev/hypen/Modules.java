package dev.hypen;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;

public final class Modules {
    public static final Map<String, Module> ALL = new LinkedHashMap<>();
    public static long stopwatchStart = System.currentTimeMillis();
    private static final long START = System.currentTimeMillis();

    public static boolean on(String id) {
        Module m = ALL.get(id);
        return m != null && m.enabled;
    }

    private static void add(String cat, String id, String name, Function<MinecraftClient, String> text) {
        ALL.put(id, new Module(id, name, cat, text));
    }

    private static void hud(String id, String name, Function<MinecraftClient, String> text) {
        add("HUD", id, name, text);
    }

    private static int count(MinecraftClient c, Item item) {
        int n = 0;
        for (int i = 0; i < c.player.getInventory().size(); i++) {
            ItemStack s = c.player.getInventory().getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    static {
        hud("fps", "FPS", c -> "FPS: " + c.getCurrentFps());
        hud("cps", "CPS", c -> "CPS: " + Hud.cps(0) + " | " + Hud.cps(1));
        hud("ping", "Ping", c -> {
            var e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
            return "Ping: " + (e == null ? 0 : e.getLatency()) + " ms";
        });
        hud("coords", "Koordinat", c -> String.format("XYZ: %d %d %d", c.player.getBlockX(), c.player.getBlockY(), c.player.getBlockZ()));
        hud("direction", "Yön", c -> "Yön: " + c.player.getHorizontalFacing().asString());
        hud("speed", "Hız", c -> String.format("Hız: %.2f b/s", Hud.speed));
        hud("biome", "Biyom", c -> "Biyom: " + c.world.getBiome(c.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        hud("clock", "Saat", c -> "Saat: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        hud("day", "Gün", c -> "Gün: " + c.world.getTimeOfDay() / 24000L);
        hud("server", "Sunucu IP", c -> c.getCurrentServerEntry() == null ? "Tek oyuncu" : c.getCurrentServerEntry().address);
        hud("players", "Oyuncu Sayısı", c -> "Oyuncu: " + c.getNetworkHandler().getPlayerList().size());
        hud("health", "Can", c -> String.format("Can: %.1f", c.player.getHealth() + c.player.getAbsorptionAmount()));
        hud("held", "Eldeki Dayanıklılık", c -> {
            ItemStack s = c.player.getMainHandStack();
            return s.isDamageable() ? "El: " + (s.getMaxDamage() - s.getDamage()) : "El: -";
        });
        hud("arrows", "Ok Sayacı", c -> "Ok: " + count(c, Items.ARROW));
        hud("totems", "Totem Sayacı", c -> "Totem: " + count(c, Items.TOTEM_OF_UNDYING));
        hud("gapples", "Altın Elma Sayacı", c -> "Elma: " + count(c, Items.GOLDEN_APPLE));
        hud("pearls", "İnci Sayacı", c -> "İnci: " + count(c, Items.ENDER_PEARL));
        hud("death", "Son Ölüm Yeri", c -> "Ölüm: " + c.player.getLastDeathPos()
                .map(g -> g.pos().getX() + " " + g.pos().getY() + " " + g.pos().getZ()).orElse("-"));
        hud("lookentity", "Bakılan Varlık", c -> c.targetedEntity == null ? "Hedef: -"
                : "Hedef: " + c.targetedEntity.getName().getString()
                + String.format(" (%.1f m)", c.player.distanceTo(c.targetedEntity)));
        hud("elytra", "Elytra Dayanıklılığı", c -> {
            ItemStack s = c.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
            return "Elytra: " + (s.isOf(Items.ELYTRA) ? String.valueOf(s.getMaxDamage() - s.getDamage()) : "-");
        });
        hud("targethud", "Hedef Paneli (Tek Oyunculu)", null);
        hud("waypoint", "Konum İşareti", Waypoint::text);
        hud("stopwatch", "Kronometre", c -> {
            long ms = System.currentTimeMillis() - stopwatchStart;
            return String.format("Kronometre: %02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10);
        });
        hud("totemwarn", "Totem Uyarısı", null);
        hud("armorwarn", "Zırh Uyarısı", null);
        hud("durability", "Dayanıklılık Uyarısı", null);
        hud("keys", "Keystrokes", null);
        hud("armor", "Zırh Durumu", null);
        hud("potions", "İksir Efektleri", null);
        hud("crosshair", "Nokta İmleç", null);

        add("Hileler", "playeresp", "Oyuncu ESP", null);
        add("Hileler", "nametags", "Can Etiketi", null);
        add("Hileler", "esp2d", "Gelişmiş ESP", null);
        add("Hileler", "tracer", "Yön Çizgisi", null);
        add("Hileler", "hitguide", "Vuruş Rehberi", null);
        add("Hileler", "autototem", "Auto Totem", null);
        add("Oyun", "zoom", "Zoom (C)", null);
        add("Oyun", "fullbright", "Fullbright", null);
        add("Oyun", "sprint", "Otomatik Koşma", null);
        add("Oyun", "respawn", "Otomatik Yeniden Doğ", null);

        add("Görsel", "lowhealth", "Düşük Can Uyarısı", null);
        add("Görsel", "nofire", "Ateş Perdesini Gizle", null);
        add("Görsel", "nowater", "Su Perdesini Gizle", null);
        add("Görsel", "novignette", "Vignette Kapat", null);
        add("Görsel", "nonausea", "Mide Bulantısını Gizle", null);
        add("Görsel", "noscoreboard", "Scoreboard Gizle", null);
        add("Görsel", "nobossbar", "Boss Barı Gizle", null);
        add("Görsel", "noeffects", "Vanilla Efekt İkonlarını Gizle", null);
        add("Görsel", "nohurtcam", "Hasar Sallantısını Kapat", null);
        add("Görsel", "nobob", "Yürüme Sallantısını Kapat", null);

        add("Animasyon", "animzoom", "Yumuşak Zoom", null);
        add("Animasyon", "animchat", "Sohbet Animasyonu", null);
        add("Animasyon", "animtab", "Tab Animasyonu", null);
        add("Animasyon", "animmenu", "Menü Animasyonu", null);
        add("Hileler", "killaura", "Killaura", null);
        add("Hileler", "mobesp", "Canavar ESP", null);
        add("Hileler", "animalesp", "Hayvan ESP", null);
        add("Hileler", "itemesp", "Eşya ESP", null);
        for (String[] cheat : Cheats.LIST) add("Hileler", cheat[0], cheat[1], null);

        add("Client", "watermark", "Menü Logosu", null);
        add("Client", "buttons", "Modern Düğmeler", null);
        add("Client", "badge", "Client Rozeti", null);
        add("Client", "chroma", "Gökkuşağı HUD", null);
        add("Client", "background", "HUD Arka Planı", null);
    }
}
