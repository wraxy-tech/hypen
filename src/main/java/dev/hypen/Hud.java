package dev.hypen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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

    private static void crosshair(DrawContext ctx, int cx, int cy, int c) {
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


    public static void render(DrawContext ctx, boolean editing, float tick) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null || (c.options.hudHidden && !editing)) return;
        pollMouse(c);
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        if (Modules.on("lowhealth") && c.player.getHealth() <= Theme.HEALTHS[Theme.health] && !c.player.isCreative()) {
            ctx.fillGradient(0, 0, sw, sh / 4, 0x70FF0000, 0x00FF0000);
            ctx.fillGradient(0, sh - sh / 4, sw, sh, 0x00FF0000, 0x70FF0000);
        }
        if (Modules.on("crosshair")) crosshair(ctx, sw / 2, sh / 2, Theme.color(Modules.ALL.get("crosshair")));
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
            float size = Theme.SIZES[m.size];
            m.w = Math.round(m.w * size);
            m.h = Math.round(m.h * size);
            if (m.w > 0) visible.add(m);
        }
        layout(visible, limitW, limitH);
        for (Module m : visible) {
            float size = Theme.SIZES[m.size];
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(m.sx, m.sy);
            ctx.getMatrices().scale(size, size);
            int color = Theme.color(m);
            String text = texts.get(m);
            if (text != null)
                line(ctx, c, m, text, (m.id.equals("durability") || m.id.endsWith("warn")) && m.color == 0 ? 0xFFFF5555 : color);
            else switch (m.id) {
                case "keys" -> keys(ctx, c, m, color);
                case "armor" -> armor(ctx, c, color);
                case "potions" -> potions(ctx, c, m, color);
                default -> {}
            }
            ctx.getMatrices().popMatrix();
        }
        ctx.getMatrices().popMatrix();
    }

    private static void textSize(MinecraftClient c, Module m, String s, Map<Module, String> texts) {
        // "FPS: 60" -> etiket kapalıysa "60"
        int colon = s.indexOf(": ");
        if (!m.label && colon >= 0) s = s.substring(colon + 2);
        s = SmallCaps.of(s);
        texts.put(m, s);
        m.w = c.textRenderer.getWidth(s) + (m.icon ? 19 : 6);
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
                    int w = Math.max(c.textRenderer.getWidth(potionName(e)), c.textRenderer.getWidth(potionTime(e)))
                            + (m.icon ? 26 : 10);
                    m.w = Math.max(m.w, w);
                    m.h += 21;
                }
                if (m.h == 0 && editing) textSize(c, m, "İksirler", texts);
            }
            case "durability" -> {
                ItemStack s = c.player.getMainHandStack();
                boolean low = s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() / 10;
                if (low || editing) textSize(c, m, "Dikkat: eşya kırılmak üzere!", texts);
            }
            case "totemwarn" -> {
                boolean missing = !c.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
                if (missing || editing) textSize(c, m, "Sol elde totem yok!", texts);
            }
            case "armorwarn" -> {
                boolean low = false;
                for (EquipmentSlot slot : ARMOR) {
                    ItemStack s = c.player.getEquippedStack(slot);
                    low |= s.isDamageable() && s.getMaxDamage() - s.getDamage() <= s.getMaxDamage() / 10;
                }
                if (low || editing) textSize(c, m, "Zırhın kırılmak üzere!", texts);
            }
            case "fullwarn" -> {
                if (Modules.freeSlots(c) == 0 || editing) textSize(c, m, "Envanter dolu!", texts);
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
        int w = c.textRenderer.getWidth(s) + (m.icon ? 19 : 6);
        if (Modules.on("background") && m.bg) {
            Theme.round(ctx, 0, 0, w, 13, 3, Theme.hudBg());
            ctx.fill(0, 3, 1, 10, Theme.accent());
        }
        if (m.icon) Icons.draw(ctx, m.id, 3, 2);
        ctx.drawTextWithShadow(c.textRenderer, s, m.icon ? 16 : 3, 3, color);
    }

    private static void key(DrawContext ctx, MinecraftClient c, Module m, int x, int y, int w, String s, boolean down, int color) {
        if (down) Theme.round(ctx, x, y, w, 19, 4, Theme.accent());
        else if (m.bg) Theme.round(ctx, x, y, w, 19, 4, Theme.hudBg());
        ctx.drawCenteredTextWithShadow(c.textRenderer, SmallCaps.of(s), x + w / 2, y + 6, color);
    }

    private static void keys(DrawContext ctx, MinecraftClient c, Module m, int color) {
        var o = c.options;
        key(ctx, c, m, 20, 0, 19, "W", o.forwardKey.isPressed(), color);
        key(ctx, c, m, 0, 20, 19, "A", o.leftKey.isPressed(), color);
        key(ctx, c, m, 20, 20, 19, "S", o.backKey.isPressed(), color);
        key(ctx, c, m, 40, 20, 19, "D", o.rightKey.isPressed(), color);
        key(ctx, c, m, 0, 40, 29, "LMB", o.attackKey.isPressed(), color);
        key(ctx, c, m, 30, 40, 29, "RMB", o.useKey.isPressed(), color);
    }

    private static void armor(DrawContext ctx, MinecraftClient c, int color) {
        int row = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack s = c.player.getEquippedStack(slot);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, 0, row * 18);
            if (s.isDamageable())
                ctx.drawTextWithShadow(c.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()), 20, row * 18 + 4, color);
            row++;
        }
    }

    private static String roman(int amp) {
        return switch (amp + 1) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(amp + 1);
        };
    }

    private static String potionName(StatusEffectInstance e) {
        return SmallCaps.of(e.getEffectType().value().getName().getString()) + " " + roman(e.getAmplifier());
    }

    private static String potionTime(StatusEffectInstance e) {
        if (e.isInfinite()) return "∞";
        int sec = e.getDuration() / 20;
        return String.format("%d:%02d", sec / 60, sec % 60);
    }

    private static void potions(DrawContext ctx, MinecraftClient c, Module m, int color) {
        int row = 0;
        boolean drawBg = Modules.on("background") && m.bg;
        for (StatusEffectInstance e : c.player.getStatusEffects()) {
            int y = row++ * 21;
            String name = potionName(e);
            String time = potionTime(e);
            int w = Math.max(c.textRenderer.getWidth(name), c.textRenderer.getWidth(time)) + (m.icon ? 26 : 10);
            int effectCol = e.getEffectType().value().getColor() | 0xFF000000;
            if (drawBg) {
                Theme.round(ctx, 0, y, w, 19, 4, Theme.hudBg());
                ctx.fill(0, y + 3, 2, y + 16, effectCol);
            }
            if (m.icon) {
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(e.getEffectType()), 4, y + 2, 14, 14);
            }
            int tx = m.icon ? 21 : 5;
            int timeCol = !e.isInfinite() && e.getDuration() <= 200 ? 0xFFFF6B6B : 0xFFB8C0D4;
            ctx.drawTextWithShadow(c.textRenderer, name, tx, y + 2, color);
            ctx.drawTextWithShadow(c.textRenderer, time, tx, y + 10, timeCol);
        }
    }
}
