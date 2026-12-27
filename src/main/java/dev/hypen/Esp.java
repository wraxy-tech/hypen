package dev.hypen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** 2B kutu, can barı, mesafe ve çizgi. */
public final class Esp {
    /** GameRenderer mixin'i her karede günceller. */
    public static float fov = 70;
    /** false: yalnızca görebildiğin hedefler. */
    public static boolean walls;

    public static void render(DrawContext ctx, float tick) {
        MinecraftClient c = MinecraftClient.getInstance();
        boolean boxes = Modules.on("esp2d"), tracers = Modules.on("tracer");
        boolean mobs = Modules.on("mobesp"), animals = Modules.on("animalesp"), items = Modules.on("itemesp");
        if ((!boxes && !tracers && !mobs && !animals && !items) || c.player == null || c.world == null || !c.options.getPerspective().isFirstPerson()) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        Vec3d eye = c.player.getCameraPosVec(tick);
        double yaw = Math.toRadians(c.player.getYaw(tick)), pitch = Math.toRadians(c.player.getPitch(tick));
        Vec3d forward = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d up = new Vec3d(-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), Math.cos(yaw) * Math.sin(pitch));
        double focal = h / 2.0 / Math.tan(Math.toRadians(fov) / 2);

        for (Entity p : c.world.getEntities()) {
            if (p == c.player || !p.isAlive() || p.isSpectator()) continue;
            boolean player = p instanceof PlayerEntity;
            int base_color;
            if (player && (boxes || tracers)) base_color = Theme.accent();
            else if (mobs && p instanceof Monster) base_color = 0xFFEF4444;
            else if (animals && p instanceof PassiveEntity) base_color = 0xFFFDE047;
            else if (items && p instanceof ItemEntity) base_color = 0xFFFFFFFF;
            else continue;
            if (!walls && !c.player.canSee(p)) continue;
            Vec3d base = p.getLerpedPos(tick);
            double half = p.getWidth() / 2.0;
            double minX = 1e9, minY = 1e9, maxX = -1e9, maxY = -1e9;
            boolean behind = false;
            for (int i = 0; i < 8; i++) {
                Vec3d rel = base.add((i & 1) == 0 ? -half : half, (i & 2) == 0 ? 0 : p.getHeight(),
                        (i & 4) == 0 ? -half : half).subtract(eye);
                double depth = rel.dotProduct(forward);
                if (depth < 0.1) {
                    behind = true;
                    break;
                }
                double sx = w / 2.0 + rel.dotProduct(right) / depth * focal;
                double sy = h / 2.0 - rel.dotProduct(up) / depth * focal;
                minX = Math.min(minX, sx);
                maxX = Math.max(maxX, sx);
                minY = Math.min(minY, sy);
                maxY = Math.max(maxY, sy);
            }
            if (behind || maxX < 0 || minX > w || maxY < 0 || minY > h) continue;
            int x1 = (int) Math.max(-10, minX), x2 = (int) Math.min(w + 10, maxX);
            int y1 = (int) Math.max(-10, minY), y2 = (int) Math.min(h + 10, maxY);
            double distance = c.player.distanceTo(p);
            // Yeşil: vuruş menzilinde (yaklaşık 3 blok)
            int color = player && distance <= 3.2 ? 0xFF22C55E : base_color;
            if (tracers && player) line(ctx, w / 2, h - 1, (x1 + x2) / 2, y2, color);
            if (player && !boxes) continue;
            ctx.fill(x1, y1, x2, y1 + 1, color);
            ctx.fill(x1, y2 - 1, x2, y2, color);
            ctx.fill(x1, y1, x1 + 1, y2, color);
            ctx.fill(x2 - 1, y1, x2, y2, color);
            if (p instanceof LivingEntity living) {
                float health = Math.min(1f, living.getHealth() / living.getMaxHealth());
                ctx.fill(x1 - 4, y1, x1 - 2, y2, 0xA0000000);
                ctx.fill(x1 - 4, y2 - Math.round((y2 - y1) * health), x1 - 2, y2,
                        0xFF000000 | java.awt.Color.HSBtoRGB(health / 3f, 0.8f, 1f));
            }
            ctx.drawCenteredTextWithShadow(c.textRenderer,
                    String.format("%s  %.1f m", (p instanceof ItemEntity item ? item.getStack().getName() : p.getName()).getString(), distance), (x1 + x2) / 2, y1 - 10, color);
        }
    }

    private static void line(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.min(600, Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1)));
        for (int i = 0; i <= steps; i++) {
            float t = steps == 0 ? 0 : i / (float) steps;
            int x = Math.round(x1 + (x2 - x1) * t), y = Math.round(y1 + (y2 - y1) * t);
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    /** İmlecin altında vuruş zamanlaması. */
    public static void hitGuide(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!Modules.on("hitguide") || c.player == null || !(c.targetedEntity instanceof PlayerEntity)) return;
        float charge = c.player.getAttackCooldownProgress(0f);
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2 + 14;
        ctx.fill(cx - 15, cy, cx + 15, cy + 3, 0xA0000000);
        ctx.fill(cx - 15, cy, cx - 15 + Math.round(30 * charge), cy + 3, charge >= 1f ? 0xFF22C55E : 0xFFF59E0B);
        if (charge >= 1f)
            ctx.drawCenteredTextWithShadow(c.textRenderer, SmallCaps.of("Vur!"), cx, cy + 6, 0xFF22C55E);
    }
}
