package dev.hypen;

/** Kare hızından bağımsız yumuşak geçişler. */
public final class Anim {
    private static float zoom = 1f;
    private static long zoomTime = System.nanoTime();
    private static long chatStart, tabStart;
    private static boolean tabVisible;

    /** FOV bu sayıya bölünür. */
    public static float zoom(boolean active) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - zoomTime) / 1e9f);
        zoomTime = now;
        float target = active ? Theme.zoom() : 1f;
        if (!Modules.on("animzoom")) zoom = target;
        else zoom += (target - zoom) * (1 - (float) Math.exp(-dt * 12));
        return zoom;
    }

    /** 0'dan 1'e, sonda yavaşlayan ilerleme. */
    public static float ease(long start, int millis) {
        float left = 1 - Math.min(1f, (System.currentTimeMillis() - start) / (float) millis);
        return 1 - left * left * left;
    }

    /** Hedefe kare hızından bağımsız yaklaşır. */
    public static float approach(float value, float target, float dt, float speed) {
        return value + (target - value) * (1 - (float) Math.exp(-dt * speed));
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int x = a >>> shift & 255, y = b >>> shift & 255;
            out |= Math.round(x + (y - x) * t) << shift;
        }
        return out;
    }

    public static void newMessage() {
        chatStart = System.currentTimeMillis();
    }

    public static float chatOffset() {
        return Modules.on("animchat") ? (1 - ease(chatStart, 220)) * 9 : 0;
    }

    public static void tab(boolean visible) {
        if (visible && !tabVisible) tabStart = System.currentTimeMillis();
        tabVisible = visible;
    }

    public static float tabOffset() {
        return Modules.on("animtab") ? -(1 - ease(tabStart, 220)) * 40 : 0;
    }
}
