package dev.hypen;

import java.util.List;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/** Tek oyunculuda hedefteki (ör. bot) oyuncunun bilgisi. */
public final class Target {
    public static PlayerEntity player;
    public static volatile List<ItemStack> hotbar = List.of();

    public static void update(MinecraftClient c) {
        player = null;
        if (!Modules.on("targethud") || !SinglePlayer.active()) return;
        if (c.targetedEntity instanceof PlayerEntity p) player = p;
        else {
            double best = 32;
            for (PlayerEntity p : c.world.getPlayers()) {
                if (p == c.player || c.player.distanceTo(p) >= best) continue;
                best = c.player.distanceTo(p);
                player = p;
            }
        }
        if (player == null) {
            hotbar = List.of();
            return;
        }
        UUID id = player.getUuid();
        var server = c.getServer();
        // Envanter sunucu tarafında; kopyasını sunucu iş parçacığında alıyoruz
        server.execute(() -> {
            var p = server.getPlayerManager().getPlayer(id);
            if (p == null) return;
            hotbar = java.util.stream.IntStream.range(0, 9)
                    .mapToObj(i -> p.getInventory().getStack(i).copy()).toList();
        });
    }
}
