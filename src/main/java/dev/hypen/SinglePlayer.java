package dev.hypen;

import net.minecraft.client.MinecraftClient;

public final class SinglePlayer {
    private static AutoTotem autoTotem;

    private SinglePlayer() {
    }

    public static boolean active() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.player != null && client.world != null;
    }

    public static void autoTotem(MinecraftClient client) {
        if (client == null) {
            client = MinecraftClient.getInstance();
        }
        if (autoTotem == null) {
            Module m = Modules.ALL.get("autototem");
            autoTotem = (m instanceof AutoTotem at) ? at : new AutoTotem();
        }
        autoTotem.onTick(client);
    }
}
