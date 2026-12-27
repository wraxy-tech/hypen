package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

/** İşaretli konumlar: uzaklık ve yön gösterir. */
public final class Waypoint {
    public static final String[] NAMES = {"İşaret", "Ev", "Farm", "Portal"};
    public static final String[] IDS = {"waypoint", "home", "farm", "portal"};
    public static final int[][] POS = new int[4][3];
    public static final String[] WORLDS = {"", "", "", ""};
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    public static int index(String id) {
        return java.util.Arrays.asList(IDS).indexOf(id);
    }

    public static void setHere(MinecraftClient c, int i) {
        if (c.player == null) return;
        POS[i] = new int[]{c.player.getBlockX(), c.player.getBlockY(), c.player.getBlockZ()};
        WORLDS[i] = c.world.getRegistryKey().getValue().toString();
    }

    public static String text(MinecraftClient c, int i) {
        String name = NAMES[i] + ": ";
        if (WORLDS[i].isEmpty()) return name + "-";
        if (!WORLDS[i].equals(c.world.getRegistryKey().getValue().toString())) return name + "başka boyutta";
        double dx = POS[i][0] + 0.5 - c.player.getX(), dz = POS[i][2] + 0.5 - c.player.getZ();
        float turn = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - c.player.getYaw());
        return name + (int) Math.hypot(dx, dz) + " m " + ARROWS[Math.floorMod(Math.round(turn / 45f), 8)];
    }
}
