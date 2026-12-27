package dev.hypen;

import net.minecraft.client.gui.DrawContext;

/** Oyun dışı menülerin hareketli mavi arka planı. */
public final class Backdrop {
    public static void draw(DrawContext ctx, int w, int h) {
        ctx.fillGradient(0, 0, w, h, 0xFF0B1022, 0xFF05060C);
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 60; i++) {
            int x = (int) ((i * 97 + time * (3 + i % 5)) % (w + 10)) - 5;
            int y = (int) (h - (i * 53 + time * (6 + i % 7)) % (h + 10));
            int size = 1 + i % 2;
            ctx.fill(x, y, x + size, y + size, (0x30 + i % 4 * 0x18) << 24 | 0x60A5FA);
        }
        ctx.fillGradient(0, h - h / 3, w, h, 0x003B82F6, 0x303B82F6);
    }
}
