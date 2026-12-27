package dev.hypen;

import java.util.Map;

/** Menüde üstüne gelince çıkan açıklamalar. */
public final class Descriptions {
    private static final Map<String, String> TEXT = Map.ofEntries(
            Map.entry("esp", "Canlıları duvar arkasından gösterir (tek oyunculu)"),
            Map.entry("autototem", "Boş sol ele totem takar (tek oyunculu)"),
            Map.entry("targethud", "Hedefin canı, zırhı ve hotbarı (tek oyunculu)"),
            Map.entry("playeresp", "Oyuncuları duvar arkasından gösterir (tek oyunculu)"),
            Map.entry("nametags", "İsimlerin yanında can yazar (tek oyunculu)"),
            Map.entry("esp2d", "Kutu, can barı ve mesafe; yeşil = menzilde"),
            Map.entry("tracer", "Ekranın altından oyuncuya çizgi çeker"),
            Map.entry("hitguide", "Vuruş dolunca Vur yazar"),
            Map.entry("killaura", "Yakındaki bota ve canavara kendiliğinden vurur (tek oyunculu)"),
            Map.entry("mobesp", "Canavarları kutuyla gösterir (tek oyunculu)"),
            Map.entry("animalesp", "Hayvanları kutuyla gösterir (tek oyunculu)"),
            Map.entry("itemesp", "Yerdeki eşyaları kutuyla gösterir (tek oyunculu)"),
            Map.entry("zoom", "C tuşuna basılı tutunca yakınlaştırır"),
            Map.entry("cinezoom", "Zoom sırasında kamerayı yumuşatır"),
            Map.entry("fullbright", "Karanlık yerleri aydınlatır"),
            Map.entry("sprint", "Yürürken sürekli koşar"),
            Map.entry("sneak", "Sürekli eğik durur"),
            Map.entry("respawn", "Ölünce kendiliğinden yeniden doğar"),
            Map.entry("lowhealth", "Canın azalınca ekran kızarır"),
            Map.entry("nofire", "Yanarken ekrandaki alevi gizler"),
            Map.entry("nowater", "Su altındaki perdeyi gizler"),
            Map.entry("novignette", "Ekran kenarı karartmasını kapatır"),
            Map.entry("noportal", "Portal dalgalanmasını gizler"),
            Map.entry("nonausea", "Bulantı efektini gizler"),
            Map.entry("nooverlay", "Balkabağı ve kar görüntüsünü gizler"),
            Map.entry("noscoreboard", "Sağdaki skor tablosunu gizler"),
            Map.entry("nobossbar", "Üstteki boss barını gizler"),
            Map.entry("notitles", "Büyük ekran yazılarını gizler"),
            Map.entry("noeffects", "Sağ üstteki efekt simgelerini gizler"),
            Map.entry("nohurtcam", "Hasar alınca ekran sallanmaz"),
            Map.entry("nobob", "Yürürken ekran sallanmaz"),
            Map.entry("animzoom", "Zoom yumuşak açılıp kapanır"),
            Map.entry("animchat", "Yeni mesajda sohbet kayar"),
            Map.entry("animtab", "Oyuncu listesi kayarak iner"),
            Map.entry("animmenu", "Menü kayarak açılır"),
            Map.entry("animswitch", "Anahtarlar kayarak hareket eder"),
            Map.entry("badge", "Hypen kullananların isminde logo çıkar"),
            Map.entry("chroma", "HUD yazıları gökkuşağı olur"),
            Map.entry("background", "HUD yazılarının arkasına kutu koyar"),
            Map.entry("watermark", "Menülerde Hypen Client yazısını gösterir"),
            Map.entry("buttons", "Oyun menülerindeki düğmeleri yeniler"),
            Map.entry("keys", "Bastığın tuşları gösterir"),
            Map.entry("crosshair", "Ekran ortasına özel imleç çizer"),
            Map.entry("durability", "Eşya kırılmak üzereyken uyarır"));

    public static String of(Module m) {
        for (String[] cheat : Cheats.LIST)
            if (cheat[0].equals(m.id)) return cheat[2] + " (tek oyunculu)";
        return TEXT.getOrDefault(m.id, "Ekranda gösterir: " + m.name);
    }
}
