package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;

public class Esp extends Module {
    public static boolean walls = true;
    public static float fov = 70.0f;
    public double maxDistance = 128.0;

    public Esp() {
        super(
                "esp",
                "ESP",
                "Oyuncularin konumunu ve yonunu gosterir.",
                client -> client.world != null ? String.valueOf(countTargets(client)) : "0"
        );
    }

    public static void render(DrawContext ctx, float tickDelta) {
        Module mod = Modules.ALL.get("esp");
        if (!(mod instanceof Esp esp) || !esp.enabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        Vec3d camPos = client.gameRenderer.getCamera().getPos();

        float yaw = MathHelper.lerp(tickDelta, client.player.prevYaw, client.player.getYaw());
        float pitch = MathHelper.lerp(tickDelta, client.player.prevPitch, client.player.getPitch());

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive() || player.isRemoved()) continue;
            double distSq = client.player.squaredDistanceTo(player);
            if (distSq > esp.maxDistance * esp.maxDistance) continue;

            double x = MathHelper.lerp(tickDelta, player.lastRenderX, player.getX()) - camPos.x;
            double y = MathHelper.lerp(tickDelta, player.lastRenderY, player.getY()) + player.getHeight() * 0.5 - camPos.y;
            double z = MathHelper.lerp(tickDelta, player.lastRenderZ, player.getZ()) - camPos.z;

            Vector4f screen = projectToScreen(x, y, z, yaw, pitch, fov, width, height);
            if (screen != null && screen.w > 0 && screen.x >= 0 && screen.x <= width && screen.y >= 0 && screen.y <= height) {
                int sx = Math.round(screen.x);
                int sy = Math.round(screen.y);
                ctx.fill(sx - 8, sy - 14, sx + 8, sy + 14, 0x90FF3B3B);
                int dist = (int) Math.sqrt(distSq);
                ctx.drawCenteredTextWithShadow(client.textRenderer, player.getName().getString() + " [" + dist + "m]", sx, sy - 24, 0xFFFFFFFF);
            } else {
                double angle = Math.atan2(z, x) - Math.toRadians(yaw + 90.0);
                int cx = width / 2 + (int) (Math.cos(angle) * (width * 0.35));
                int cy = height / 2 + (int) (Math.sin(angle) * (height * 0.35));
                cx = MathHelper.clamp(cx, 16, width - 16);
                cy = MathHelper.clamp(cy, 16, height - 16);
                ctx.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xE0FF5555);
            }
        }
    }

    public static void hitGuide(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        ctx.fill(cx - 1, cy - 6, cx + 1, cy - 2, 0x80FFFFFF);
        ctx.fill(cx - 1, cy + 2, cx + 1, cy + 6, 0x80FFFFFF);
    }

    private static Vector4f projectToScreen(double dx, double dy, double dz, float yawDeg, float pitchDeg, float fovDeg, int width, int height) {
        double yawRad = Math.toRadians(-yawDeg);
        double pitchRad = Math.toRadians(-pitchDeg);

        double cosYaw = Math.cos(yawRad);
        double sinYaw = Math.sin(yawRad);
        double rx = dx * cosYaw - dz * sinYaw;
        double rz = dx * sinYaw + dz * cosYaw;

        double cosPitch = Math.cos(pitchRad);
        double sinPitch = Math.sin(pitchRad);
        double ry = dy * cosPitch - rz * sinPitch;
        double finalZ = dy * sinPitch + rz * cosPitch;

        if (finalZ <= 0.05) return null;

        double scale = 1.0 / Math.tan(Math.toRadians(fovDeg * 0.5));
        double aspect = (double) width / Math.max(1, height);
        double ndcX = (rx * scale / aspect) / finalZ;
        double ndcY = (ry * scale) / finalZ;

        float sx = (float) ((ndcX * 0.5 + 0.5) * width);
        float sy = (float) ((-ndcY * 0.5 + 0.5) * height);
        return new Vector4f(sx, sy, (float) finalZ, (float) finalZ);
    }

    private static int countTargets(MinecraftClient client) {
        int count = 0;
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p != client.player && p.isAlive()) count++;
        }
        return count;
    }
}
