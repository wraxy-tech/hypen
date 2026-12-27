package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

/** Tek bir işaretli konum: uzaklık ve yön gösterir. */
public final class Waypoint {
    public static int x, y, z;
    public static String world = "";
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    public static void setHere(MinecraftClient c) {
        if (c.player == null) return;
        x = c.player.getBlockX();
        y = c.player.getBlockY();
        z = c.player.getBlockZ();
        world = c.world.getRegistryKey().getValue().toString();
    }

    public static String text(MinecraftClient c) {
        if (world.isEmpty()) return "İşaret: -";
        if (!world.equals(c.world.getRegistryKey().getValue().toString())) return "İşaret: başka boyutta";
        double dx = x + 0.5 - c.player.getX(), dz = z + 0.5 - c.player.getZ();
        float turn = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - c.player.getYaw());
        return "İşaret: " + (int) Math.hypot(dx, dz) + " m " + ARROWS[Math.floorMod(Math.round(turn / 45f), 8)];
    }
}
