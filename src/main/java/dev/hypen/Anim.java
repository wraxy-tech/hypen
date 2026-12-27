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
