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
        hud("nether", "Nether Koordinat", c -> {
            boolean nether = c.world.getRegistryKey() == net.minecraft.world.World.NETHER;
            double f = nether ? 8 : 0.125;
            return (nether ? "Overworld: " : "Nether: ") + (int) Math.floor(c.player.getX() * f) + " " + (int) Math.floor(c.player.getZ() * f);
        });
        hud("direction", "Yön", c -> "Yön: " + c.player.getHorizontalFacing().asString());
        hud("angle", "Açı", c -> String.format("Yaw: %.1f  Pitch: %.1f", MathHelper.wrapDegrees(c.player.getYaw()), c.player.getPitch()));
        hud("speed", "Hız", c -> String.format("Hız: %.2f b/s", Hud.speed));
        hud("biome", "Biyom", c -> "Biyom: " + c.world.getBiome(c.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        hud("light", "Işık", c -> "Işık: " + c.world.getLightLevel(LightType.BLOCK, c.player.getBlockPos()));
        hud("target", "Bakılan Blok", c -> {
            if (c.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK)
                return "Blok: " + c.world.getBlockState(b.getBlockPos()).getBlock().getName().getString();
            return "Blok: -";
        });
        hud("clock", "Saat", c -> "Saat: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        hud("day", "Gün", c -> "Gün: " + c.world.getTimeOfDay() / 24000L);
        hud("session", "Oyun Süresi", c -> {
            long s = (System.currentTimeMillis() - START) / 1000;
            return String.format("Süre: %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
        });
        hud("server", "Sunucu IP", c -> c.getCurrentServerEntry() == null ? "Tek oyuncu" : c.getCurrentServerEntry().address);
        hud("memory", "RAM", c -> {
            Runtime r = Runtime.getRuntime();
            return "RAM: " + (r.totalMemory() - r.freeMemory()) / 1048576 + "/" + r.maxMemory() / 1048576 + " MB";
        });
        hud("entities", "Varlık Sayısı", c -> "Varlık: " + c.world.getRegularEntityCount());
        hud("players", "Oyuncu Sayısı", c -> "Oyuncu: " + c.getNetworkHandler().getPlayerList().size());
        hud("health", "Can", c -> String.format("Can: %.1f", c.player.getHealth() + c.player.getAbsorptionAmount()));
        hud("saturation", "Doygunluk", c -> String.format("Doygunluk: %.1f", c.player.getHungerManager().getSaturationLevel()));
        hud("xp", "XP Seviyesi", c -> "XP: " + c.player.experienceLevel);
        hud("held", "Eldeki Dayanıklılık", c -> {
            ItemStack s = c.player.getMainHandStack();
            return s.isDamageable() ? "El: " + (s.getMaxDamage() - s.getDamage()) : "El: -";
        });
        hud("arrows", "Ok Sayacı", c -> "Ok: " + count(c, Items.ARROW));
        hud("totems", "Totem Sayacı", c -> "Totem: " + count(c, Items.TOTEM_OF_UNDYING));
        hud("gapples", "Altın Elma Sayacı", c -> "Elma: " + count(c, Items.GOLDEN_APPLE));
        hud("pearls", "İnci Sayacı", c -> "İnci: " + count(c, Items.ENDER_PEARL));
        hud("durability", "Dayanıklılık Uyarısı", null);
        hud("keys", "Keystrokes", null);
        hud("armor", "Zırh Durumu", null);
        hud("potions", "İksir Efektleri", null);
        hud("crosshair", "Nokta İmleç", null);

        add("Oyun", "zoom", "Zoom (C)", null);
        add("Oyun", "cinezoom", "Sinematik Zoom", null);
        add("Oyun", "fullbright", "Fullbright", null);
        add("Oyun", "sprint", "Otomatik Koşma", null);
        add("Oyun", "sneak", "Sürekli Eğilme", null);

        add("Görsel", "nofire", "Ateş Perdesini Gizle", null);
        add("Görsel", "nowater", "Su Perdesini Gizle", null);
        add("Görsel", "novignette", "Vignette Kapat", null);
        add("Görsel", "noportal", "Portal Efektini Gizle", null);
        add("Görsel", "nonausea", "Mide Bulantısını Gizle", null);
        add("Görsel", "nooverlay", "Balkabağı/Kar Perdesi Kapat", null);
        add("Görsel", "noscoreboard", "Scoreboard Gizle", null);
        add("Görsel", "nobossbar", "Boss Barı Gizle", null);
        add("Görsel", "notitles", "Başlıkları Gizle", null);
        add("Görsel", "noeffects", "Vanilla Efekt İkonlarını Gizle", null);
        add("Görsel", "nohurtcam", "Hasar Sallantısını Kapat", null);
        add("Görsel", "nobob", "Yürüme Sallantısını Kapat", null);

        add("Client", "badge", "Client Rozeti", null);
        add("Client", "chroma", "Gökkuşağı HUD", null);
        add("Client", "background", "HUD Arka Planı", null);
    }
}
