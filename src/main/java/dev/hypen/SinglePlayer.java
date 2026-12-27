package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public final class InventoryHelper {
    private static long lastSwapTimeMs = 0L;
    private static final long SWAP_COOLDOWN_MS = 120L; // Çok oyunculu sunucularda paket spam'ini önler

    public static void autoTotem(MinecraftClient c) {
        autoTotem(c, false);
    }

    /**
     * @param allowWhenInventoryOpen true yapılırsa envanter ekranı açıkken de çalışır.
     */
    public static void autoTotem(MinecraftClient c, boolean allowWhenInventoryOpen) {
        if (c == null || c.player == null || c.interactionManager == null) {
            return;
        }

        if (c.player.isSpectator() || c.player.isDead()) {
            return;
        }

        // Çok oyunculu sunucularda çok sık SWAP paketi göndermemek için kısa bekleme
        long now = System.currentTimeMillis();
        if (now - lastSwapTimeMs < SWAP_COOLDOWN_MS) {
            return;
        }

        PlayerScreenHandler handler = c.player.playerScreenHandler;
        if (handler == null || c.player.currentScreenHandler != handler) {
            return;
        }

        // Varsayılan olarak açık bir GUI/ekran varsa bekle; istenirse envanterde çalışmasına izin ver
        if (!allowWhenInventoryOpen && c.currentScreen != null) {
            return;
        }

        // Sol el zaten doluysa dokunma
        if (!c.player.getOffHandStack().isEmpty()) {
            return;
        }

        // 0..8: hotbar, 9..35: ana envanter
        for (int invIndex = 0; invIndex < 36; invIndex++) {
            if (!c.player.getInventory().getStack(invIndex).isOf(Items.TOTEM_OF_UNDYING)) {
                continue;
            }

            // PlayerScreenHandler slot eşleşmesi:
            // Hotbar (0..8) -> handler slot 36..44
            // Ana envanter (9..35) -> handler slot 9..35
            int screenSlotId = invIndex < 9 ? invIndex + 36 : invIndex;

            // Offhand slot index'i SWAP işleminde 40'tır
            c.interactionManager.clickSlot(
                handler.syncId,
                screenSlotId,
                40,
                SlotActionType.SWAP,
                c.player
            );

            lastSwapTimeMs = now;
            return;
        }
    }
}
