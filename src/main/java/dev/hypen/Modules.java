package dev.hypen;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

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

    static int freeSlots(MinecraftClient c) {
        int n = 0;
        for (int i = 0; i < 36; i++) if (c.player.getInventory().getStack(i).isEmpty()) n++;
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
        hud("waypoint", "Konum İşareti", c -> Waypoint.text(c, 0));
        hud("stopwatch", "Kronometre", c -> {
            long ms = System.currentTimeMillis() - stopwatchStart;
            return String.format("Kronometre: %02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10);
        });
        hud("home", "Ev İşareti", c -> Waypoint.text(c, 1));
        hud("farm", "Farm İşareti", c -> Waypoint.text(c, 2));
        hud("portal", "Portal İşareti", c -> Waypoint.text(c, 3));
        hud("weather", "Hava Durumu", c -> "Hava: " + (c.world.isThundering() ? "Fırtına" : c.world.isRaining() ? "Yağmur" : "Açık"));
        hud("mctime", "Oyun Saati", c -> {
            long t = (c.world.getTimeOfDay() + 6000) % 24000;
            return String.format("MC Saati: %02d:%02d", t / 1000, t % 1000 * 60 / 1000);
        });
        hud("slots", "Boş Slot", c -> "Boş slot: " + freeSlots(c));
        hud("fullwarn", "Envanter Dolu Uyarısı", null);
        hud("reach", "Vuruş Mesafesi", c -> String.format("Mesafe: %.2f", Combat.reach));
        hud("combo", "Kombo Sayacı", c -> "Kombo: " + Combat.combo());
        hud("potcount", "İksir Sayacı", c -> "Atılan iksir: " + count(c, Items.SPLASH_POTION));
        hud("offhand", "Sol El Dayanıklılığı", c -> {
            ItemStack s = c.player.getOffHandStack();
            return s.isDamageable() ? "Sol el: " + (s.getMaxDamage() - s.getDamage()) : "Sol el: -";
        });
        hud("pack", "Aktif Kaynak Paketi", c -> {
            String last = "-";
            for (String id : c.getResourcePackManager().getEnabledIds())
                if (id.startsWith("file/")) last = id.substring(5);
            return "Paket: " + last;
        });
        hud("session", "Oyun Süresi", c -> {
            long s = (System.currentTimeMillis() - START) / 1000;
            return String.format("Süre: %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
        });
        hud("memory", "RAM", c -> {
            Runtime r = Runtime.getRuntime();
            return "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + "/" + r.maxMemory() / 1048576 + " MB";
        });
        hud("entities", "Varlık Sayısı", c -> "Varlık: " + c.world.getRegularEntityCount());
        hud("totemwarn", "Totem Uyarısı", null);
        hud("armorwarn", "Zırh Uyarısı", null);
        hud("durability", "Dayanıklılık Uyarısı", null);
        hud("keys", "Keystrokes", null);
        hud("armor", "Zırh Durumu", null);
        hud("potions", "İksir Efektleri", null);
        hud("crosshair", "Nokta İmleç", null);

        add("Oyun", "zoom", "Zoom (C)", null);
        add("Oyun", "fullbright", "Fullbright", null);
        add("Oyun", "sprint", "Otomatik Koşma", null);
        add("Oyun", "respawn", "Otomatik Yeniden Doğ", null);

        add("Görsel", "lowhealth", "Düşük Can Uyarısı", null);
        add("Görsel", "lowfire", "Alçak Ateş", null);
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
        add("Animasyon", "animswitch", "Geçiş Animasyonu", null);

        // Pelerinler (birini açınca diğeri kapanır)
        add("Kozmetik", "cape", "Hypen Pelerini", null);
        add("Kozmetik", "cape_galaxy", "Galaksi Pelerini", null);
        add("Kozmetik", "cape_fire", "Alev Pelerini", null);
        add("Kozmetik", "cape_emerald", "Zümrüt Pelerini", null);
        add("Kozmetik", "cape_sakura", "Sakura Pelerini", null);
        add("Kozmetik", "cape_shadow", "Gölge Pelerini", null);
        // 3D Sırt & Kanat Kozmetikleri
        add("Kozmetik", "wings", "Melek Kanatları (3D)", null);
        add("Kozmetik", "dragonwings", "Ejderha Kanatları (3D)", null);
        add("Kozmetik", "butterfly", "Kelebek Kanatları (3D)", null);
        add("Kozmetik", "katana", "Katana (3D)", null);
        add("Kozmetik", "scarf", "Atkı (3D)", null);
        // 3D Baş Kozmetikleri
        add("Kozmetik", "halo", "Hale (3D)", null);
        add("Kozmetik", "crown", "Kral Tacı (3D)", null);
        add("Kozmetik", "horns", "Şeytan Boynuzları (3D)", null);
        add("Kozmetik", "catears", "Kedi Kulakları (3D)", null);
        add("Kozmetik", "glasses", "Neon Gözlük (3D)", null);
        // 3D Yörünge & Aura
        add("Kozmetik", "orbs", "Yörünge Kristali (3D)", null);
        add("Kozmetik", "aura", "Enerji Halkası (3D)", null);
        // Parçacık İzleri
        add("Kozmetik", "trail", "Işık İzi", null);
        add("Kozmetik", "flametrail", "Alev İzi", null);
        add("Kozmetik", "hearts", "Kalp İzi", null);
        add("Kozmetik", "sakura", "Sakura İzi", null);
        add("Kozmetik", "frost", "Buz İzi", null);

        add("Client", "timestamps", "Sohbet Saati", null);
        add("Client", "customtitle", "Hypen Menüleri", null);
        add("Client", "customesc", "Hypen ESC Menüsü", null);
        add("Client", "watermark", "Menü Logosu", null);
        add("Client", "buttons", "Modern Düğmeler", null);
        add("Client", "badge", "Client Rozeti", null);
        add("Client", "chroma", "Gökkuşağı HUD", null);
        add("Client", "background", "HUD Arka Planı", null);
    }
}
