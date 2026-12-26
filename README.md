# Hypen Client (Fabric 1.21.11)

## Derleme
1. JDK 21 kur.
2. Bu klasörde: `gradlew.bat build` (Linux/Mac: `./gradlew build`)
3. `build/libs/hypen-client-1.0.0.jar` dosyasını (sources olmayanı) Fabric Loader + Fabric API kurulu `.minecraft/mods` klasörüne at.

## Kullanım
Sağ Shift: menü. C: zoom. "HUD Düzenle" ile yazıları sürükle.

## Rozet (✦)
Kendi rozetin hep görünür. Başkalarınınki için `server/server.py` bir sunucuda çalışmalı ve herkesin
`.minecraft/config/hypen.json` dosyasındaki `serverUrl` aynı adres olmalı, ör. `"http://IP:8080"`
(oyun kapalıyken düzenle). Sunucuya kendi UUID'n ve sekme listesindeki UUID'ler gönderilir.
Kimlik doğrulaması yok: biri rozeti taklit edebilir.
