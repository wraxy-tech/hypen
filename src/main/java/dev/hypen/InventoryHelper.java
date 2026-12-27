package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public final class InventoryHelper {
    private static long lastSwapTimeMs = 0L;
    private static final long SWAP_COOLDOWN_MS = 120L;

    private InventoryHelper() {}

    public static void autoTotem(MinecraftClient c) {
        autoTotem(c, false);
    }

    public static void autoTotem(MinecraftClient c, boolean allowWhenInventoryOpen) {
        if (c == null || c.player == null || c.interactionManager == null) {
            return;
        }

        if (c.player.isSpectator() || c.player.isDead()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastSwapTimeMs < SWAP_COOLDOWN_MS) {
            return;
        }

        PlayerScreenHandler handler = c.player.playerScreenHandler;
        if (handler == null || c.player.currentScreenHandler != handler) {
            return;
        }

        if (!allowWhenInventoryOpen && c.currentScreen != null) {
            return;
        }

        if (!c.player.getOffHandStack().isEmpty()) {
            return;
        }

        for (int invIndex = 0; invIndex < 36; invIndex++) {
            if (!c.player.getInventory().getStack(invIndex).isOf(Items.TOTEM_OF_UNDYING)) {
                continue;
            }

            int screenSlotId = invIndex < 9 ? invIndex + 36 : invIndex;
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
