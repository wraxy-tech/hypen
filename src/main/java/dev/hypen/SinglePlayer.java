package dev.hypen;

import net.minecraft.client.MinecraftClient;

public final class SinglePlayer {
    private SinglePlayer() {}

    // Tek oyunculu zorunluluğu kaldırıldı; tek ve çok oyunculuda oyuncu varsa aktif kabul edilir
    public static boolean active() {
        MinecraftClient c = MinecraftClient.getInstance();
        return c != null && c.player != null;
    }

    public static void autoTotem(MinecraftClient c) {
        InventoryHelper.autoTotem(c);
    }
}
