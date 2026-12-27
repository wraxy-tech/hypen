package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public final class InventoryHelper {
    public static void autoTotem(MinecraftClient c) {
        if (c == null || c.player == null || c.interactionManager == null) return;
        var handler = c.player.playerScreenHandler;
        // Sadece sol el boşsa doldurur; kalkan vb. yerinde kalır
        if (c.currentScreen != null || c.player.currentScreenHandler != handler
                || !c.player.getOffHandStack().isEmpty() || c.player.isSpectator()) return;
        for (int i = 0; i < 36; i++) {
            if (!c.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? i + 36 : i;
            c.interactionManager.clickSlot(handler.syncId, slot, 40, SlotActionType.SWAP, c.player);
            return;
        }
    }
}
