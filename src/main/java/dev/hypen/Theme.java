package dev.hypen;

import net.minecraft.client.gui.DrawContext;

/** Görünüm ayarları ve yuvarlak köşeli çizim. */
public final class Theme {
    public static final String[] ACCENT_NAMES = {"Mavi", "Mor", "Yeşil", "Kırmızı", "Turuncu", "Pembe"};
    private static final int[] ACCENTS = {0xFF3B82F6, 0xFF8B5CF6, 0xFF22C55E, 0xFFEF4444, 0xFFF59E0B, 0xFFEC4899};
    public static final float[] SCALES = {0.75f, 1f, 1.25f, 1.5f};
    public static final int[] BG_ALPHAS = {0x40, 0x80, 0xB0, 0xE0};
    public static final int[] ZOOMS = {2, 4, 6, 8};
    public static final String[] CROSSHAIRS = {"Nokta", "Artı", "Daire"};

    public static final String[] COLOR_NAMES = {"Varsayılan", "Mavi", "Kırmızı", "Yeşil", "Sarı", "Pembe", "Gökkuşağı"};
    private static final int[] COLORS = {0xFFFFFFFF, 0xFF60A5FA, 0xFFF87171, 0xFF4ADE80, 0xFFFDE047, 0xFFF472B6};
    public static final float[] SIZES = {0.6f, 0.8f, 1f, 1.25f, 1.5f};
    public static final int[] HEALTHS = {4, 6, 8, 10};
    public static int health = 1;

    private static int rainbow() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f);
    }

    /** Modülün yazı rengi. */
    public static int color(Module m) {
        if (m.color == COLORS.length) return rainbow();
        if (m.color == 0 && Modules.on("chroma")) return rainbow();
        return COLORS[m.color];
    }

    public static int accent, scale = 1, bg = 1, zoom = 1, crosshair;

    public static int accent() { return ACCENTS[accent]; }
    public static float scale() { return SCALES[scale]; }
    public static int hudBg() { return BG_ALPHAS[bg] << 24 | 0x0B0B10; }
    public static int zoom() { return ZOOMS[zoom]; }

    public static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int cut = r - (int) Math.round(Math.sqrt(r * r - d * d));
            ctx.fill(x + cut, y + i, x + w - cut, y + i + 1, color);
            ctx.fill(x + cut, y + h - i - 1, x + w - cut, y + h - i, color);
        }
        ctx.fill(x, y + r, x + w, y + h - r, color);
    }
}
