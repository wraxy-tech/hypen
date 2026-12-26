package dev.hypen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    public static double speed;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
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

    private static void crosshair(DrawContext ctx, int cx, int cy) {
        int c = color();
        if (Theme.crosshair == 0) ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, c);
        else if (Theme.crosshair == 1) {
            ctx.fill(cx - 4, cy, cx + 5, cy + 1, c);
            ctx.fill(cx, cy - 4, cx + 1, cy + 5, c);
        } else {
            for (int a = 0; a < 360; a += 15) {
                int x = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * 4);
                int y = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * 4);
                ctx.fill(x, y, x + 1, y + 1, c);
            }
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
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        if (Modules.on("lowhealth") && c.player.getHealth() <= 6 && !c.player.isCreative()) {
            ctx.fillGradient(0, 0, sw, sh / 4, 0x70FF0000, 0x00FF0000);
            ctx.fillGradient(0, sh - sh / 4, sw, sh, 0x00FF0000, 0x70FF0000);
        }
        if (Modules.on("crosshair")) crosshair(ctx, sw / 2, sh / 2);
        float scale = Theme.scale();
        int limitW = (int) (sw / scale), limitH = (int) (sh / scale);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(scale, scale);
        List<Module> visible = new ArrayList<>();
        Map<Module, String> texts = new HashMap<>();
        for (Module m : Modules.ALL.values()) {
            m.w = 0;
            m.h = 0;
            if (!m.movable() || !m.enabled || m.id.equals("crosshair")) continue;
            measure(c, m, editing, texts);
            if (m.w > 0) visible.add(m);
        }
        layout(visible, limitW, limitH);
        for (Module m : visible) {
            switch (m.id) {
                case "keys" -> keys(ctx, c, m.sx, m.sy);
                case "armor" -> {
                    if (texts.containsKey(m)) line(ctx, c, m, texts.get(m), color());
                    else armor(ctx, c, m.sx, m.sy);
                }
                case "potions" -> {
                    if (texts.containsKey(m)) line(ctx, c, m, texts.get(m), color());
                    else potions(ctx, c, m.sx, m.sy);
                }
                default -> line(ctx, c, m, texts.get(m), m.id.equals("durability") ? 0xFFFF5555 : color());
            }
        }
        ctx.getMatrices().popMatrix();
    }

    private static void textSize(MinecraftClient c, Module m, String s, Map<Module, String> texts) {
        texts.put(m, s);
        m.w = c.textRenderer.getWidth(s) + 19;
        m.h = 13;
    }

    private static void measure(MinecraftClient c, Module m, boolean editing, Map<Module, String> texts) {
        switch (m.id) {
            case "keys" -> {
                m.w = 59;
                m.h = 59;
            }
            case "armor" -> {
                int rows = 0;
                for (EquipmentSlot slot : ARMOR)
                    if (!c.player.getEquippedStack(slot).isEmpty()) rows++;
                if (rows > 0) {
                    m.w = 46;
                    m.h = rows * 18;
                } else if (editing) textSize(c, m, "Zırh", texts);
            }
            case "potions" -> {
                for (StatusEffectInstance e : c.player.getStatusEffects()) {
                    m.w = Math.max(m.w, c.textRenderer.getWidth(potionText(e)));
                    m.h += 11;
                }
                if (m.h == 0 && editing) textSize(c, m, "İksirler", texts);
            }
            case "durability" -> {
                ItemStack s = c.player.getMainHandStack();
                boolean low = s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() / 10;
                if (low || editing) textSize(c, m, "Dikkat: eşya kırılmak üzere!", texts);
            }
            default -> textSize(c, m, m.text.apply(c), texts);
        }
    }

    private static boolean overlaps(Module m, int x, int y, Module o) {
        return x < o.sx + o.w + 2 && x + m.w + 2 > o.sx && y < o.sy + o.h + 2 && y + m.h + 2 > o.sy;
    }

    /** Elle taşınanlar yerinde kalır; diğerleri boşluklara, sırayla sol ve sağ sütunlara dizilir. */
    private static void layout(List<Module> list, int width, int height) {
        List<Module> placed = new ArrayList<>();
        for (Module m : list) {
            if (m.x < 0) continue;
            m.sx = Math.max(0, Math.min(m.x, width - m.w));
            m.sy = Math.max(0, Math.min(m.y, height - m.h));
            placed.add(m);
        }
        int[] used = {4, 4};
        int side = 0, y = 4, columnW = 0;
        for (Module m : list) {
            if (m.x >= 0) continue;
            for (int tries = 0; tries < 200; tries++) {
                if (y + m.h > height - 4 && y > 4) {
                    used[side] += columnW + 4;
                    side = 1 - side;
                    y = 4;
                    columnW = 0;
                }
                int x = side == 0 ? used[0] : width - used[1] - m.w;
                Module hit = null;
                for (Module o : placed)
                    if (overlaps(m, x, y, o)) {
                        hit = o;
                        break;
                    }
                m.sx = x;
                m.sy = y;
                if (hit == null) break;
                y = hit.sy + hit.h + 2;
            }
            placed.add(m);
            y = m.sy + m.h + 2;
            columnW = Math.max(columnW, m.w);
        }
    }

    private static void line(DrawContext ctx, MinecraftClient c, Module m, String s, int color) {
        int x = m.sx, y = m.sy;
        if (Modules.on("background")) {
            Theme.round(ctx, x, y, m.w, m.h, 3, Theme.hudBg());
            ctx.fill(x, y + 3, x + 1, y + m.h - 3, Theme.accent());
        }
        Icons.draw(ctx, m.id, x + 3, y + 2);
        ctx.drawTextWithShadow(c.textRenderer, s, x + 16, y + 3, color);
    }

    private static void key(DrawContext ctx, MinecraftClient c, int x, int y, int w, String s, boolean down) {
        Theme.round(ctx, x, y, w, 19, 4, down ? Theme.accent() : Theme.hudBg());
        ctx.drawCenteredTextWithShadow(c.textRenderer, s, x + w / 2, y + 6, color());
    }

    private static void keys(DrawContext ctx, MinecraftClient c, int x, int y) {
        var o = c.options;
        key(ctx, c, x + 20, y, 19, "W", o.forwardKey.isPressed());
        key(ctx, c, x, y + 20, 19, "A", o.leftKey.isPressed());
        key(ctx, c, x + 20, y + 20, 19, "S", o.backKey.isPressed());
        key(ctx, c, x + 40, y + 20, 19, "D", o.rightKey.isPressed());
        key(ctx, c, x, y + 40, 29, "LMB", o.attackKey.isPressed());
        key(ctx, c, x + 30, y + 40, 29, "RMB", o.useKey.isPressed());
    }

    private static void armor(DrawContext ctx, MinecraftClient c, int x, int y) {
        int row = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack s = c.player.getEquippedStack(slot);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, x, y + row * 18);
            if (s.isDamageable())
                ctx.drawTextWithShadow(c.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), x + 20, y + row * 18 + 4, color());
            row++;
        }
    }

    private static String potionText(StatusEffectInstance e) {
        int sec = e.getDuration() / 20;
        return e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                + (e.isInfinite() ? "  ∞" : String.format("  %d:%02d", sec / 60, sec % 60));
    }

    private static void potions(DrawContext ctx, MinecraftClient c, int x, int y) {
        int row = 0;
        for (StatusEffectInstance e : c.player.getStatusEffects())
            ctx.drawTextWithShadow(c.textRenderer, potionText(e), x, y + row++ * 11, color());
    }
}
