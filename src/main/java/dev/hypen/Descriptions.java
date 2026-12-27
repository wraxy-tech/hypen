package dev.hypen;

import java.util.Map;

/** Menüde üstüne gelince çıkan açıklamalar. */
public final class Descriptions {
    private static final Map<String, String> TEXT = Map.ofEntries(
            Map.entry("fullwarn", "Envanterde boş yer kalmayınca uyarır"),
            Map.entry("home", "Sağ tıkla konum koy; uzaklık ve yön gösterir"),
            Map.entry("farm", "Sağ tıkla konum koy; uzaklık ve yön gösterir"),
            Map.entry("portal", "Sağ tıkla konum koy; uzaklık ve yön gösterir"),
            Map.entry("customtitle", "Yeni ana menü, arka plan ve duraklatma düğmeleri"),
            Map.entry("lowfire", "Yanarken alevi aşağıda gösterir"),
            Map.entry("timestamps", "Sohbet mesajlarının başına saat ekler"),
            Map.entry("cape", "Hypen pelerini"),
            Map.entry("wings", "Sırtında kanat (F5 ile görünür)"),
            Map.entry("halo", "Başının üstünde halka (F5 ile görünür)"),
            Map.entry("trail", "Yürürken ışık izi bırakır"),
            Map.entry("flametrail", "Yürürken alev izi bırakır"),
            Map.entry("hearts", "Yürürken kalp çıkarır"),
            Map.entry("customesc", "ESC tuşunda Hypen menüsü açılır"),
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
        return TEXT.getOrDefault(m.id, "Ekranda gösterir: " + m.name);
    }
}
