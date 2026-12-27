package dev.hypen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Dünyaya girince sohbete logolu karşılama mesajı yazar (yalnızca sen görürsün). */
public final class Welcome {
    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (client.player == null) return;
            client.player.sendMessage(Badge.prefix(Text.empty()
                    .append(Text.literal(SmallCaps.of("Hypen Client")).formatted(Formatting.AQUA, Formatting.BOLD))
                    .append(Text.literal(SmallCaps.of(" açıldı! Menü: Sağ Shift")).formatted(Formatting.GRAY))), false);
        }));
    }
}
