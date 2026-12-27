package dev.hypen;

import java.util.function.Function;
import net.minecraft.client.MinecraftClient;

public class Module {
    public final String id, name, category;
    /** HUD yazısı; yazısız modüllerde null. */
    public final Function<MinecraftClient, String> text;
    public boolean enabled;
    public int x = -1, y = -1;
    // Kişisel ayarlar: renk (0 = varsayılan), boyut, arka plan, simge, etiket
    public int color, size = 2;
    // Menüdeki anahtarın kayma durumu (0-1)
    public float anim, hover;
    // Aç/kapat tuşu (GLFW kodu, -1 = yok)
    public int key = -1;
    public boolean keyDown;
    public boolean bg = true, icon = true, label = true;
    // Son çizilen boyut (HUD editörü için)
    public int w, h;
    // Ekranda çizildiği yer (x/y -1 ise otomatik dizilir)
    public int sx, sy;

    public Module(String id, String name, String category, Function<MinecraftClient, String> text) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.text = text;
    }

    public boolean movable() {
        return category.equals("HUD");
    }

    public boolean keybindable() {
        return category.equals("Oyun") || category.equals("Görsel") || id.equals("stopwatch");
    }
}
