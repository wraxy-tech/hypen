package dev.hypen;

import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    public static double speed;
    @SuppressWarnings("unchecked")
    private static final ArrayDeque<Long>[] CLICKS = new ArrayDeque[]{new ArrayDeque<>(), new ArrayDeque<>()};
    private static final boolean[] DOWN = new boolean[2];

    public static int cps(int button) {
        return CLICKS[button].size();
    }

    private static void pollMouse(MinecraftClient c) {
        long now = System.currentTimeMillis();
        for (int b = 0; b < 2; b++) {
            boolean down = GLFW.glfwGetMouseButton(c.getWindow().getHandle(), b) == GLFW.GLFW_PRESS;
            if (down && !DOWN[b] && c.currentScreen == null) CLICKS[b].add(now);
            DOWN[b] = down;
            while (!CLICKS[b].isEmpty() && now - CLICKS[b].peekFirst() > 1000) CLICKS[b].removeFirst();
        }
    }

    private static int color() {
        if (!Modules.on("chroma")) return 0xFFFFFFFF;
        return 0xFF000000 | java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f);
    }

    public static void render(DrawContext ctx, boolean editing) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || (c.options.hudHidden && !editing)) return;
        pollMouse(c);
        if (Modules.on("crosshair")) {
            int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
            ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, color());
        }
        int autoX = 4, autoY = 4;
        for (Module m : Modules.ALL.values()) {
            if (!m.movable() || !m.enabled || m.id.equals("crosshair")) continue;
            // Yerleşmemiş modüller sütun sütun dizilir
            if (m.x < 0) {
                int need = m.id.equals("keys") ? 62 : m.id.equals("armor") ? 74 : 14;
                if (autoY + need > ctx.getScaledWindowHeight()) {
                    autoY = 4;
                    autoX += 130;
                }
                m.x = autoX;
                m.y = autoY;
                autoY += need;
            }
            int x = Math.max(0, Math.min(m.x, ctx.getScaledWindowWidth() - 20));
            int y = Math.max(0, Math.min(m.y, ctx.getScaledWindowHeight() - 10));
            switch (m.id) {
                case "keys" -> keys(ctx, c, m, x, y);
                case "armor" -> armor(ctx, c, m, x, y, editing);
                case "potions" -> potions(ctx, c, m, x, y, editing);
                case "durability" -> {
                    ItemStack s = c.player.getMainHandStack();
                    boolean low = s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() / 10;
                    if (low || editing) line(ctx, c, m, x, y, "Dikkat: eşya kırılmak üzere!", 0xFFFF5555);
                }
                default -> line(ctx, c, m, x, y, m.text.apply(c), color());
            }
        }
    }

    private static void line(DrawContext ctx, MinecraftClient c, Module m, int x, int y, String s, int color) {
        m.w = c.textRenderer.getWidth(s) + 6;
        m.h = 13;
        if (Modules.on("background")) ctx.fill(x, y, x + m.w, y + m.h, 0x80000000);
        ctx.drawTextWithShadow(c.textRenderer, s, x + 3, y + 3, color);
    }

    private static void key(DrawContext ctx, MinecraftClient c, int x, int y, int w, String s, boolean down) {
        ctx.fill(x, y, x + w, y + 19, down ? 0xC0FFFFFF : 0x80000000);
        ctx.drawCenteredTextWithShadow(c.textRenderer, s, x + w / 2, y + 6, down ? 0xFF000000 : color());
    }

    private static void keys(DrawContext ctx, MinecraftClient c, Module m, int x, int y) {
        var o = c.options;
        key(ctx, c, x + 20, y, 19, "W", o.forwardKey.isPressed());
        key(ctx, c, x, y + 20, 19, "A", o.leftKey.isPressed());
        key(ctx, c, x + 20, y + 20, 19, "S", o.backKey.isPressed());
        key(ctx, c, x + 40, y + 20, 19, "D", o.rightKey.isPressed());
        key(ctx, c, x, y + 40, 29, "LMB", o.attackKey.isPressed());
        key(ctx, c, x + 30, y + 40, 29, "RMB", o.useKey.isPressed());
        m.w = 59;
        m.h = 59;
    }

    private static void armor(DrawContext ctx, MinecraftClient c, Module m, int x, int y, boolean editing) {
        int row = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = c.player.getEquippedStack(slot);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, x, y + row * 18);
            if (s.isDamageable())
                ctx.drawTextWithShadow(c.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), x + 20, y + row * 18 + 4, color());
            row++;
        }
        if (row == 0 && editing) line(ctx, c, m, x, y, "Zırh", color());
        else {
            m.w = 46;
            m.h = row * 18;
        }
    }

    private static void potions(DrawContext ctx, MinecraftClient c, Module m, int x, int y, boolean editing) {
        int row = 0, width = 0;
        for (StatusEffectInstance e : c.player.getStatusEffects()) {
            int sec = e.getDuration() / 20;
            String s = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                    + (e.isInfinite() ? "  ∞" : String.format("  %d:%02d", sec / 60, sec % 60));
            ctx.drawTextWithShadow(c.textRenderer, s, x, y + row * 11, color());
            width = Math.max(width, c.textRenderer.getWidth(s));
            row++;
        }
        if (row == 0 && editing) line(ctx, c, m, x, y, "İksirler", color());
        else {
            m.w = width;
            m.h = row * 11;
        }
    }
}
