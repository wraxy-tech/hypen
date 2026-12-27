package dev.hypen;

import java.util.Random;
import java.util.function.IntBinaryOperator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * 3D kozmetikler ve ek pelerinler için dokuları çalışma zamanında üretip kaydeder.
 * Böylece ekstra PNG dosyası gerekmeden tüm 3D modeller ve pelerinler eksiksiz çalışır.
 */
public final class CosmeticTextures {
    public static final Identifier WHITE = Identifier.of("hypen", "textures/hypen_white.png");
    private static boolean registered;

    public static void ensureRegistered() {
        if (registered) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getTextureManager() == null) return;
        registered = true;

        var tm = client.getTextureManager();

        // 1x1 saf beyaz doku (tüm 3D kozmetik geometrisi için renklenebilir)
        NativeImage white = new NativeImage(NativeImage.Format.RGBA, 1, 1, false);
        white.setColorArgb(0, 0, 0xFFFFFFFF);
        NativeImageBackedTexture whiteTex = new NativeImageBackedTexture(() -> "hypen_white", white);
        whiteTex.upload();
        tm.registerTexture(WHITE, whiteTex);

        // 5 prosedürel 64x32 pelerin dokusu (klasik cape.png zaten resources içinde mevcut)
        registerCape(tm, "cape_galaxy", 0xFF241452, 0xFF18103E, galaxyPainter());
        registerCape(tm, "cape_fire", 0xFF411010, 0xFF5F1610, CosmeticTextures::firePixel);
        registerCape(tm, "cape_emerald", 0xFF16965C, 0xFF0E603E, CosmeticTextures::emeraldPixel);
        registerCape(tm, "cape_sakura", 0xFF6E3056, 0xFFA84C7A, CosmeticTextures::sakuraPixel);
        registerCape(tm, "cape_shadow", 0xFF141A26, 0xFF26A5E1, CosmeticTextures::shadowPixel);
    }

    private static void registerCape(net.minecraft.client.texture.TextureManager tm,
                                     String name, int topCol, int sideCol, IntBinaryOperator painter) {
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, 64, 32, false);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                img.setColorArgb(x, y, 0x00000000);
            }
        }
        // Ön yüz (1..10, 1..16) ve arka yüz (12..21, 1..16)
        for (int py = 0; py < 16; py++) {
            for (int px = 0; px < 10; px++) {
                int argb = painter.applyAsInt(px, py);
                img.setColorArgb(1 + px, 1 + py, argb);
                img.setColorArgb(12 + px, 1 + py, argb);
            }
        }
        // Üst, alt ve yan kenarlar
        for (int x = 1; x <= 10; x++) img.setColorArgb(x, 0, topCol);
        for (int x = 11; x <= 20; x++) img.setColorArgb(x, 0, sideCol);
        for (int y = 1; y <= 16; y++) {
            img.setColorArgb(0, y, sideCol);
            img.setColorArgb(11, y, sideCol);
        }
        Identifier id = Identifier.of("hypen", "textures/" + name + ".png");
        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "hypen_" + name, img);
        tex.upload();
        tm.registerTexture(id, tex);
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static int argb(int r, int g, int b) {
        return 0xFF000000 | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static IntBinaryOperator galaxyPainter() {
        int[][] stars = new int[10][16];
        Random rng = new Random(42);
        for (int i = 0; i < 22; i++) {
            stars[rng.nextInt(10)][rng.nextInt(16)] = rng.nextBoolean() ? 2 : 1;
        }
        return (x, y) -> {
            if (stars[x][y] == 2) return 0xFFFFFAE1;
            if (stars[x][y] == 1) return 0xFFC3E1FF;
            double t = y / 15.0;
            double swirl = Math.sin(x * 0.65 + y * 0.38) * 0.5 + 0.5;
            int r = (int) (14 + 42 * swirl + 55 * t * (1 - swirl));
            int g = (int) (10 + 18 * swirl + 15 * (1 - t));
            int b = (int) (42 + 85 * t + 65 * swirl);
            if (x == 0 || x == 9 || y == 15) { r += 38; g += 24; b += 55; }
            return argb(r, g, b);
        };
    }

    private static int firePixel(int x, int y) {
        double t = y / 15.0;
        double wave = Math.sin(x * 0.9 + y * 0.55) * 0.25 + Math.cos(x * 0.5 - y * 0.4) * 0.15;
        double f = Math.max(0.0, Math.min(1.0, t + wave * 0.7));
        int r, g, b;
        if (f < 0.35) {
            r = (int) (28 + f * 260);
            g = (int) (10 + f * 30);
            b = (int) (18 + f * 20);
        } else if (f < 0.7) {
            double k = (f - 0.35) / 0.35;
            r = (int) (140 + k * 105);
            g = (int) (22 + k * 92);
            b = (int) (18 - k * 10);
        } else {
            double k = (f - 0.7) / 0.3;
            r = 255;
            g = (int) (120 + k * 125);
            b = (int) (12 + k * 85);
        }
        if ((x == 0 || x == 9) && y < 13) { r += 20; g += 8; }
        return argb(r, g, b);
    }

    private static int emeraldPixel(int x, int y) {
        double t = y / 15.0;
        double d = Math.abs(x - 4.5) + Math.abs(y - 7.5) * 0.75;
        if (x == 0 || x == 9 || y == 0 || y == 15) return argb(28, 196, 118);
        if (d < 2.0) return argb(140, 255, 195);
        if (d < 3.4) return argb(34, 212, 128);
        if (d < 4.1) return argb(14, 122, 76);
        return argb((int) (8 + 12 * (1 - t)), (int) (38 + 46 * t), (int) (30 + 30 * t));
    }

    private static int sakuraPixel(int x, int y) {
        int h = x * 31 + y * 17;
        if ((x == 2 && y == 3) || (x == 7 && y == 2) || (x == 4 && y == 6) || (x == 8 && y == 7)
                || (x == 1 && y == 9) || (x == 5 && y == 10) || (x == 3 && y == 13) || (x == 6 && y == 12)) {
            return (h % 3 == 0) ? 0xFFFFDCEB : 0xFFFFA5CD;
        }
        if (x == 0 || x == 9 || y == 15) return argb(248, 175, 210);
        double t = y / 15.0;
        return argb((int) (58 + 145 * t), (int) (28 + 86 * t), (int) (52 + 108 * t));
    }

    private static int shadowPixel(int x, int y) {
        if (x == 0 || x == 9 || y == 15) return argb(56, 198, 255);
        double dx = Math.abs(x - 4.5);
        if (y >= 4 && y <= 12 && Math.abs((y - 5) - (4.5 - dx) * 1.4) < 0.7) {
            return argb(85, 228, 255);
        }
        int grid = ((x + y) % 2) * 5;
        return argb(14 + grid, 16 + grid, 24 + grid);
    }
}
