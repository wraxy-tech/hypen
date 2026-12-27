package dev.hypen;

import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private enum State {
        IDLE,
        WAIT_OPEN,
        SWAP,
        WAIT_CLOSE
    }

    private State state = State.IDLE;
    private int waitTicks = 0;
    private int targetSlot = -1;
    private boolean openedByMod = false;

    public int openDelay = 1;
    public int closeDelay = 1;
    public boolean closeAfterSwap = true;

    public AutoTotem() {
        super(
                "autototem",
                "Auto Totem",
                "Envanteri acip offhand'e totem koyar.",
                client -> client.player != null
                        ? String.valueOf(countTotems(client))
                        : "0"
        );
    }

    public void onTick(MinecraftClient client) {
        if (!this.enabled || client.player == null || client.interactionManager == null) {
            reset(client);
            return;
        }

        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        ItemStack offhand = client.player.getOffHandStack();
        boolean needsTotem = offhand.isEmpty() || !offhand.isOf(Items.TOTEM_OF_UNDYING);

        switch (state) {
            case IDLE -> {
                if (!needsTotem) return;

                targetSlot = findTotemSlot(client);
                if (targetSlot == -1) return;

                if (!(client.currentScreen instanceof InventoryScreen)) {
                    client.setScreen(new InventoryScreen(client.player));
                    openedByMod = true;
                    state = State.WAIT_OPEN;
                    waitTicks = Math.max(1, openDelay);
                } else {
                    openedByMod = false;
                    state = State.SWAP;
                }
            }

            case WAIT_OPEN -> {
                if (!(client.currentScreen instanceof HandledScreen<?>)) {
                    reset(client);
                    return;
                }
                state = State.SWAP;
            }

            case SWAP -> {
                if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
                    reset(client);
                    return;
                }

                int slotToUse = findTotemSlot(client);
                if (slotToUse == -1) {
                    finishOrClose(client);
                    return;
                }

                int syncId = screen.getScreenHandler().syncId;
                client.interactionManager.clickSlot(syncId, slotToUse, 40, SlotActionType.SWAP, client.player);

                if (closeAfterSwap && openedByMod) {
                    state = State.WAIT_CLOSE;
                    waitTicks = Math.max(1, closeDelay);
                } else {
                    reset(client);
                }
            }

            case WAIT_CLOSE -> {
                if (openedByMod && client.currentScreen instanceof InventoryScreen) {
                    client.setScreen(null);
                }
                reset(client);
            }
        }
    }

    private void finishOrClose(MinecraftClient client) {
        if (closeAfterSwap && openedByMod && client.currentScreen instanceof InventoryScreen) {
            client.setScreen(null);
        }
        reset(client);
    }

    private void reset(MinecraftClient client) {
        state = State.IDLE;
        waitTicks = 0;
        targetSlot = -1;
        openedByMod = false;
    }

    private int findTotemSlot(MinecraftClient client) {
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = client.player.playerScreenHandler.getSlot(i).getStack();
            if (!stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                return i;
            }
        }
        return -1;
    }

    private static int countTotems(MinecraftClient client) {
        int count = 0;
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
